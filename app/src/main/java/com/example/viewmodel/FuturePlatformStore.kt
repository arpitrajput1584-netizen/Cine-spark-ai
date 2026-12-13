package com.example.viewmodel

import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FuturePlatformStore(
    private val onAudit: (String) -> Unit,
    private val onNotify: (String, String, NotificationCategory) -> Unit
) {
    private fun now(): String = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date())

    // 1. Autonomous AI Agent System
    private val _agentRuns = MutableStateFlow<List<AgentTaskRun>>(emptyList())
    val agentRuns: StateFlow<List<AgentTaskRun>> = _agentRuns.asStateFlow()

    private val _agentAutoExecuteSafeSteps = MutableStateFlow(true)
    val agentAutoExecuteSafeSteps: StateFlow<Boolean> = _agentAutoExecuteSafeSteps.asStateFlow()

    fun setAgentAutoExecuteSafeSteps(enabled: Boolean) {
        _agentAutoExecuteSafeSteps.value = enabled
        onAudit("Agent safe-step auto-execution set to $enabled")
    }

    fun planAutonomousAgentTask(goal: String): AgentTaskRun? {
        val clean = goal.trim()
        if (clean.isBlank()) return null

        val restrictedKeywords = listOf("purchase", "buy plan", "delete all", "publish to youtube", "disable security", "change password")
        val isRestricted = restrictedKeywords.any { clean.lowercase().contains(it) }

        val run = if (isRestricted) {
            AgentTaskRun(
                id = "agent_${System.currentTimeMillis()}",
                goal = clean,
                plannedSteps = listOf("Blocked: Autonomous agents cannot purchase plans, publish publicly, delete records, or modify security settings."),
                requiresApprovalFor = "Unauthorized sensitive action blocked by Guardian",
                status = "Blocked (Restricted Action)",
                progress = 0f,
                createdAt = now()
            ).also {
                onAudit("Blocked autonomous agent task requesting restricted action: '$clean'")
                onNotify("Agent Action Blocked", "Agents cannot execute purchases, publishing, deletions, or security edits.", NotificationCategory.SECURITY)
            }
        } else {
            AgentTaskRun(
                id = "agent_${System.currentTimeMillis()}",
                goal = clean,
                plannedSteps = listOf(
                    "1. Analyze creative brief & match Character Vault references",
                    "2. Generate structured script & storyboard plan",
                    "3. Stage non-destructive timeline clips in Video Editor",
                    "4. Run Smart Quality Engine pre-export audit"
                ),
                requiresApprovalFor = "Approve before pushing clips or exporting",
                status = "Awaiting Approval",
                progress = 0.5f,
                createdAt = now()
            ).also {
                onAudit("Planned multi-step agent workflow: '$clean'")
            }
        }
        _agentRuns.update { listOf(run) + it }
        return run
    }

    fun approveAndCompleteAgentTask(taskId: String) {
        _agentRuns.update { list ->
            list.map {
                if (it.id == taskId && it.status == "Awaiting Approval") {
                    it.copy(status = "Completed (Local Plan)", progress = 1.0f)
                } else it
            }
        }
        onAudit("User approved & completed agent run $taskId")
    }

    // 3. Personal AI Creative Memory (Strictly isolated per userEmail)
    private val _memoryItems = MutableStateFlow(
        listOf(
            PersonalMemoryItem(
                id = "mem_1",
                ownerEmail = "arpitrajput1584@gmail.com",
                category = "Visual Style",
                title = "Signature Neon Anamorphic Look",
                value = "2.39:1 framing, teal/magenta rim lighting, 24fps film cadence"
            ),
            PersonalMemoryItem(
                id = "mem_other",
                ownerEmail = "other.creator@example.com",
                category = "Prompt Favorite",
                title = "Private External User Memory",
                value = "Should never leak to another signed-in user"
            )
        )
    )

    fun memoriesForUser(userEmail: String): List<PersonalMemoryItem> =
        _memoryItems.value.filter { it.ownerEmail.equals(userEmail, ignoreCase = true) }

    private val _memoryVersion = MutableStateFlow(0)
    val memoryVersion: StateFlow<Int> = _memoryVersion.asStateFlow()

    fun addPersonalMemory(ownerEmail: String, category: String, title: String, value: String, consent: Boolean): Boolean {
        if (title.isBlank() || value.isBlank() || !consent) return false
        val item = PersonalMemoryItem(
            id = "mem_${System.currentTimeMillis()}",
            ownerEmail = ownerEmail,
            category = category,
            title = title.trim(),
            value = value.trim(),
            consentGranted = consent
        )
        _memoryItems.update { listOf(item) + it }
        _memoryVersion.update { it + 1 }
        return true
    }

    fun deletePersonalMemory(ownerEmail: String, memoryId: String) {
        _memoryItems.update { list ->
            list.filterNot { it.id == memoryId && it.ownerEmail.equals(ownerEmail, ignoreCase = true) }
        }
        _memoryVersion.update { it + 1 }
    }

    // 5. Enterprise Team Workspaces (Separated from Personal Private Projects)
    private val _workspaces = MutableStateFlow(
        listOf(
            TeamWorkspace(
                id = "ws_1",
                orgName = "CineSpark Studios Org",
                workspaceName = "Main Film Production Team",
                isOrganizationShared = true,
                members = listOf(
                    TeamMemberEntry("arpitrajput1584@gmail.com", "Workspace Admin"),
                    TeamMemberEntry("editor@cinesparkai.com", "Editor")
                ),
                sharedProjectTitles = listOf("Brand Launch Teaser v1"),
                activityLog = listOf("Organization workspace created")
            )
        )
    )
    val workspaces: StateFlow<List<TeamWorkspace>> = _workspaces.asStateFlow()

    fun createTeamWorkspace(orgName: String, workspaceName: String, adminEmail: String) {
        if (orgName.isBlank() || workspaceName.isBlank()) return
        val ws = TeamWorkspace(
            id = "ws_${System.currentTimeMillis()}",
            orgName = orgName.trim(),
            workspaceName = workspaceName.trim(),
            isOrganizationShared = true,
            members = listOf(TeamMemberEntry(adminEmail, "Workspace Admin")),
            sharedProjectTitles = emptyList(),
            activityLog = listOf("Workspace created by $adminEmail")
        )
        _workspaces.update { listOf(ws) + it }
        onAudit("Created team workspace '${ws.workspaceName}' under '${ws.orgName}'")
    }

    fun inviteMemberToWorkspace(workspaceId: String, memberEmail: String, role: String) {
        if (memberEmail.isBlank() || !memberEmail.contains("@")) return
        _workspaces.update { list ->
            list.map { ws ->
                if (ws.id == workspaceId) {
                    ws.copy(
                        members = ws.members + TeamMemberEntry(memberEmail.trim(), role),
                        activityLog = listOf("Invited ${memberEmail.trim()} as $role") + ws.activityLog
                    )
                } else ws
            }
        }
        onAudit("Invited $memberEmail ($role) to workspace $workspaceId")
    }

    // 6. AI Security & Privacy Guardian (Upload Validation & Brute-Force Tracking)
    private val _failedAttemptCount = MutableStateFlow(0)
    val failedAttemptCount: StateFlow<Int> = _failedAttemptCount.asStateFlow()

    private val _lastUploadValidationResult = MutableStateFlow<String?>(null)
    val lastUploadValidationResult: StateFlow<String?> = _lastUploadValidationResult.asStateFlow()

    fun validateFileUpload(fileName: String, sizeMb: Float): Boolean {
        val allowedExt = setOf("mp4", "mov", "webm", "jpg", "jpeg", "png", "webp", "wav", "mp3")
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val ok = ext in allowedExt && sizeMb > 0f && sizeMb <= 2048f
        _lastUploadValidationResult.value = if (ok) {
            "Verified safe media file '$fileName' (${String.format("%.1f", sizeMb)} MB)"
        } else {
            onAudit("Blocked invalid upload '$fileName' (${sizeMb}MB)")
            "Blocked '$fileName': unsupported extension or exceeds 2048 MB limit."
        }
        return ok
    }

    fun recordAuthAttempt(success: Boolean): Boolean {
        if (success) {
            _failedAttemptCount.value = 0
            return false
        }
        val count = _failedAttemptCount.value + 1
        _failedAttemptCount.value = count
        if (count >= 5) {
            onAudit("Brute-force protection triggered after $count failed attempts")
            onNotify("Security Alert", "Multiple failed access attempts detected ($count). Lock recommended.", NotificationCategory.SECURITY)
            return true
        }
        return false
    }

    // 7. Future Technology Integration Hub
    private val _providers = MutableStateFlow(
        listOf(
            ProviderIntegrationEntry("prov_gemini", "Firebase AI Logic (Gemini)", "Text / Multimodal", "v1beta", "Awaiting Firebase AI Logic", false),
            ProviderIntegrationEntry("prov_veo", "Veo Video Diffusion API", "Video", "v2", "Awaiting API Config", false),
            ProviderIntegrationEntry("prov_imagen", "Imagen 3 Visual API", "Image", "v3", "Awaiting API Config", false),
            ProviderIntegrationEntry("prov_tts", "Android On-Device Neural TTS", "Audio", "API 24+", "Live On-Device", true),
            ProviderIntegrationEntry("prov_camerax", "Android CameraX + Camera2", "Camera", "1.4.x", "Live On-Device", true),
            ProviderIntegrationEntry("prov_3d_canvas", "CineSpark 3D Wireframe Viewport", "3D", "1.0", "Live On-Device", true)
        )
    )
    val providers: StateFlow<List<ProviderIntegrationEntry>> = _providers.asStateFlow()

    fun toggleProvider(id: String, isAdmin: Boolean): Boolean {
        if (!isAdmin) return false
        _providers.update { list ->
            list.map { if (it.id == id) it.copy(isEnabled = !it.isEnabled) else it }
        }
        onAudit("Admin toggled tech integration provider $id")
        return true
    }

    fun registerNewProvider(name: String, modality: String, version: String, isAdmin: Boolean): Boolean {
        if (!isAdmin || name.isBlank()) return false
        val entry = ProviderIntegrationEntry(
            id = "prov_${System.currentTimeMillis()}",
            providerName = name.trim(),
            modality = modality,
            apiVersion = version.ifBlank { "v1" },
            healthStatus = "Awaiting API Config",
            isEnabled = false
        )
        _providers.update { listOf(entry) + it }
        onAudit("Registered integration provider '${entry.providerName}' ($modality ${entry.apiVersion})")
        return true
    }

    fun rollbackProvidersToOnDeviceBaseline(isAdmin: Boolean): Boolean {
        if (!isAdmin) return false
        _providers.update { list ->
            list.map {
                val isLiveLocal = it.healthStatus == "Live On-Device"
                it.copy(
                    isEnabled = isLiveLocal,
                    healthStatus = if (isLiveLocal) "Live On-Device" else "Rolled Back"
                )
            }
        }
        onAudit("Rolled back integration hub to verified on-device baseline")
        return true
    }
}
