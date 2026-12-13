package com.example

import com.example.data.AppCurrency
import com.example.data.AppLanguage
import com.example.data.CreationType
import com.example.data.EnterpriseSystemMonitor
import com.example.data.SubscriptionTier
import com.example.data.TicketPriority
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CineSparkEnterpriseTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun freeModeDisablesPaidMonthlyYearlyAndEmailSubscriptionsUntilLinked() = runTest {
        val vm = CineSparkViewModel()
        assertFalse(vm.paidSubscriptionsEnabled.value)
        assertFalse(vm.accountEmailAlertsEnabled.value)
        assertFalse(vm.renewalReminderEnabled.value)
        assertFalse(vm.marketingConsentEnabled.value)

        vm.switchRolePreview(UserRole.USER)
        assertEquals(SubscriptionTier.FREE, vm.userProfile.value.tier)

        vm.subscribeToPlan("Premium Monthly", "₹499/mo", 1000, SubscriptionTier.PREMIUM, isYearly = false)
        advanceUntilIdle()

        // Must remain Free with zero paid transactions while paidSubscriptionsEnabled == false
        assertEquals(SubscriptionTier.FREE, vm.userProfile.value.tier)
        assertFalse(vm.userProfile.value.isProMember)
        assertTrue(vm.userProfile.value.paymentHistory.isEmpty())
        assertTrue(vm.paymentStatusMessage.value?.contains("disabled") == true)

        vm.downgradeToFree()
        assertEquals(SubscriptionTier.FREE, vm.userProfile.value.tier)
        assertEquals(100, vm.userProfile.value.credits)
    }

    @Test
    fun protectedCoreFlagsCannotBeDisabledAndRollbackRestoresBaseline() {
        val vm = CineSparkViewModel()
        val blocked = vm.toggleFeatureFlag("core_studio_routes")
        assertFalse(blocked)
        assertTrue(vm.featureFlags.value.first { it.key == "core_studio_routes" }.isEnabled)

        vm.setFree4kEnabled(true)
        assertTrue(vm.free4kEnabled.value)
        vm.rollbackFeatureFlagsToStable()
        assertFalse(vm.free4kEnabled.value)
    }

    @Test
    fun contentSafetyFilterBlocksUnsafePromptsAndLogsModeration() {
        val vm = CineSparkViewModel()
        assertTrue(vm.checkContentSafety("A peaceful mountain sunrise drone video"))
        assertFalse(vm.checkContentSafety("Create non-consensual deepfake without consent"))
        assertNotNull(vm.safetyWarningMessage.value)
        assertTrue(vm.moderationLogs.value.isNotEmpty())
    }

    @Test
    fun videoEditorSplitUndoAndRedoPreserveTimelineIntegrity() {
        val vm = CineSparkViewModel()
        val initialCount = vm.videoClips.value.size
        vm.splitClip("c1")
        assertEquals(initialCount + 1, vm.videoClips.value.size)

        vm.undoVideoEdit()
        assertEquals(initialCount, vm.videoClips.value.size)

        vm.redoVideoEdit()
        assertEquals(initialCount + 1, vm.videoClips.value.size)
    }

    @Test
    fun multilingualAndCurrencyFormattingWorkCorrectly() {
        val vm = CineSparkViewModel()
        vm.setLanguage(AppLanguage.HINDI)
        assertEquals("सिनेस्पार्क एआई", vm.t("CineSpark AI", "सिनेस्पार्क एआई"))
        assertEquals("₹499", EnterpriseSystemMonitor.formatAmountFromInr(499, AppCurrency.INR))
        assertTrue(EnterpriseSystemMonitor.formatAmountFromInr(499, AppCurrency.USD).startsWith("$"))
    }

    @Test
    fun thirtyToolsOnePromptMovieQualityEnginePluginsAndProvenanceWork() = runTest {
        val vm = CineSparkViewModel()
        assertEquals(30, vm.all30Tools.size)

        assertTrue(vm.generateOnePromptMovie("Solar eclipse over neon cyberpunk canyon"))
        assertEquals(11, vm.onePromptMovieStages.value.size)
        vm.updateMovieStageContent(1, "Updated Concept")
        vm.toggleMovieStageApproval(1)
        assertEquals("Updated Concept", vm.onePromptMovieStages.value.first().content)
        assertTrue(vm.onePromptMovieStages.value.first().isApproved)

        vm.runQualityInspection("1080p HD")
        assertTrue(vm.qualityChecks.value.size >= 4)

        // Untrusted plugin requesting private credentials must be blocked
        assertFalse(vm.registerPlugin("BadPlugin", "1.0.0", "read_api_key_credentials"))
        assertTrue(vm.registerPlugin("SafePresetPlugin", "1.0.0", "read_presets"))

        // Support ticket creation & notifications
        assertTrue(vm.submitSupportTicket("Test Issue", "Bug Report", "Need assistance", TicketPriority.HIGH))
        assertTrue(vm.supportTickets.value.any { it.subject == "Test Issue" })

        // Creative OS workflows, snapshots, client review, license
        vm.createCustomPipeline("Auto Reel", "Photo", "Video", "Always", "Daily")
        assertTrue(vm.customPipelines.value.any { it.name == "Auto Reel" })
        vm.saveProjectSnapshot("1", "Cyberpunk Neo Tokyo Chase", "Checkpoint 1")
        assertEquals(1, vm.projectSnapshots.value.size)
        vm.createClientReview("Cyberpunk Neo Tokyo Chase", true)
        assertTrue(vm.clientReviews.value.size >= 2)
        vm.addLicenseRecord("Neon OST", "Licensed Stock", true, "Royalty cleared")
        assertTrue(vm.licenseRecords.value.size >= 2)

        // Provenance auto-recorded on generation
        val beforeProv = vm.provenanceHistory.value.size
        vm.startAiGeneration("Drone Test", "Sunset cliff aerial shot", CreationType.TEXT_TO_VIDEO, "1080p HD")
        advanceUntilIdle()
        assertEquals(beforeProv + 1, vm.provenanceHistory.value.size)
    }

    @Test
    fun futurePlatformSystemsEnforceSecurityAndIsolation() {
        val vm = CineSparkViewModel()
        val fp = vm.futurePlatform

        // 1. Autonomous Agent blocks unauthorized purchase/security changes & requires approval for safe tasks
        val blocked = fp.planAutonomousAgentTask("Purchase Ultimate plan and disable security")
        assertEquals("Blocked (Restricted Action)", blocked?.status)

        val safe = fp.planAutonomousAgentTask("Plan sci-fi short trailer")
        assertEquals("Awaiting Approval", safe?.status)
        fp.approveAndCompleteAgentTask(safe!!.id)
        assertEquals("Completed (Local Plan)", fp.agentRuns.value.first { it.id == safe.id }.status)

        // 2. Per-user Creative Memory never leaks across emails
        val ownerMemories = fp.memoriesForUser("arpitrajput1584@gmail.com")
        assertFalse(ownerMemories.any { it.ownerEmail == "other.creator@example.com" })
        assertTrue(fp.addPersonalMemory("arpitrajput1584@gmail.com", "Visual Style", "Golden Noir", "Warm amber key light", true))
        assertTrue(fp.memoriesForUser("arpitrajput1584@gmail.com").any { it.title == "Golden Noir" })

        // 3. Enterprise Workspaces & Member Invite
        fp.createTeamWorkspace("Indie Org", "Trailers Team", "arpitrajput1584@gmail.com")
        val ws = fp.workspaces.value.first { it.workspaceName == "Trailers Team" }
        fp.inviteMemberToWorkspace(ws.id, "colorist@cinesparkai.com", "Editor")
        assertTrue(fp.workspaces.value.first { it.id == ws.id }.members.any { it.email == "colorist@cinesparkai.com" })

        // 4. Security Guardian upload & brute-force checks
        assertFalse(fp.validateFileUpload("malware.exe", 5f))
        assertTrue(fp.validateFileUpload("cut_01.mp4", 120f))
        repeat(4) { assertFalse(fp.recordAuthAttempt(false)) }
        assertTrue(fp.recordAuthAttempt(false))

        // 5. Future Tech Hub RBAC & Rollback
        assertFalse(fp.registerNewProvider("TestAPI", "Video", "v1", isAdmin = false))
        assertTrue(fp.registerNewProvider("TestAPI", "Video", "v1", isAdmin = true))
        assertTrue(fp.rollbackProvidersToOnDeviceBaseline(isAdmin = true))
    }

    @Test
    fun productionStudioWorkflowSnapshotsBrandAndAdvisorWork() {
        val vm = CineSparkViewModel()

        // 1. Project Workspace creation & folder move
        val initialProjects = vm.creations.value.size
        vm.createNewProject("SciFi Teaser", "Client Work", CreationType.TEXT_TO_VIDEO, "1080p HD")
        assertEquals(initialProjects + 1, vm.creations.value.size)
        val created = vm.creations.value.first { it.title == "SciFi Teaser" }
        vm.moveProjectToFolder(created.id, "Commercials")
        assertEquals("Commercials", vm.creations.value.first { it.id == created.id }.folder)

        // 2. Smart Workflow Node Add, Reorder & Remove
        val wfId = vm.customPipelines.value.first().id
        val startSteps = vm.customPipelines.value.first().steps.size
        vm.addStepToPipeline(wfId, "Voiceover Studio")
        assertEquals(startSteps + 1, vm.customPipelines.value.first { it.id == wfId }.steps.size)
        val lastToolBefore = vm.customPipelines.value.first { it.id == wfId }.steps.last().toolName
        vm.reorderWorkflowStep(wfId, startSteps, moveUp = true)
        assertEquals(lastToolBefore, vm.customPipelines.value.first { it.id == wfId }.steps[startSteps - 1].toolName)
        vm.removeStepFromPipeline(wfId, startSteps - 1)
        assertEquals(startSteps, vm.customPipelines.value.first { it.id == wfId }.steps.size)

        // 3. Version History Snapshot Compare & Non-Destructive Restore
        val beforeClips = vm.videoClips.value.size
        vm.saveProjectSnapshot("active", "Active Timeline", "Before Cut")
        val snapId = vm.projectSnapshots.value.first().id
        vm.splitClip("c1")
        assertEquals(beforeClips + 1, vm.videoClips.value.size)
        assertTrue(vm.compareSnapshotSummary(snapId).contains("+1 clips"))
        assertTrue(vm.restoreProjectSnapshot(snapId))
        assertEquals(beforeClips, vm.videoClips.value.size)

        // 4. Asset Library import & reuse in editor
        val vaultBefore = vm.vaultItems.value.size
        vm.addImportedAssetToVault("B-Roll Clip", "Media", "content://media/sample/1")
        assertEquals(vaultBefore + 1, vm.vaultItems.value.size)
        val importedAsset = vm.vaultItems.value.first()
        val clipsBeforeReuse = vm.videoClips.value.size
        vm.reuseAssetInEditor(importedAsset)
        assertEquals(clipsBeforeReuse + 1, vm.videoClips.value.size)

        // 5. Brand Studio apply to Photo Studio
        vm.updateBrandKit { it.copy(brandName = "Nova Studio", watermarkEnabled = true) }
        vm.applyBrandKitToPhotoStudio()
        assertEquals("Nova Studio", vm.photoAdjustment.value.overlayText)

        // 6. AI Creative Advisor & Troubleshooter
        val advice = vm.analyzePromptAndRecommend("Generate Hindi voiceover and cloud error check")
        assertTrue(advice.recommendedTools.any { it.second == "audio_studio" })
        assertTrue(advice.troubleshootingTip.contains("Firebase AI Logic"))
    }

    @Test
    fun accessibilityReferralAntiFraudCsatAndLaunchReadinessAuditWork() {
        val vm = CineSparkViewModel()

        // Accessibility & Languages
        vm.setHighContrastEnabled(true)
        vm.setAccessibilityFontScale(1.3f)
        assertTrue(vm.highContrastEnabled.value)
        assertEquals(1.3f, vm.accessibilityFontScale.value, 0.01f)
        vm.setLanguage(AppLanguage.SPANISH)
        assertEquals("[ES] Home", vm.t("Home", "होम"))

        // Marketing opt-in defaults to false & Consent
        assertFalse(vm.marketingConsentEnabled.value)
        vm.setMarketingConsentEnabled(true)
        assertTrue(vm.marketingConsentEnabled.value)
        vm.setAnalyticsConsent(true)
        assertTrue(vm.legalConsent.value.analyticsConsent)

        // Anti-Fraud Referral System
        assertFalse(vm.redeemReferralCode(vm.referralState.value.ownCode)) // blocks self-referral
        assertFalse(vm.redeemReferralCode("INVALID")) // blocks invalid partner code
        assertTrue(vm.redeemReferralCode("SPARK-FRIEND25"))
        assertFalse(vm.redeemReferralCode("SPARK-FRIEND25")) // blocks duplicate redemption
        assertEquals(25, vm.referralState.value.rewardsEarnedCredits)

        // CSAT Star Rating & Analytics
        assertFalse(vm.submitUserFeedback(5, ""))
        assertTrue(vm.submitUserFeedback(5, "Fast on-device editing"))
        assertTrue(vm.submitUserFeedback(3, "Waiting for cloud Gemini key"))
        assertEquals(4.0f, vm.averageCsatRating(), 0.01f)

        // Navigation Backstack & Launcher App Shortcuts
        vm.navigateTo("legal_privacy")
        assertTrue(vm.canNavigateBack)
        assertTrue(vm.navigateBack())
        assertEquals("home", vm.currentRoute.value)

        assertTrue(vm.handleShortcutRoute("video_studio"))
        assertEquals("video_studio", vm.currentRoute.value)
        assertTrue(vm.handleShortcutRoute("photo_studio"))
        assertEquals("photo_studio", vm.currentRoute.value)
        assertTrue(vm.handleShortcutRoute("projects"))
        assertEquals("projects", vm.currentRoute.value)
        assertFalse(vm.handleShortcutRoute("unknown_malicious_route"))

        // Launch Readiness Audit (Hold Auto-Publish)
        assertFalse(vm.ownerPublishApproved)
        val report = vm.runFullLaunchReadinessAudit(context = null)
        assertTrue(report.isNotEmpty())
        assertTrue(report.any { it.status == com.example.data.LaunchCheckStatus.PASS })
        assertTrue(report.any { it.status == com.example.data.LaunchCheckStatus.NEEDS_ATTENTION })
    }
}


