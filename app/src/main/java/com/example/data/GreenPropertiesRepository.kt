package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.AdminSecurityConfig
import com.example.data.model.AppConstants
import com.example.data.model.ApprovalStatus
import com.example.data.model.BlockConfig
import com.example.data.model.EscrowLead
import com.example.data.model.HousingSociety
import com.example.data.model.LeadStatus
import com.example.data.model.PropertyListing
import com.example.data.model.PropertyMedia
import com.example.data.model.SellerPrivateContact
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID

class GreenPropertiesRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUser(): FirebaseUser {
        return auth.currentUser
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun requireUserId(): String = requireUser().uid

    fun isVerifiedAdminSession(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(AppConstants.ADMIN_EMAIL, ignoreCase = false)
    }

    private fun <T> Flow<T>.wrapFirestoreLogging(operation: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(ex, operation, path)
            }
            throw error
        }

    // --- USER PROFILE ---
    suspend fun ensureCurrentUserProfile(): Result<UserProfile> = try {
        val user = requireUser()
        val uid = user.uid
        val docRef = db.collection("users").document(uid)
        val snap = docRef.get().await()
        if (snap.exists()) {
            val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(userId = uid, displayName = user.displayName ?: "Member", email = user.email ?: "")
            Result.success(existing)
        } else {
            val initialRole = if (isVerifiedAdminSession()) UserRole.ADMIN.name else UserRole.BUYER.name
            val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "Member").take(80)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to displayName,
                "email" to (user.email ?: "user@greenproperties.pk"),
                "phone" to "",
                "phoneVerified" to false,
                "role" to initialRole,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val created = docRef.get().await().toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(id = uid, userId = uid, displayName = displayName, email = user.email ?: "", role = initialRole)
            Result.success(created)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
        Result.failure(e)
    }

    fun observeCurrentUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.GET, path, uid)
        )
    }

    suspend fun updateMyContactProfile(displayName: String, normalizedPhone: String, phoneVerified: Boolean, role: UserRole): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(displayName.trim().length in 1..80) { "Name must be 1-80 characters" }
            val safeRole = if (role == UserRole.ADMIN && !isVerifiedAdminSession()) UserRole.BUYER else role
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to displayName.trim().take(80),
                    "phone" to normalizedPhone.take(25),
                    "phoneVerified" to phoneVerified,
                    "role" to safeRole.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "users", uid)
        )
    }

    suspend fun adminUpdateUserRole(targetUserId: String, newRole: UserRole): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            require(isVerifiedAdminSession()) { "Only verified Admin can update user roles" }
            require(targetUserId.isNotBlank())
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "role" to newRole.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- HOUSING SOCIETIES & BLOCK CONFIGS ---
    fun observeSocieties(): Flow<List<HousingSociety>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("societies")
                .snapshots()
                .map { snap -> snap.toObjects(HousingSociety::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "societies", uid)
        )
    }

    fun observeBlockConfigs(): Flow<List<BlockConfig>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("blockConfigs")
                .snapshots()
                .map { snap -> snap.toObjects(BlockConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "blockConfigs", uid)
        )
    }

    suspend fun saveSociety(society: HousingSociety): Result<Unit> {
        val id = society.id.takeIf { it.isNotBlank() } ?: slugifyId(society.name)
        val path = "societies/$id"
        return try {
            require(isVerifiedAdminSession()) { "Only verified Admin can manage societies" }
            require(society.name.trim().length in 2..120) { "Society name must be 2-120 chars" }
            require(society.city.trim().length in 2..60) { "City must be 2-60 chars" }
            val docRef = db.collection("societies").document(id)
            val exists = docRef.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "name" to society.name.trim().take(120),
                "city" to society.city.trim().take(60),
                "description" to society.description.trim().take(1000),
                "comingSoon" to society.comingSoon,
                "approvalAuthority" to society.approvalAuthority.trim().take(60),
                "nocNumber" to society.nocNumber.trim().take(80),
                "registryOffice" to society.registryOffice.trim().take(200),
                "helpline" to society.helpline.trim().take(30),
                "agentName" to society.agentName.trim().take(80),
                "agentPhone" to society.agentPhone.trim().take(30),
                "agentDesignation" to society.agentDesignation.trim().take(80),
                "developedBlocks" to society.developedBlocks.take(50),
                "underDevelopedBlocks" to society.underDevelopedBlocks.take(50),
                "residentialTypes" to society.residentialTypes.take(10),
                "commercialTypes" to society.commercialTypes.take(10),
                "residentialSizes" to society.residentialSizes.take(25),
                "commercialSizes" to society.commercialSizes.take(25),
                "allowSell" to society.allowSell,
                "allowRent" to society.allowRent,
                "requirePlotNumber" to society.requirePlotNumber,
                "showInstallmentBreakdown" to society.showInstallmentBreakdown,
                "requireMapPin" to society.requireMapPin,
                "requirePhotos" to society.requirePhotos,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSociety(societyId: String): Result<Unit> {
        val path = "societies/$societyId"
        return try {
            require(isVerifiedAdminSession()) { "Admin required" }
            db.collection("societies").document(societyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBlockConfig(config: BlockConfig): Result<Unit> {
        val id = config.id.takeIf { it.isNotBlank() }
            ?: slugifyId("${config.societyId}_${config.blockName}_${config.tier}")
        val path = "blockConfigs/$id"
        return try {
            require(isVerifiedAdminSession()) { "Admin required" }
            val docRef = db.collection("blockConfigs").document(id)
            val exists = docRef.get().await().exists()
            val payload = mutableMapOf<String, Any>(
                "societyId" to config.societyId,
                "blockName" to config.blockName.trim().take(80),
                "tier" to config.tier,
                "residentialSizes" to config.residentialSizes.take(25),
                "commercialSizes" to config.commercialSizes.take(25),
                "allowRent" to config.allowRent,
                "showInstallmentBreakdown" to config.showInstallmentBreakdown,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload).await()
            } else {
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBlockConfig(configId: String): Result<Unit> {
        val path = "blockConfigs/$configId"
        return try {
            require(isVerifiedAdminSession()) { "Admin required" }
            db.collection("blockConfigs").document(configId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- PROPERTIES & MEDIA & ESCROW ISOLATED CONTACTS ---
    fun observeApprovedProperties(): Flow<List<PropertyListing>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("properties")
                .whereEqualTo("approvalStatus", ApprovalStatus.APPROVED.name)
                .snapshots()
                .map { snap -> snap.toObjects(PropertyListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "properties", uid)
        )
    }

    fun observeMySubmittedProperties(): Flow<List<PropertyListing>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("properties")
                .whereEqualTo("ownerId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(PropertyListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "properties", uid)
        )
    }

    fun observeAllPropertiesAdmin(): Flow<List<PropertyListing>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("properties")
                .snapshots()
                .map { snap -> snap.toObjects(PropertyListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "properties", uid)
        )
    }

    suspend fun fetchPropertyMedia(propertyId: String, isAdminQuery: Boolean, approvedOnly: Boolean): Result<List<PropertyMedia>> = try {
        val uid = requireUserId()
        val col = db.collection("properties").document(propertyId).collection("media")
        val query = when {
            isAdminQuery && isVerifiedAdminSession() -> col
            approvedOnly -> col.whereEqualTo("approvalStatus", ApprovalStatus.APPROVED.name)
            else -> col.whereEqualTo("ownerId", uid)
        }
        val list = query.get().await()
            .toObjects(PropertyMedia::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.sortOrder }
        Result.success(list)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "properties/$propertyId/media")
        Result.failure(e)
    }

    suspend fun fetchPrivateSellerContact(propertyId: String): Result<SellerPrivateContact?> = try {
        requireUserId()
        val snap = db.collection("properties").document(propertyId)
            .collection("privateContact").document("seller")
            .get().await()
        Result.success(snap.toObject(SellerPrivateContact::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "properties/$propertyId/privateContact/seller")
        Result.failure(e)
    }

    suspend fun submitOrSaveProperty(
        listing: PropertyListing,
        sellerName: String,
        sellerPhone: String,
        sellerEmail: String,
        compressedImagesBase64: List<String>,
        asAdminDirectSave: Boolean = false
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val propertyId = listing.id.takeIf { it.isNotBlank() } ?: "prop_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "properties/$propertyId"
        return try {
            val isAdmin = asAdminDirectSave && isVerifiedAdminSession()
            val status = if (isAdmin) listing.approvalStatus else ApprovalStatus.PENDING.name
            val docRef = db.collection("properties").document(propertyId)
            val existingSnap = docRef.get().await()
            val ownerToUse = if (existingSnap.exists()) {
                existingSnap.getString("ownerId") ?: uid
            } else {
                uid
            }

            val cleanMedia = compressedImagesBase64.take(5)
            val finalMediaCount = if (cleanMedia.isNotEmpty()) cleanMedia.size.toLong() else listing.mediaCount

            val rawPayload: Map<String, Any?> = mapOf(
                "ownerId" to ownerToUse,
                "societyId" to listing.societyId,
                "societyName" to listing.societyName.take(120),
                "purpose" to listing.purpose,
                "blockTier" to listing.blockTier,
                "blockName" to listing.blockName.take(80),
                "zone" to listing.zone,
                "propertyType" to listing.propertyType,
                "sizeLabel" to listing.sizeLabel.take(40),
                "plotNumber" to listing.plotNumber.take(40),
                "pricePkr" to listing.pricePkr.coerceAtLeast(0L),
                "landCostPkr" to listing.landCostPkr.coerceAtLeast(0L),
                "developmentChargesPkr" to listing.developmentChargesPkr.coerceAtLeast(0L),
                "totalBookingPricePkr" to listing.totalBookingPricePkr.coerceAtLeast(0L),
                "paidAmountPkr" to listing.paidAmountPkr.coerceAtLeast(0L),
                "latitude" to listing.latitude,
                "longitude" to listing.longitude,
                "mapsUrl" to listing.mapsUrl.take(300),
                "description" to listing.description.take(2000),
                "mediaCount" to finalMediaCount,
                "coverSampleKey" to listing.coverSampleKey.takeIf { it.isNotBlank() },
                "approvalStatus" to status,
                "disapprovalTags" to if (isAdmin) listing.disapprovalTags.take(10) else emptyList<String>(),
                "disapprovalReason" to if (isAdmin) listing.disapprovalReason.take(500) else "",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            val payload = rawPayload.filterValues { it != null } as MutableMap<String, Any>
            if (!existingSnap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
            }

            val batch = db.batch()
            if (!existingSnap.exists()) {
                batch.set(docRef, payload)
            } else {
                batch.update(docRef, payload)
            }

            val contactRef = docRef.collection("privateContact").document("seller")
            val contactExists = contactRef.get().await().exists()
            val contactPayload = mutableMapOf<String, Any>(
                "ownerId" to ownerToUse,
                "sellerName" to sellerName.trim().ifBlank { "Property Owner" }.take(80),
                "sellerPhone" to sellerPhone.trim().ifBlank { "+923008006322" }.take(25),
                "sellerEmail" to sellerEmail.trim().take(120),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!contactExists) {
                contactPayload["createdAt"] = FieldValue.serverTimestamp()
                batch.set(contactRef, contactPayload)
            } else {
                batch.update(contactRef, contactPayload)
            }

            if (cleanMedia.isNotEmpty()) {
                val existingMedia = docRef.collection("media").get().await()
                existingMedia.documents.forEach { batch.delete(it.reference) }
                cleanMedia.forEachIndexed { idx, base64 ->
                    val mediaRef = docRef.collection("media").document("media_${idx}_${UUID.randomUUID().toString().take(6)}")
                    batch.set(
                        mediaRef,
                        mapOf(
                            "ownerId" to ownerToUse,
                            "approvalStatus" to status,
                            "sortOrder" to idx.toLong(),
                            "imageBase64" to base64.take(440000),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(propertyId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetPropertyApproval(
        propertyId: String,
        newStatus: ApprovalStatus,
        tags: List<String> = emptyList(),
        reason: String = ""
    ): Result<Unit> {
        val path = "properties/$propertyId"
        return try {
            require(isVerifiedAdminSession()) { "Only verified Admin can audit properties" }
            val docRef = db.collection("properties").document(propertyId)
            val mediaDocs = docRef.collection("media").get().await()
            val batch = db.batch()
            batch.update(
                docRef,
                mapOf(
                    "approvalStatus" to newStatus.name,
                    "disapprovalTags" to tags.take(10),
                    "disapprovalReason" to reason.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            mediaDocs.documents.forEach { mediaDoc ->
                batch.update(mediaDoc.reference, mapOf("approvalStatus" to newStatus.name))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProperty(propertyId: String): Result<Unit> {
        val path = "properties/$propertyId"
        return try {
            requireUserId()
            val docRef = db.collection("properties").document(propertyId)
            val mediaDocs = docRef.collection("media").get().await()
            val batch = db.batch()
            mediaDocs.documents.forEach { batch.delete(it.reference) }
            if (isVerifiedAdminSession()) {
                val contactRef = docRef.collection("privateContact").document("seller")
                if (contactRef.get().await().exists()) {
                    batch.delete(contactRef)
                }
            }
            batch.delete(docRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ESCROW BUYER LEADS CRM ---
    fun observeMyLeads(): Flow<List<EscrowLead>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("leads")
                .whereEqualTo("buyerId", uid)
                .snapshots()
                .map { it.toObjects(EscrowLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "leads", uid)
        )
    }

    fun observeAllLeadsAdmin(): Flow<List<EscrowLead>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("leads")
                .snapshots()
                .map { it.toObjects(EscrowLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .wrapFirestoreLogging(OperationType.LIST, "leads", uid)
        )
    }

    suspend fun submitBuyerLead(
        buyerName: String,
        buyerPhone: String,
        buyerEmail: String,
        property: PropertyListing,
        message: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in required"))
        val leadId = "lead_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "leads/$leadId"
        return try {
            require(buyerName.trim().length in 1..80) { "Enter your name" }
            require(buyerPhone.trim().length in 5..25) { "Enter a valid phone number" }
            val summary = "${property.sizeLabel} ${property.propertyType} • ${property.blockName} (${com.example.data.model.formatPkr(property.pricePkr)})".take(200)
            val payload = mapOf(
                "buyerId" to uid,
                "buyerName" to buyerName.trim().take(80),
                "buyerPhone" to buyerPhone.trim().take(25),
                "buyerEmail" to buyerEmail.trim().take(120),
                "propertyId" to property.id,
                "propertySummary" to summary,
                "societyName" to property.societyName.take(120),
                "message" to message.trim().take(500),
                "status" to LeadStatus.NEW.name,
                "adminNotes" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("leads").document(leadId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateLead(leadId: String, status: LeadStatus, adminNotes: String): Result<Unit> {
        val path = "leads/$leadId"
        return try {
            require(isVerifiedAdminSession()) { "Admin required" }
            db.collection("leads").document(leadId).update(
                mapOf(
                    "status" to status.name,
                    "adminNotes" to adminNotes.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteLead(leadId: String): Result<Unit> {
        val path = "leads/$leadId"
        return try {
            require(isVerifiedAdminSession()) { "Admin required" }
            db.collection("leads").document(leadId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN SECURITY PIN CONFIG ---
    suspend fun verifyAdminPin(pinInput: String): Result<Boolean> = try {
        require(isVerifiedAdminSession()) { "Verified Admin Google account required" }
        val snap = db.collection("adminSecurity").document("config").get().await()
        val expectedHash = snap.getString("pinHash") ?: sha256(AppConstants.DEFAULT_ADMIN_PIN)
        Result.success(sha256(pinInput.trim()) == expectedHash)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "adminSecurity/config")
        Result.failure(e)
    }

    suspend fun resetAdminPinWithOfficialPhone(phoneInput: String, newPin: String): Result<Unit> = try {
        require(isVerifiedAdminSession()) { "Verified Admin Google account required" }
        require(com.example.data.model.isAdminRecoveryPhone(phoneInput)) {
            "Rejected: Admin PIN reset is strictly locked to official number +923008006322 (03008006322)."
        }
        require(newPin.trim().length in 4..20) { "New Admin Password/PIN must be 4-20 characters" }
        db.collection("adminSecurity").document("config").set(
            mapOf(
                "pinHash" to sha256(newPin.trim()),
                "recoveryPhone" to AppConstants.ADMIN_RECOVERY_PHONE_E164,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "adminSecurity/config")
        Result.failure(e)
    }

    // --- SEEDING & JSON BACKUP ---
    suspend fun seedDefaultsToFirestore(forceOverwrite: Boolean = false): Result<Int> = try {
        require(isVerifiedAdminSession()) { "Only verified Admin can seed Cloud Firestore" }
        val uid = requireUserId()
        val existingSocieties = db.collection("societies").get().await()
        if (!forceOverwrite && !existingSocieties.isEmpty) {
            return Result.success(0)
        }
        var count = 0
        DefaultSeedData.defaultSocieties.forEach { soc ->
            saveSociety(soc).getOrThrow()
            count++
        }
        DefaultSeedData.defaultBlockConfigs.forEach { cfg ->
            saveBlockConfig(cfg).getOrThrow()
            count++
        }
        DefaultSeedData.defaultProperties(uid).forEach { (prop, contact) ->
            submitOrSaveProperty(
                listing = prop,
                sellerName = contact.sellerName,
                sellerPhone = contact.sellerPhone,
                sellerEmail = contact.sellerEmail,
                compressedImagesBase64 = emptyList(),
                asAdminDirectSave = true
            ).getOrThrow()
            count++
        }
        DefaultSeedData.defaultLeads(uid).forEach { lead ->
            val ref = db.collection("leads").document(lead.id)
            if (!ref.get().await().exists() || forceOverwrite) {
                ref.set(
                    mapOf(
                        "buyerId" to lead.buyerId,
                        "buyerName" to lead.buyerName,
                        "buyerPhone" to lead.buyerPhone,
                        "buyerEmail" to lead.buyerEmail,
                        "propertyId" to lead.propertyId,
                        "propertySummary" to lead.propertySummary,
                        "societyName" to lead.societyName,
                        "message" to lead.message,
                        "status" to lead.status,
                        "adminNotes" to lead.adminNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                count++
            }
        }
        val secRef = db.collection("adminSecurity").document("config")
        if (!secRef.get().await().exists()) {
            secRef.set(
                mapOf(
                    "pinHash" to sha256(AppConstants.DEFAULT_ADMIN_PIN),
                    "recoveryPhone" to AppConstants.ADMIN_RECOVERY_PHONE_E164,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        Result.success(count)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "seed")
        Result.failure(e)
    }

    suspend fun exportBackupJson(
        societies: List<HousingSociety>,
        blockConfigs: List<BlockConfig>,
        properties: List<PropertyListing>,
        leads: List<EscrowLead>
    ): String {
        val root = JSONObject()
        root.put("brand", AppConstants.BRAND_NAME)
        root.put("domain", AppConstants.OFFICIAL_DOMAIN)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val socArr = JSONArray()
        societies.forEach { s ->
            socArr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("city", s.city)
                put("description", s.description)
                put("comingSoon", s.comingSoon)
                put("approvalAuthority", s.approvalAuthority)
                put("nocNumber", s.nocNumber)
                put("registryOffice", s.registryOffice)
                put("helpline", s.helpline)
                put("agentName", s.agentName)
                put("agentPhone", s.agentPhone)
                put("agentDesignation", s.agentDesignation)
                put("developedBlocks", JSONArray(s.developedBlocks))
                put("underDevelopedBlocks", JSONArray(s.underDevelopedBlocks))
                put("residentialTypes", JSONArray(s.residentialTypes))
                put("commercialTypes", JSONArray(s.commercialTypes))
                put("residentialSizes", JSONArray(s.residentialSizes))
                put("commercialSizes", JSONArray(s.commercialSizes))
                put("allowSell", s.allowSell)
                put("allowRent", s.allowRent)
                put("requirePlotNumber", s.requirePlotNumber)
                put("showInstallmentBreakdown", s.showInstallmentBreakdown)
                put("requireMapPin", s.requireMapPin)
                put("requirePhotos", s.requirePhotos)
            })
        }
        root.put("societies", socArr)

        val cfgArr = JSONArray()
        blockConfigs.forEach { c ->
            cfgArr.put(JSONObject().apply {
                put("id", c.id)
                put("societyId", c.societyId)
                put("blockName", c.blockName)
                put("tier", c.tier)
                put("residentialSizes", JSONArray(c.residentialSizes))
                put("commercialSizes", JSONArray(c.commercialSizes))
                put("allowRent", c.allowRent)
                put("showInstallmentBreakdown", c.showInstallmentBreakdown)
            })
        }
        root.put("blockConfigs", cfgArr)

        val propArr = JSONArray()
        properties.forEach { p ->
            propArr.put(JSONObject().apply {
                put("id", p.id)
                put("societyId", p.societyId)
                put("societyName", p.societyName)
                put("purpose", p.purpose)
                put("blockTier", p.blockTier)
                put("blockName", p.blockName)
                put("zone", p.zone)
                put("propertyType", p.propertyType)
                put("sizeLabel", p.sizeLabel)
                put("plotNumber", p.plotNumber)
                put("pricePkr", p.pricePkr)
                put("landCostPkr", p.landCostPkr)
                put("developmentChargesPkr", p.developmentChargesPkr)
                put("totalBookingPricePkr", p.totalBookingPricePkr)
                put("paidAmountPkr", p.paidAmountPkr)
                put("mapsUrl", p.mapsUrl)
                put("description", p.description)
                put("approvalStatus", p.approvalStatus)
            })
        }
        root.put("properties", propArr)

        val leadArr = JSONArray()
        leads.forEach { l ->
            leadArr.put(JSONObject().apply {
                put("id", l.id)
                put("buyerName", l.buyerName)
                put("buyerPhone", l.buyerPhone)
                put("propertySummary", l.propertySummary)
                put("societyName", l.societyName)
                put("status", l.status)
                put("adminNotes", l.adminNotes)
            })
        }
        root.put("leads", leadArr)
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Result<Int> = try {
        require(isVerifiedAdminSession()) { "Admin required for backup import" }
        val root = JSONObject(jsonText)
        var imported = 0
        val socArr = root.optJSONArray("societies") ?: JSONArray()
        for (i in 0 until socArr.length()) {
            val o = socArr.getJSONObject(i)
            val society = HousingSociety(
                id = o.optString("id"),
                name = o.optString("name"),
                city = o.optString("city"),
                description = o.optString("description"),
                comingSoon = o.optBoolean("comingSoon", false),
                approvalAuthority = o.optString("approvalAuthority", "LDA Approved"),
                nocNumber = o.optString("nocNumber"),
                registryOffice = o.optString("registryOffice"),
                helpline = o.optString("helpline"),
                agentName = o.optString("agentName"),
                agentPhone = o.optString("agentPhone"),
                agentDesignation = o.optString("agentDesignation"),
                developedBlocks = o.optJSONArray("developedBlocks").toStringList(),
                underDevelopedBlocks = o.optJSONArray("underDevelopedBlocks").toStringList(),
                residentialTypes = o.optJSONArray("residentialTypes").toStringList().ifEmpty { listOf("PLOT", "HOUSE") },
                commercialTypes = o.optJSONArray("commercialTypes").toStringList().ifEmpty { listOf("PLOT", "SHOP", "PLAZA") },
                residentialSizes = o.optJSONArray("residentialSizes").toStringList(),
                commercialSizes = o.optJSONArray("commercialSizes").toStringList(),
                allowSell = o.optBoolean("allowSell", true),
                allowRent = o.optBoolean("allowRent", true),
                requirePlotNumber = o.optBoolean("requirePlotNumber", true),
                showInstallmentBreakdown = o.optBoolean("showInstallmentBreakdown", true),
                requireMapPin = o.optBoolean("requireMapPin", true),
                requirePhotos = o.optBoolean("requirePhotos", true)
            )
            saveSociety(society).getOrThrow()
            imported++
        }
        val cfgArr = root.optJSONArray("blockConfigs") ?: JSONArray()
        for (i in 0 until cfgArr.length()) {
            val o = cfgArr.getJSONObject(i)
            saveBlockConfig(
                BlockConfig(
                    id = o.optString("id"),
                    societyId = o.optString("societyId"),
                    blockName = o.optString("blockName"),
                    tier = o.optString("tier", "DEVELOPED"),
                    residentialSizes = o.optJSONArray("residentialSizes").toStringList(),
                    commercialSizes = o.optJSONArray("commercialSizes").toStringList(),
                    allowRent = o.optBoolean("allowRent", true),
                    showInstallmentBreakdown = o.optBoolean("showInstallmentBreakdown", false)
                )
            ).getOrThrow()
            imported++
        }
        Result.success(imported)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i)
                if (item.isNotBlank()) add(item)
            }
        }
    }

    private fun slugifyId(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(64)
        return cleaned.ifBlank { "id_${UUID.randomUUID().toString().take(12)}" }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
