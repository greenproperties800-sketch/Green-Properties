package com.example.ui.components

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddHomeWork
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.DefaultSeedData
import com.example.data.ImageCompressionUtil
import com.example.data.model.AppConstants
import com.example.data.model.HousingSociety
import com.example.data.model.PropertyMedia
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.isAdminRecoveryPhone
import com.example.data.model.normalizePakistaniPhone
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldSoft
import com.example.ui.theme.MediumGreen
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald
import com.example.ui.viewmodel.TopDestination

@Composable
fun GreenPropertiesTopBar(
    activeDestination: TopDestination,
    userEmail: String?,
    isVerifiedAdmin: Boolean,
    onNavigate: (TopDestination) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    Surface(
        color = DeepForestGreen,
        contentColor = Color.White,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_company_logo),
                        contentDescription = "Green Properties Logo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(1.2.dp, LuxuryGold.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                            .padding(2.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = AppConstants.BRAND_NAME,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = LuxuryGold.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.5.dp, LuxuryGold.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = AppConstants.OFFICIAL_DOMAIN,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = "Verified Agency Escrow • Pakistan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.76f),
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Account Profile & Phone Settings",
                            tint = Color.White
                        )
                    }

                    // Top-Right Admin Panel Gate
                    Button(
                        onClick = { onNavigate(TopDestination.ADMIN_PANEL) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeDestination == TopDestination.ADMIN_PANEL) LuxuryGold else PrimaryEmerald,
                            contentColor = if (activeDestination == TopDestination.ADMIN_PANEL) DeepForestGreen else LuxuryGold
                        ),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.85f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("admin_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Admin Panel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTabChip(
                    label = "Marketplace",
                    icon = Icons.Filled.Storefront,
                    selected = activeDestination == TopDestination.MARKETPLACE,
                    testTag = "nav_marketplace",
                    onClick = { onNavigate(TopDestination.MARKETPLACE) }
                )
                NavTabChip(
                    label = "Website View",
                    icon = Icons.Filled.Language,
                    selected = activeDestination == TopDestination.WEBSITE_VIEW,
                    testTag = "nav_website_view",
                    onClick = { onNavigate(TopDestination.WEBSITE_VIEW) }
                )
                NavTabChip(
                    label = "Sell Property",
                    icon = Icons.Filled.AddHomeWork,
                    selected = activeDestination == TopDestination.SELL_PROPERTY,
                    testTag = "nav_sell_property",
                    onClick = { onNavigate(TopDestination.SELL_PROPERTY) }
                )
                NavTabChip(
                    label = "Help & Contact",
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    selected = activeDestination == TopDestination.HELP_CONTACT,
                    testTag = "nav_help_contact",
                    onClick = { onNavigate(TopDestination.HELP_CONTACT) }
                )
                if (!userEmail.isNullOrBlank()) {
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clickable(onClick = onSignOut)
                            .testTag("sign_out_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isVerifiedAdmin) "Admin Signed In • Sign Out" else "Sign Out",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) LuxuryGold else Color.White.copy(alpha = 0.12f),
        contentColor = if (selected) DeepForestGreen else Color.White,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun CompactFooterAndSellCta(
    showSellCta: Boolean,
    onSellClick: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        color = DeepForestGreen,
        contentColor = Color.White,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (showSellCta) {
                Button(
                    onClick = onSellClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryGold,
                        contentColor = DeepForestGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(44.dp)
                        .testTag("bottom_sell_cta")
                ) {
                    Icon(Icons.Filled.AddHomeWork, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sell Property via Escrow",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Compact Single-Row Social Media Bar (non-overlapping)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialFooterChip(
                    label = "YouTube",
                    icon = Icons.Filled.PlayCircle,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConstants.YOUTUBE_URL)))
                    }
                )
                SocialFooterChip(
                    label = "Facebook",
                    icon = Icons.Filled.Public,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConstants.FACEBOOK_URL)))
                    }
                )
                SocialFooterChip(
                    label = "TikTok",
                    icon = Icons.Filled.VideoLibrary,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConstants.TIKTOK_URL)))
                    }
                )
            }
        }
    }
}

