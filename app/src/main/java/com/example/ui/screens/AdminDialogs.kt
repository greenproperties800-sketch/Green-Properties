package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ImageCompressionUtil
import com.example.data.model.AppConstants
import com.example.data.model.ApprovalStatus
import com.example.data.model.BlockConfig
import com.example.data.model.BlockTier
import com.example.data.model.HousingSociety
import com.example.data.model.ListingPurpose
import com.example.data.model.PropertyListing
import com.example.data.model.PropertyMedia
import com.example.data.model.PropertyType
import com.example.data.model.PropertyZone
import com.example.data.model.SellerPrivateContact
import com.example.data.model.formatPkr
import com.example.ui.components.PropertyImagePager
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald
import kotlinx.coroutines.launch

@Composable
fun AdminInspectPropertyDialog(
    property: PropertyListing,
    mediaList: List<PropertyMedia>,
    onFetchSellerContact: suspend (String) -> Result<SellerPrivateContact?>,
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onOpenDisapprove: () -> Unit,
    onDelist: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    var sellerContact by remember(property.id) { mutableStateOf<SellerPrivateContact?>(null) }

    LaunchedEffect(property.id) {
        onFetchSellerContact(property.id).onSuccess { sellerContact = it }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Inspect Submission • ${property.sizeLabel} ${property.propertyType}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PropertyImagePager(
                    coverSampleKey = property.coverSampleKey,
                    propertyType = property.propertyType,
                    mediaList = mediaList,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )

                Text(
                    text = "${property.societyName} • ${property.blockName} (${property.blockTier})",
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepForestGreen
                )
                Text(
                    text = "Plot/Unit: ${property.plotNumber.ifBlank { "N/A" }} • Purpose: ${property.purpose} • Zone: ${property.zone}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Demand: ${formatPkr(property.pricePkr)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryEmerald,
                    fontWeight = FontWeight.Bold
                )
                if (property.totalBookingPricePkr > 0L) {
                    Text(
                        text = "Land: ${formatPkr(property.landCostPkr)} | Dev: ${formatPkr(property.developmentChargesPkr)} | Total: ${formatPkr(property.totalBookingPricePkr)} | Paid: ${formatPkr(property.paidAmountPkr)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                if (property.description.isNotBlank()) {
                    Text(property.description, style = MaterialTheme.typography.bodySmall)
                }

                // Private Seller Contact (Visible ONLY to Admin)
                Surface(
                    color = MintContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Private Seller Identity (Admin Escrow Only)",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Name: ${sellerContact?.sellerName ?: "Loading..."}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Phone: ${sellerContact?.sellerPhone ?: "N/A"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!sellerContact?.sellerPhone.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${sellerContact?.sellerPhone}")))
                                }
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Seller")
                            }
                        }
                    }
                }

                if (property.mapsUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(property.mapsUrl)))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verify Google Maps Pin")
                    }
                }

                HorizontalDivider()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                        modifier = Modifier.weight(1f)
                    ) { Text("Approve Live") }
                    OutlinedButton(
                        onClick = onOpenDisapprove,
                        modifier = Modifier.weight(1f)
                    ) { Text("Disapprove") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Edit Details") }
                    if (property.approvalStatus == ApprovalStatus.APPROVED.name) {
                        OutlinedButton(onClick = onDelist, modifier = Modifier.weight(1f)) { Text("Delist") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun AdminDisapproveDialog(
    property: PropertyListing,
    onDismiss: () -> Unit,
    onConfirmDisapprove: (tags: List<String>, reason: String) -> Unit
) {
    var selectedTags by remember { mutableStateOf(property.disapprovalTags.toSet()) }
    var customReason by remember { mutableStateOf(property.disapprovalReason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Disapprove Submission") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select audit flags for ${property.sizeLabel} ${property.propertyType}:", style = MaterialTheme.typography.bodySmall)
                AppConstants.DISAPPROVAL_TAGS.forEach { tag ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = tag in selectedTags,
                            onCheckedChange = { checked ->
                                selectedTags = if (checked) selectedTags + tag else selectedTags - tag
                            }
                        )
                        Text(tag, style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedTextField(
                    value = customReason,
                    onValueChange = { customReason = it },
                    label = { Text("Custom Audit Note for Seller") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = { onConfirmDisapprove(selectedTags.toList(), customReason) }
            ) { Text("Confirm Disapprove") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPropertyEditorDialog(
    initial: PropertyListing?,
    societies: List<HousingSociety>,
    onDismiss: () -> Unit,
    onSave: (
        listing: PropertyListing,
        sellerName: String,
        sellerPhone: String,
        compressedImages: List<String>
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSociety by remember {
        mutableStateOf(societies.firstOrNull { it.id == initial?.societyId } ?: societies.firstOrNull())
    }
    var purpose by remember { mutableStateOf(ListingPurpose.fromRaw(initial?.purpose)) }
    var blockTier by remember { mutableStateOf(BlockTier.fromRaw(initial?.blockTier)) }
    var blockName by remember { mutableStateOf(initial?.blockName ?: selectedSociety?.developedBlocks?.firstOrNull().orEmpty()) }
    var zone by remember { mutableStateOf(PropertyZone.fromRaw(initial?.zone)) }
    var propertyType by remember { mutableStateOf(PropertyType.fromRaw(initial?.propertyType)) }
    var sizeLabel by remember { mutableStateOf(initial?.sizeLabel ?: "5 Marla") }
    var plotNumber by remember { mutableStateOf(initial?.plotNumber ?: "") }
    var priceText by remember { mutableStateOf(initial?.pricePkr?.takeIf { it > 0 }?.toString() ?: "") }
    var landCostText by remember { mutableStateOf(initial?.landCostPkr?.takeIf { it > 0 }?.toString() ?: "") }
    var devChargesText by remember { mutableStateOf(initial?.developmentChargesPkr?.takeIf { it > 0 }?.toString() ?: "") }
    var paidAmountText by remember { mutableStateOf(initial?.paidAmountPkr?.takeIf { it > 0 }?.toString() ?: "") }
    var mapsUrl by remember { mutableStateOf(initial?.mapsUrl ?: "https://maps.google.com/?q=31.6088,74.2254") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var status by remember { mutableStateOf(ApprovalStatus.fromRaw(initial?.approvalStatus ?: ApprovalStatus.APPROVED.name)) }
    var sellerName by remember { mutableStateOf("Green Properties Verified Inventory") }
    var sellerPhone by remember { mutableStateOf(AppConstants.ADMIN_RECOVERY_PHONE_E164) }
    var compressedPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var isCompressing by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                isCompressing = true
                compressedPhotos = uris.take(5).mapNotNull { ImageCompressionUtil.compressUriToBase64(context, it) }
                isCompressing = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add New Property (Admin)" else "Edit Property Listing") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Society", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    societies.forEach { soc ->
                        FilterChip(
                            selected = selectedSociety?.id == soc.id,
                            onClick = {
                                selectedSociety = soc
                                blockName = soc.developedBlocks.firstOrNull() ?: soc.underDevelopedBlocks.firstOrNull().orEmpty()
                            },
                            label = { Text(soc.name) }
                        )
                    }
                }

                Text("Status / Purpose / Tier", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ApprovalStatus.entries.forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.name) })
                    }
                    ListingPurpose.entries.forEach { p ->
                        FilterChip(selected = purpose == p, onClick = {
                            purpose = p
                            if (p == ListingPurpose.RENT && propertyType == PropertyType.PLOT) propertyType = PropertyType.HOUSE
                        }, label = { Text(p.name) })
                    }
                    BlockTier.entries.forEach { t ->
                        FilterChip(selected = blockTier == t, onClick = { blockTier = t }, label = { Text(t.label) })
                    }
                }

                OutlinedTextField(value = blockName, onValueChange = { blockName = it }, label = { Text("Block Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PropertyZone.entries.forEach { z ->
                        FilterChip(selected = zone == z, onClick = { zone = z }, label = { Text(z.name) })
                    }
                    PropertyType.entries.filter { !(purpose == ListingPurpose.RENT && it == PropertyType.PLOT) }.forEach { pt ->
                        FilterChip(selected = propertyType == pt, onClick = { propertyType = pt }, label = { Text(pt.name) })
                    }
                }

                OutlinedTextField(value = sizeLabel, onValueChange = { sizeLabel = it }, label = { Text("Size (e.g. 5 Marla, 1 Kanal)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = plotNumber, onValueChange = { plotNumber = it }, label = { Text("Plot / Unit Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Demand / Rent Price (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (blockTier == BlockTier.UNDER_DEVELOPED) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = landCostText, onValueChange = { landCostText = it.filter { c -> c.isDigit() } }, label = { Text("Land Cost") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = devChargesText, onValueChange = { devChargesText = it.filter { c -> c.isDigit() } }, label = { Text("Dev Charges") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    OutlinedTextField(value = paidAmountText, onValueChange = { paidAmountText = it.filter { c -> c.isDigit() } }, label = { Text("Paid Amount") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                OutlinedTextField(value = mapsUrl, onValueChange = { mapsUrl = it }, label = { Text("Google Maps URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sellerName, onValueChange = { sellerName = it }, label = { Text("Private Seller Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sellerPhone, onValueChange = { sellerPhone = it }, label = { Text("Private Seller Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                OutlinedButton(
                    enabled = !isCompressing,
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCompressing) "Compressing..." else "Upload Photos (${compressedPhotos.size}/5)")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isCompressing && selectedSociety != null,
                onClick = {
                    val soc = selectedSociety ?: return@Button
                    val land = landCostText.toLongOrNull() ?: 0L
                    val dev = devChargesText.toLongOrNull() ?: 0L
                    val listing = (initial ?: PropertyListing()).copy(
                        societyId = soc.id,
                        societyName = soc.name,
                        purpose = purpose.name,
                        blockTier = blockTier.name,
                        blockName = blockName.ifBlank { "Block A" },
                        zone = zone.name,
                        propertyType = propertyType.name,
                        sizeLabel = sizeLabel.ifBlank { "5 Marla" },
                        plotNumber = plotNumber.trim(),
                        pricePkr = priceText.toLongOrNull() ?: 0L,
                        landCostPkr = land,
                        developmentChargesPkr = dev,
                        totalBookingPricePkr = land + dev,
                        paidAmountPkr = paidAmountText.toLongOrNull() ?: 0L,
                        mapsUrl = mapsUrl.trim(),
                        description = description.trim(),
                        approvalStatus = status.name
                    )
                    onSave(listing, sellerName, sellerPhone, compressedPhotos)
                }
            ) { Text("Save Property") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSocietyEditorDialog(
    initial: HousingSociety?,
    onDismiss: () -> Unit,
    onSave: (HousingSociety) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "Lahore") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var comingSoon by remember { mutableStateOf(initial?.comingSoon ?: false) }
    var authority by remember { mutableStateOf(initial?.approvalAuthority ?: AppConstants.APPROVAL_AUTHORITIES.first()) }
    var nocNumber by remember { mutableStateOf(initial?.nocNumber ?: "") }
    var registryOffice by remember { mutableStateOf(initial?.registryOffice ?: "") }
    var helpline by remember { mutableStateOf(initial?.helpline ?: AppConstants.ADMIN_RECOVERY_PHONE_E164) }
    var agentName by remember { mutableStateOf(initial?.agentName ?: "Usman Malik") }
    var agentPhone by remember { mutableStateOf(initial?.agentPhone ?: AppConstants.ADMIN_RECOVERY_PHONE_E164) }
    var agentDesignation by remember { mutableStateOf(initial?.agentDesignation ?: "Senior Society Desk Lead") }
    var devBlocksText by remember { mutableStateOf((initial?.developedBlocks ?: listOf("Block A", "Block B")).joinToString(", ")) }
    var underDevBlocksText by remember { mutableStateOf((initial?.underDevelopedBlocks ?: listOf("Extension Block")).joinToString(", ")) }
    var resSizesText by remember { mutableStateOf((initial?.residentialSizes ?: listOf("3 Marla", "5 Marla", "10 Marla", "1 Kanal")).joinToString(", ")) }
    var comSizesText by remember { mutableStateOf((initial?.commercialSizes ?: listOf("2 Marla", "4 Marla", "8 Marla")).joinToString(", ")) }
    var allowRent by remember { mutableStateOf(initial?.allowRent ?: true) }
    var requirePlotNumber by remember { mutableStateOf(initial?.requirePlotNumber ?: true) }
    var showInstallments by remember { mutableStateOf(initial?.showInstallmentBreakdown ?: true) }
    var requireMapPin by remember { mutableStateOf(initial?.requireMapPin ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Housing Society" else "Edit Housing Society") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Society Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Coming Soon Badge (Locks Sell Flow)")
                    Switch(checked = comingSoon, onCheckedChange = { comingSoon = it })
                }

                Text("Approval Authority", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppConstants.APPROVAL_AUTHORITIES.forEach { auth ->
                        FilterChip(selected = authority == auth, onClick = { authority = auth }, label = { Text(auth) })
                    }
                }

                OutlinedTextField(value = nocNumber, onValueChange = { nocNumber = it }, label = { Text("NOC Reference Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = registryOffice, onValueChange = { registryOffice = it }, label = { Text("Registry / Transfer Office Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = helpline, onValueChange = { helpline = it }, label = { Text("Official Verification Helpline") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider()
                Text("Assigned Society Agent", style = MaterialTheme.typography.labelLarge, color = PrimaryEmerald)
                OutlinedTextField(value = agentName, onValueChange = { agentName = it }, label = { Text("Agent Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = agentDesignation, onValueChange = { agentDesignation = it }, label = { Text("Agent Designation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = agentPhone, onValueChange = { agentPhone = it }, label = { Text("Agent Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                HorizontalDivider()
                OutlinedTextField(value = devBlocksText, onValueChange = { devBlocksText = it }, label = { Text("Developed Blocks (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = underDevBlocksText, onValueChange = { underDevBlocksText = it }, label = { Text("Under-Developed Blocks (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = resSizesText, onValueChange = { resSizesText = it }, label = { Text("Residential Sizes (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = comSizesText, onValueChange = { comSizesText = it }, label = { Text("Commercial Sizes (comma-separated)") }, modifier = Modifier.fillMaxWidth())

                HorizontalDivider()
                Text("SELL Button Flow Feature Toggles", style = MaterialTheme.typography.labelLarge, color = PrimaryEmerald)
                ToggleRow("Allow RENT listings", allowRent) { allowRent = it }
                ToggleRow("Require Plot / Unit Number", requirePlotNumber) { requirePlotNumber = it }
                ToggleRow("Show Installment Breakdown", showInstallments) { showInstallments = it }
                ToggleRow("Require Google Maps Pin", requireMapPin) { requireMapPin = it }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().length >= 2 && city.trim().length >= 2,
                onClick = {
                    val splitCsv: (String) -> List<String> = { raw ->
                        raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    }
                    onSave(
                        (initial ?: HousingSociety()).copy(
                            name = name.trim(),
                            city = city.trim(),
                            description = description.trim(),
                            comingSoon = comingSoon,
                            approvalAuthority = authority,
                            nocNumber = nocNumber.trim(),
                            registryOffice = registryOffice.trim(),
                            helpline = helpline.trim(),
                            agentName = agentName.trim(),
                            agentPhone = agentPhone.trim(),
                            agentDesignation = agentDesignation.trim(),
                            developedBlocks = splitCsv(devBlocksText),
                            underDevelopedBlocks = splitCsv(underDevBlocksText),
                            residentialSizes = splitCsv(resSizesText),
                            commercialSizes = splitCsv(comSizesText),
                            allowRent = allowRent,
                            requirePlotNumber = requirePlotNumber,
                            showInstallmentBreakdown = showInstallments,
                            requireMapPin = requireMapPin
                        )
                    )
                }
            ) { Text("Save Society") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBlockConfigEditorDialog(
    initial: BlockConfig?,
    societies: List<HousingSociety>,
    onDismiss: () -> Unit,
    onSave: (BlockConfig) -> Unit
) {
    var selectedSocietyId by remember { mutableStateOf(initial?.societyId ?: societies.firstOrNull()?.id.orEmpty()) }
    var blockName by remember { mutableStateOf(initial?.blockName ?: "") }
    var tier by remember { mutableStateOf(BlockTier.fromRaw(initial?.tier)) }
    var resSizesText by remember { mutableStateOf((initial?.residentialSizes ?: listOf("3 Marla", "5 Marla", "10 Marla")).joinToString(", ")) }
    var comSizesText by remember { mutableStateOf((initial?.commercialSizes ?: listOf("2 Marla", "4 Marla")).joinToString(", ")) }
    var allowRent by remember { mutableStateOf(initial?.allowRent ?: true) }
    var showInstallments by remember { mutableStateOf(initial?.showInstallmentBreakdown ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Block Size Override" else "Edit Block Override") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    societies.forEach { soc ->
                        FilterChip(
                            selected = selectedSocietyId == soc.id,
                            onClick = { selectedSocietyId = soc.id },
                            label = { Text(soc.name) }
                        )
                    }
                }
                OutlinedTextField(value = blockName, onValueChange = { blockName = it }, label = { Text("Block Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BlockTier.entries.forEach { t ->
                        FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t.label) })
                    }
                }
                OutlinedTextField(value = resSizesText, onValueChange = { resSizesText = it }, label = { Text("Residential Sizes (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = comSizesText, onValueChange = { comSizesText = it }, label = { Text("Commercial Sizes (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                ToggleRow("Allow RENT in this block", allowRent) { allowRent = it }
                ToggleRow("Show Installments in this block", showInstallments) { showInstallments = it }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedSocietyId.isNotBlank() && blockName.isNotBlank(),
                onClick = {
                    val splitCsv: (String) -> List<String> = { raw ->
                        raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    }
                    onSave(
                        (initial ?: BlockConfig()).copy(
                            societyId = selectedSocietyId,
                            blockName = blockName.trim(),
                            tier = tier.name,
                            residentialSizes = splitCsv(resSizesText),
                            commercialSizes = splitCsv(comSizesText),
                            allowRent = allowRent,
                            showInstallmentBreakdown = showInstallments
                        )
                    )
                }
            ) { Text("Save Block Override") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
