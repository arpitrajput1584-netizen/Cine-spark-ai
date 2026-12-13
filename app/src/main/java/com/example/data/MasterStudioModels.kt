package com.example.data

data class CharacterModel(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val rigType: String,
    val voiceStyle: String = "Cinematic Neutral",
    val version: Int = 1,
    val consentVerified: Boolean = true
)

data class RenderJob(
    val id: String,
    val title: String,
    val resolution: String,
    val progress: Float,
    val status: String, // "Rendering", "Completed", "Queued", "Paused"
    val createdAt: String = ""
)

data class AssetVaultItem(
    val id: String,
    val name: String,
    val type: String, // "3D Model", "Texture", "LUT", "Character", "Template"
    val size: String,
    val url: String,
    val folder: String = "General"
)

data class WorkflowRule(
    val id: String,
    val name: String,
    val trigger: String,
    val action: String,
    val isEnabled: Boolean,
    val lastRun: String = "Never"
)

data class StudioToolEntry(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val route: String,
    val requiredTier: SubscriptionTier,
    val partGroup: String = "Core Studios",
    val readinessLabel: String = "On-Device / Local"
)

enum class SubscriptionTier(val label: String) {
    FREE("Free"),
    PREMIUM("Premium"),
    ULTIMATE("Ultimate"),
    ADMIN_MASTER("Admin Master")
}

enum class UserRole {
    USER,
    ADMIN_MASTER
}

data class AdminAuditEntry(
    val id: String,
    val action: String,
    val actor: String,
    val timestamp: String
)

data class PromoCodeItem(
    val code: String,
    val discountPercent: Int,
    val isActive: Boolean
)

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिंदी (Hindi)"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    JAPANESE("ja", "日本語")
}

enum class AppCurrency(val code: String, val symbol: String, val multiplierFromInr: Double) {
    INR("INR", "₹", 1.0),
    USD("USD", "$", 0.012),
    EUR("EUR", "€", 0.011),
    GBP("GBP", "£", 0.0095)
}

enum class NotificationCategory {
    PAYMENT,
    SUBSCRIPTION,
    CREDITS,
    RENDER,
    SECURITY,
    SUPPORT,
    SYSTEM
}

data class SmartNotification(
    val id: String,
    val title: String,
    val message: String,
    val category: NotificationCategory,
    val timestamp: String,
    val isRead: Boolean = false
)

enum class TicketPriority {
    LOW, MEDIUM, HIGH, URGENT
}

enum class TicketStatus(val label: String) {
    OPEN("Open"),
    IN_REVIEW("In Review"),
    RESOLVED("Resolved")
}

data class SupportTicket(
    val id: String,
    val subject: String,
    val category: String,
    val description: String,
    val priority: TicketPriority,
    val status: TicketStatus,
    val createdAt: String
)

data class FeatureFlagItem(
    val key: String,
    val label: String,
    val description: String,
    val isEnabled: Boolean,
    val isProtectedCore: Boolean = false,
    val rolloutStage: String = "Stable"
)

data class ModerationLogEntry(
    val id: String,
    val promptSnippet: String,
    val reason: String,
    val actionTaken: String,
    val timestamp: String
)

data class BackupSnapshotInfo(
    val fileName: String,
    val lastBackupAt: String,
    val sizeBytes: Long,
    val projectsCount: Int,
    val charactersCount: Int,
    val status: String
)

data class DeviceHealthSnapshot(
    val deviceModel: String,
    val androidVersion: String,
    val appVersion: String,
    val heapUsedMb: Long,
    val heapMaxMb: Long,
    val systemRamAvailMb: Long,
    val systemRamTotalMb: Long,
    val storageFreeMb: Long,
    val storageTotalMb: Long,
    val isNetworkConnected: Boolean,
    val networkTransport: String,
    val capturedAt: String
)

data class QaTestCaseSummary(
    val name: String,
    val area: String,
    val status: String
)

data class AiModelConfig(
    val id: String,
    val name: String,
    val capability: String,
    val status: String,
    val isSelected: Boolean
)

data class MoviePipelineStage(
    val stageNumber: Int,
    val title: String,
    val content: String,
    val isApproved: Boolean = false
)

data class QualityCheckItem(
    val checkName: String,
    val status: String, // "PASS", "WARN", "REQUIRES_API"
    val detail: String,
    val recommendation: String
)

data class BrandKitConfig(
    val brandName: String = "CineSpark AI",
    val primaryHex: String = "#6366F1",
    val accentHex: String = "#EC4899",
    val fontFamilyName: String = "Space Grotesk",
    val watermarkEnabled: Boolean = false,
    val logoUri: String = ""
)

data class TierLimitConfig(
    val dailyCreditsFree: Int = 50,
    val maxVideoDurationFreeSec: Int = 30,
    val maxStorageMbFree: Int = 500,
    val maxBatchJobsFree: Int = 2
)

enum class LaunchCheckStatus(val label: String) {
    PASS("PASS"),
    FAIL("FAIL"),
    NEEDS_ATTENTION("NEEDS ATTENTION")
}

data class LaunchCheckItem(
    val name: String,
    val area: String,
    val status: LaunchCheckStatus,
    val cause: String,
    val suggestedFix: String
)

data class LegalConsentState(
    val analyticsConsent: Boolean = false,
    val aiDisclosureAccepted: Boolean = true,
    val dataExportCount: Int = 0,
    val deletionRequested: Boolean = false
)

data class UserFeedbackEntry(
    val id: String,
    val rating: Int, // 1..5
    val comment: String,
    val timestamp: String
)

data class ReferralState(
    val ownCode: String = "SPARK-ARPIT",
    val redeemedCodes: List<String> = emptyList(),
    val rewardsEarnedCredits: Int = 0
)


