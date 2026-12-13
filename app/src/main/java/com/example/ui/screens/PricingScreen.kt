package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCurrency
import com.example.data.SubscriptionTier
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricingScreen(viewModel: CineSparkViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val isProcessing by viewModel.isPaymentProcessing.collectAsState()
    val paymentStatusMessage by viewModel.paymentStatusMessage.collectAsState()
    val appliedPromo by viewModel.appliedPromoCode.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val customerGstin by viewModel.customerGstin.collectAsState()

    var isYearly by remember { mutableStateOf(false) }
    var promoInput by remember { mutableStateOf("") }
    var promoFeedback by remember { mutableStateOf<String?>(null) }
    var selectedMethod by remember { mutableStateOf("UPI / GPay / PhonePe") }
    var gstinInput by remember(customerGstin) { mutableStateOf(customerGstin) }

    val scrollState = rememberScrollState()

    val premiumInr = if (isYearly) 4999 else 499
    val ultimateInr = if (isYearly) 19999 else 1999

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("pricing_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = viewModel.t("Pricing & Membership", "सदस्यता और मूल्य निर्धारण"),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "cinesparkai.com • GST & Multi-Currency",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Free Mode Notice (No Paid or Email Subscriptions)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "100% Free Mode Active: Paid monthly/yearly subscriptions and email subscriptions are turned off because payment/account details have not been added yet.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(14.dp)
            )
        }

        // Current Active Membership Summary
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Active Access: ${profile.planName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("FREE", fontWeight = FontWeight.Bold, color = Color(0xFF10B981), fontSize = 13.sp)
                }
                Text("No recurring fees, no monthly billing, and no email subscription required.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // FREE PLAN ONLY
        PricingCard(
            title = "Free Creator Access",
            price = viewModel.formatInrPrice(0),
            period = "Free Forever",
            features = listOf(
                "All AI video, photo, 3D, movie & audio tools unlocked free",
                "Live on-device CameraX, TTS audio, & timeline editor",
                "Project workspace, autosave, version history & backups",
                "Zero monthly, yearly, or email subscriptions"
            ),
            buttonText = "Free Plan Active (All Tools Unlocked)",
            isRecommended = true,
            buttonTag = "select_free_plan_btn",
            onClick = { viewModel.navigateTo("tools_hub") }
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Paid Plans Paused", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Monthly and yearly paid subscriptions are disabled until you add your merchant bank/payment account details.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }

    if (isProcessing) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Processing Preview Checkout...") },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator()
                    Text("Validating plan & calculating 18% GST invoice breakdown...", fontSize = 12.sp)
                }
            },
            confirmButton = {}
        )
    }

    paymentStatusMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearPaymentStatus() },
            title = { Text("Plan Updated (Preview Mode)") },
            text = { Text(message, fontSize = 13.sp) },
            confirmButton = {
                Button(onClick = { viewModel.clearPaymentStatus() }) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
fun PricingCard(
    title: String,
    price: String,
    period: String,
    features: List<String>,
    buttonText: String,
    isRecommended: Boolean,
    buttonTag: String = "pricing_action_btn",
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isRecommended) Brush.linearGradient(listOf(Color(0xFF4F46E5).copy(alpha = 0.2f), Color(0xFFEC4899).copy(alpha = 0.2f)))
                    else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface))
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    if (isRecommended) {
                        Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary) {
                            Text("RECOMMENDED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }

                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(price, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(period, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                features.forEach { feature ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(feature, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag(buttonTag),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isRecommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(buttonText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isRecommended) Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
