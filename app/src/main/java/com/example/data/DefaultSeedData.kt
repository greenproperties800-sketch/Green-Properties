package com.example.data

import com.example.data.model.AppConstants
import com.example.data.model.ApprovalStatus
import com.example.data.model.BlockConfig
import com.example.data.model.BlockTier
import com.example.data.model.EscrowLead
import com.example.data.model.HousingSociety
import com.example.data.model.LeadStatus
import com.example.data.model.ListingPurpose
import com.example.data.model.PropertyListing
import com.example.data.model.PropertyType
import com.example.data.model.PropertyZone
import com.example.data.model.SellerPrivateContact

object DefaultSeedData {

    const val SAMPLE_KEY_VILLA = "sample_villa"
    const val SAMPLE_KEY_PLOT = "sample_plot"
    const val SAMPLE_KEY_COMMERCIAL = "sample_commercial"

    val defaultSocieties: List<HousingSociety> = listOf(
        HousingSociety(
            id = "al_rehman_garden_phase_2",
            name = "AL REHMAN GARDEN PHASE 2",
            city = "Lahore",
            description = "Premier gated community on Main Sharaqpur Road near Faizpur Interchange M-2 Motorway with underground utilities, grand mosque, and 24/7 security.",
            comingSoon = false,
            approvalAuthority = "LDA Approved",
            nocNumber = "LDA/DMP-II/3248-ARG2",
            registryOffice = "Al Rehman Developers Transfer Wing, Main Sharaqpur Road, Lahore",
            helpline = "+923008006322",
            agentName = "Usman Malik",
            agentPhone = "+923008006322",
            agentDesignation = "Senior Society Desk Lead",
            developedBlocks = listOf("Block A", "Block B", "Block C", "Block D", "Block E", "Executive Block"),
            underDevelopedBlocks = listOf("Block F Extension", "Block G", "Overseas Enclave"),
            residentialTypes = listOf(PropertyType.PLOT.name, PropertyType.HOUSE.name),
            commercialTypes = listOf(PropertyType.PLOT.name, PropertyType.SHOP.name, PropertyType.PLAZA.name),
            residentialSizes = listOf("3 Marla", "3.5 Marla", "5 Marla", "7 Marla", "10 Marla", "1 Kanal"),
            commercialSizes = listOf("2 Marla", "4 Marla", "5 Marla", "8 Marla"),
            allowSell = true,
            allowRent = true,
            requirePlotNumber = true,
            showInstallmentBreakdown = true,
            requireMapPin = true,
            requirePhotos = true
        ),
        HousingSociety(
            id = "lahore_motorway_city",
            name = "Lahore Motorway City",
            city = "Lahore",
            description = "Rapidly developing residential & commercial hub at Kot Abdul Malik / M-2 Motorway Interchange offering developed possession plots and easy installment plans.",
            comingSoon = false,
            approvalAuthority = "TMA Approved",
            nocNumber = "TMA/FS-LMC/1194-2024",
            registryOffice = "LMC Head Transfer Office, Main Boulevard, Kot Abdul Malik, Lahore",
            helpline = "+923008006322",
            agentName = "Hamza Tariq",
            agentPhone = "+923218006322",
            agentDesignation = "LMC Verification Officer",
            developedBlocks = listOf("A Block", "B Block", "Tulip Block", "Executive Block"),
            underDevelopedBlocks = listOf("Jasmine Block", "Rose Extension", "Commercial Broadway"),
            residentialTypes = listOf(PropertyType.PLOT.name, PropertyType.HOUSE.name),
            commercialTypes = listOf(PropertyType.PLOT.name, PropertyType.SHOP.name, PropertyType.PLAZA.name),
            residentialSizes = listOf("3 Marla", "5 Marla", "8 Marla", "10 Marla", "1 Kanal"),
            commercialSizes = listOf("2 Marla", "4 Marla", "8 Marla"),
            allowSell = true,
            allowRent = true,
            requirePlotNumber = true,
            showInstallmentBreakdown = true,
            requireMapPin = true,
            requirePhotos = true
        ),
        HousingSociety(
            id = "dha_lahore",
            name = "Defence Housing Authority Lahore (DHA)",
            city = "Lahore",
            description = "Pakistan's flagship luxury residential and commercial authority across Phases 1 to 10. Official Green Properties Escrow Desk launching soon.",
            comingSoon = true,
            approvalAuthority = "DHA Autonomous",
            nocNumber = "DHA-LHR-AUTONOMOUS-ACT",
            registryOffice = "DHA Main Complex, Phase 6, Lahore",
            helpline = "+923008006322",
            agentName = "Usman Malik",
            agentPhone = "+923008006322",
            agentDesignation = "DHA Desk Director",
            developedBlocks = listOf("Phase 5", "Phase 6", "Phase 7", "Phase 8"),
            underDevelopedBlocks = listOf("Phase 9 Prism", "Phase 10"),
            residentialTypes = listOf(PropertyType.PLOT.name, PropertyType.HOUSE.name),
            commercialTypes = listOf(PropertyType.PLOT.name, PropertyType.SHOP.name, PropertyType.PLAZA.name),
            residentialSizes = listOf("5 Marla", "10 Marla", "1 Kanal", "2 Kanal"),
            commercialSizes = listOf("4 Marla", "8 Marla"),
            allowSell = true,
            allowRent = true,
            requirePlotNumber = true,
            showInstallmentBreakdown = false,
            requireMapPin = true,
            requirePhotos = true
        )
    )

