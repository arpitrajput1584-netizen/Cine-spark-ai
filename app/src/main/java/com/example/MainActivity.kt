package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CineSparkSplashOverlay
import com.example.ui.screens.*
import com.example.ui.theme.CineSparkTheme
import com.example.viewmodel.CineSparkViewModel

class MainActivity : ComponentActivity() {
  private var shortcutRouteState by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    shortcutRouteState = intent?.getStringExtra("cinespark_route")
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    )
    setContent {
      val viewModel: CineSparkViewModel = viewModel()
      val highContrast by viewModel.highContrastEnabled.collectAsStateWithLifecycle()
      val fontScale by viewModel.accessibilityFontScale.collectAsStateWithLifecycle()
      val baseDensity = LocalDensity.current
      val pendingShortcut = shortcutRouteState
      var showSplash by remember { mutableStateOf(pendingShortcut == null) }

      LaunchedEffect(pendingShortcut) {
        if (pendingShortcut != null) {
          if (viewModel.handleShortcutRoute(pendingShortcut)) {
            showSplash = false
          }
          shortcutRouteState = null
        }
      }

      CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, fontScale = fontScale)
      ) {
        CineSparkTheme(highContrast = highContrast) {
          val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
          val showOnboarding by viewModel.showOnboarding.collectAsStateWithLifecycle()
          val onboardingStep by viewModel.onboardingStep.collectAsStateWithLifecycle()
          val sessionLocked by viewModel.sessionLocked.collectAsStateWithLifecycle()

          BackHandler(enabled = viewModel.canNavigateBack) {
            viewModel.navigateBack()
          }

          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
              modifier = Modifier.fillMaxSize(),
              bottomBar = {
                if (!useNavRail) {
                  NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                  ) {
                    NavigationBarItem(
                      icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                      label = { Text("Home") },
                      selected = currentRoute == "home",
                      onClick = { viewModel.navigateTo("home") }
                    )
                    NavigationBarItem(
                      icon = { Icon(Icons.Default.Movie, contentDescription = "Video") },
                      label = { Text("Video") },
                      selected = currentRoute == "video_studio",
                      onClick = { viewModel.navigateTo("video_studio") }
                    )
                    NavigationBarItem(
                      icon = { Icon(Icons.Default.Timeline, contentDescription = "Editor") },
                      label = { Text("Editor") },
                      selected = currentRoute == "video_editor",
                      onClick = { viewModel.navigateTo("video_editor") }
                    )
                    NavigationBarItem(
                      icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Photo") },
                      label = { Text("Photo") },
                      selected = currentRoute == "photo_studio",
                      onClick = { viewModel.navigateTo("photo_studio") }
                    )
                    NavigationBarItem(
                      icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                      label = { Text("Account") },
                      selected = currentRoute == "account",
                      onClick = { viewModel.navigateTo("account") }
                    )
                  }
                }
              }
            ) { innerPadding ->
              Row(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(innerPadding)
              ) {
                if (useNavRail) {
                  NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                  ) {
                    NavigationRailItem(
                      icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                      label = { Text("Home") },
                      selected = currentRoute == "home",
                      onClick = { viewModel.navigateTo("home") }
                    )
                    NavigationRailItem(
                      icon = { Icon(Icons.Default.Movie, contentDescription = "Video") },
                      label = { Text("Video") },
                      selected = currentRoute == "video_studio",
                      onClick = { viewModel.navigateTo("video_studio") }
                    )
                    NavigationRailItem(
                      icon = { Icon(Icons.Default.Timeline, contentDescription = "Editor") },
                      label = { Text("Editor") },
                      selected = currentRoute == "video_editor",
                      onClick = { viewModel.navigateTo("video_editor") }
                    )
                    NavigationRailItem(
                      icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "Photo") },
                      label = { Text("Photo") },
                      selected = currentRoute == "photo_studio",
                      onClick = { viewModel.navigateTo("photo_studio") }
                    )
                    NavigationRailItem(
                      icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                      label = { Text("Account") },
                      selected = currentRoute == "account",
                      onClick = { viewModel.navigateTo("account") }
                    )
                  }
                }
                Box(
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                  contentAlignment = androidx.compose.ui.Alignment.TopCenter
                ) {
                  Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                    when (currentRoute) {
                      "home" -> HomeScreen(viewModel)
                      "video_studio" -> VideoStudioScreen(viewModel)
                      "video_editor" -> VideoEditorScreen(viewModel)
                      "photo_studio" -> PhotoStudioScreen(viewModel)
                      "projects" -> ProjectsScreen(viewModel)
                      "threed_studio" -> ThreeDStudioScreen(viewModel)
                      "audio_studio" -> AudioStudioScreen(viewModel)
                      "creator_tools" -> CreatorToolsScreen(viewModel)
                      "pricing" -> PricingScreen(viewModel)
                      "account" -> AccountScreen(viewModel)
                      "admin_dashboard" -> AdminDashboardScreen(viewModel)
                      "super_assistant" -> SuperAssistantScreen(viewModel)
                      "movie_maker" -> MovieMakerScreen(viewModel)
                      "character_vault" -> CharacterVaultScreen(viewModel)
                      "render_farm" -> RenderFarmScreen(viewModel)
                      "camera_studio" -> CameraStudioScreen(viewModel)
                      "support_center" -> SupportCenterScreen(viewModel)
                      "notifications_center" -> NotificationsCenterScreen(viewModel)
                      "tools_hub" -> ToolsDirectoryScreen(viewModel)
                      "one_prompt_movie" -> OnePromptMovieScreen(viewModel)
                      "quality_engine" -> SmartQualityEngineScreen(viewModel)
                      "brand_kit_studio" -> BrandKitAndBatchScreen(viewModel)
                      "creative_os" -> CreativeOsScreen(viewModel)
                      "future_platform" -> FuturePlatformScreen(viewModel)
                      "legal_privacy" -> LegalPrivacyScreen(viewModel)
                      else -> {
                        if (currentRoute.startsWith("tool_workbench:")) {
                          SpecializedToolWorkbenchScreen(
                            toolId = currentRoute.removePrefix("tool_workbench:"),
                            viewModel = viewModel
                          )
                        } else {
                          HomeScreen(viewModel)
                        }
                      }
                    }
                  }
                }
              }
            }
          }

        if (showOnboarding) {
          val steps = listOf(
            "Welcome to CineSpark AI" to "All 18 creative, camera, editing, support, and enterprise admin tools are organized in the Home directory.",
            "On-Device Live Studios" to "Camera Studio (CameraX + hardware capabilities), Audio Studio (EN/HI TTS), Photo ColorMatrix, and Multi-Track Editor work live on-device.",
            "Backups, Notifications & Localization" to "Switch between English/Hindi and INR/USD/EUR/GBP in Account, or export a verified JSON backup to device storage.",
            "Cloud AI & Billing Transparency" to "Cloud Gemini generation and Razorpay live billing stay clearly labeled in Preview Mode until Firebase AI Logic & verified merchant keys are connected."
          )
          val current = steps[onboardingStep.coerceIn(0, steps.lastIndex)]
          AlertDialog(
            onDismissRequest = { viewModel.dismissOnboarding() },
            title = { Text("${current.first} (${onboardingStep + 1}/${steps.size})", fontWeight = FontWeight.Bold) },
            text = { Text(current.second, fontSize = 13.sp) },
            confirmButton = {
              Button(onClick = { viewModel.nextOnboardingStep() }) {
                Text(if (onboardingStep < steps.lastIndex) "Next" else "Finish")
              }
            },
            dismissButton = {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onboardingStep > 0) {
                  TextButton(onClick = { viewModel.prevOnboardingStep() }) { Text("Back") }
                }
                TextButton(onClick = { viewModel.dismissOnboarding() }) { Text("Skip") }
              }
            }
          )
        }

        if (sessionLocked) {
          AlertDialog(
            onDismissRequest = {},
            title = { Text("Session Security Lock Active") },
            text = { Text("Owner security lock is engaged. Unlock to resume studio operations.") },
            confirmButton = {
              Button(onClick = { viewModel.setSessionLocked(false) }) {
                Text("Unlock Owner Session")
              }
            }
          )
        }

        AnimatedVisibility(
          visible = showSplash,
          exit = fadeOut(animationSpec = tween(durationMillis = 260))
        ) {
          CineSparkSplashOverlay(onFinished = { showSplash = false })
        }
      }
    }
  }
}

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val route = intent.getStringExtra("cinespark_route")
    if (route != null) {
      shortcutRouteState = route
    }
  }
}
