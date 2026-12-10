package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AppConstants
import com.example.data.model.ApprovalStatus
import com.example.data.model.BlockConfig
import com.example.data.model.EscrowLead
import com.example.data.model.HousingSociety
import com.example.data.model.LeadStatus
import com.example.data.model.PropertyListing
import com.example.data.model.UserProfile
import com.example.data.model.normalizePakistaniPhone
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.PrimaryEmerald
import org.json.JSONArray
import org.json.JSONObject

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsiteViewScreen(
    userEmail: String,
    userProfile: UserProfile?,
    isVerifiedAdmin: Boolean,
    societies: List<HousingSociety>,
    blockConfigs: List<BlockConfig>,
    approvedProperties: List<PropertyListing>,
    allPropertiesAdmin: List<PropertyListing>,
    allLeadsAdmin: List<EscrowLead>,
    onSubmitLead: (property: PropertyListing, buyerName: String, buyerPhone: String, msg: String) -> Unit,
    onSubmitProperty: (listing: PropertyListing, sellerName: String, sellerPhone: String) -> Unit,
    onApproveProperty: (String) -> Unit,
    onDisapproveProperty: (String, List<String>, String) -> Unit,
    onUpdateLeadStatus: (String, LeadStatus) -> Unit,
    onResetAdminPin: (phone: String, newPin: String) -> Unit
) {
    val context = LocalContext.current
    var isDesktopViewport by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val stateJson = remember(
        userEmail,
        userProfile,
        isVerifiedAdmin,
        societies,
        blockConfigs,
        approvedProperties,
        allPropertiesAdmin,
        allLeadsAdmin
    ) {
        buildStateJson(
            userEmail = userEmail,
            userName = userProfile?.displayName ?: userEmail.substringBefore("@"),
            isAdminAccount = isVerifiedAdmin,
            societies = societies,
            blockConfigs = blockConfigs,
            approvedProperties = approvedProperties,
            allProperties = allPropertiesAdmin,
            leads = allLeadsAdmin
        )
    }

    LaunchedEffect(stateJson, webViewRef) {
        val wv = webViewRef ?: return@LaunchedEffect
        val escaped = JSONObject.quote(stateJson)
        wv.evaluateJavascript("window.updateGreenPropsState && window.updateGreenPropsState($escaped);", null)
    }

    LaunchedEffect(isDesktopViewport, webViewRef) {
        val wv = webViewRef ?: return@LaunchedEffect
        wv.settings.useWideViewPort = isDesktopViewport
        wv.settings.loadWithOverviewMode = isDesktopViewport
        wv.setInitialScale(if (isDesktopViewport) 60 else 0)
        wv.reload()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintSurface)
    ) {
        // Browser-style address & Desktop/Mobile toggle bar
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MintContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = MintSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MintContainer),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = PrimaryEmerald, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "https://${AppConstants.OFFICIAL_DOMAIN}",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                FilterChip(
                    selected = !isDesktopViewport,
                    onClick = { isDesktopViewport = false },
                    label = { Text("Mobile") },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryEmerald,
                        selectedLabelColor = LuxuryGold,
                        selectedLeadingIconColor = LuxuryGold
                    ),
                    modifier = Modifier.testTag("web_mobile_toggle")
                )
                Spacer(modifier = Modifier.width(4.dp))
                FilterChip(
                    selected = isDesktopViewport,
                    onClick = { isDesktopViewport = true },
                    label = { Text("Desktop") },
                    leadingIcon = { Icon(Icons.Filled.Computer, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryEmerald,
                        selectedLabelColor = LuxuryGold,
                        selectedLeadingIconColor = LuxuryGold
                    ),
                    modifier = Modifier.testTag("web_desktop_toggle")
                )
                IconButton(
                    onClick = { webViewRef?.reload() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reload Website View", tint = PrimaryEmerald)
                }
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("website_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false

                    val bridge = object {
                        @JavascriptInterface
                        fun getInitialStateJson(): String = stateJson

                        @JavascriptInterface
                        fun submitLead(propertyId: String, buyerName: String, buyerPhone: String, message: String) {
                            val prop = approvedProperties.firstOrNull { it.id == propertyId } ?: return
                            val normalized = normalizePakistaniPhone(buyerPhone) ?: buyerPhone.trim()
                            post {
                                onSubmitLead(prop, buyerName.trim(), normalized, message.trim())
                            }
                        }

                        @JavascriptInterface
                        fun submitProperty(payloadJson: String) {
                            try {
                                val obj = JSONObject(payloadJson)
                                val land = obj.optLong("landCostPkr", 0L)
                                val dev = obj.optLong("developmentChargesPkr", 0L)
                                val listing = PropertyListing(
                                    societyId = obj.optString("societyId"),
                                    societyName = obj.optString("societyName"),
                                    purpose = obj.optString("purpose", "SELL"),
                                    blockTier = obj.optString("blockTier", "DEVELOPED"),
                                    blockName = obj.optString("blockName"),
                                    zone = obj.optString("zone", "RESIDENTIAL"),
                                    propertyType = obj.optString("propertyType", "PLOT"),
                                    sizeLabel = obj.optString("sizeLabel", "5 Marla"),
                                    plotNumber = obj.optString("plotNumber"),
                                    pricePkr = obj.optLong("pricePkr", 0L),
                                    landCostPkr = land,
                                    developmentChargesPkr = dev,
                                    totalBookingPricePkr = land + dev,
                                    paidAmountPkr = obj.optLong("paidAmountPkr", 0L),
                                    mapsUrl = obj.optString("mapsUrl"),
                                    description = obj.optString("description"),
                                    approvalStatus = ApprovalStatus.PENDING.name
                                )
                                val sName = obj.optString("sellerName", "Owner")
                                val sPhone = normalizePakistaniPhone(obj.optString("sellerPhone")) ?: obj.optString("sellerPhone")
                                post { onSubmitProperty(listing, sName, sPhone) }
                            } catch (_: Exception) {}
                        }

                        @JavascriptInterface
                        fun verifyAdminPin(pin: String): Boolean {
                            return isVerifiedAdmin && pin.trim() == AppConstants.DEFAULT_ADMIN_PIN
                        }

                        @JavascriptInterface
                        fun resetAdminPin(phone: String, newPin: String) {
                            post { onResetAdminPin(phone, newPin) }
                        }

                        @JavascriptInterface
                        fun approveProperty(propertyId: String) {
                            post { onApproveProperty(propertyId) }
                        }

                        @JavascriptInterface
                        fun disapproveProperty(propertyId: String, tag: String, reason: String) {
                            post { onDisapproveProperty(propertyId, listOf(tag), reason) }
                        }

                        @JavascriptInterface
                        fun updateLeadStatus(leadId: String, statusName: String) {
                            post { onUpdateLeadStatus(leadId, LeadStatus.fromRaw(statusName)) }
                        }
                    }

                    addJavascriptInterface(bridge, "GreenPropsBridge")
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val uri = request?.url ?: return false
                            val scheme = uri.scheme?.lowercase() ?: ""
                            if (scheme == "file" || uri.host == "appassets.androidplatform.net") {
                                return false
                            }
                            if (scheme == "http" || scheme == "https" || scheme == "tel" || scheme == "mailto") {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                } catch (_: Exception) {}
                                return true
                            }
                            return false
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            val escaped = JSONObject.quote(stateJson)
                            view?.evaluateJavascript("window.updateGreenPropsState && window.updateGreenPropsState($escaped);", null)
                        }
                    }
                    loadUrl("file:///android_asset/web/index.html")
                    webViewRef = this
                }
            }
        )
    }
}

