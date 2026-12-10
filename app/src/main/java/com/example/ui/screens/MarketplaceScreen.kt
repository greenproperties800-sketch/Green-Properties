package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConstants
import com.example.data.model.BlockTier
import com.example.data.model.HousingSociety
import com.example.data.model.ListingPurpose
import com.example.data.model.PropertyListing
import com.example.data.model.PropertyMedia
import com.example.data.model.PropertyType
import com.example.data.model.PropertyZone
import com.example.data.model.SortOption
import com.example.data.model.UserProfile
import com.example.data.model.formatPkr
import com.example.data.model.normalizePakistaniPhone
import com.example.ui.components.PropertyImagePager
import com.example.ui.components.SocietyCredentialsAndAgentBlock
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldSoft
import com.example.ui.theme.MediumGreen
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import com.example.ui.viewmodel.MarketplaceFilters

@Composable
fun MarketplaceScreen(
    societies: List<HousingSociety>,
    approvedListings: List<PropertyListing>,
    allApprovedCountBySociety: Map<String, Int>,
    filters: MarketplaceFilters,
    mediaCache: Map<String, List<PropertyMedia>>,
    userProfile: UserProfile?,
    userEmail: String,
    isBusy: Boolean,
    onUpdateFilters: ((MarketplaceFilters) -> MarketplaceFilters) -> Unit,
    onSelectSociety: (String?) -> Unit,
    onLoadMedia: (String) -> Unit,
    onSubmitLead: (buyerName: String, buyerPhone: String, property: PropertyListing, message: String, onDone: () -> Unit) -> Unit
) {
    var leadModalProperty by remember { mutableStateOf<PropertyListing?>(null) }
    val selectedSociety = remember(societies, filters.selectedSocietyId) {
        societies.firstOrNull { it.id == filters.selectedSocietyId }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MintSurface),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // 1. SELECT HOUSING SOCIETY (Maximized Above the Fold immediately under Header)
        item {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SELECT HOUSING SOCIETY",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Verified NOCs • Assigned Society Desk Agents",
                                style = MaterialTheme.typography.labelSmall,
                                color = MediumGreen
                            )
                        }
                        if (selectedSociety != null) {
                            TextButton(
                                onClick = { onSelectSociety(null) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Show All", color = PrimaryEmerald)
                            }
                        }
                    }

                    // Live Search Bar at top of SELECT HOUSING SOCIETY
                    OutlinedTextField(
                        value = filters.societySearchQuery,
                        onValueChange = { q -> onUpdateFilters { it.copy(societySearchQuery = q) } },
                        placeholder = { Text("Search society by name, city, or authority (e.g. LDA, DHA)...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = PrimaryEmerald) },
                        trailingIcon = {
                            if (filters.societySearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onUpdateFilters { it.copy(societySearchQuery = "") } }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryEmerald,
                            unfocusedBorderColor = MintContainer,
                            focusedContainerColor = MintSurface,
                            unfocusedContainerColor = MintSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("society_search_input")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(societies, key = { it.id }) { society ->
                            val liveCount = allApprovedCountBySociety[society.id] ?: 0
                            val isSelected = filters.selectedSocietyId == society.id
                            SocietySelectorCard(
                                society = society,
                                liveCount = liveCount,
                                isSelected = isSelected,
                                onClick = {
                                    if (!society.comingSoon) {
                                        onSelectSociety(if (isSelected) null else society.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 2. Selected Society Detail Banner (with Agent & full Credentials)
        if (selectedSociety != null) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PrimaryEmerald.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedSociety.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepForestGreen
                                )
                                Text(
                                    text = "${selectedSociety.city} • ${selectedSociety.developedBlocks.size} Developed • ${selectedSociety.underDevelopedBlocks.size} Under-Developed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MediumGreen
                                )
                            }
                        }
                        if (selectedSociety.description.isNotBlank()) {
                            Text(
                                text = selectedSociety.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SocietyCredentialsAndAgentBlock(society = selectedSociety, compact = false)
                    }
                }
            }
        }

        // 3. Verified Marketplace Filters
        item {
            MarketplaceFilterBar(
                filters = filters,
                selectedSociety = selectedSociety,
                onUpdateFilters = onUpdateFilters
            )
        }

        // 4. Verified Listings Count Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Verified Properties (${approvedListings.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MintContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = PrimaryEmerald, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "100% Agency Escrow",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryEmerald
                        )
                    }
                }
            }
        }

        if (approvedListings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Apartment, contentDescription = null, tint = MediumGreen, modifier = Modifier.size(40.dp))
                        Text(
                            text = "No matching verified properties",
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepForestGreen
                        )
                        Text(
                            text = "Adjust your filters or select another housing society above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = { onUpdateFilters { MarketplaceFilters(societySearchQuery = it.societySearchQuery) } }) {
                            Text("Reset All Filters")
                        }
                    }
                }
            }
        } else {
            items(approvedListings, key = { it.id }) { listing ->
                LaunchedEffect(listing.id, listing.mediaCount) {
                    if (listing.mediaCount > 0L) {
                        onLoadMedia(listing.id)
                    }
                }
                PropertyListingCard(
                    listing = listing,
                    mediaList = mediaCache[listing.id].orEmpty(),
                    onContactAgency = { leadModalProperty = listing }
                )
            }
        }
    }

    if (leadModalProperty != null) {
        BuyerEscrowInquiryDialog(
            property = leadModalProperty!!,
            userProfile = userProfile,
            userEmail = userEmail,
            isBusy = isBusy,
            onDismiss = { leadModalProperty = null },
            onSubmit = { name, phone, msg ->
                onSubmitLead(name, phone, leadModalProperty!!, msg) {
                    leadModalProperty = null
                }
            }
        )
    }
}

