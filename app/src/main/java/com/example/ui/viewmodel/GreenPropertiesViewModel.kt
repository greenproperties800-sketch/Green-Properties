package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultSeedData
import com.example.data.GreenPropertiesRepository
import com.example.data.model.ApprovalStatus
import com.example.data.model.BlockConfig
import com.example.data.model.BlockTier
import com.example.data.model.EscrowLead
import com.example.data.model.HousingSociety
import com.example.data.model.LeadStatus
import com.example.data.model.ListingPurpose
import com.example.data.model.PropertyListing
import com.example.data.model.PropertyMedia
import com.example.data.model.PropertyType
import com.example.data.model.PropertyZone
import com.example.data.model.SellerPrivateContact
import com.example.data.model.SortOption
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class MarketplaceFilters(
    val societySearchQuery: String = "",
    val selectedSocietyId: String? = null,
    val purpose: ListingPurpose? = null,
    val blockTier: BlockTier? = null,
    val blockName: String? = null,
    val zone: PropertyZone? = null,
    val propertyType: PropertyType? = null,
    val sizeLabel: String? = null,
    val sortOption: SortOption = SortOption.LATEST
)

enum class TopDestination {
    MARKETPLACE,
    WEBSITE_VIEW,
    SELL_PROPERTY,
    HELP_CONTACT,
    ADMIN_PANEL
}

