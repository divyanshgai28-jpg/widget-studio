package com.widgetstudio.app

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.glance.appwidget.updateAll
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.AppThemeMode
import com.widgetstudio.app.model.ChatEntry
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.ui.components.bounceClick
import com.widgetstudio.app.ui.screens.CreateStudioScreen
import com.widgetstudio.app.ui.screens.HomeDashboardScreen
import com.widgetstudio.app.ui.screens.MyWidgetsScreen
import com.widgetstudio.app.ui.screens.SettingsSheet
import com.widgetstudio.app.ui.screens.WelcomeHeroScreen
import com.widgetstudio.app.ui.theme.LocalStudioPalette
import com.widgetstudio.app.ui.theme.WidgetStudioTheme
import com.widgetstudio.app.widget.Slot1Widget
import com.widgetstudio.app.widget.Slot1WidgetReceiver
import com.widgetstudio.app.widget.Slot2Widget
import com.widgetstudio.app.widget.Slot2WidgetReceiver
import com.widgetstudio.app.widget.Slot3Widget
import com.widgetstudio.app.widget.Slot3WidgetReceiver
import com.widgetstudio.app.worker.WidgetUpdateWorker
import kotlinx.coroutines.launch

enum class StudioDestination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    CREATE("Create", Icons.Rounded.AutoAwesome),
    WIDGETS("Widgets", Icons.Rounded.Dashboard)
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WidgetUpdateWorker.schedulePeriodicSync(this)

        setContent {
            val context = LocalContext.current
            val themeMode by WidgetStudioDataStore.getThemeMode(context)
                .collectAsState(initial = AppThemeMode.AURORA)

            WidgetStudioTheme(themeMode = themeMode) {
                WidgetStudioRoot(
                    themeMode = themeMode,
                    onThemeChange = { newMode ->
                        // Persisted in composable scope
                    }
                )
            }
        }
    }
}