@Composable
private fun SocietySelectorCard(
    society: HousingSociety,
    liveCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MintContainer else MintSurface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PrimaryEmerald else MintContainer
        ),
        modifier = Modifier
            .width(305.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !society.comingSoon, onClick = onClick)
            .testTag("society_card_${society.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = society.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${society.city} • ${society.developedBlocks.size} Dev / ${society.underDevelopedBlocks.size} Under-Dev",
                        style = MaterialTheme.typography.labelSmall,
                        color = MediumGreen
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = if (society.comingSoon) WarningSoft else PrimaryEmerald,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (society.comingSoon) "COMING SOON" else "$liveCount LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (society.comingSoon) WarningAmber else LuxuryGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Assigned Agent & Official Credentials directly inside Society Card
            SocietyCredentialsAndAgentBlock(society = society, compact = true)
        }
    }
}

@Composable
private fun MarketplaceFilterBar(
    filters: MarketplaceFilters,
    selectedSociety: HousingSociety?,
    onUpdateFilters: ((MarketplaceFilters) -> MarketplaceFilters) -> Unit
) {
    val availableBlocks = remember(selectedSociety, filters.blockTier) {
        if (selectedSociety == null) emptyList()
        else when (filters.blockTier) {
            BlockTier.DEVELOPED -> selectedSociety.developedBlocks
            BlockTier.UNDER_DEVELOPED -> selectedSociety.underDevelopedBlocks
            null -> selectedSociety.developedBlocks + selectedSociety.underDevelopedBlocks
        }
    }

    val availableSizes = remember(selectedSociety, filters.zone) {
        when {
            selectedSociety != null && filters.zone == PropertyZone.COMMERCIAL -> selectedSociety.commercialSizes
            selectedSociety != null && filters.zone == PropertyZone.RESIDENTIAL -> selectedSociety.residentialSizes
            selectedSociety != null -> (selectedSociety.residentialSizes + selectedSociety.commercialSizes).distinct()
            else -> AppConstants.ALL_RESIDENTIAL_SIZES
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Purpose + Tier + Zone row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ListingPurpose.entries.forEach { purpose ->
                val selected = filters.purpose == purpose
                FilterChip(
                    selected = selected,
                    onClick = {
                        onUpdateFilters {
                            val nextPurpose = if (selected) null else purpose
                            val nextType = if (nextPurpose == ListingPurpose.RENT && it.propertyType == PropertyType.PLOT) null else it.propertyType
                            it.copy(purpose = nextPurpose, propertyType = nextType)
                        }
                    },
                    label = { Text(purpose.label) }
                )
            }
            BlockTier.entries.forEach { tier ->
                val selected = filters.blockTier == tier
                FilterChip(
                    selected = selected,
                    onClick = {
                        onUpdateFilters { it.copy(blockTier = if (selected) null else tier, blockName = null) }
                    },
                    label = { Text(tier.label) }
                )
            }
            PropertyZone.entries.forEach { zone ->
                val selected = filters.zone == zone
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateFilters { it.copy(zone = if (selected) null else zone, sizeLabel = null) } },
                    label = { Text(zone.label) }
                )
            }
        }

        // Property Type + Sort row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PropertyType.entries
                .filter { !(filters.purpose == ListingPurpose.RENT && it == PropertyType.PLOT) }
                .forEach { type ->
                    val selected = filters.propertyType == type
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateFilters { it.copy(propertyType = if (selected) null else type) } },
                        label = { Text(type.label) }
                    )
                }
            SortOption.entries.forEach { sort ->
                val selected = filters.sortOption == sort
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateFilters { it.copy(sortOption = sort) } },
                    label = { Text("Sort: ${sort.label}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LuxuryGoldSoft,
                        selectedLabelColor = DeepForestGreen
                    )
                )
            }
        }

        // Block & Size chips when applicable
        if (availableBlocks.isNotEmpty() || availableSizes.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                availableBlocks.forEach { block ->
                    val selected = filters.blockName == block
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateFilters { it.copy(blockName = if (selected) null else block) } },
                        label = { Text(block) }
                    )
                }
                availableSizes.forEach { size ->
                    val selected = filters.sizeLabel == size
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateFilters { it.copy(sizeLabel = if (selected) null else size) } },
                        label = { Text(size) }
                    )
                }
            }
        }
    }
}

