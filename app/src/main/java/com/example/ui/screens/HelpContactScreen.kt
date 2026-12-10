package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConstants
import com.example.data.model.EscrowLead
import com.example.data.model.HousingSociety
import com.example.data.model.LeadStatus
import com.example.ui.components.SocietyCredentialsAndAgentBlock
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald

@Composable
fun HelpContactScreen(
    societies: List<HousingSociety>,
    myLeads: List<EscrowLead>
) {
    val context = LocalContext.current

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = LuxuryGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "100% Agency Escrow Protection",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Green Properties (greenproperties.pk) mediates every deal end-to-end—verifying NOCs, society transfer offices, plot files, and token agreements without exposing private seller identities.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${AppConstants.ADMIN_RECOVERY_PHONE_E164}")))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = DeepForestGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Desk", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/923008006322"))
                                )
                            },
                            border = BorderStroke(1.dp, LuxuryGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Official Escrow Email: ${AppConstants.ADMIN_EMAIL}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGold
                        )
                    }
                }
            }
        }

        if (myLeads.isNotEmpty()) {
            item {
                Text(
                    text = "My Escrow Inquiries (${myLeads.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            items(myLeads, key = { it.id }) { lead ->
                val status = LeadStatus.fromRaw(lead.status)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MintContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(lead.societyName, style = MaterialTheme.typography.titleSmall, color = DeepForestGreen)
                            Surface(color = MintContainer, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(lead.propertySummary, style = MaterialTheme.typography.bodySmall)
                        if (lead.message.isNotBlank()) {
                            Text(lead.message, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Official Society Verification Desks",
                style = MaterialTheme.typography.titleMedium,
                color = DeepForestGreen,
                fontWeight = FontWeight.Bold
            )
        }

        items(societies, key = { it.id }) { soc ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MintContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${soc.name} (${soc.city})",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                    SocietyCredentialsAndAgentBlock(society = soc, compact = false)
                }
            }
        }
    }
}