    val defaultBlockConfigs: List<BlockConfig> = listOf(
        BlockConfig(
            id = "arg2_block_a",
            societyId = "al_rehman_garden_phase_2",
            blockName = "Block A",
            tier = BlockTier.DEVELOPED.name,
            residentialSizes = listOf("3 Marla", "5 Marla", "10 Marla"),
            commercialSizes = listOf("2 Marla", "4 Marla"),
            allowRent = true,
            showInstallmentBreakdown = false
        ),
        BlockConfig(
            id = "arg2_overseas",
            societyId = "al_rehman_garden_phase_2",
            blockName = "Overseas Enclave",
            tier = BlockTier.UNDER_DEVELOPED.name,
            residentialSizes = listOf("3.5 Marla", "5 Marla", "7 Marla", "10 Marla", "1 Kanal"),
            commercialSizes = listOf("4 Marla", "8 Marla"),
            allowRent = false,
            showInstallmentBreakdown = true
        ),
        BlockConfig(
            id = "lmc_jasmine",
            societyId = "lahore_motorway_city",
            blockName = "Jasmine Block",
            tier = BlockTier.UNDER_DEVELOPED.name,
            residentialSizes = listOf("3 Marla", "5 Marla", "10 Marla"),
            commercialSizes = listOf("2 Marla", "4 Marla"),
            allowRent = false,
            showInstallmentBreakdown = true
        )
    )