@Composable
private fun SocialFooterChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = LuxuryGold, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocietyCredentialsAndAgentBlock(
    society: HousingSociety,
    compact: Boolean = false
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Assigned Society Agent directly under the society name/header
        if (society.agentName.isNotBlank()) {
            Surface(
                color = LuxuryGoldSoft,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = "Assigned Society Agent",
                            tint = DeepForestGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${society.agentName} • ${society.agentDesignation.ifBlank { "Society Desk Agent" }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepForestGreen,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = society.agentPhone.ifBlank { AppConstants.ADMIN_RECOVERY_PHONE_E164 },
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryEmerald
                            )
                        }
                    }
                    if (society.agentPhone.isNotBlank()) {
                        IconButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${society.agentPhone}")))
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call Society Agent",
                                tint = PrimaryEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Official Society Credentials Pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CredentialPill(text = society.approvalAuthority, highlight = true)
            if (society.nocNumber.isNotBlank()) {
                CredentialPill(text = "NOC: ${society.nocNumber}")
            }
            if (!compact && society.registryOffice.isNotBlank()) {
                CredentialPill(text = "Transfer: ${society.registryOffice}")
            }
            if (society.helpline.isNotBlank()) {
                CredentialPill(text = "Helpline: ${society.helpline}")
            }
        }
    }
}

