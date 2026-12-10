package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

object AppConstants {
    const val OFFICIAL_DOMAIN = "greenproperties.pk"
    const val BRAND_NAME = "GREEN PROPERTIES"
    const val ADMIN_EMAIL = "greenproperties800@gmail.com"
    const val ADMIN_RECOVERY_PHONE_E164 = "+923008006322"
    const val ADMIN_RECOVERY_PHONE_LOCAL = "03008006322"
    const val DEFAULT_ADMIN_PIN = "800632"

    const val YOUTUBE_URL = "https://www.youtube.com/@greenpropertiesusmanmalik"
    const val FACEBOOK_URL = "https://www.facebook.com/greenpropertiesusmanmalik"
    const val TIKTOK_URL = "https://www.tiktok.com/@greenproperties800"

    val APPROVAL_AUTHORITIES = listOf(
        "LDA Approved",
        "RDA Approved",
        "DHA Autonomous",
        "CDA Approved",
        "TMA Approved",
        "FDA Approved",
        "NOC Under Process"
    )

    val DISAPPROVAL_TAGS = listOf(
        "WATERMARK_PHONE_DETECTED",
        "UNREALISTIC_PRICE",
        "INVALID_LOCATION",
        "UNCLEAR_MEDIA",
        "DUPLICATE_SUBMISSION"
    )

    val ALL_RESIDENTIAL_SIZES = listOf("3 Marla", "3.5 Marla", "5 Marla", "7 Marla", "8 Marla", "10 Marla", "1 Kanal", "2 Kanal")
    val ALL_COMMERCIAL_SIZES = listOf("2 Marla", "4 Marla", "5 Marla", "8 Marla", "10 Marla")
}

enum class UserRole {
    BUYER, SELLER, ADMIN;
    companion object {
        fun fromRaw(raw: String?): UserRole = entries.firstOrNull { it.name == raw } ?: BUYER
    }
}

enum class ListingPurpose(val label: String) {
    SELL("For Sale"),
    RENT("For Rent");
    companion object {
        fun fromRaw(raw: String?): ListingPurpose = entries.firstOrNull { it.name == raw } ?: SELL
    }
}

enum class BlockTier(val label: String) {
    DEVELOPED("Developed"),
    UNDER_DEVELOPED("Under-Developed");
    companion object {
        fun fromRaw(raw: String?): BlockTier = entries.firstOrNull { it.name == raw } ?: DEVELOPED
    }
}

enum class PropertyZone(val label: String) {
    RESIDENTIAL("Residential"),
    COMMERCIAL("Commercial");
    companion object {
        fun fromRaw(raw: String?): PropertyZone = entries.firstOrNull { it.name == raw } ?: RESIDENTIAL
    }
}

enum class PropertyType(val label: String) {
    PLOT("Plot"),
    HOUSE("House"),
    SHOP("Shop"),
    PLAZA("Plaza");
    companion object {
        fun fromRaw(raw: String?): PropertyType = entries.firstOrNull { it.name == raw } ?: PLOT
    }
}

