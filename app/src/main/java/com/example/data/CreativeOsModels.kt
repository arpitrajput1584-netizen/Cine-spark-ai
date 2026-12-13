package com.example.data

data class CustomWorkflowStep(
    val toolName: String,
    val condition: String = "Always Run"
)

data class CustomWorkflowPipeline(
    val id: String,
    val name: String,
    val steps: List<CustomWorkflowStep>,
    val scheduleLabel: String = "Manual",
    val retryOnFailure: Boolean = true,
    val lastStatus: String = "Ready",
    val lastProgress: Float = 0f
)

data class StyleReferenceItem(
    val id: String,
    val title: String,
    val category: String,
    val notes: String,
    val imageUriOrUrl: String,
    val rightsConfirmed: Boolean = true
)

data class ProjectSnapshot(
    val id: String,
    val projectId: String,
    val projectTitle: String,
    val note: String,
    val clipCount: Int,
    val savedAt: String,
    val clipsSnapshot: List<VideoClip> = emptyList()
)

data class ExportHistoryRecord(
    val id: String,
    val title: String,
    val resolution: String,
    val frameRate: String,
    val codec: String,
    val aspectRatio: String,
    val createdAt: String,
    val status: String
)

data class LicenseRightsRecord(
    val id: String,
    val assetOrProjectName: String,
    val sourceType: String,
    val commercialAllowed: Boolean,
    val attributionNote: String,
    val disputeStatus: String = "Clear"
)

data class TimestampComment(
    val timestampLabel: String,
    val author: String,
    val comment: String
)

data class ClientReviewSession(
    val id: String,
    val projectTitle: String,
    val shareCode: String,
    val expiresOn: String,
    val isPasswordProtected: Boolean,
    val status: String,
    val comments: List<TimestampComment> = emptyList()
)

data class StudioPluginEntry(
    val id: String,
    val name: String,
    val version: String,
    val permissionScope: String,
    val isAdminApproved: Boolean,
    val isEnabled: Boolean,
    val securityVerified: Boolean
)

data class ProvenanceEntry(
    val id: String,
    val assetTitle: String,
    val modelUsed: String,
    val promptSummary: String,
    val settingsSummary: String,
    val timestamp: String
)

// --- 7 FUTURE-READY ENTERPRISE SYSTEM MODELS ---

data class AgentTaskRun(
    val id: String,
    val goal: String,
    val plannedSteps: List<String>,
    val requiresApprovalFor: String,
    val status: String, // "Awaiting Approval", "Completed (Local Plan)", "Blocked (Restricted Action)"
    val progress: Float,
    val createdAt: String
)

data class PersonalMemoryItem(
    val id: String,
    val ownerEmail: String, // Strictly scoped per user
    val category: String, // "Visual Style", "Prompt Favorite", "Editing Pref", "Brand Guideline"
    val title: String,
    val value: String,
    val consentGranted: Boolean = true
)

data class TeamMemberEntry(
    val email: String,
    val role: String // "Viewer", "Editor", "Workspace Admin"
)

data class TeamWorkspace(
    val id: String,
    val orgName: String,
    val workspaceName: String,
    val isOrganizationShared: Boolean,
    val members: List<TeamMemberEntry>,
    val sharedProjectTitles: List<String>,
    val activityLog: List<String>
)

data class ProviderIntegrationEntry(
    val id: String,
    val providerName: String,
    val modality: String, // "Video", "Image", "Audio", "3D", "Editing"
    val apiVersion: String,
    val healthStatus: String, // "Live On-Device", "Awaiting API Config", "Rolled Back"
    val isEnabled: Boolean
)

data class AssistantRecommendation(
    val recommendedTools: List<Pair<String, String>>, // title to route
    val projectImprovements: List<String>,
    val troubleshootingTip: String
)
