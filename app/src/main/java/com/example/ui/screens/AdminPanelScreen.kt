package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.example.data.model.formatPkr
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldSoft
import com.example.ui.theme.MediumGreen
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft
import kotlinx.coroutines.launch

enum class AdminSection(val label: String, val icon: ImageVector) {
    OVERVIEW("Overview", Icons.Filled.GridView),
    QUEUE("Audit Queue", Icons.Filled.FactCheck),
    INVENTORY("Inventory", Icons.Filled.Inventory2),
    SOCIETIES("Societies", Icons.Filled.LocationCity),
    BLOCKS("Blocks Matrix", Icons.Filled.Tune),
    LEADS("Escrow Leads", Icons.Filled.SupportAgent),
    USERS_SYNC("Users & Sync", Icons.Filled.People)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    societies: List<HousingSociety>,
    blockConfigs: List<BlockConfig>,
    allProperties: List<PropertyListing>,
    allLeads: List<EscrowLead>,
    allUsers: List<UserProfile>,
    mediaCache: Map<String, List<PropertyMedia>>,
    isBusy: Boolean,
    onLoadMediaAdmin: (String) -> Unit,
    onFetchSellerContact: suspend (String) -> Result<SellerPrivateContact?>,
    onApproveProperty: (String) -> Unit,
    onDisapproveProperty: (String, List<String>, String) -> Unit,
    onDelistProperty: (String) -> Unit,
    onSavePropertyAdmin: (PropertyListing, String, String, List<String>, () -> Unit) -> Unit,
    onDeleteProperty: (String) -> Unit,
    onSaveSociety: (HousingSociety, () -> Unit) -> Unit,
    onDeleteSociety: (String) -> Unit,
    onSaveBlockConfig: (BlockConfig, () -> Unit) -> Unit,
    onDeleteBlockConfig: (String) -> Unit,
    onUpdateLead: (String, LeadStatus, String) -> Unit,
    onDeleteLead: (String) -> Unit,
    onUpdateUserRole: (String, UserRole) -> Unit,
    onSeedCloud: (Boolean) -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var section by remember { mutableStateOf(AdminSection.OVERVIEW) }
    var queueTab by remember { mutableStateOf<ApprovalStatus?>(ApprovalStatus.PENDING) }
    var queueSearch by remember { mutableStateOf("") }

    var inventorySearch by remember { mutableStateOf("") }
    var inventoryStatusFilter by remember { mutableStateOf<ApprovalStatus?>(null) }
    var inventorySocietyFilter by remember { mutableStateOf<String?>(null) }

    var inspectTarget by remember { mutableStateOf<PropertyListing?>(null) }
    var disapproveTarget by remember { mutableStateOf<PropertyListing?>(null) }
    var propertyEditorTarget by remember { mutableStateOf<Pair<Boolean, PropertyListing?>>(false to null) }
    var societyEditorTarget by remember { mutableStateOf<Pair<Boolean, HousingSociety?>>(false to null) }
    var blockConfigEditorTarget by remember { mutableStateOf<Pair<Boolean, BlockConfig?>>(false to null) }