@Composable
fun CredentialPill(text: String, highlight: Boolean = false) {
    Surface(
        color = if (highlight) PrimaryEmerald else MintContainer,
        contentColor = if (highlight) Color.White else DeepForestGreen,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, if (highlight) PrimaryEmerald else MediumGreen.copy(alpha = 0.35f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (highlight) {
                Icon(Icons.Filled.Verified, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PropertyImagePager(
    coverSampleKey: String,
    propertyType: String,
    mediaList: List<PropertyMedia>,
    modifier: Modifier = Modifier
) {
    val fallbackRes = remember(coverSampleKey, propertyType) {
        when {
            coverSampleKey == DefaultSeedData.SAMPLE_KEY_VILLA || propertyType == "HOUSE" -> R.drawable.img_property_villa
            coverSampleKey == DefaultSeedData.SAMPLE_KEY_COMMERCIAL || propertyType == "SHOP" || propertyType == "PLAZA" -> R.drawable.img_property_commercial
            else -> R.drawable.img_property_plot
        }
    }

    val decodedBitmaps = remember(mediaList) {
        mediaList.take(5).mapNotNull { media ->
            ImageCompressionUtil.decodeBase64ToBytes(media.imageBase64)?.let { bytes ->
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        }
    }

    val pageCount = if (decodedBitmaps.isNotEmpty()) decodedBitmaps.size else 1
    val pagerState = rememberPagerState(pageCount = { pageCount })

    Box(modifier = modifier) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            if (decodedBitmaps.isNotEmpty()) {
                Image(
                    bitmap = decodedBitmaps[page],
                    contentDescription = "Property photo ${page + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = fallbackRes),
                    contentDescription = "Property showcase photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (pageCount > 1) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / $pageCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun AuthGateScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepForestGreen, PrimaryEmerald, Color(0xFF061B0D))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_company_logo),
                    contentDescription = "Green Properties Logo",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.5.dp, LuxuryGold, RoundedCornerShape(16.dp))
                        .padding(3.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = AppConstants.BRAND_NAME,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = AppConstants.OFFICIAL_DOMAIN,
                        style = MaterialTheme.typography.labelLarge,
                        color = LuxuryGold
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.25f)),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.height(190.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_green_properties),
                        contentDescription = "Green Properties Pakistani Housing Estates",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, DeepForestGreen.copy(alpha = 0.9f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Pakistan's Escrow-Verified Property Hub",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "100% Agency Privacy • Direct Society Desk Agents • LDA / DHA / TMA NOCs",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryGold
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MintSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sign In to Access Marketplace",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForestGreen
                    )
                    Text(
                        text = "Every property listing, society credential, and buyer inquiry is synced live with Cloud Firestore under strict Agency Escrow privacy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryEmerald
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = MediumGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Seller identities & phone numbers are never exposed publicly.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MediumGreen
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            GoogleAuthHelper.onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryEmerald,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = LuxuryGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Signing in...")
                        } else {
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = LuxuryGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sign in with Google",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Official Admin Gate: ${AppConstants.ADMIN_EMAIL} • Helpline: ${AppConstants.ADMIN_RECOVERY_PHONE_E164}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryEmerald.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
fun UserProfilePhoneModal(
    profile: UserProfile?,
    userEmail: String,
    isVerifiedAdmin: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (displayName: String, normalizedPhone: String, phoneVerified: Boolean, role: UserRole) -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile?.displayName ?: "") }
    var phoneInput by remember(profile) { mutableStateOf(profile?.phone ?: "") }
    var selectedRole by remember(profile) {
        mutableStateOf(
            if (isVerifiedAdmin) UserRole.ADMIN
            else UserRole.fromRaw(profile?.role).let { if (it == UserRole.ADMIN) UserRole.BUYER else it }
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = PrimaryEmerald)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Account & +92 Contact Profile")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Signed in as: $userEmail",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryEmerald
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it; validationError = null },
                    label = { Text("Pakistani Mobile (+92 / 03XX)") },
                    placeholder = { Text("03001234567 or +923001234567") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Account Role", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isVerifiedAdmin) {
                        FilterChip(
                            selected = true,
                            onClick = {},
                            label = { Text("ADMIN (Verified)") }
                        )
                    } else {
                        listOf(UserRole.BUYER, UserRole.SELLER).forEach { r ->
                            FilterChip(
                                selected = selectedRole == r,
                                onClick = { selectedRole = r },
                                label = { Text(r.name) }
                            )
                        }
                    }
                }
                Text(
                    text = "Role escalation to ADMIN is blocked by Cloud Firestore security rules.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = {
                    if (name.trim().isEmpty()) {
                        validationError = "Please enter your full name."
                        return@Button
                    }
                    val normalized = if (phoneInput.isBlank()) "" else normalizePakistaniPhone(phoneInput)
                    if (normalized == null) {
                        validationError = "Enter a valid Pakistani mobile number (03XXXXXXXXX or +923XXXXXXXXX)."
                        return@Button
                    }
                    onSave(name.trim(), normalized, normalized.isNotBlank(), selectedRole)
                }
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminSecurityGateDialog(
    currentEmail: String?,
    isVerifiedAdminAccount: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onVerifyPin: (pin: String, onError: (String) -> Unit) -> Unit,
    onResetPin: (phone: String, newPin: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var isResetMode by remember { mutableStateOf(false) }
    var recoveryPhoneInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var successText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryEmerald)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Strict Admin Security Gate")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = if (isVerifiedAdminAccount) MintContainer else MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isVerifiedAdminAccount)
                                "Verified Admin Google Account: $currentEmail"
                            else
                                "Locked: Signed in as ${currentEmail ?: "Unknown"}. Admin Panel requires ${AppConstants.ADMIN_EMAIL}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isVerifiedAdminAccount) DeepForestGreen else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (isVerifiedAdminAccount) {
                    if (!isResetMode) {
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { pinInput = it; errorText = null },
                            label = { Text("Admin Password / Security PIN") },
                            placeholder = { Text("Default: 800632") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_pin_input")
                        )
                        TextButton(
                            onClick = { isResetMode = true; errorText = null; successText = null },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Forgot Admin Password? Verify Official Number")
                        }
                    } else {
                        Text(
                            text = "Admin password reset requires exact match of official recovery number ${AppConstants.ADMIN_RECOVERY_PHONE_E164} (${AppConstants.ADMIN_RECOVERY_PHONE_LOCAL}).",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = recoveryPhoneInput,
                            onValueChange = { recoveryPhoneInput = it; errorText = null },
                            label = { Text("Official Admin Phone (+92 / 03XX)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { newPinInput = it; errorText = null },
                            label = { Text("New Admin Password / PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            onClick = { isResetMode = false; errorText = null },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Back to PIN Sign-In")
                        }
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (successText != null) {
                    Text(
                        text = successText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryEmerald,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            if (isVerifiedAdminAccount) {
                Button(
                    enabled = !isBusy,
                    onClick = {
                        if (!isResetMode) {
                            onVerifyPin(pinInput) { errorText = it }
                        } else {
                            if (!isAdminRecoveryPhone(recoveryPhoneInput)) {
                                errorText = "Rejected: Only ${AppConstants.ADMIN_RECOVERY_PHONE_E164} (${AppConstants.ADMIN_RECOVERY_PHONE_LOCAL}) is authorized for Admin reset."
                                return@Button
                            }
                            onResetPin(
                                recoveryPhoneInput,
                                newPinInput,
                                {
                                    isResetMode = false
                                    pinInput = newPinInput
                                    successText = "Password updated! Enter it to unlock Admin Panel."
                                },
                                { errorText = it }
                            )
                        }
                    },
                    modifier = Modifier.testTag("admin_gate_submit")
                ) {
                    Text(if (isResetMode) "Verify & Reset" else "Unlock Admin Panel")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