    fun defaultProperties(adminUid: String): List<Pair<PropertyListing, SellerPrivateContact>> = listOf(
        PropertyListing(
            id = "seed_arg2_house_5m",
            ownerId = adminUid,
            societyId = "al_rehman_garden_phase_2",
            societyName = "AL REHMAN GARDEN PHASE 2",
            purpose = ListingPurpose.SELL.name,
            blockTier = BlockTier.DEVELOPED.name,
            blockName = "Block B",
            zone = PropertyZone.RESIDENTIAL.name,
            propertyType = PropertyType.HOUSE.name,
            sizeLabel = "5 Marla",
            plotNumber = "House 142-B",
            pricePkr = 16_500_000L,
            landCostPkr = 0L,
            developmentChargesPkr = 0L,
            totalBookingPricePkr = 0L,
            paidAmountPkr = 0L,
            latitude = 31.6088,
            longitude = 74.2254,
            mapsUrl = "https://maps.google.com/?q=31.6088,74.2254",
            description = "Brand new double-story modern designer villa near central park and grand mosque. 4 bedrooms with attached baths, solid woodwork, and registry/inteqal ready.",
            mediaCount = 1L,
            coverSampleKey = SAMPLE_KEY_VILLA,
            approvalStatus = ApprovalStatus.APPROVED.name,
            disapprovalTags = emptyList(),
            disapprovalReason = ""
        ) to SellerPrivateContact(
            ownerId = adminUid,
            sellerName = "Chaudhry Bilal",
            sellerPhone = "+923004112233",
            sellerEmail = AppConstants.ADMIN_EMAIL
        ),

        PropertyListing(
            id = "seed_arg2_plot_overseas_5m",
            ownerId = adminUid,
            societyId = "al_rehman_garden_phase_2",
            societyName = "AL REHMAN GARDEN PHASE 2",
            purpose = ListingPurpose.SELL.name,
            blockTier = BlockTier.UNDER_DEVELOPED.name,
            blockName = "Overseas Enclave",
            zone = PropertyZone.RESIDENTIAL.name,
            propertyType = PropertyType.PLOT.name,
            sizeLabel = "5 Marla",
            plotNumber = "File OE-884",
            pricePkr = 3_450_000L,
            landCostPkr = 2_450_000L,
            developmentChargesPkr = 1_000_000L,
            totalBookingPricePkr = 3_450_000L,
            paidAmountPkr = 1_850_000L,
            latitude = 31.6112,
            longitude = 74.2219,
            mapsUrl = "https://maps.google.com/?q=31.6112,74.2219",
            description = "Balloted Overseas Enclave 5 Marla residential file on 40ft road. Clean installment ledger verified by Green Properties Agency Desk.",
            mediaCount = 1L,
            coverSampleKey = SAMPLE_KEY_PLOT,
            approvalStatus = ApprovalStatus.APPROVED.name,
            disapprovalTags = emptyList(),
            disapprovalReason = ""
        ) to SellerPrivateContact(
            ownerId = adminUid,
            sellerName = "Mian Kashif",
            sellerPhone = "+923214556677",
            sellerEmail = AppConstants.ADMIN_EMAIL
        ),

        PropertyListing(
            id = "seed_lmc_plaza_4m",
            ownerId = adminUid,
            societyId = "lahore_motorway_city",
            societyName = "Lahore Motorway City",
            purpose = ListingPurpose.SELL.name,
            blockTier = BlockTier.DEVELOPED.name,
            blockName = "Executive Block",
            zone = PropertyZone.COMMERCIAL.name,
            propertyType = PropertyType.PLAZA.name,
            sizeLabel = "4 Marla",
            plotNumber = "Plaza 19-C",
            pricePkr = 32_000_000L,
            landCostPkr = 0L,
            developmentChargesPkr = 0L,
            totalBookingPricePkr = 0L,
            paidAmountPkr = 0L,
            latitude = 31.6441,
            longitude = 74.2571,
            mapsUrl = "https://maps.google.com/?q=31.6441,74.2571",
            description = "Main Boulevard 4 Marla Commercial Plaza with 3-floor rental yield and dedicated parking apron right off M-2 Motorway.",
            mediaCount = 1L,
            coverSampleKey = SAMPLE_KEY_COMMERCIAL,
            approvalStatus = ApprovalStatus.APPROVED.name,
            disapprovalTags = emptyList(),
            disapprovalReason = ""
        ) to SellerPrivateContact(
            ownerId = adminUid,
            sellerName = "Haji Farooq",
            sellerPhone = "+923334998877",
            sellerEmail = AppConstants.ADMIN_EMAIL
        ),

        PropertyListing(
            id = "seed_lmc_pending_3m",
            ownerId = adminUid,
            societyId = "lahore_motorway_city",
            societyName = "Lahore Motorway City",
            purpose = ListingPurpose.SELL.name,
            blockTier = BlockTier.UNDER_DEVELOPED.name,
            blockName = "Jasmine Block",
            zone = PropertyZone.RESIDENTIAL.name,
            propertyType = PropertyType.PLOT.name,
            sizeLabel = "3 Marla",
            plotNumber = "Plot J-207",
            pricePkr = 1_950_000L,
            landCostPkr = 1_400_000L,
            developmentChargesPkr = 550_000L,
            totalBookingPricePkr = 1_950_000L,
            paidAmountPkr = 925_000L,
            latitude = 31.6458,
            longitude = 74.2542,
            mapsUrl = "https://maps.google.com/?q=31.6458,74.2542",
            description = "Corner facing park 3 Marla plot in Jasmine Block. Awaiting Admin Audit verification before going live.",
            mediaCount = 1L,
            coverSampleKey = SAMPLE_KEY_PLOT,
            approvalStatus = ApprovalStatus.PENDING.name,
            disapprovalTags = emptyList(),
            disapprovalReason = ""
        ) to SellerPrivateContact(
            ownerId = adminUid,
            sellerName = "Salman Raza",
            sellerPhone = "+923458881122",
            sellerEmail = AppConstants.ADMIN_EMAIL
        )
    )

    fun defaultLeads(adminUid: String): List<EscrowLead> = listOf(
        EscrowLead(
            id = "seed_lead_1",
            buyerId = adminUid,
            buyerName = "Zainab Ahmed",
            buyerPhone = "+923015554433",
            buyerEmail = "zainab.buyer@example.pk",
            propertyId = "seed_arg2_house_5m",
            propertySummary = "5 Marla House • Block B (PKR 1.65 Crore)",
            societyName = "AL REHMAN GARDEN PHASE 2",
            message = "Interested in scheduling a family viewing this Saturday afternoon via Green Properties Escrow Desk.",
            status = LeadStatus.VIEWING_SCHEDULED.name,
            adminNotes = "Usman Malik assigned for Saturday 4 PM visit."
        ),
        EscrowLead(
            id = "seed_lead_2",
            buyerId = adminUid,
            buyerName = "Kamran Siddiqui",
            buyerPhone = "+923229991100",
            buyerEmail = "kamran.invest@example.pk",
            propertyId = "seed_lmc_plaza_4m",
            propertySummary = "4 Marla Plaza • Executive Block (PKR 3.2 Crore)",
            societyName = "Lahore Motorway City",
            message = "Please share rental income statement and transfer fee schedule through agency escrow.",
            status = LeadStatus.NEW.name,
            adminNotes = ""
        )
    )
}
