package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DefaultSeedData
import com.example.data.GreenPropertiesRepository
import com.example.data.model.ApprovalStatus
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.components.AdminSecurityGateDialog
import com.example.ui.components.AuthGateScreen
import com.example.ui.components.CompactFooterAndSellCta
import com.example.ui.components.GreenPropertiesTopBar
import com.example.ui.components.UserProfilePhoneModal
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HelpContactScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.SellPropertyScreen
import com.example.ui.screens.WebsiteViewScreen
import com.example.ui.theme.GreenPropertiesTheme
import com.example.ui.viewmodel.GreenPropertiesViewModel
import com.example.ui.viewmodel.TopDestination
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GreenPropertiesTheme {
                GreenPropertiesRoot()
            }
        }
    }
}

@Composable
fun GreenPropertiesRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {}
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthGateScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: GreenPropertiesViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        GreenPropertiesViewModel(
                            repository = GreenPropertiesRepository(db),
                            currentUserId = uid
                        )
                    }
                }
            )
            GreenPropertiesAuthenticatedApp(
                viewModel = viewModel,
                userEmail = user.email.orEmpty(),
                onSignOut = {
                    GoogleAuthHelper.signOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun GreenPropertiesAuthenticatedApp(
    viewModel: GreenPropertiesViewModel,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val activeDestination by viewModel.activeDestination.collectAsStateWithLifecycle()
    val societies by viewModel.filteredSocieties.collectAsStateWithLifecycle()
    val societiesRawState by viewModel.societiesState.collectAsStateWithLifecycle()
    val blockConfigsState by viewModel.blockConfigsState.collectAsStateWithLifecycle()
    val approvedListings by viewModel.filteredApprovedListings.collectAsStateWithLifecycle()
    val allApprovedState by viewModel.approvedPropertiesState.collectAsStateWithLifecycle()
    val mySubmissionsState by viewModel.mySubmissionsState.collectAsStateWithLifecycle()
    val myLeadsState by viewModel.myLeadsState.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val adminPropertiesState by viewModel.adminAllPropertiesState.collectAsStateWithLifecycle()
    val adminLeadsState by viewModel.adminAllLeadsState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminAllUsersState.collectAsStateWithLifecycle()

    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val mediaCache by viewModel.propertyMediaCache.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val showAdminModal by viewModel.showAdminAuthModal.collectAsStateWithLifecycle()
    val showProfileModal by viewModel.showProfileModal.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = activeDestination != TopDestination.MARKETPLACE) {
        viewModel.navigateTo(TopDestination.MARKETPLACE)
    }

    val allSocieties = (societiesRawState as? UiState.Success)?.data ?: DefaultSeedData.defaultSocieties
    val blockConfigs = (blockConfigsState as? UiState.Success)?.data ?: DefaultSeedData.defaultBlockConfigs
    val allApproved = (allApprovedState as? UiState.Success)?.data ?: emptyList()
    val approvedCountBySociety = remember(allApproved) {
        allApproved.groupingBy { it.societyId }.eachCount()
    }
    val mySubmissions = (mySubmissionsState as? UiState.Success)?.data ?: emptyList()
    val myLeads = (myLeadsState as? UiState.Success)?.data ?: emptyList()
    val userProfile = (userProfileState as? UiState.Success)?.data
    val adminProperties = (adminPropertiesState as? UiState.Success)?.data ?: emptyList()
    val adminLeads = (adminLeadsState as? UiState.Success)?.data ?: emptyList()
    val adminUsers = (adminUsersState as? UiState.Success)?.data ?: emptyList()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            GreenPropertiesTopBar(
                activeDestination = activeDestination,
                userEmail = userEmail,
                isVerifiedAdmin = viewModel.isVerifiedAdminAccount,
                onNavigate = viewModel::navigateTo,
                onOpenProfile = { viewModel.openProfileModal(true) },
                onSignOut = onSignOut
            )
        },
        bottomBar = {
            if (activeDestination != TopDestination.WEBSITE_VIEW) {
                CompactFooterAndSellCta(
                    showSellCta = activeDestination != TopDestination.SELL_PROPERTY && activeDestination != TopDestination.ADMIN_PANEL,
                    onSellClick = { viewModel.navigateTo(TopDestination.SELL_PROPERTY) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeDestination) {
                TopDestination.MARKETPLACE -> MarketplaceScreen(
                    societies = societies,
                    approvedListings = approvedListings,
                    allApprovedCountBySociety = approvedCountBySociety,
                    filters = filters,
                    mediaCache = mediaCache,
                    userProfile = userProfile,
                    userEmail = userEmail,
                    isBusy = isBusy,
                    onUpdateFilters = viewModel::updateFilters,
                    onSelectSociety = viewModel::selectSociety,
                    onLoadMedia = { propId -> viewModel.loadPropertyMedia(propId, asAdmin = false, approvedOnly = true) },
                    onSubmitLead = { name, phone, property, msg, done ->
                        viewModel.submitBuyerEscrowLead(name, phone, userEmail, property, msg, done)
                    }
                )

                TopDestination.WEBSITE_VIEW -> WebsiteViewScreen(
                    userEmail = userEmail,
                    userProfile = userProfile,
                    isVerifiedAdmin = viewModel.isVerifiedAdminAccount,
                    societies = allSocieties,
                    blockConfigs = blockConfigs,
                    approvedProperties = allApproved,
                    allPropertiesAdmin = adminProperties,
                    allLeadsAdmin = adminLeads,
                    onSubmitLead = { property, name, phone, msg ->
                        viewModel.submitBuyerEscrowLead(name, phone, userEmail, property, msg) {}
                    },
                    onSubmitProperty = { listing, sName, sPhone ->
                        viewModel.submitPropertyListing(listing, sName, sPhone, userEmail, emptyList(), false) {}
                    },
                    onApproveProperty = viewModel::adminApproveProperty,
                    onDisapproveProperty = viewModel::adminDisapproveProperty,
                    onUpdateLeadStatus = { leadId, status -> viewModel.updateLead(leadId, status, "") },
                    onResetAdminPin = { phone, newPin -> viewModel.resetAdminPin(phone, newPin, {}, {}) }
                )

                TopDestination.SELL_PROPERTY -> SellPropertyScreen(
                    societies = allSocieties,
                    blockConfigs = blockConfigs,
                    mySubmissions = mySubmissions,
                    userProfile = userProfile,
                    userEmail = userEmail,
                    isBusy = isBusy,
                    onSubmitListing = { listing, sName, sPhone, sEmail, images, onDone ->
                        viewModel.submitPropertyListing(
                            listing = listing,
                            sellerName = sName,
                            sellerPhone = sPhone,
                            sellerEmail = sEmail,
                            compressedImagesBase64 = images,
                            asAdminDirectSave = false,
                            onComplete = onDone
                        )
                    },
                    onDeletePending = viewModel::deleteProperty
                )

                TopDestination.HELP_CONTACT -> HelpContactScreen(
                    societies = allSocieties,
                    myLeads = myLeads
                )

                TopDestination.ADMIN_PANEL -> AdminPanelScreen(
                    societies = allSocieties,
                    blockConfigs = blockConfigs,
                    allProperties = adminProperties,
                    allLeads = adminLeads,
                    allUsers = adminUsers,
                    mediaCache = mediaCache,
                    isBusy = isBusy,
                    onLoadMediaAdmin = { propId -> viewModel.loadPropertyMedia(propId, asAdmin = true, approvedOnly = false) },
                    onFetchSellerContact = viewModel::fetchPrivateSellerContactForAdmin,
                    onApproveProperty = viewModel::adminApproveProperty,
                    onDisapproveProperty = viewModel::adminDisapproveProperty,
                    onDelistProperty = viewModel::adminDelistProperty,
                    onSavePropertyAdmin = { listing, sName, sPhone, photos, onDone ->
                        viewModel.submitPropertyListing(
                            listing = listing,
                            sellerName = sName,
                            sellerPhone = sPhone,
                            sellerEmail = userEmail,
                            compressedImagesBase64 = photos,
                            asAdminDirectSave = true,
                            onComplete = onDone
                        )
                    },
                    onDeleteProperty = viewModel::deleteProperty,
                    onSaveSociety = viewModel::saveSociety,
                    onDeleteSociety = viewModel::deleteSociety,
                    onSaveBlockConfig = viewModel::saveBlockConfig,
                    onDeleteBlockConfig = viewModel::deleteBlockConfig,
                    onUpdateLead = viewModel::updateLead,
                    onDeleteLead = viewModel::deleteLead,
                    onUpdateUserRole = viewModel::updateUserRole,
                    onSeedCloud = viewModel::seedCloudDatabase,
                    onGenerateBackupJson = viewModel::generateBackupJson,
                    onImportBackupJson = viewModel::importBackupJson,
                    onNotify = viewModel::postMessage
                )
            }
        }
    }

    if (showAdminModal) {
        AdminSecurityGateDialog(
            currentEmail = userEmail,
            isVerifiedAdminAccount = viewModel.isVerifiedAdminAccount,
            isBusy = isBusy,
            onDismiss = viewModel::closeAdminAuthModal,
            onVerifyPin = viewModel::verifyAdminPinAndEnter,
            onResetPin = viewModel::resetAdminPin
        )
    }

    if (showProfileModal) {
        UserProfilePhoneModal(
            profile = userProfile,
            userEmail = userEmail,
            isVerifiedAdmin = viewModel.isVerifiedAdminAccount,
            isBusy = isBusy,
            onDismiss = { viewModel.openProfileModal(false) },
            onSave = viewModel::saveUserContactProfile
        )
    }
}