private fun buildStateJson(
    userEmail: String,
    userName: String,
    isAdminAccount: Boolean,
    societies: List<HousingSociety>,
    blockConfigs: List<BlockConfig>,
    approvedProperties: List<PropertyListing>,
    allProperties: List<PropertyListing>,
    leads: List<EscrowLead>
): String {
    val root = JSONObject()
    root.put("userEmail", userEmail)
    root.put("userName", userName)
    root.put("isAdminAccount", isAdminAccount)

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
        })
    }
    root.put("societies", socArr)

    fun propArray(list: List<PropertyListing>): JSONArray {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(JSONObject().apply {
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
                put("coverSampleKey", p.coverSampleKey)
                put("approvalStatus", p.approvalStatus)
            })
        }
        return arr
    }

    root.put("approvedProperties", propArray(approvedProperties))
    root.put("allProperties", propArray(allProperties))

    val leadArr = JSONArray()
    leads.forEach { l ->
        leadArr.put(JSONObject().apply {
            put("id", l.id)
            put("buyerName", l.buyerName)
            put("buyerPhone", l.buyerPhone)
            put("propertySummary", l.propertySummary)
            put("societyName", l.societyName)
            put("status", l.status)
        })
    }
    root.put("leads", leadArr)
    return root.toString()
}
