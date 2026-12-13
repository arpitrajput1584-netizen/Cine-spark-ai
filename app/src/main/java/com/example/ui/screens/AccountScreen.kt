package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCurrency
import com.example.data.AppLanguage
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel
import com.example.viewmodel.TransactionRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(viewModel: CineSparkViewModel) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsState()
    val language by viewModel.language.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val backupInfo by viewModel.backupInfo.collectAsState()
    val backupMessage by viewModel.backupMessage.collectAsState()
    val customerGstin by viewModel.customerGstin.collectAsState()
    val timeZoneLabel by viewModel.timeZoneLabel.collectAsState()
    val highContrast by viewModel.highContrastEnabled.collectAsState()
    val fontScale by viewModel.accessibilityFontScale.collectAsState()
    val referralState by viewModel.referralState.collectAsState()
    val referralMsg by viewModel.referralStatusMessage.collectAsState()
    val creations by viewModel.creations.collectAsState()
    val exportHistory by viewModel.exportHistory.collectAsState()
    val creditsUsed by viewModel.totalCreditsConsumed.collectAsState()

    var selectedInvoiceTx by remember { mutableStateOf<TransactionRecord?>(null) }
    var referralInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.refreshDeviceHealth(context)
    }

    val scrollState = rememberScrollState()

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
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("account_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text(
                    text = viewModel.t("Account & Enterprise Settings", "खाता और सेटिंग्स"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // User Profile Header Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "AR", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(text = profile.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = profile.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (profile.role == UserRole.ADMIN_MASTER) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (profile.role == UserRole.ADMIN_MASTER) "Owner • Admin Master" else "Standard User (${profile.tier.label})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profile.role == UserRole.ADMIN_MASTER) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Role Preview Switcher (test User vs Admin permissions cleanly)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = profile.role == UserRole.ADMIN_MASTER,
                        onClick = { viewModel.switchRolePreview(UserRole.ADMIN_MASTER) },
                        label = { Text("Owner Admin View", fontSize = 11.sp) },
                        modifier = Modifier.testTag("role_admin_chip")
                    )
                    FilterChip(
                        selected = profile.role == UserRole.USER,
                        onClick = { viewModel.switchRolePreview(UserRole.USER) },
                        label = { Text("Preview User View", fontSize = 11.sp) },
                        modifier = Modifier.testTag("role_user_chip")
                    )
                }
            }
        }

        // Free Access Status Card (No Paid or Email Subscriptions)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(viewModel.t("Plan & Access", "मेरा प्लान"), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Mode: 100% Free Creator Access (Subscriptions Disabled)", fontSize = 13.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                Text("Paid monthly/yearly plans and email subscriptions are turned off until payment account details are added.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Multilingual, Currency & Timezone Settings
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(viewModel.t("Language & Global Region", "भाषा और क्षेत्र"), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppLanguage.entries) { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { viewModel.setLanguage(lang) },
                            label = { Text(lang.label, fontSize = 11.sp) },
                            modifier = Modifier.testTag("lang_${lang.code}_chip")
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppCurrency.entries.forEach { curr ->
                        FilterChip(
                            selected = currency == curr,
                            onClick = { viewModel.setCurrency(curr) },
                            label = { Text("${curr.symbol} ${curr.code}", fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Asia/Kolkata (IST)", "UTC", "America/New_York").forEach { tz ->
                        FilterChip(
                            selected = timeZoneLabel == tz,
                            onClick = { viewModel.setTimeZoneLabel(tz) },
                            label = { Text(tz.substringBefore(" "), fontSize = 10.sp) }
                        )
                    }
                }
            }
        }

        // Accessibility & Device Compatibility Controls
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Accessibility & Compatibility", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("High-Contrast Studio Mode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Boosts background, text & border contrast", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = highContrast,
                        onCheckedChange = { viewModel.setHighContrastEnabled(it) },
                        modifier = Modifier.testTag("high_contrast_switch")
                    )
                }
                Text("Adjustable Text Size (${fontScale}x)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1.0f to "Default", 1.15f to "Large", 1.3f to "XL").forEach { (scale, label) ->
                        FilterChip(
                            selected = fontScale == scale,
                            onClick = { viewModel.setAccessibilityFontScale(scale) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
                Text(
                    "TalkBack content descriptions, keyboard tab navigation, and adaptive phone/tablet/ChromeOS layouts active. Separate iOS/Web target required for non-Android OSes.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // User Activity Summary (No Email Subscriptions)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("User Activity Dashboard", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Projects: ${creations.size} • Exports Queued: ${exportHistory.size} • Credits Used: $creditsUsed",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Email subscriptions, renewal billing reminders, and promotional emails are disabled in Free Mode.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Referral & Anti-Fraud Reward Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Referral & Creator Rewards", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Your Code: ${referralState.ownCode} • Bonus Credits Earned: ${referralState.rewardsEarnedCredits}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = referralInput,
                        onValueChange = { referralInput = it },
                        placeholder = { Text("Enter partner code (SPARK-...)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("referral_code_input")
                    )
                    Button(onClick = {
                        viewModel.redeemReferralCode(referralInput)
                        referralInput = ""
                    }, modifier = Modifier.testTag("redeem_referral_btn")) {
                        Text("Redeem", fontSize = 11.sp)
                    }
                }
                referralMsg?.let { Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }

        // Admin Control Center Shortcut (visible when Admin Master)
        if (profile.role == UserRole.ADMIN_MASTER) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo("admin_dashboard") }
                    .testTag("open_admin_dashboard_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                        Column {
                            Text("Enterprise Admin Control Center", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("20-module monitoring, security, flags, GST & backups", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Verified Local Backup & Restore Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Project Backup & Recovery (On-Device JSON)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = backupInfo?.let {
                        "Verified Snapshot: ${it.lastBackupAt} • ${it.sizeBytes} bytes (${it.projectsCount} projects)"
                    } ?: "No local backup file created yet.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                backupMessage?.let {
                    Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.createLocalBackup(context) },
                        modifier = Modifier.weight(1f).testTag("create_backup_btn")
                    ) {
                        Text("Create Backup", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { viewModel.restoreLocalBackup(context) },
                        modifier = Modifier.weight(1f).testTag("restore_backup_btn")
                    ) {
                        Text("Restore Backup", fontSize = 11.sp)
                    }
                }
            }
        }

        // Payment History & GST Receipts
        if (profile.paymentHistory.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Payment History & GST Invoices", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    profile.paymentHistory.forEach { tx ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${tx.planName} (${tx.amount})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(tx.status, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("${tx.date} • ${tx.paymentMethod} • Ref: ${tx.id}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { selectedInvoiceTx = tx }) {
                                    Text("View GST Invoice", fontSize = 11.sp)
                                }
                                if (tx.status == "Preview Verified") {
                                    TextButton(onClick = { viewModel.requestRefund(tx.id) }) {
                                        Text("Request Refund", fontSize = 11.sp)
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    }
                }
            }
        }

        // Support, Notifications, Tour & Domain Menu
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                ListItem(
                    headlineContent = { Text("Customer Support & Help Center") },
                    supportingContent = { Text("Create support tickets, FAQs & feature requests") },
                    leadingContent = { Icon(Icons.Default.SupportAgent, contentDescription = null) },
                    modifier = Modifier.clickable { viewModel.navigateTo("support_center") }.testTag("account_support_link")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                ListItem(
                    headlineContent = { Text("Legal, Privacy & Data Rights") },
                    supportingContent = { Text("Privacy policy, terms, AI disclosures & JSON data export") },
                    leadingContent = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                    modifier = Modifier.clickable { viewModel.navigateTo("legal_privacy") }.testTag("account_legal_link")
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                ListItem(
                    headlineContent = { Text("Smart Notification Center") },
                    leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null) },
                    modifier = Modifier.clickable { viewModel.navigateTo("notifications_center") }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                ListItem(
                    headlineContent = { Text("Interactive Onboarding Tour") },
                    leadingContent = { Icon(Icons.Default.School, contentDescription = null) },
                    modifier = Modifier.clickable { viewModel.openOnboarding() }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                ListItem(
                    headlineContent = { Text("My Saved Projects & Asset Vault") },
                    leadingContent = { Icon(Icons.Default.Folder, contentDescription = null) },
                    modifier = Modifier.clickable { viewModel.navigateTo("projects") }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                ListItem(
                    headlineContent = { Text("Official Domain: https://cinesparkai.com") },
                    supportingContent = { Text("Canonical Brand: CineSpark AI") },
                    leadingContent = { Icon(Icons.Default.Language, contentDescription = null) }
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }

    selectedInvoiceTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { selectedInvoiceTx = null },
            title = { Text("GST Invoice Preview") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CineSpark AI (https://cinesparkai.com)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Invoice Ref: INV-${tx.id}", fontSize = 12.sp)
                    Text("Date: ${tx.date}", fontSize = 12.sp)
                    Text("Customer: ${profile.name} (${profile.email})", fontSize = 12.sp)
                    if (customerGstin.isNotBlank()) {
                        Text("Customer GSTIN: $customerGstin", fontSize = 12.sp)
                    }
                    HorizontalDivider()
                    Text("Plan: ${tx.planName} (SAC 998314)", fontSize = 12.sp)
                    Text("Taxable Base (Est.): ₹${tx.baseAmountInr}", fontSize = 12.sp)
                    Text("GST 18% (Est.): ₹${tx.gstAmountInr}", fontSize = 12.sp)
                    Text("Total Recorded: ${tx.amount}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        "Preview document only. Verify tax compliance & Razorpay settlement before issuing production GST invoices.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { selectedInvoiceTx = null }) {
                    Text("Close")
                }
            }
        )
    }
}
