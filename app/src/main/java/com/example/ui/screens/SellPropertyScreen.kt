package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ImageCompressionUtil
import com.example.data.model.ApprovalStatus
import com.example.data.model.BlockConfig
import com.example.data.model.BlockTier
import com.example.data.model.HousingSociety
import com.example.data.model.ListingPurpose
import com.example.data.model.PropertyListing
import com.example.data.model.PropertyType
import com.example.data.model.PropertyZone
import com.example.data.model.UserProfile
import com.example.data.model.formatPkr
import com.example.data.model.normalizePakistaniPhone
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MediumGreen
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellPropertyScreen(
    societies: List<HousingSociety>,
    blockConfigs: List<BlockConfig>,
    mySubmissions: List<PropertyListing>,
    userProfile: UserProfile?,
    userEmail: String,
    isBusy: Boolean,
    onSubmitListing: (
        listing: PropertyListing,
        sellerName: String,
        sellerPhone: String,
        sellerEmail: String,
        compressedImages: List<String>,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeletePending: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val activeSocieties = remember(societies) { societies.filter { !it.comingSoon } }
    var selectedSociety by remember(activeSocieties) { mutableStateOf(activeSocieties.firstOrNull()) }

    var purpose by remember { mutableStateOf(ListingPurpose.SELL) }
    var blockTier by remember { mutableStateOf(BlockTier.DEVELOPED) }
    var selectedBlock by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf(PropertyZone.RESIDENTIAL) }
    var propertyType by remember { mutableStateOf(PropertyType.PLOT) }
    var sizeLabel by remember { mutableStateOf("5 Marla") }

    var plotNumber by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var landCostText by remember { mutableStateOf("") }
    var devChargesText by remember { mutableStateOf("") }
    var paidAmountText by remember { mutableStateOf("") }
    var latText by remember { mutableStateOf("31.6088") }
    var lngText by remember { mutableStateOf("74.2254") }
    var mapsUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var sellerName by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
    var sellerPhone by remember(userProfile) { mutableStateOf(userProfile?.phone ?: "") }

    var compressedPhotosBase64 by remember { mutableStateOf<List<String>>(emptyList()) }
    var isCompressingPhotos by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Android Photo Picker (Zero permissions required)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isCompressingPhotos = true
                val compressed = uris.take(5).mapNotNull { uri ->
                    ImageCompressionUtil.compressUriToBase64(context, uri)
                }
                compressedPhotosBase64 = compressed
                isCompressingPhotos = false
            }
        }
    }

    // Dynamic schema resolution from Society + BlockConfig overrides
    val blocksForTier = remember(selectedSociety, blockTier) {
        val soc = selectedSociety ?: return@remember emptyList()
        if (blockTier == BlockTier.DEVELOPED) soc.developedBlocks else soc.underDevelopedBlocks
    }

    LaunchedEffect(blocksForTier) {
        if (selectedBlock !in blocksForTier) {
            selectedBlock = blocksForTier.firstOrNull().orEmpty()
        }
    }

    val matchingBlockConfig = remember(selectedSociety, selectedBlock, blockTier, blockConfigs) {
        val socId = selectedSociety?.id ?: return@remember null
        blockConfigs.firstOrNull {
            it.societyId == socId && it.blockName == selectedBlock && it.tier == blockTier.name
        }
    }

    val allowRent = (matchingBlockConfig?.allowRent ?: selectedSociety?.allowRent ?: true)
    LaunchedEffect(allowRent) {
        if (!allowRent && purpose == ListingPurpose.RENT) {
            purpose = ListingPurpose.SELL
        }
    }

    val allowedTypes = remember(selectedSociety, zone, purpose) {
        val soc = selectedSociety
        val raw = if (zone == PropertyZone.RESIDENTIAL) {
            soc?.residentialTypes ?: listOf("PLOT", "HOUSE")
        } else {
            soc?.commercialTypes ?: listOf("PLOT", "SHOP", "PLAZA")
        }
        raw.mapNotNull { name -> PropertyType.entries.firstOrNull { it.name == name } }
            .filter { !(purpose == ListingPurpose.RENT && it == PropertyType.PLOT) }
    }

    LaunchedEffect(allowedTypes) {
        if (propertyType !in allowedTypes && allowedTypes.isNotEmpty()) {
            propertyType = allowedTypes.first()
        }
    }

    val allowedSizes = remember(selectedSociety, matchingBlockConfig, zone) {
        val overrideSizes = if (zone == PropertyZone.RESIDENTIAL) {
            matchingBlockConfig?.residentialSizes.orEmpty()
        } else {
            matchingBlockConfig?.commercialSizes.orEmpty()
        }
        if (overrideSizes.isNotEmpty()) overrideSizes
        else if (zone == PropertyZone.RESIDENTIAL) {
            selectedSociety?.residentialSizes ?: listOf("3 Marla", "5 Marla", "10 Marla", "1 Kanal")
        } else {
            selectedSociety?.commercialSizes ?: listOf("2 Marla", "4 Marla", "8 Marla")
        }
    }

    LaunchedEffect(allowedSizes) {
        if (sizeLabel !in allowedSizes && allowedSizes.isNotEmpty()) {
            sizeLabel = allowedSizes.first()
        }
    }

    val showInstallments = (matchingBlockConfig?.showInstallmentBreakdown ?: selectedSociety?.showInstallmentBreakdown ?: false) &&
        blockTier == BlockTier.UNDER_DEVELOPED

    val landCostVal = landCostText.toLongOrNull() ?: 0L
    val devChargesVal = devChargesText.toLongOrNull() ?: 0L
    val totalBookingCalc = landCostVal + devChargesVal

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MintSurface),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Sell or Rent via Agency Escrow",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Every submission is audited by Green Properties Admin before going live. Your phone number is never shown publicly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryGold
                    )
                }
            }
        }

        // Dynamic Schema Form
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MintContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("1. Select Housing Society", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        societies.forEach { soc ->
                            val isSelected = selectedSociety?.id == soc.id
                            FilterChip(
                                selected = isSelected,
                                enabled = !soc.comingSoon,
                                onClick = { selectedSociety = soc },
                                label = {
                                    Text(if (soc.comingSoon) "${soc.name} (Coming Soon)" else soc.name)
                                },
                                leadingIcon = if (soc.comingSoon) {
                                    { Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null
                            )
                        }
                    }

                    if (selectedSociety != null) {
                        val soc = selectedSociety!!
                        HorizontalDivider(color = MintContainer)

                        Text("2. Purpose & Block Tier", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (soc.allowSell) {
                                FilterChip(
                                    selected = purpose == ListingPurpose.SELL,
                                    onClick = { purpose = ListingPurpose.SELL },
                                    label = { Text("SELL") }
                                )
                            }
                            if (allowRent) {
                                FilterChip(
                                    selected = purpose == ListingPurpose.RENT,
                                    onClick = { purpose = ListingPurpose.RENT },
                                    label = { Text("RENT") }
                                )
                            }
                            BlockTier.entries.forEach { tier ->
                                FilterChip(
                                    selected = blockTier == tier,
                                    onClick = { blockTier = tier },
                                    label = { Text(tier.label) }
                                )
                            }
                        }

                        Text("3. Select ${blockTier.label} Block", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            blocksForTier.forEach { blk ->
                                FilterChip(
                                    selected = selectedBlock == blk,
                                    onClick = { selectedBlock = blk },
                                    label = { Text(blk) }
                                )
                            }
                        }

                        Text("4. Zone, Property Type & Size", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PropertyZone.entries.forEach { z ->
                                FilterChip(
                                    selected = zone == z,
                                    onClick = { zone = z },
                                    label = { Text(z.label) }
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            allowedTypes.forEach { t ->
                                FilterChip(
                                    selected = propertyType == t,
                                    onClick = { propertyType = t },
                                    label = { Text(t.label) }
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            allowedSizes.forEach { sz ->
                                FilterChip(
                                    selected = sizeLabel == sz,
                                    onClick = { sizeLabel = sz },
                                    label = { Text(sz) }
                                )
                            }
                        }

                        HorizontalDivider(color = MintContainer)

                        Text("5. Unit Details & Pricing (PKR)", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        if (soc.requirePlotNumber) {
                            OutlinedTextField(
                                value = plotNumber,
                                onValueChange = { plotNumber = it },
                                label = { Text("Plot / House / Shop Number *") },
                                placeholder = { Text("e.g. Plot 142-B or File OE-410") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(if (purpose == ListingPurpose.RENT) "Monthly Rent (PKR) *" else "Demand Price (PKR) *") },
                            placeholder = { Text("e.g. 16500000") },
                            supportingText = {
                                val parsed = priceText.toLongOrNull() ?: 0L
                                if (parsed > 0) Text("Formatted: ${formatPkr(parsed)}")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sell_price_input")
                        )

                        if (showInstallments) {
                            Surface(
                                color = MintSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MintContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Under-Developed Installment Breakdown",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PrimaryEmerald
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = landCostText,
                                            onValueChange = { landCostText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Land Cost (PKR)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = devChargesText,
                                            onValueChange = { devChargesText = it.filter { ch -> ch.isDigit() } },
                                            label = { Text("Dev Charges (PKR)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Text(
                                        text = "Auto-Calculated Total Booking Price: ${formatPkr(totalBookingCalc)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepForestGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    OutlinedTextField(
                                        value = paidAmountText,
                                        onValueChange = { paidAmountText = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("Paid Amount So Far (PKR)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        if (soc.requireMapPin) {
                            Text("6. Google Maps Pin", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = latText,
                                    onValueChange = { latText = it },
                                    label = { Text("Latitude") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = lngText,
                                    onValueChange = { lngText = it },
                                    label = { Text("Longitude") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = mapsUrl,
                                onValueChange = { mapsUrl = it },
                                label = { Text("Or Paste Google Maps URL (Optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Compressed Photos via Android Photo Picker
                        Text("7. Property Photos (Max 5, Client-Side Compressed)", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                enabled = !isCompressingPhotos,
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isCompressingPhotos) "Compressing..." else "Select Photos (${compressedPhotosBase64.size}/5)")
                            }
                            if (compressedPhotosBase64.isNotEmpty()) {
                                Text("${compressedPhotosBase64.size} ready", style = MaterialTheme.typography.labelMedium, color = PrimaryEmerald)
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Property Highlights & Corner/Park Features") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider(color = MintContainer)

                        Text("8. Private Seller Escrow Contact (Hidden from Public)", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                        OutlinedTextField(
                            value = sellerName,
                            onValueChange = { sellerName = it },
                            label = { Text("Owner / Seller Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = sellerPhone,
                            onValueChange = { sellerPhone = it },
                            label = { Text("Seller Mobile (+92 / 03XX) *") },
                            placeholder = { Text("03001234567") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (validationError != null) {
                            Surface(color = ErrorSoft, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = validationError!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            enabled = !isBusy && !isCompressingPhotos,
                            onClick = {
                                val price = priceText.toLongOrNull() ?: 0L
                                if (selectedBlock.isBlank()) {
                                    validationError = "Please select a block."
                                    return@Button
                                }
                                if (soc.requirePlotNumber && plotNumber.isBlank()) {
                                    validationError = "Plot / Unit number is required for ${soc.name}."
                                    return@Button
                                }
                                if (price <= 0L) {
                                    validationError = "Please enter a valid price in PKR."
                                    return@Button
                                }
                                val normalizedPhone = normalizePakistaniPhone(sellerPhone)
                                if (sellerName.trim().isEmpty() || normalizedPhone == null) {
                                    validationError = "Enter your full name and a valid Pakistani mobile (03XXXXXXXXX / +923XXXXXXXXX)."
                                    return@Button
                                }
                                validationError = null
                                val lat = latText.toDoubleOrNull()
                                val lng = lngText.toDoubleOrNull()
                                val finalMapsUrl = mapsUrl.trim().ifBlank {
                                    if (lat != null && lng != null) "https://maps.google.com/?q=$lat,$lng" else ""
                                }

                                val listing = PropertyListing(
                                    societyId = soc.id,
                                    societyName = soc.name,
                                    purpose = purpose.name,
                                    blockTier = blockTier.name,
                                    blockName = selectedBlock,
                                    zone = zone.name,
                                    propertyType = propertyType.name,
                                    sizeLabel = sizeLabel,
                                    plotNumber = plotNumber.trim(),
                                    pricePkr = price,
                                    landCostPkr = if (showInstallments) landCostVal else 0L,
                                    developmentChargesPkr = if (showInstallments) devChargesVal else 0L,
                                    totalBookingPricePkr = if (showInstallments) totalBookingCalc else 0L,
                                    paidAmountPkr = if (showInstallments) (paidAmountText.toLongOrNull() ?: 0L) else 0L,
                                    latitude = lat,
                                    longitude = lng,
                                    mapsUrl = finalMapsUrl,
                                    description = description.trim(),
                                    mediaCount = compressedPhotosBase64.size.toLong(),
                                    approvalStatus = ApprovalStatus.PENDING.name
                                )
                                onSubmitListing(
                                    listing,
                                    sellerName.trim(),
                                    normalizedPhone,
                                    userEmail,
                                    compressedPhotosBase64
                                ) {
                                    plotNumber = ""
                                    priceText = ""
                                    landCostText = ""
                                    devChargesText = ""
                                    paidAmountText = ""
                                    description = ""
                                    compressedPhotosBase64 = emptyList()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_sell_property_button")
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, tint = LuxuryGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit for Admin Audit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // My Submitted Listings Audit Status Tracker
        item {
            Text(
                text = "My Property Submissions (${mySubmissions.size})",
                style = MaterialTheme.typography.titleMedium,
                color = DeepForestGreen,
                fontWeight = FontWeight.Bold
            )
        }

        items(mySubmissions, key = { it.id }) { sub ->
            val status = ApprovalStatus.fromRaw(sub.approvalStatus)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MintContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${sub.sizeLabel} ${sub.propertyType} • ${sub.societyName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForestGreen,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = when (status) {
                                ApprovalStatus.APPROVED -> MintContainer
                                ApprovalStatus.PENDING -> WarningSoft
                                ApprovalStatus.DISAPPROVED -> ErrorSoft
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when (status) {
                                    ApprovalStatus.APPROVED -> PrimaryEmerald
                                    ApprovalStatus.PENDING -> WarningAmber
                                    ApprovalStatus.DISAPPROVED -> MaterialTheme.colorScheme.error
                                },
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = "${sub.blockName} (${sub.plotNumber.ifBlank { "No unit #" }}) • ${formatPkr(sub.pricePkr)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (status == ApprovalStatus.DISAPPROVED && (sub.disapprovalTags.isNotEmpty() || sub.disapprovalReason.isNotBlank())) {
                        Text(
                            text = "Audit Feedback: ${sub.disapprovalTags.joinToString(", ")} ${sub.disapprovalReason}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (status != ApprovalStatus.APPROVED) {
                        OutlinedButton(
                            onClick = { onDeletePending(sub.id) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Withdraw Submission", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