@Composable
fun WidgetStudioRoot(
    themeMode: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val systemDark = isSystemInDarkTheme()

    val onboardingDone by WidgetStudioDataStore.getOnboardingDone(context).collectAsState(initial = null)
    val savedApiKey by WidgetStudioDataStore.getGeminiApiKey(context).collectAsState(initial = "")
    val activeSlotNum by WidgetStudioDataStore.getActiveSlot(context).collectAsState(initial = 1)
    val slot1 by WidgetStudioDataStore.getSlotBlueprint(context, 1).collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_1)
    val slot2 by WidgetStudioDataStore.getSlotBlueprint(context, 2).collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_2)
    val slot3 by WidgetStudioDataStore.getSlotBlueprint(context, 3).collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_3)
    val recentBlueprints by WidgetStudioDataStore.getRecentBlueprints(context).collectAsState(initial = emptyList())
    val favorites by WidgetStudioDataStore.getFavoriteBlueprints(context).collectAsState(initial = emptyList())

    var replayIntro by remember { mutableStateOf(false) }
    var destination by remember { mutableStateOf(StudioDestination.HOME) }
    var showSettings by remember { mutableStateOf(false) }
    var promptInput by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var isRefreshingLive by remember { mutableStateOf(false) }

    val activeSlotBlueprint = when (activeSlotNum) {
        2 -> slot2
        3 -> slot3
        else -> slot1
    }
    var draftBlueprint by remember(activeSlotNum) { mutableStateOf(activeSlotBlueprint) }

    LaunchedEffect(activeSlotBlueprint.id, activeSlotBlueprint.lastUpdatedMillis) {
        draftBlueprint = activeSlotBlueprint
    }

    val chatMessages = remember {
        mutableStateListOf(
            ChatEntry(
                isUser = false,
                text = "Tell me what widget you want on your home screen, or ask to tweak the one above — size, tone, tasks, or live data."
            )
        )
    }

    val showingWelcome = replayIntro || onboardingDone == false

    // Keep system status & navigation bar icon polarity crisp across every screen
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val lightBars = !showingWelcome && !systemDark
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = lightBars
        controller.isAppearanceLightNavigationBars = lightBars
    }

    suspend fun refreshSlotGlance(slotNum: Int) {
        when (slotNum) {
            2 -> Slot2Widget().updateAll(context)
            3 -> Slot3Widget().updateAll(context)
            else -> Slot1Widget().updateAll(context)
        }
    }

    fun submitPrompt(rawPrompt: String, isVariation: Boolean = false) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Describe the widget you want first.") }
            return
        }
        keyboard?.hide()

        if (savedApiKey.isBlank()) {
            showSettings = true
            scope.launch { snackbarHostState.showSnackbar("Add your Gemini API key in Settings to generate.") }
            return
        }

        if (!isVariation) {
            chatMessages.add(ChatEntry(isUser = true, text = trimmed))
        } else {
            chatMessages.add(ChatEntry(isUser = true, text = "Try another variation"))
        }
        isGenerating = true

        scope.launch {
            try {
                val result = AiWidgetEngine.generateWidget(
                    prompt = trimmed,
                    apiKey = savedApiKey,
                    isVariation = isVariation,
                    currentBlueprint = if (isVariation) null else draftBlueprint,
                    slot = activeSlotNum
                )
                val updatedBp = result.blueprint.copy(slot = activeSlotNum)
                draftBlueprint = updatedBp
                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, updatedBp)
                WidgetStudioDataStore.recordRecentBlueprint(context, updatedBp)
                refreshSlotGlance(activeSlotNum)
                chatMessages.add(
                    ChatEntry(
                        isUser = false,
                        text = result.explanation,
                        modelTag = result.engineUsed
                    )
                )
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Couldn't generate widget. Check your API key."
                chatMessages.add(
                    ChatEntry(
                        isUser = false,
                        text = "Couldn't complete that request: $msg"
                    )
                )
                snackbarHostState.showSnackbar(msg)
            } finally {
                isGenerating = false
            }
        }
    }

    fun refreshLiveMetricFor(bp: WidgetBlueprint, slotNum: Int) {
        val url = bp.apiUrl
        if (url.isNullOrBlank()) {
            scope.launch {
                refreshSlotGlance(slotNum)
                snackbarHostState.showSnackbar("Slot $slotNum refreshed.")
            }
            return
        }
        isRefreshingLive = true
        scope.launch {
            val fresh = AiWidgetEngine.fetchLiveApiMetric(url, bp.apiJsonPath, bp.apiUnit)
            isRefreshingLive = false
            if (fresh != null) {
                val updated = bp.copy(
                    primaryMetric = fresh,
                    lastUpdated = AiWidgetEngine.currentTimeLabel(),
                    lastUpdatedMillis = System.currentTimeMillis()
                )
                if (slotNum == activeSlotNum) draftBlueprint = updated
                WidgetStudioDataStore.saveSlotBlueprint(context, slotNum, updated)
                refreshSlotGlance(slotNum)
                snackbarHostState.showSnackbar("Updated: $fresh")
            } else {
                snackbarHostState.showSnackbar("Couldn't reach live feed right now.")
            }
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                submitPrompt(spoken)
            }
        }
    }

    fun launchVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe your widget…")
        }
        try {
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            scope.launch { snackbarHostState.showSnackbar("Voice input isn't available on this device.") }
        }
    }

    BackHandler(enabled = replayIntro || destination != StudioDestination.HOME) {
        if (replayIntro) {
            replayIntro = false
        } else {
            destination = StudioDestination.HOME
        }
    }

    // Hold obsidian background while DataStore resolves initial onboarding flag
    if (onboardingDone == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF141122))
        )
        return
    }

    AnimatedContent(
        targetState = showingWelcome,
        transitionSpec = {
            fadeIn(tween(420, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(320, easing = FastOutSlowInEasing))
        },
        label = "WelcomeVsApp"
    ) { isWelcome ->
        if (isWelcome) {
            WelcomeHeroScreen(
                showDismissButton = replayIntro,
                onStart = {
                    scope.launch {
                        WidgetStudioDataStore.setOnboardingDone(context, true)
                    }
                    replayIntro = false
                    destination = StudioDestination.HOME
                },
                onDismiss = {
                    replayIntro = false
                }
            )
        } else {
            Scaffold(
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(
                            bottom = if (destination == StudioDestination.CREATE) 10.dp else 78.dp
                        )
                    )
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = destination,
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { if (forward) it / 8 else -it / 8 } +
                                    fadeIn(tween(260))) togetherWith
                                    (slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { if (forward) -it / 8 else it / 8 } +
                                            fadeOut(tween(180)))
                        },
                        label = "MainDestination"
                    ) { dest ->
                        when (dest) {
                            StudioDestination.HOME -> {
                                HomeDashboardScreen(
                                    hasApiKey = savedApiKey.isNotBlank(),
                                    activeSlotNum = activeSlotNum,
                                    activeBlueprint = draftBlueprint,
                                    recentBlueprints = recentBlueprints,
                                    onOpenStudio = { destination = StudioDestination.CREATE },
                                    onOpenStudioWithPrompt = { prompt ->
                                        destination = StudioDestination.CREATE
                                        submitPrompt(prompt)
                                    },
                                    onSelectBlueprint = { chosen ->
                                        val placed = chosen.copy(slot = activeSlotNum)
                                        draftBlueprint = placed
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, placed)
                                            refreshSlotGlance(activeSlotNum)
                                        }
                                        chatMessages.clear()
                                        chatMessages.add(
                                            ChatEntry(
                                                isUser = false,
                                                text = "Loaded “${chosen.title}” into Slot $activeSlotNum. Tell me anything you'd like to customize."
                                            )
                                        )
                                        destination = StudioDestination.CREATE
                                    },
                                    onOpenWidgetsTab = { destination = StudioDestination.WIDGETS },
                                    onSyncLiveWidgets = {
                                        WidgetUpdateWorker.enqueueImmediateSync(context)
                                        scope.launch {
                                            refreshSlotGlance(1)
                                            refreshSlotGlance(2)
                                            refreshSlotGlance(3)
                                            snackbarHostState.showSnackbar("Refreshing all home screen widgets…")
                                        }
                                    },
                                    onReplayIntro = { replayIntro = true },
                                    onOpenSettings = { showSettings = true }
                                )
                            }

                            StudioDestination.CREATE -> {
                                val isFav = favorites.any { it.id == draftBlueprint.id }
                                CreateStudioScreen(
                                    activeBlueprint = draftBlueprint,
                                    activeSlotNum = activeSlotNum,
                                    isFavorite = isFav,
                                    isGenerating = isGenerating,
                                    isRefreshingLive = isRefreshingLive,
                                    chatMessages = chatMessages,
                                    promptInput = promptInput,
                                    onPromptChange = { promptInput = it },
                                    onSubmitPrompt = { submitPrompt(it) },
                                    onVoiceInput = { launchVoiceInput() },
                                    onTryAgain = {
                                        val prompt = draftBlueprint.lastPrompt.ifBlank {
                                            "Create a clean, useful daily widget"
                                        }
                                        submitPrompt(prompt, isVariation = true)
                                    },
                                    onSelectSlot = { newSlot ->
                                        scope.launch {
                                            WidgetStudioDataStore.setActiveSlot(context, newSlot)
                                        }
                                    },
                                    onUpdateSize = { newSize ->
                                        val updated = draftBlueprint.copy(size = newSize)
                                        draftBlueprint = updated
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, updated)
                                            refreshSlotGlance(activeSlotNum)
                                        }
                                    },
                                    onUpdateTone = { newTone ->
                                        val updated = draftBlueprint.copy(accentTone = newTone)
                                        draftBlueprint = updated
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, updated)
                                            refreshSlotGlance(activeSlotNum)
                                        }
                                    },
                                    onBlueprintUpdate = { updated ->
                                        draftBlueprint = updated
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, updated)
                                            refreshSlotGlance(activeSlotNum)
                                        }
                                    },
                                    onRefreshLiveMetric = { refreshLiveMetricFor(draftBlueprint, activeSlotNum) },
                                    onAddToHomeScreen = {
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, draftBlueprint)
                                            refreshSlotGlance(activeSlotNum)
                                            pinWidgetToHomeScreen(context, activeSlotNum)
                                        }
                                    },
                                    onToggleFavorite = {
                                        scope.launch {
                                            val added = WidgetStudioDataStore.toggleFavoriteBlueprint(context, draftBlueprint)
                                            snackbarHostState.showSnackbar(
                                                if (added) "Saved to Favorites." else "Removed from Favorites."
                                            )
                                        }
                                    },
                                    onBack = { destination = StudioDestination.HOME }
                                )
                            }

                            StudioDestination.WIDGETS -> {
                                MyWidgetsScreen(
                                    activeSlotNum = activeSlotNum,
                                    slot1 = slot1,
                                    slot2 = slot2,
                                    slot3 = slot3,
                                    favorites = favorites,
                                    onEditSlot = { slotNum ->
                                        scope.launch {
                                            WidgetStudioDataStore.setActiveSlot(context, slotNum)
                                            destination = StudioDestination.CREATE
                                        }
                                    },
                                    onPinSlot = { slotNum ->
                                        scope.launch {
                                            refreshSlotGlance(slotNum)
                                            pinWidgetToHomeScreen(context, slotNum)
                                        }
                                    },
                                    onRefreshSlot = { slotNum ->
                                        val target = when (slotNum) {
                                            2 -> slot2
                                            3 -> slot3
                                            else -> slot1
                                        }
                                        if (target.archetype == WidgetArchetype.LIVE_METRIC && !target.apiUrl.isNullOrBlank()) {
                                            refreshLiveMetricFor(target, slotNum)
                                        } else {
                                            scope.launch {
                                                refreshSlotGlance(slotNum)
                                                snackbarHostState.showSnackbar("Slot $slotNum refreshed.")
                                            }
                                        }
                                    },
                                    onResetSlot = { slotNum ->
                                        scope.launch {
                                            WidgetStudioDataStore.resetSlot(context, slotNum)
                                            refreshSlotGlance(slotNum)
                                            snackbarHostState.showSnackbar("Slot $slotNum reset.")
                                        }
                                    },
                                    onLoadFavorite = { fav ->
                                        val placed = fav.copy(slot = activeSlotNum)
                                        draftBlueprint = placed
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, placed)
                                            refreshSlotGlance(activeSlotNum)
                                        }
                                        destination = StudioDestination.CREATE
                                    },
                                    onRemoveFavorite = { fav ->
                                        scope.launch {
                                            WidgetStudioDataStore.toggleFavoriteBlueprint(context, fav)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Floating Bottom Pill Navigation Bar (Hidden in Create Studio for focus, like Screen 3)
                    AnimatedVisibility(
                        visible = destination != StudioDestination.CREATE,
                        enter = slideInVertically(tween(260)) { it } + fadeIn(),
                        exit = slideOutVertically(tween(220)) { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 24.dp, vertical = 14.dp)
                    ) {
                        FloatingPillNavBar(
                            current = destination,
                            onSelect = { destination = it }
                        )
                    }
                }
            }

            if (showSettings) {
                SettingsSheet(
                    currentKey = savedApiKey,
                    currentThemeMode = themeMode,
                    hasRecentHistory = recentBlueprints.isNotEmpty(),
                    onDismiss = { showSettings = false },
                    onSaveKey = { key ->
                        scope.launch {
                            WidgetStudioDataStore.saveGeminiApiKey(context, key)
                            showSettings = false
                            snackbarHostState.showSnackbar(
                                if (key.isBlank()) "API key cleared." else "Gemini API key saved on device."
                            )
                        }
                    },
                    onSelectTheme = { mode ->
                        scope.launch {
                            WidgetStudioDataStore.setThemeMode(context, mode)
                            onThemeChange(mode)
                        }
                    },
                    onReplayIntro = { replayIntro = true },
                    onClearHistory = {
                        scope.launch {
                            WidgetStudioDataStore.clearRecentBlueprints(context)
                            snackbarHostState.showSnackbar("Recent AI history cleared.")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FloatingPillNavBar(
    current: StudioDestination,
    onSelect: (StudioDestination) -> Unit
) {
    val palette = LocalStudioPalette.current

    Surface(
        shape = CircleShape,
        color = palette.navBarBg,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier
            .shadow(
                elevation = if (palette.isDark) 0.dp else 14.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.10f)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioDestination.entries.forEach { dest ->
                val selected = current == dest
                val bg by animateColorAsState(
                    targetValue = if (selected) palette.navBarActivePill else Color.Transparent,
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
                    label = "NavBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) palette.navBarActiveContent else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "NavFg"
                )

                Surface(
                    shape = CircleShape,
                    color = bg,
                    modifier = Modifier.bounceClick { onSelect(dest) }
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (selected) 18.dp else 16.dp,
                            vertical = 10.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = dest.label,
                            tint = fg,
                            modifier = Modifier.size(19.dp)
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = fg
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun pinWidgetToHomeScreen(context: Context, slotNum: Int) {
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val receiverClass = when (slotNum) {
        2 -> Slot2WidgetReceiver::class.java
        3 -> Slot3WidgetReceiver::class.java
        else -> Slot1WidgetReceiver::class.java
    }
    val provider = ComponentName(context, receiverClass)

    if (appWidgetManager.isRequestPinAppWidgetSupported) {
        val ok = appWidgetManager.requestPinAppWidget(provider, null, null)
        Toast.makeText(
            context,
            if (ok) "Confirm placement to add Slot $slotNum." else "Touch and hold home screen to add Slot $slotNum.",
            Toast.LENGTH_SHORT
        ).show()
    } else {
        Toast.makeText(
            context,
            "Touch and hold home screen to add Widget Studio · Slot $slotNum.",
            Toast.LENGTH_LONG
        ).show()
    }
}