enum class ApprovalStatus(val label: String) {
    PENDING("Pending Review"),
    APPROVED("Approved Live"),
    DISAPPROVED("Disapproved");
    companion object {
        fun fromRaw(raw: String?): ApprovalStatus = entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class LeadStatus(val label: String) {
    NEW("New Lead"),
    CONTACTED("Contacted"),
    VIEWING_SCHEDULED("Viewing Scheduled"),
    DEAL_IN_PROGRESS("Deal In Progress"),
    CLOSED("Closed");
    companion object {
        fun fromRaw(raw: String?): LeadStatus = entries.firstOrNull { it.name == raw } ?: NEW
    }
}

enum class SortOption(val label: String) {
    LATEST("Latest"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val phoneVerified: Boolean = false,
    val role: String = UserRole.BUYER.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HousingSociety(
    @DocumentId val id: String = "",
    val name: String = "",
    val city: String = "",
    val description: String = "",
    val comingSoon: Boolean = false,
    val approvalAuthority: String = "LDA Approved",
    val nocNumber: String = "",
    val registryOffice: String = "",
    val helpline: String = "",
    val agentName: String = "",
    val agentPhone: String = "",
    val agentDesignation: String = "",
    val developedBlocks: List<String> = emptyList(),
    val underDevelopedBlocks: List<String> = emptyList(),
    val residentialTypes: List<String> = listOf("PLOT", "HOUSE"),
    val commercialTypes: List<String> = listOf("PLOT", "SHOP", "PLAZA"),
    val residentialSizes: List<String> = listOf("3 Marla", "5 Marla", "7 Marla", "10 Marla", "1 Kanal"),
    val commercialSizes: List<String> = listOf("2 Marla", "4 Marla", "8 Marla"),
    val allowSell: Boolean = true,
    val allowRent: Boolean = true,
    val requirePlotNumber: Boolean = true,
    val showInstallmentBreakdown: Boolean = true,
    val requireMapPin: Boolean = true,
    val requirePhotos: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlockConfig(
    @DocumentId val id: String = "",
    val societyId: String = "",
    val blockName: String = "",
    val tier: String = BlockTier.DEVELOPED.name,
    val residentialSizes: List<String> = emptyList(),
    val commercialSizes: List<String> = emptyList(),
    val allowRent: Boolean = true,
    val showInstallmentBreakdown: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PropertyListing(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val societyId: String = "",
    val societyName: String = "",
    val purpose: String = ListingPurpose.SELL.name,
    val blockTier: String = BlockTier.DEVELOPED.name,
    val blockName: String = "",
    val zone: String = PropertyZone.RESIDENTIAL.name,
    val propertyType: String = PropertyType.PLOT.name,
    val sizeLabel: String = "",
    val plotNumber: String = "",
    val pricePkr: Long = 0L,
    val landCostPkr: Long = 0L,
    val developmentChargesPkr: Long = 0L,
    val totalBookingPricePkr: Long = 0L,
    val paidAmountPkr: Long = 0L,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val mapsUrl: String = "",
    val description: String = "",
    val mediaCount: Long = 0L,
    val coverSampleKey: String = "",
    val approvalStatus: String = ApprovalStatus.PENDING.name,
    val disapprovalTags: List<String> = emptyList(),
    val disapprovalReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PropertyMedia(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val approvalStatus: String = ApprovalStatus.PENDING.name,
    val sortOrder: Long = 0L,
    val imageBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SellerPrivateContact(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val sellerEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EscrowLead(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhone: String = "",
    val buyerEmail: String = "",
    val propertyId: String = "",
    val propertySummary: String = "",
    val societyName: String = "",
    val message: String = "",
    val status: String = LeadStatus.NEW.name,
    val adminNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSecurityConfig(
    @DocumentId val id: String = "",
    val pinHash: String = "",
    val recoveryPhone: String = AppConstants.ADMIN_RECOVERY_PHONE_E164,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun formatPkr(amount: Long): String {
    if (amount <= 0L) return "PKR 0"
    return when {
        amount >= 10_000_000L -> {
            val crores = amount.toDouble() / 10_000_000.0
            val formatted = String.format(Locale.US, "%.2f", crores).trimEnd('0').trimEnd('.')
            "PKR $formatted Crore"
        }
        amount >= 100_000L -> {
            val lacs = amount.toDouble() / 100_000.0
            val formatted = String.format(Locale.US, "%.2f", lacs).trimEnd('0').trimEnd('.')
            "PKR $formatted Lac"
        }
        else -> {
            val nf = NumberFormat.getNumberInstance(Locale.US)
            "PKR ${nf.format(amount)}"
        }
    }
}

fun normalizePakistaniPhone(input: String): String? {
    val digits = input.filter { it.isDigit() || it == '+' }.trim()
    return when {
        digits.matches(Regex("^\\+923\\d{9}$")) -> digits
        digits.matches(Regex("^923\\d{9}$")) -> "+$digits"
        digits.matches(Regex("^03\\d{9}$")) -> "+92${digits.drop(1)}"
        else -> null
    }
}

fun isAdminRecoveryPhone(input: String): Boolean {
    return normalizePakistaniPhone(input) == AppConstants.ADMIN_RECOVERY_PHONE_E164
}