    // SAF JSON Backup Export & Import (zero storage permissions required)
    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onGenerateBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
                onNotify("Full JSON backup exported successfully.")
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!text.isNullOrBlank()) {
                    onImportBackupJson(text)
                }
            }
        }
    }

    val pendingCount = allProperties.count { it.approvalStatus == ApprovalStatus.PENDING.name }
    val approvedCount = allProperties.count { it.approvalStatus == ApprovalStatus.APPROVED.name }
    val disapprovedCount = allProperties.count { it.approvalStatus == ApprovalStatus.DISAPPROVED.name }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintSurface)
    ) {
        // Admin Section Switcher Bar
        Surface(color = PrimaryEmerald, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminSection.entries.forEach { sec ->
                    val selected = section == sec
                    Surface(
                        color = if (selected) LuxuryGold else Color.White.copy(alpha = 0.14f),
                        contentColor = if (selected) DeepForestGreen else Color.White,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .clickable { section = sec }
                            .testTag("admin_tab_${sec.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(sec.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (sec == AdminSection.QUEUE && pendingCount > 0) "${sec.label} ($pendingCount)" else sec.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                AdminSection.OVERVIEW -> {
                    item {
                        Text("Operational Overview & KPIs", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
                    }
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            KpiCard("Pending Audits", pendingCount.toString(), WarningSoft, WarningAmber, Modifier.fillMaxWidth(0.48f)) {
                                section = AdminSection.QUEUE
                                queueTab = ApprovalStatus.PENDING
                            }
                            KpiCard("Approved Live", approvedCount.toString(), MintContainer, PrimaryEmerald, Modifier.fillMaxWidth(0.48f)) {
                                section = AdminSection.INVENTORY
                            }
                            KpiCard("Disapproved", disapprovedCount.toString(), ErrorSoft, MaterialTheme.colorScheme.error, Modifier.fillMaxWidth(0.48f)) {
                                section = AdminSection.QUEUE
                                queueTab = ApprovalStatus.DISAPPROVED
                            }
                            KpiCard("Escrow Leads", allLeads.size.toString(), LuxuryGoldSoft, DeepForestGreen, Modifier.fillMaxWidth(0.48f)) {
                                section = AdminSection.LEADS
                            }
                            KpiCard("Housing Societies", societies.size.toString(), Color.White, DeepForestGreen, Modifier.fillMaxWidth(0.48f)) {
                                section = AdminSection.SOCIETIES
                            }
                            KpiCard("Registered Users", allUsers.size.toString(), Color.White, PrimaryEmerald, Modifier.fillMaxWidth(0.48f)) {
                                section = AdminSection.USERS_SYNC
                            }
                        }
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MintContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Quick Admin Actions", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { propertyEditorTarget = true to null }) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add Property")
                                    }
                                    OutlinedButton(onClick = { societyEditorTarget = true to null }) {
                                        Text("Add Society")
                                    }
                                    OutlinedButton(onClick = { section = AdminSection.QUEUE; queueTab = ApprovalStatus.PENDING }) {
                                        Text("Audit Pending ($pendingCount)")
                                    }
                                    OutlinedButton(onClick = { section = AdminSection.LEADS }) {
                                        Text("Open Escrow CRM")
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.QUEUE -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Submissions Audit Queue", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
                            OutlinedTextField(
                                value = queueSearch,
                                onValueChange = { queueSearch = it },
                                placeholder = { Text("Search by society, block, plot, or type...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(selected = queueTab == ApprovalStatus.PENDING, onClick = { queueTab = ApprovalStatus.PENDING }, label = { Text("Pending ($pendingCount)") })
                                FilterChip(selected = queueTab == ApprovalStatus.DISAPPROVED, onClick = { queueTab = ApprovalStatus.DISAPPROVED }, label = { Text("Disapproved ($disapprovedCount)") })
                                FilterChip(selected = queueTab == ApprovalStatus.APPROVED, onClick = { queueTab = ApprovalStatus.APPROVED }, label = { Text("Approved ($approvedCount)") })
                                FilterChip(selected = queueTab == null, onClick = { queueTab = null }, label = { Text("All (${allProperties.size})") })
                            }
                        }
                    }

                    val queueItems = allProperties.filter { prop ->
                        (queueTab == null || prop.approvalStatus == queueTab!!.name) &&
                            (queueSearch.isBlank() ||
                                prop.societyName.contains(queueSearch, ignoreCase = true) ||
                                prop.blockName.contains(queueSearch, ignoreCase = true) ||
                                prop.plotNumber.contains(queueSearch, ignoreCase = true) ||
                                prop.propertyType.contains(queueSearch, ignoreCase = true))
                    }

                    items(queueItems, key = { it.id }) { prop ->
                        AdminPropertyRowCard(
                            property = prop,
                            onInspect = {
                                onLoadMediaAdmin(prop.id)
                                inspectTarget = prop
                            },
                            onApprove = { onApproveProperty(prop.id) },
                            onDisapprove = { disapproveTarget = prop },
                            onEdit = { propertyEditorTarget = true to prop },
                            onDelist = { onDelistProperty(prop.id) },
                            onDelete = { onDeleteProperty(prop.id) }
                        )
                    }
                }

                AdminSection.INVENTORY -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Marketplace Inventory", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
                                Button(onClick = { propertyEditorTarget = true to null }) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add")
                                }
                            }
                            OutlinedTextField(
                                value = inventorySearch,
                                onValueChange = { inventorySearch = it },
                                placeholder = { Text("Filter inventory...") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(selected = inventoryStatusFilter == null, onClick = { inventoryStatusFilter = null }, label = { Text("All Status") })
                                ApprovalStatus.entries.forEach { st ->
                                    FilterChip(selected = inventoryStatusFilter == st, onClick = { inventoryStatusFilter = st }, label = { Text(st.name) })
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(selected = inventorySocietyFilter == null, onClick = { inventorySocietyFilter = null }, label = { Text("All Societies") })
                                societies.forEach { soc ->
                                    FilterChip(selected = inventorySocietyFilter == soc.id, onClick = { inventorySocietyFilter = soc.id }, label = { Text(soc.name) })
                                }
                            }
                        }
                    }

                    val invItems = allProperties.filter { prop ->
                        (inventoryStatusFilter == null || prop.approvalStatus == inventoryStatusFilter!!.name) &&
                            (inventorySocietyFilter == null || prop.societyId == inventorySocietyFilter) &&
                            (inventorySearch.isBlank() ||
                                prop.societyName.contains(inventorySearch, true) ||
                                prop.blockName.contains(inventorySearch, true) ||
                                prop.plotNumber.contains(inventorySearch, true))
                    }

                    items(invItems, key = { it.id }) { prop ->
                        AdminPropertyRowCard(
                            property = prop,
                            onInspect = {
                                onLoadMediaAdmin(prop.id)
                                inspectTarget = prop
                            },
                            onApprove = { onApproveProperty(prop.id) },
                            onDisapprove = { disapproveTarget = prop },
                            onEdit = { propertyEditorTarget = true to prop },
                            onDelist = { onDelistProperty(prop.id) },
                            onDelete = { onDeleteProperty(prop.id) }
                        )
                    }
                }

                AdminSection.SOCIETIES -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Housing Societies & Credentials", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
                            Button(onClick = { societyEditorTarget = true to null }) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }

                    items(societies, key = { it.id }) { soc ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MintContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(soc.name, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                                        Text("${soc.city} • ${soc.approvalAuthority} • NOC: ${soc.nocNumber}", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row {
                                        IconButton(onClick = { societyEditorTarget = true to soc }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit Society", tint = PrimaryEmerald)
                                        }
                                        IconButton(onClick = { onDeleteSociety(soc.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete Society", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Text(
                                    text = "Agent: ${soc.agentName} (${soc.agentDesignation}) • ${soc.agentPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MediumGreen
                                )
                                Text(
                                    text = "Developed: ${soc.developedBlocks.joinToString(", ")} | Under-Dev: ${soc.underDevelopedBlocks.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                AdminSection.BLOCKS -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Blocks & Plot Sizes Matrix", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
                            Button(onClick = { blockConfigEditorTarget = true to null }) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Override")
                            }
                        }
                    }

                    items(blockConfigs, key = { it.id }) { cfg ->
                        val socName = societies.firstOrNull { it.id == cfg.societyId }?.name ?: cfg.societyId
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MintContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${cfg.blockName} (${cfg.tier})", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                                        Text(socName, style = MaterialTheme.typography.labelSmall, color = MediumGreen)
                                    }
                                    Row {
                                        IconButton(onClick = { blockConfigEditorTarget = true to cfg }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit Block Config", tint = PrimaryEmerald)
                                        }
                                        IconButton(onClick = { onDeleteBlockConfig(cfg.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete Block Config", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Text("Residential Sizes: ${cfg.residentialSizes.joinToString(", ")}", style = MaterialTheme.typography.labelSmall)
                                Text("Commercial Sizes: ${cfg.commercialSizes.joinToString(", ")}", style = MaterialTheme.typography.labelSmall)
                                Text("Allow Rent: ${cfg.allowRent} • Installments: ${cfg.showInstallmentBreakdown}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                AdminSection.LEADS -> {
                    item {
                        Text("Escrow Buyer Leads CRM (${allLeads.size})", style = MaterialTheme.typography.titleLarge, color = DeepForestGreen)
                    }

                    items(allLeads, key = { it.id }) { lead ->
                        var notesInput by remember(lead.id, lead.adminNotes) { mutableStateOf(lead.adminNotes) }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MintContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${lead.buyerName} • ${lead.buyerPhone}", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                                        Text("${lead.societyName} • ${lead.propertySummary}", style = MaterialTheme.typography.labelSmall, color = MediumGreen)
                                    }
                                    IconButton(onClick = { onDeleteLead(lead.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete Lead", tint = MaterialTheme.colorScheme.error)
                                    }
                                }

                                if (lead.message.isNotBlank()) {
                                    Text(lead.message, style = MaterialTheme.typography.bodySmall)
                                }

                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LeadStatus.entries.forEach { st ->
                                        FilterChip(
                                            selected = lead.status == st.name,
                                            onClick = { onUpdateLead(lead.id, st, notesInput) },
                                            label = { Text(st.label) }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = notesInput,
                                    onValueChange = { notesInput = it },
                                    label = { Text("Escrow CRM Notes") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${lead.buyerPhone}")))
                                        }
                                    ) {
                                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val waDigits = lead.buyerPhone.filter { it.isDigit() }
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waDigits")))
                                        }
                                    ) { Text("WhatsApp") }
                                    Button(
                                        onClick = { onUpdateLead(lead.id, LeadStatus.fromRaw(lead.status), notesInput) }
                                    ) { Text("Save Notes") }
                                }
                            }
                        }
                    }
                }

                AdminSection.USERS_SYNC -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MintContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Cloud Firestore Sync & JSON Backup", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        enabled = !isBusy,
                                        onClick = { onSeedCloud(true) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Seed / Sync Cloud")
                                    }
                                    OutlinedButton(
                                        onClick = { exportBackupLauncher.launch("green_properties_backup.json") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Export JSON")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { importBackupLauncher.launch(arrayOf("application/json")) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Import JSON Backup to Cloud Firestore")
                                }
                            }
                        }
                    }

                    item {
                        Text("User Accounts (${allUsers.size})", style = MaterialTheme.typography.titleMedium, color = DeepForestGreen)
                    }

                    items(allUsers, key = { it.userId }) { u ->
                        val isRootAdmin = u.email.equals(AppConstants.ADMIN_EMAIL, ignoreCase = true)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, MintContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${u.displayName} • ${u.email}", style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                                Text("Phone: ${u.phone.ifBlank { "Not set" }} • Role: ${u.role}", style = MaterialTheme.typography.bodySmall)
                                if (!isRootAdmin) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(UserRole.BUYER, UserRole.SELLER).forEach { r ->
                                            FilterChip(
                                                selected = u.role == r.name,
                                                onClick = { onUpdateUserRole(u.userId, r) },
                                                label = { Text(r.name) }
                                            )
                                        }
                                    }
                                } else {
                                    Text("Primary Protected Admin (${AppConstants.ADMIN_EMAIL})", style = MaterialTheme.typography.labelSmall, color = PrimaryEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (inspectTarget != null) {
        AdminInspectPropertyDialog(
            property = inspectTarget!!,
            mediaList = mediaCache[inspectTarget!!.id].orEmpty(),
            onFetchSellerContact = onFetchSellerContact,
            onDismiss = { inspectTarget = null },
            onApprove = {
                onApproveProperty(inspectTarget!!.id)
                inspectTarget = null
            },
            onOpenDisapprove = {
                disapproveTarget = inspectTarget
                inspectTarget = null
            },
            onDelist = {
                onDelistProperty(inspectTarget!!.id)
                inspectTarget = null
            },
            onEdit = {
                propertyEditorTarget = true to inspectTarget
                inspectTarget = null
            }
        )
    }

    if (disapproveTarget != null) {
        AdminDisapproveDialog(
            property = disapproveTarget!!,
            onDismiss = { disapproveTarget = null },
            onConfirmDisapprove = { tags, reason ->
                onDisapproveProperty(disapproveTarget!!.id, tags, reason)
                disapproveTarget = null
            }
        )
    }

    if (propertyEditorTarget.first) {
        AdminPropertyEditorDialog(
            initial = propertyEditorTarget.second,
            societies = societies,
            onDismiss = { propertyEditorTarget = false to null },
            onSave = { listing, sName, sPhone, photos ->
                onSavePropertyAdmin(listing, sName, sPhone, photos) {
                    propertyEditorTarget = false to null
                }
            }
        )
    }

    if (societyEditorTarget.first) {
        AdminSocietyEditorDialog(
            initial = societyEditorTarget.second,
            onDismiss = { societyEditorTarget = false to null },
            onSave = { soc ->
                onSaveSociety(soc) { societyEditorTarget = false to null }
            }
        )
    }

    if (blockConfigEditorTarget.first) {
        AdminBlockConfigEditorDialog(
            initial = blockConfigEditorTarget.second,
            societies = societies,
            onDismiss = { blockConfigEditorTarget = false to null },
            onSave = { cfg ->
                onSaveBlockConfig(cfg) { blockConfigEditorTarget = false to null }
            }
        )
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    bgColor: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelMedium, color = DeepForestGreen)
        }
    }
}

@Composable
private fun AdminPropertyRowCard(
    property: PropertyListing,
    onInspect: () -> Unit,
    onApprove: () -> Unit,
    onDisapprove: () -> Unit,
    onEdit: () -> Unit,
    onDelist: () -> Unit,
    onDelete: () -> Unit
) {
    val status = ApprovalStatus.fromRaw(property.approvalStatus)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${property.sizeLabel} ${property.propertyType} • ${property.societyName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${property.blockName} (${property.plotNumber.ifBlank { "No unit #" }}) • ${formatPkr(property.pricePkr)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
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

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(onClick = onInspect, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("Inspect", style = MaterialTheme.typography.labelSmall)
                }
                if (status != ApprovalStatus.APPROVED) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryEmerald),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Approve Live", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    OutlinedButton(onClick = onDelist, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("Delist", style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedButton(onClick = onDisapprove, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("Disapprove", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("Edit", style = MaterialTheme.typography.labelSmall)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Property", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
