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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.LaunchCheckStatus
import com.example.data.TicketStatus
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: CineSparkViewModel) {
    val context = LocalContext.current
    val profile by viewModel.userProfile.collectAsState()
    val deviceHealth by viewModel.deviceHealth.collectAsState()
    val featureFlags by viewModel.featureFlags.collectAsState()
    val promoCodes by viewModel.promoCodes.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val moderationLogs by viewModel.moderationLogs.collectAsState()
    val mfaEnabled by viewModel.mfaEnabled.collectAsState()
    val rateLimit by viewModel.rateLimitPerMin.collectAsState()
    val sessionLocked by viewModel.sessionLocked.collectAsState()
    val totalCreditsConsumed by viewModel.totalCreditsConsumed.collectAsState()
    val budgetAlertCredits by viewModel.monthlyBudgetAlertCredits.collectAsState()
    val backupInfo by viewModel.backupInfo.collectAsState()
    val backupMessage by viewModel.backupMessage.collectAsState()
    val supportTickets by viewModel.supportTickets.collectAsState()
    val renderJobs by viewModel.renderJobs.collectAsState()
    val creations by viewModel.creations.collectAsState()
    val tierLimits by viewModel.tierLimits.collectAsState()
    val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsState()
    val launchChecks by viewModel.launchChecks.collectAsState()
    val feedbackList by viewModel.userFeedbackList.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    var newPromoCode by remember { mutableStateOf("") }
    var newPromoDiscount by remember { mutableStateOf("25") }
    var flagAlertMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshDeviceHealth(context)
        if (launchChecks.isEmpty()) {
            viewModel.runFullLaunchReadinessAudit(context)
        }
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
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = "Admin Control Center",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "20-Module Enterprise Suite • v${BuildConfig.VERSION_NAME}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    text = if (profile.role == UserRole.ADMIN_MASTER) "Owner Master" else "Restricted",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Strict RBAC Access Check
        if (profile.role != UserRole.ADMIN_MASTER) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth().testTag("admin_access_denied_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Authorized Admin Access Required", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.error)
                    Text("Standard user accounts cannot access system monitoring, feature flags, audit logs, or billing controls.", fontSize = 12.sp)
                    Button(
                        onClick = { viewModel.switchRolePreview(UserRole.ADMIN_MASTER) },
                        modifier = Modifier.testTag("restore_owner_role_btn")
                    ) {
                        Text("Switch Back to Owner Admin Master")
                    }
                }
            }
            return@Column
        }

        // Verified Runtime Summary Cards (no fabricated revenue/user totals)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Local Projects", "${creations.size}", Icons.Default.Folder, Color(0xFF6366F1), modifier = Modifier.weight(1f))
            StatCard("Render Queue", "${renderJobs.size} Jobs", Icons.Default.CloudSync, Color(0xFFEC4899), modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Network", deviceHealth?.networkTransport ?: "Checking", Icons.Default.Wifi, Color(0xFF10B981), modifier = Modifier.weight(1f))
            StatCard("Credits Used", "$totalCreditsConsumed", Icons.Default.Bolt, Color(0xFFF59E0B), modifier = Modifier.weight(1f))
        }

        val tabs = listOf("Monitoring", "Users & Promo", "Finance & GST", "Flags & Versions", "Security & Audit", "Backups, Support & QA")
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 0.dp,
            divider = {}
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("admin_tab_$idx"),
                    text = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (selectedTab) {
                    0 -> { // Monitoring & Cloud Infrastructure Status
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Verified Device & Service Monitoring", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { viewModel.refreshDeviceHealth(context) }) { Text("Refresh") }
                        }
                        deviceHealth?.let { h ->
                            Text("• Device: ${h.deviceModel} (${h.androidVersion})", fontSize = 12.sp)
                            Text("• App Build: v${h.appVersion}", fontSize = 12.sp)
                            Text("• JVM Heap: ${h.heapUsedMb} MB / ${h.heapMaxMb} MB", fontSize = 12.sp)
                            Text("• System RAM Free: ${h.systemRamAvailMb} MB / ${h.systemRamTotalMb} MB", fontSize = 12.sp)
                            Text("• Internal Storage Free: ${h.storageFreeMb} MB / ${h.storageTotalMb} MB", fontSize = 12.sp)
                            Text("• Network: ${if (h.isNetworkConnected) "Connected (${h.networkTransport})" else "Offline"}", fontSize = 12.sp, color = if (h.isNetworkConnected) Color(0xFF10B981) else MaterialTheme.colorScheme.error)
                            Text("• Captured: ${h.capturedAt}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                        Text("External Cloud & Scaling Status", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("• AI Cloud Provider: ${if (viewModel.isAiCloudConnected) "Connected" else "Local Preview (Firebase AI Logic not enabled)"}", fontSize = 12.sp, color = Color(0xFFF59E0B))
                        Text("• Payment Gateway: Preview Mode (Requires Razorpay merchant keys & webhook)", fontSize = 12.sp, color = Color(0xFFF59E0B))
                        Text("• Cloud Autoscaling / GPU Farm: Not connected (Local queue & priority flags active)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    1 -> { // Users, Subscriptions & Promo Codes
                        Text("Owner, Roles & Promo Management", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("• Owner: ${profile.name} (${profile.email})", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Text("• Active Plan: ${profile.planName} | Credits: ${profile.credits}", fontSize = 12.sp)
                        Button(
                            onClick = { viewModel.grantCreditsToSelf(1000) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_grant_credits_btn")
                        ) {
                            Text("Grant +1,000 Credits to Active Account")
                        }
                        HorizontalDivider()
                        Text("Configurable Free-Tier Allowances", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Daily Credits: ${tierLimits.dailyCreditsFree} • Max Video: ${tierLimits.maxVideoDurationFreeSec}s • Batch Max: ${tierLimits.maxBatchJobsFree}", fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { viewModel.updateTierLimits { it.copy(dailyCreditsFree = (it.dailyCreditsFree + 10).coerceAtMost(500)) } }) {
                                Text("+10 Credits", fontSize = 10.sp)
                            }
                            OutlinedButton(onClick = { viewModel.updateTierLimits { it.copy(maxVideoDurationFreeSec = (it.maxVideoDurationFreeSec + 15).coerceAtMost(120)) } }) {
                                Text("+15s Video", fontSize = 10.sp)
                            }
                        }
                        HorizontalDivider()
                        Text("Create Promo Code", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newPromoCode,
                                onValueChange = { newPromoCode = it },
                                label = { Text("Code", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newPromoDiscount,
                                onValueChange = { newPromoDiscount = it.filter { c -> c.isDigit() } },
                                label = { Text("% Off", fontSize = 11.sp) },
                                modifier = Modifier.width(84.dp)
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.createPromoCode(newPromoCode, newPromoDiscount.toIntOrNull() ?: 20)
                                newPromoCode = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Publish Promo Code")
                        }
                        promoCodes.forEach { p ->
                            Text("• ${p.code}: ${p.discountPercent}% off (${if (p.isActive) "Active" else "Inactive"})", fontSize = 11.sp)
                        }
                    }

                    2 -> { // AI Cost Analytics, Business BI & GST Invoices
                        val pausedOrFailed = renderJobs.count { it.status == "Paused" || it.status.contains("Failed", true) }
                        val avgCsat = viewModel.averageCsatRating()
                        Text("Business Intelligence & Credit Ledger", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("• Active Device Account: 1 (Multi-user cloud totals require backend DB)", fontSize = 11.sp)
                        Text("• Active Plan Status: ${profile.tier.label} | Cancelled Flag: ${profile.isCancelled}", fontSize = 11.sp)
                        Text("• Render Jobs: ${renderJobs.size} Total | Paused/Failed: $pausedOrFailed", fontSize = 11.sp)
                        Text("• CSAT Feedback: ${feedbackList.size} review(s) | Avg: ${if (feedbackList.isEmpty()) "N/A" else String.format("%.1f/5.0", avgCsat)}", fontSize = 11.sp)
                        HorizontalDivider()
                        Text("• Local Credits Consumed This Session: $totalCreditsConsumed credits", fontSize = 12.sp)
                        Text("• Monthly Credit Alert Cap: $budgetAlertCredits credits", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.setMonthlyBudgetAlertCredits(budgetAlertCredits + 1000) }) {
                                Text("+1,000 Cap", fontSize = 11.sp)
                            }
                            OutlinedButton(onClick = { viewModel.setMonthlyBudgetAlertCredits(budgetAlertCredits - 500) }) {
                                Text("-500 Cap", fontSize = 11.sp)
                            }
                        }
                        HorizontalDivider()
                        Text("Preview Transactions (${profile.paymentHistory.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        if (profile.paymentHistory.isEmpty()) {
                            Text("No preview checkout transactions recorded yet.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            profile.paymentHistory.forEach { tx ->
                                Text("• ${tx.id}: ${tx.planName} | ${tx.amount} (Est. Base ₹${tx.baseAmountInr}, GST 18% ₹${tx.gstAmountInr}) • ${tx.status}", fontSize = 11.sp)
                            }
                        }
                        Text(
                            "Estimated local session metrics only — multi-tenant active users, live MRR, and GST filings require connected backend & Razorpay webhooks.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    3 -> { // Feature Flags & Version Control
                        Text("Feature Flags & Version History", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        flagAlertMessage?.let { msg ->
                            Text(msg, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        }
                        featureFlags.forEach { flag ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${flag.label} [${flag.rolloutStage}]", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(flag.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = flag.isEnabled,
                                    onCheckedChange = {
                                        val changed = viewModel.toggleFeatureFlag(flag.key)
                                        flagAlertMessage = if (!changed) "Protected core feature '${flag.label}' cannot be disabled." else null
                                    }
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.rollbackFeatureFlagsToStable()
                                flagAlertMessage = "Rolled back non-core flags to stable baseline."
                            },
                            modifier = Modifier.fillMaxWidth().testTag("rollback_flags_btn")
                        ) {
                            Text("Rollback Non-Core Flags to Stable")
                        }

                        HorizontalDivider()
                        Text("Central AI Model Manager", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        val aiModels by viewModel.aiModels.collectAsState()
                        aiModels.forEach { model ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(model.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${model.capability} • ${model.status}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                RadioButton(selected = model.isSelected, onClick = { viewModel.selectAiModel(model.id) })
                            }
                        }

                        HorizontalDivider()
                        Text("30-Tool Access Matrix (Sample Controls)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        val tierOverrides by viewModel.toolTierOverrides.collectAsState()
                        viewModel.all30Tools.take(6).forEach { tool ->
                            val currentTier = tierOverrides[tool.id] ?: tool.requiredTier
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tool.title, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(com.example.data.SubscriptionTier.FREE, com.example.data.SubscriptionTier.PREMIUM, com.example.data.SubscriptionTier.ULTIMATE).forEach { t ->
                                        FilterChip(
                                            selected = currentTier == t,
                                            onClick = { viewModel.setToolRequiredTier(tool.id, t) },
                                            label = { Text(t.label.take(4), fontSize = 9.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    4 -> { // Security Center, Content Safety & Audit Logs
                        Text("Security Center & Content Moderation", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Require Owner MFA Policy", fontSize = 12.sp)
                            Switch(checked = mfaEnabled, onCheckedChange = { viewModel.setMfaEnabled(it) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Session Security Lock", fontSize = 12.sp)
                            Switch(checked = sessionLocked, onCheckedChange = { viewModel.setSessionLocked(it) })
                        }
                        Text("API Rate Limit Threshold: $rateLimit req/min", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.setRateLimitPerMin(rateLimit - 10) }) { Text("-10") }
                            OutlinedButton(onClick = { viewModel.setRateLimitPerMin(rateLimit + 10) }) { Text("+10") }
                        }
                        HorizontalDivider()
                        Text("Moderation Logs (${moderationLogs.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        if (moderationLogs.isEmpty()) {
                            Text("No unsafe prompts flagged yet.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            moderationLogs.take(5).forEach { m ->
                                Text("• [${m.timestamp}] ${m.reason} — ${m.actionTaken}", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        HorizontalDivider()
                        Text("System Audit Logs (${auditLogs.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        auditLogs.take(8).forEach { entry ->
                            Text("• ${entry.action} (${entry.timestamp})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    5 -> { // Backups, Support Triage & Launch Readiness QA Report
                        Text("Verified Local Backup & Disaster Recovery", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Auto-Backup on Project Save", fontSize = 12.sp)
                            Switch(checked = autoBackupEnabled, onCheckedChange = { viewModel.setAutoBackupEnabled(it) })
                        }
                        Text(
                            text = backupInfo?.let {
                                "File: ${it.fileName} • ${it.sizeBytes} bytes • ${it.status} (${it.lastBackupAt})"
                            } ?: "No verified local snapshot yet.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        backupMessage?.let { Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { viewModel.createLocalBackup(context) }, modifier = Modifier.weight(1f)) {
                                Text("Run Backup", fontSize = 11.sp)
                            }
                            OutlinedButton(onClick = { viewModel.restoreLocalBackup(context) }, modifier = Modifier.weight(1f)) {
                                Text("Test Restore", fontSize = 11.sp)
                            }
                        }
                        HorizontalDivider()
                        Text("Support Tickets (${supportTickets.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        supportTickets.forEach { t ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${t.id} [${t.priority.name}] • ${t.subject}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Status: ${t.status.label} • ${t.category}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TicketStatus.entries.forEach { st ->
                                        FilterChip(
                                            selected = t.status == st,
                                            onClick = { viewModel.updateTicketStatus(t.id, st) },
                                            label = { Text(st.label, fontSize = 10.sp) }
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Launch Readiness & QA Report", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { viewModel.runFullLaunchReadinessAudit(context) }, modifier = Modifier.testTag("run_launch_audit_btn")) {
                                Text("Re-Scan")
                            }
                        }
                        Text(
                            "Awaiting Owner Approval (${if (viewModel.ownerPublishApproved) "Approved" else "Hold — Do Not Auto-Publish"})",
                            fontSize = 11.sp,
                            color = Color(0xFFF59E0B),
                            fontWeight = FontWeight.SemiBold
                        )
                        launchChecks.forEach { chk ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(chk.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text(
                                            text = chk.status.label,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (chk.status) {
                                                LaunchCheckStatus.PASS -> Color(0xFF10B981)
                                                LaunchCheckStatus.NEEDS_ATTENTION -> Color(0xFFF59E0B)
                                                LaunchCheckStatus.FAIL -> MaterialTheme.colorScheme.error
                                            }
                                        )
                                    }
                                    Text("Cause: ${chk.cause}", fontSize = 10.sp)
                                    Text("Safe Fix: ${chk.suggestedFix}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.height(86.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
        }
    }
}
