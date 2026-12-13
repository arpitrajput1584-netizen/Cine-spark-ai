package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.CineSparkViewModel

@Composable
fun LegalPrivacyScreen(viewModel: CineSparkViewModel) {
    val context = LocalContext.current
    val consent by viewModel.legalConsent.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    var actionFeedback by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("legal_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("Legal, Privacy & Data Rights", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("CineSpark AI • https://cinesparkai.com", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Transparent AI Disclosure
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Transparent AI Content Disclosure", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "All AI-generated scripts, previews, voiceovers, and visual assets created inside CineSpark AI carry local provenance metadata and sample disclosures. Never impersonate individuals or create non-consensual likeness content.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Privacy Policy & Consent Controls
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text("Privacy Policy & Cookie/Telemetry Consent", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "CineSpark AI stores project drafts, backups, and settings on your device (filesDir) unless external cloud storage is explicitly provisioned. Private credentials and API keys are never exposed in UI bundles.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Optional Usage Diagnostics & Cookies", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Opt-in telemetry preference (disabled by default)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = consent.analyticsConsent,
                        onCheckedChange = { viewModel.setAnalyticsConsent(it) },
                        modifier = Modifier.testTag("analytics_consent_switch")
                    )
                }
            }
        }

        // Terms & Refund Policy
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Terms & Conditions", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "You retain ownership of your original inputs and projects. Third-party commercial clearance for AI model outputs depends on the active provider terms. Paid subscriptions require verified checkout confirmation.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()
                Text("Refund & Cancellation Policy", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Cancel auto-renewal anytime from Account Settings without losing access until the billing period ends. Preview transactions in test builds do not charge real funds; live Razorpay refunds follow verified settlement rules.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Data Export & Account Deletion
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your Data Rights (${profile.email})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("JSON Exports Completed: ${consent.dataExportCount} • Deletion Requested: ${consent.deletionRequested}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                actionFeedback?.let {
                    Text(it, fontSize = 11.sp, color = Color(0xFF10B981))
                }
                Button(
                    onClick = { actionFeedback = viewModel.exportUserPrivacyData(context) },
                    modifier = Modifier.fillMaxWidth().testTag("export_privacy_data_btn")
                ) {
                    Text("Export My Projects & Profile Data (JSON)")
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth().testTag("request_delete_account_btn")
                ) {
                    Text("Delete Local Drafts & Log Account Deletion Request", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Confirm Data Clearing & Deletion Request") },
            text = { Text("This clears local saved drafts and personal creative memory entries for ${profile.email} and logs an account deletion audit request. Continue?") },
            confirmButton = {
                Button(onClick = {
                    actionFeedback = viewModel.requestAccountDataDeletion(context)
                    showDeleteConfirm = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