@Composable
fun PropertyListingCard(
    listing: PropertyListing,
    mediaList: List<PropertyMedia>,
    onContactAgency: () -> Unit
) {
    val context = LocalContext.current
    val isUnderDev = listing.blockTier == BlockTier.UNDER_DEVELOPED.name

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MintContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag("property_card_${listing.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
            ) {
                PropertyImagePager(
                    coverSampleKey = listing.coverSampleKey,
                    propertyType = listing.propertyType,
                    mediaList = mediaList,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = DeepForestGreen.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${listing.sizeLabel} ${PropertyType.fromRaw(listing.propertyType).label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = LuxuryGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        color = if (listing.purpose == ListingPurpose.SELL.name) PrimaryEmerald else MediumGreen,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = ListingPurpose.fromRaw(listing.purpose).label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatPkr(listing.pricePkr),
                        style = MaterialTheme.typography.headlineSmall,
                        color = PrimaryEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = if (isUnderDev) WarningSoft else MintContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = BlockTier.fromRaw(listing.blockTier).label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnderDev) WarningAmber else PrimaryEmerald,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MediumGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = buildString {
                            append(listing.societyName)
                            append(" • ")
                            append(listing.blockName)
                            if (listing.plotNumber.isNotBlank()) {
                                append(" • ")
                                append(listing.plotNumber)
                            }
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen
                    )
                }

                if (listing.description.isNotBlank()) {
                    Text(
                        text = listing.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Under-Developed Installment Breakdown
                if (isUnderDev && (listing.landCostPkr > 0L || listing.totalBookingPricePkr > 0L)) {
                    Surface(
                        color = MintSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MintContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Installment & File Breakdown",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Land Cost: ${formatPkr(listing.landCostPkr)}", style = MaterialTheme.typography.labelSmall)
                                Text("Dev Charges: ${formatPkr(listing.developmentChargesPkr)}", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Booking: ${formatPkr(listing.totalBookingPricePkr)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                Text("Paid: ${formatPkr(listing.paidAmountPkr)}", style = MaterialTheme.typography.labelSmall, color = PrimaryEmerald, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                HorizontalDivider(color = MintContainer)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (listing.mapsUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(listing.mapsUrl)))
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(0.44f)
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Map Pin", maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onContactAgency,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryEmerald,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(if (listing.mapsUrl.isNotBlank()) 0.56f else 1f)
                            .testTag("contact_agency_${listing.id}")
                    ) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Contact Agency", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BuyerEscrowInquiryDialog(
    property: PropertyListing,
    userProfile: UserProfile?,
    userEmail: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (name: String, phone: String, message: String) -> Unit
) {
    var name by remember { mutableStateOf(userProfile?.displayName ?: "") }
    var phone by remember { mutableStateOf(userProfile?.phone ?: "") }
    var message by remember { mutableStateOf("I am interested in ${property.sizeLabel} ${property.propertyType} in ${property.societyName} (${property.blockName}). Please arrange an Escrow viewing.") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Contact Green Properties Escrow") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = MintContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "Privacy Guarantee: Seller identity & phone stay confidential. Your inquiry routes directly to Green Properties Official Escrow CRM.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepForestGreen,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Text(
                    text = "${property.sizeLabel} ${property.propertyType} • ${property.societyName} (${formatPkr(property.pricePkr)})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; error = null },
                    label = { Text("Mobile Number (+92 / 03XX)") },
                    placeholder = { Text("03001234567") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message for Agency Desk") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = {
                    if (name.trim().isEmpty()) {
                        error = "Enter your full name."
                        return@Button
                    }
                    val normalized = normalizePakistaniPhone(phone)
                    if (normalized == null) {
                        error = "Enter a valid Pakistani phone number (03XXXXXXXXX or +923XXXXXXXXX)."
                        return@Button
                    }
                    onSubmit(name.trim(), normalized, message.trim())
                }
            ) {
                Text("Submit Escrow Lead")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