class GreenPropertiesViewModel(
    private val repository: GreenPropertiesRepository,
    val currentUserId: String
) : ViewModel() {

    val isVerifiedAdminAccount: Boolean = repository.isVerifiedAdminSession()

    private val _activeDestination = MutableStateFlow(TopDestination.MARKETPLACE)
    val activeDestination: StateFlow<TopDestination> = _activeDestination.asStateFlow()

    private val _isAdminGateUnlocked = MutableStateFlow(false)
    val isAdminGateUnlocked: StateFlow<Boolean> = _isAdminGateUnlocked.asStateFlow()

    private val _showAdminAuthModal = MutableStateFlow(false)
    val showAdminAuthModal: StateFlow<Boolean> = _showAdminAuthModal.asStateFlow()

    private val _showProfileModal = MutableStateFlow(false)
    val showProfileModal: StateFlow<Boolean> = _showProfileModal.asStateFlow()

    private val _filters = MutableStateFlow(MarketplaceFilters())
    val filters: StateFlow<MarketplaceFilters> = _filters.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _propertyMediaCache = MutableStateFlow<Map<String, List<PropertyMedia>>>(emptyMap())
    val propertyMediaCache: StateFlow<Map<String, List<PropertyMedia>>> = _propertyMediaCache.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeCurrentUserProfile()
        .toUiState("Failed to load profile")

    val societiesState: StateFlow<UiState<List<HousingSociety>>> = repository.observeSocieties()
        .map { list ->
            list.ifEmpty { DefaultSeedData.defaultSocieties }
        }
        .toUiState("Failed to load housing societies")

    val blockConfigsState: StateFlow<UiState<List<BlockConfig>>> = repository.observeBlockConfigs()
        .map { list ->
            list.ifEmpty { DefaultSeedData.defaultBlockConfigs }
        }
        .toUiState("Failed to load block configurations")

    val approvedPropertiesState: StateFlow<UiState<List<PropertyListing>>> = repository.observeApprovedProperties()
        .map { list ->
            list.ifEmpty {
                DefaultSeedData.defaultProperties(currentUserId)
                    .map { it.first }
                    .filter { it.approvalStatus == ApprovalStatus.APPROVED.name }
            }
        }
        .toUiState("Failed to load verified listings")

    val mySubmissionsState: StateFlow<UiState<List<PropertyListing>>> = repository.observeMySubmittedProperties()
        .toUiState("Failed to load your submissions")

    val myLeadsState: StateFlow<UiState<List<EscrowLead>>> = repository.observeMyLeads()
        .toUiState("Failed to load your inquiries")

    // Admin streams (only active when verified admin account is signed in)
    val adminAllPropertiesState: StateFlow<UiState<List<PropertyListing>>> =
        if (isVerifiedAdminAccount) {
            repository.observeAllPropertiesAdmin().toUiState("Failed to load admin inventory")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val adminAllLeadsState: StateFlow<UiState<List<EscrowLead>>> =
        if (isVerifiedAdminAccount) {
            repository.observeAllLeadsAdmin().toUiState("Failed to load Escrow CRM leads")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val adminAllUsersState: StateFlow<UiState<List<UserProfile>>> =
        if (isVerifiedAdminAccount) {
            repository.observeAllUsersAdmin().toUiState("Failed to load users")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    val filteredSocieties: StateFlow<List<HousingSociety>> = combine(
        societiesState,
        filters
    ) { state, currentFilters ->
        val list = (state as? UiState.Success)?.data ?: DefaultSeedData.defaultSocieties
        val q = currentFilters.societySearchQuery.trim().lowercase()
        if (q.isEmpty()) list
        else list.filter {
            it.name.lowercase().contains(q) ||
                it.city.lowercase().contains(q) ||
                it.approvalAuthority.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DefaultSeedData.defaultSocieties)

    val filteredApprovedListings: StateFlow<List<PropertyListing>> = combine(
        approvedPropertiesState,
        filters
    ) { state, f ->
        val all = (state as? UiState.Success)?.data ?: emptyList()
        val filtered = all.filter { prop ->
            (f.selectedSocietyId == null || prop.societyId == f.selectedSocietyId) &&
                (f.purpose == null || prop.purpose == f.purpose.name) &&
                (f.blockTier == null || prop.blockTier == f.blockTier.name) &&
                (f.blockName == null || prop.blockName == f.blockName) &&
                (f.zone == null || prop.zone == f.zone.name) &&
                (f.propertyType == null || prop.propertyType == f.propertyType.name) &&
                (f.sizeLabel == null || prop.sizeLabel == f.sizeLabel)
        }
        when (f.sortOption) {
            SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.pricePkr }
            SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.pricePkr }
            SortOption.LATEST -> filtered.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureCurrentUserProfile()
            if (isVerifiedAdminAccount) {
                repository.seedDefaultsToFirestore(forceOverwrite = false)
            }
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("GreenPropVM", fallbackError, rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun navigateTo(destination: TopDestination) {
        if (destination == TopDestination.ADMIN_PANEL) {
            if (isVerifiedAdminAccount && _isAdminGateUnlocked.value) {
                _activeDestination.value = TopDestination.ADMIN_PANEL
            } else {
                _showAdminAuthModal.value = true
            }
        } else {
            _activeDestination.value = destination
        }
    }

    fun closeAdminAuthModal() {
        _showAdminAuthModal.value = false
    }

    fun openProfileModal(open: Boolean) {
        _showProfileModal.value = open
    }

    fun updateFilters(transform: (MarketplaceFilters) -> MarketplaceFilters) {
        _filters.value = transform(_filters.value)
    }

    fun selectSociety(societyId: String?) {
        _filters.value = _filters.value.copy(
            selectedSocietyId = societyId,
            blockName = null,
            sizeLabel = null
        )
    }

    fun loadPropertyMedia(propertyId: String, asAdmin: Boolean = false, approvedOnly: Boolean = true) {
        if (_propertyMediaCache.value.containsKey(propertyId)) return
        viewModelScope.launch {
            repository.fetchPropertyMedia(propertyId, asAdmin, approvedOnly).onSuccess { list ->
                _propertyMediaCache.value = _propertyMediaCache.value + (propertyId to list)
            }
        }
    }

    fun invalidateMediaCache(propertyId: String) {
        _propertyMediaCache.value = _propertyMediaCache.value - propertyId
    }

    suspend fun fetchPrivateSellerContactForAdmin(propertyId: String): Result<SellerPrivateContact?> {
        return repository.fetchPrivateSellerContact(propertyId)
    }

    fun verifyAdminPinAndEnter(pinInput: String, onError: (String) -> Unit) {
        if (!isVerifiedAdminAccount) {
            onError("Access denied: Only greenproperties800@gmail.com can access the Admin Panel.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            repository.verifyAdminPin(pinInput).onSuccess { ok ->
                if (ok) {
                    _isAdminGateUnlocked.value = true
                    _showAdminAuthModal.value = false
                    _activeDestination.value = TopDestination.ADMIN_PANEL
                } else {
                    onError("Incorrect Admin Password / Security PIN.")
                }
            }.onFailure { err ->
                onError(err.localizedMessage ?: "Verification failed")
            }
            _isBusy.value = false
        }
    }

    fun resetAdminPin(phoneInput: String, newPin: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.resetAdminPinWithOfficialPhone(phoneInput, newPin)
                .onSuccess {
                    _statusMessage.value = "Admin Password updated after verifying +923008006322."
                    onSuccess()
                }
                .onFailure { onError(it.localizedMessage ?: "Reset rejected") }
            _isBusy.value = false
        }
    }

    fun saveUserContactProfile(displayName: String, phone: String, phoneVerified: Boolean, role: UserRole) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateMyContactProfile(displayName, phone, phoneVerified, role)
                .onSuccess {
                    _statusMessage.value = "Profile & contact settings saved to Cloud Firestore."
                    _showProfileModal.value = false
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to update profile" }
            _isBusy.value = false
        }
    }

    fun submitPropertyListing(
        listing: PropertyListing,
        sellerName: String,
        sellerPhone: String,
        sellerEmail: String,
        compressedImagesBase64: List<String>,
        asAdminDirectSave: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitOrSaveProperty(
                listing = listing,
                sellerName = sellerName,
                sellerPhone = sellerPhone,
                sellerEmail = sellerEmail,
                compressedImagesBase64 = compressedImagesBase64,
                asAdminDirectSave = asAdminDirectSave
            ).onSuccess { id ->
                invalidateMediaCache(id)
                _statusMessage.value = if (asAdminDirectSave) {
                    "Inventory listing saved & synced to Cloud Firestore."
                } else {
                    "Submitted! Your property is now in PENDING Admin Audit Queue."
                }
                onComplete()
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Failed to submit property"
            }
            _isBusy.value = false
        }
    }

    fun submitBuyerEscrowLead(
        buyerName: String,
        buyerPhone: String,
        buyerEmail: String,
        property: PropertyListing,
        message: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.submitBuyerLead(buyerName, buyerPhone, buyerEmail, property, message)
                .onSuccess {
                    _statusMessage.value = "Inquiry routed to Green Properties Escrow Desk. Our agent will contact you shortly."
                    onSuccess()
                }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to submit inquiry"
                }
            _isBusy.value = false
        }
    }

    fun adminApproveProperty(propertyId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSetPropertyApproval(propertyId, ApprovalStatus.APPROVED)
                .onSuccess { _statusMessage.value = "Listing approved and pushed LIVE to Marketplace." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Approval failed" }
            _isBusy.value = false
        }
    }

    fun adminDisapproveProperty(propertyId: String, tags: List<String>, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSetPropertyApproval(propertyId, ApprovalStatus.DISAPPROVED, tags, reason)
                .onSuccess { _statusMessage.value = "Listing marked Disapproved with audit tags." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Action failed" }
            _isBusy.value = false
        }
    }

    fun adminDelistProperty(propertyId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminSetPropertyApproval(propertyId, ApprovalStatus.PENDING, emptyList(), "Delisted by Admin for re-verification")
                .onSuccess { _statusMessage.value = "Listing delisted from live feed." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Delist failed" }
            _isBusy.value = false
        }
    }

    fun deleteProperty(propertyId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteProperty(propertyId)
                .onSuccess { _statusMessage.value = "Property permanently deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Delete failed" }
            _isBusy.value = false
        }
    }

    fun saveSociety(society: HousingSociety, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveSociety(society)
                .onSuccess {
                    _statusMessage.value = "Housing Society '${society.name}' saved."
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Save failed" }
            _isBusy.value = false
        }
    }

    fun deleteSociety(societyId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteSociety(societyId)
                .onSuccess { _statusMessage.value = "Housing Society removed." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Delete failed" }
            _isBusy.value = false
        }
    }

    fun saveBlockConfig(config: BlockConfig, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveBlockConfig(config)
                .onSuccess {
                    _statusMessage.value = "Block config for '${config.blockName}' saved."
                    onDone()
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Save failed" }
            _isBusy.value = false
        }
    }

    fun deleteBlockConfig(configId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.deleteBlockConfig(configId)
                .onSuccess { _statusMessage.value = "Block override deleted." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Delete failed" }
            _isBusy.value = false
        }
    }

    fun updateLead(leadId: String, status: LeadStatus, notes: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminUpdateLead(leadId, status, notes)
                .onSuccess { _statusMessage.value = "Escrow lead updated to ${status.label}." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Lead update failed" }
            _isBusy.value = false
        }
    }

    fun deleteLead(leadId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminDeleteLead(leadId)
                .onSuccess { _statusMessage.value = "Lead deleted from CRM." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Delete failed" }
            _isBusy.value = false
        }
    }

    fun updateUserRole(targetUserId: String, role: UserRole) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.adminUpdateUserRole(targetUserId, role)
                .onSuccess { _statusMessage.value = "User role updated to ${role.name}." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Role update failed" }
            _isBusy.value = false
        }
    }

    fun seedCloudDatabase(forceOverwrite: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedDefaultsToFirestore(forceOverwrite)
                .onSuccess { count ->
                    _statusMessage.value = if (count > 0) {
                        "Synced $count records to Cloud Firestore."
                    } else {
                        "Cloud Firestore already has active societies."
                    }
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Cloud sync failed" }
            _isBusy.value = false
        }
    }

    suspend fun generateBackupJson(): String {
        val societies = (societiesState.value as? UiState.Success)?.data ?: emptyList()
        val configs = (blockConfigsState.value as? UiState.Success)?.data ?: emptyList()
        val properties = (adminAllPropertiesState.value as? UiState.Success)?.data ?: emptyList()
        val leads = (adminAllLeadsState.value as? UiState.Success)?.data ?: emptyList()
        return repository.exportBackupJson(societies, configs, properties, leads)
    }

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.importBackupJson(jsonText)
                .onSuccess { count -> _statusMessage.value = "Imported $count records to Cloud Firestore." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Invalid backup JSON" }
            _isBusy.value = false
        }
    }
}
