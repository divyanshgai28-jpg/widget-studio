package com.widgetstudio.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.ui.components.AudioEqualizerPlayer
import com.widgetstudio.app.ui.components.GeminiFloatingOrb
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.components.LuminousWaveform
import com.widgetstudio.app.ui.components.StarburstNebulaBackground
import com.widgetstudio.app.ui.components.SwipeToStartSlider
import com.widgetstudio.app.ui.theme.WidgetStudioTheme
import com.widgetstudio.app.widget.Slot1Widget
import com.widgetstudio.app.widget.Slot1WidgetReceiver
import com.widgetstudio.app.widget.Slot2Widget
import com.widgetstudio.app.widget.Slot2WidgetReceiver
import com.widgetstudio.app.widget.Slot3Widget
import com.widgetstudio.app.widget.Slot3WidgetReceiver
import com.widgetstudio.app.worker.WidgetUpdateWorker
import kotlinx.coroutines.launch

enum class AppNavTab(val label: String) {
    HOME("Home"),
    STUDIO("Chats"),
    SLOTS("Saved"),
    SETTINGS("Account")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Background worker for system stats & telemetry sync
        WidgetUpdateWorker.schedulePeriodicSync(this)

        setContent {
            WidgetStudioTheme {
                WidgetStudioAppRoot()
            }
        }
    }
}

/**
 * Root Application Container implementing the Ronas IT Dribbble Experience:
 * - Screen 1: Luminous Waveform Hero & "Swipe to start" slider
 * - Screen 2: "Hi, Jasmin" / "Hi, Creator" Dashboard with Starburst Nebula & History
 * - Screen 3: Conversational AI Studio with Soundwave Player, Live Preview, and Gemini Orb
 * - Sleek 4-tab modern navigation bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetStudioAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Navigation and screen states
    var showHeroWelcome by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(AppNavTab.HOME) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    // DataStore States
    val savedApiKey by WidgetStudioDataStore.getGeminiApiKey(context).collectAsState(initial = "")
    val activeSlotNum by WidgetStudioDataStore.getActiveSlot(context).collectAsState(initial = 1)

    val slot1Blueprint by WidgetStudioDataStore.getSlotBlueprint(context, 1)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_1)
    val slot2Blueprint by WidgetStudioDataStore.getSlotBlueprint(context, 2)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_2)
    val slot3Blueprint by WidgetStudioDataStore.getSlotBlueprint(context, 3)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_3)

    val currentSlotBlueprint = when (activeSlotNum) {
        2 -> slot2Blueprint
        3 -> slot3Blueprint
        else -> slot1Blueprint
    }

    var activeBlueprint by remember(currentSlotBlueprint) {
        mutableStateOf(currentSlotBlueprint)
    }

    var promptInput by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var lastUserPrompt by remember { mutableStateOf("Create a daily focus routine widget") }

    fun submitPrompt(prompt: String, isVariation: Boolean = false) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Please describe your widget first.") }
            return
        }
        keyboardController?.hide()
        isGenerating = true
        lastUserPrompt = trimmed

        scope.launch {
            try {
                val result = AiWidgetEngine.generateWidget(
                    prompt = trimmed,
                    apiKey = savedApiKey,
                    isVariation = isVariation,
                    slot = activeSlotNum
                )
                val generatedBp = result.blueprint.copy(slot = activeSlotNum)
                activeBlueprint = generatedBp
                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, generatedBp)
                snackbarHostState.showSnackbar("Designed widget for Slot $activeSlotNum!")
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Generation failed. Check your API key in Settings."
                snackbarHostState.showSnackbar(msg)
                if (savedApiKey.isBlank()) {
                    showSettingsSheet = true
                }
            } finally {
                isGenerating = false
            }
        }
    }

    // Handle Android system back button
    BackHandler(enabled = showHeroWelcome || currentTab != AppNavTab.HOME) {
        if (showHeroWelcome) {
            showHeroWelcome = false
        } else if (currentTab != AppNavTab.HOME) {
            currentTab = AppNavTab.HOME
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            if (!showHeroWelcome) {
                BottomNavigationBar(
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        if (tab == AppNavTab.SETTINGS) {
                            showSettingsSheet = true
                        } else {
                            currentTab = tab
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = showHeroWelcome,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "HeroWelcomeTransition"
            ) { isHero ->
                if (isHero) {
                    // =========================================================
                    // SCREEN 1: HERO ONBOARDING ("Make big ideas feel doable")
                    // =========================================================
                    HeroWelcomeScreen(
                        onStartClicked = {
                            showHeroWelcome = false
                            currentTab = AppNavTab.STUDIO
                        },
                        onClose = { showHeroWelcome = false }
                    )
                } else {
                    // Centered Tablet Viewport (Max 640.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (slideInHorizontally { width -> width / 4 } + fadeIn()) togetherWith
                                        (slideOutHorizontally { width -> -width / 4 } + fadeOut())
                            },
                            label = "TabTransition"
                        ) { targetTab ->
                            when (targetTab) {
                                AppNavTab.HOME -> {
                                    // =========================================
                                    // SCREEN 2: HOME DASHBOARD (Ronas IT Dribbble)
                                    // =========================================
                                    HomeDashboardView(
                                        activeSlot = activeSlotNum,
                                        onOpenStudio = { currentTab = AppNavTab.STUDIO },
                                        onShowHero = { showHeroWelcome = true },
                                        onSelectTemplate = { selectedBlueprint ->
                                            activeBlueprint = selectedBlueprint
                                            scope.launch {
                                                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, selectedBlueprint)
                                            }
                                            currentTab = AppNavTab.STUDIO
                                        },
                                        onOpenSettings = { showSettingsSheet = true }
                                    )
                                }
                                AppNavTab.STUDIO -> {
                                    // =========================================
                                    // SCREEN 3: INTERACTIVE STUDIO & CHAT
                                    // =========================================
                                    StudioChatView(
                                        activeBlueprint = activeBlueprint,
                                        activeSlot = activeSlotNum,
                                        isGenerating = isGenerating,
                                        lastPrompt = lastUserPrompt,
                                        promptInput = promptInput,
                                        onPromptChange = { promptInput = it },
                                        onSubmitPrompt = { prompt -> submitPrompt(prompt) },
                                        onTryAgain = { submitPrompt(activeBlueprint.lastPrompt.ifBlank { lastUserPrompt }, isVariation = true) },
                                        onUpdateSize = { newSize ->
                                            activeBlueprint = activeBlueprint.copy(size = newSize)
                                            scope.launch {
                                                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, activeBlueprint)
                                            }
                                        },
                                        onBlueprintUpdate = { updated ->
                                            activeBlueprint = updated
                                            scope.launch {
                                                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, updated)
                                            }
                                        },
                                        onRefreshLiveMetric = {
                                            val url = activeBlueprint.apiUrl
                                            if (!url.isNullOrBlank()) {
                                                scope.launch {
                                                    val freshVal = AiWidgetEngine.fetchLiveApiMetric(
                                                        url,
                                                        activeBlueprint.apiJsonPath,
                                                        activeBlueprint.apiUnit
                                                    )
                                                    if (freshVal != null) {
                                                        activeBlueprint = activeBlueprint.copy(
                                                            primaryMetric = freshVal,
                                                            lastUpdated = "Just now"
                                                        )
                                                        WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, activeBlueprint)
                                                    }
                                                }
                                            }
                                        },
                                        onAddToHomeScreen = {
                                            scope.launch {
                                                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, activeBlueprint)
                                                when (activeSlotNum) {
                                                    2 -> Slot2Widget().updateAll(context)
                                                    3 -> Slot3Widget().updateAll(context)
                                                    else -> Slot1Widget().updateAll(context)
                                                }
                                                pinWidgetToHomeScreen(context, activeSlotNum)
                                            }
                                        },
                                        onBack = { currentTab = AppNavTab.HOME },
                                        onOpenSettings = { showSettingsSheet = true }
                                    )
                                }
                                AppNavTab.SLOTS -> {
                                    // =========================================
                                    // SLOTS MANAGEMENT VIEW
                                    // =========================================
                                    SlotsManagementView(
                                        activeSlotNum = activeSlotNum,
                                        slot1 = slot1Blueprint,
                                        slot2 = slot2Blueprint,
                                        slot3 = slot3Blueprint,
                                        onSelectSlot = { sNum ->
                                            scope.launch {
                                                WidgetStudioDataStore.setActiveSlot(context, sNum)
                                                currentTab = AppNavTab.STUDIO
                                            }
                                        },
                                        onResetSlot = { sNum ->
                                            scope.launch {
                                                WidgetStudioDataStore.resetSlot(context, sNum)
                                                snackbarHostState.showSnackbar("Slot $sNum restored to defaults.")
                                            }
                                        },
                                        onPinSlot = { sNum ->
                                            pinWidgetToHomeScreen(context, sNum)
                                        }
                                    )
                                }
                                AppNavTab.SETTINGS -> {
                                    // Settings bottom sheet opens
                                    Box(modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
            }
        }

        // Settings Modal Bottom Sheet
        if (showSettingsSheet) {
            GeminiSettingsBottomSheet(
                currentKey = savedApiKey,
                onDismiss = { showSettingsSheet = false },
                onSaveKey = { newKey ->
                    scope.launch {
                        WidgetStudioDataStore.saveGeminiApiKey(context, newKey)
                        showSettingsSheet = false
                        snackbarHostState.showSnackbar("Gemini API Key saved securely.")
                    }
                }
            )
        }
    }
}

// =============================================================================
// 1. SCREEN 1: HERO ONBOARDING ("Make big ideas feel doable")
// With Luminous Waveform & Draggable "Swipe to start" slider
// =============================================================================
@Composable
fun HeroWelcomeScreen(
    onStartClicked: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0E17)) // Midnight Deep Space
    ) {
        // Floating Top Close Icon
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopEnd)
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFF1F1D32))
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Hero Typography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Sparkle Badge
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1F1D32),
                    border = BorderStroke(1.dp, Color(0xFF322E4E))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFF6E6A),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Widget Studio AI",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFDBCE)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Make big ideas\nfeel doable",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 44.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Your AI assistant for intelligent Android widgets, research, planning, and more.",
                    fontSize = 14.sp,
                    color = Color(0xFFB4B0C7),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Animated Luminous Waveform Graphic
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center
            ) {
                LuminousWaveform(
                    modifier = Modifier.fillMaxSize(),
                    baseColor = Color(0xFFFF6E6A),
                    secondaryColor = Color(0xFFE93B81),
                    accentColor = Color(0xFF8B5CF6)
                )
            }

            // Interactive Draggable "Swipe to start" Slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SwipeToStartSlider(
                    onUnlocked = onStartClicked,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// =============================================================================
// 2. SCREEN 2: HOME DASHBOARD (Greeting, Starburst Card, History & Templates)
// =============================================================================
@Composable
fun HomeDashboardView(
    activeSlot: Int,
    onOpenStudio: () -> Unit,
    onShowHero: () -> Unit,
    onSelectTemplate: (WidgetBlueprint) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = remember { listOf("All", "Tasks", "Focus", "Daily", "System", "Live API") }

    val starterTemplates = remember {
        listOf(
            Triple(
                WidgetBlueprint(
                    title = "Galaxy Tab S10 FE",
                    subtitle = "System Hardware Glance",
                    archetype = WidgetArchetype.DEVICE_STATS,
                    primaryMetric = "88%",
                    size = WidgetSize.SIZE_4X2
                ),
                "System",
                "Battery, storage, and Wi-Fi 6 status glance"
            ),
            Triple(
                WidgetBlueprint(
                    title = "Daily Priorities",
                    subtitle = "Interactive Tasks",
                    archetype = WidgetArchetype.CHECKLIST,
                    items = listOf("Morning System Design Review", "Record Kotlin Demo", "Gym & Posture Workout", "Refactor Widget Studio"),
                    checkedStates = listOf(true, false, false, false),
                    primaryMetric = "1/4 Done",
                    size = WidgetSize.SIZE_4X2
                ),
                "Tasks",
                "Checkable priority tasks with live progress"
            ),
            Triple(
                WidgetBlueprint(
                    title = "Focus Session",
                    subtitle = "Pomodoro Study Timer",
                    archetype = WidgetArchetype.TIMER,
                    timerSeconds = 1500,
                    timerRemaining = 1500,
                    primaryMetric = "25:00",
                    size = WidgetSize.SIZE_2X2
                ),
                "Focus",
                "25-minute Pomodoro timer with play/pause"
            ),
            Triple(
                WidgetBlueprint(
                    title = "Daily Stoic Wisdom",
                    subtitle = "Marcus Aurelius",
                    archetype = WidgetArchetype.QUOTE,
                    primaryMetric = "You have power over your mind - not outside events. Realize this, and you will find strength.",
                    size = WidgetSize.SIZE_2X2
                ),
                "Daily",
                "Daily philosophical inspiration card"
            ),
            Triple(
                WidgetBlueprint(
                    title = "Live Weather Glance",
                    subtitle = "New Delhi • Current",
                    archetype = WidgetArchetype.LIVE_METRIC,
                    primaryMetric = "22°C",
                    apiUrl = "https://api.open-meteo.com/v1/forecast?latitude=28.5355&longitude=77.3910&current_weather=true",
                    apiJsonPath = "current_weather.temperature",
                    apiUnit = "°C",
                    size = WidgetSize.SIZE_4X2
                ),
                "Live API",
                "Real-time Open-Meteo weather temperature"
            ),
            Triple(
                WidgetBlueprint(
                    title = "Daily Hydration",
                    subtitle = "Water Tracker",
                    archetype = WidgetArchetype.COUNTER,
                    counterValue = 5,
                    counterTarget = 8,
                    counterUnit = "glasses",
                    primaryMetric = "5 / 8 glasses",
                    size = WidgetSize.SIZE_2X2
                ),
                "Daily",
                "Interactive + / − habit tracker"
            )
        )
    }

    val filteredList = remember(selectedFilter) {
        if (selectedFilter == "All") starterTemplates
        else starterTemplates.filter { it.second == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Header: Avatar & Greeting + Notification & Hero Icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar with Sparkle Badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFF9472), Color(0xFFE93B81))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Hi, Creator",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "How may I help you today?",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // View Hero Experience Icon
                IconButton(
                    onClick = onShowHero,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Show Hero",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Settings Icon
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2. "Next level" Hero Banner Card with Glowing Starburst Nebula
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF1B1A2C), // Deep midnight card
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clickable { onOpenStudio() }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Glowing Rotating Starburst Nebula on the right
                StarburstNebulaBackground(modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                        Text(
                            text = "Next level",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Unlock Gemini 2.5 Flash, live JSON telemetry, and persistent home screen widgets.",
                            fontSize = 12.sp,
                            color = Color(0xFFB4B0C7),
                            lineHeight = 16.sp
                        )
                    }

                    // Pill Button: "Get Started >"
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.clickable { onOpenStudio() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Open Studio",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B1A2C)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF1B1A2C),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Carousel Dot Indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp, 5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }

        // 3. History & Starter Templates Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "History & Presets",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Slot $activeSlot Active",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Filter Pills Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filters) { filterTag ->
                val isSelected = filterTag == selectedFilter
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.clickable { selectedFilter = filterTag }
                ) {
                    Text(
                        text = filterTag,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // List of Template / History Items (Matching Dribbble layout)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredList.forEach { (bp, category, description) ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectTemplate(bp) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Icon Badge
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (bp.archetype) {
                                            WidgetArchetype.DEVICE_STATS -> Icons.Default.Speed
                                            WidgetArchetype.CHECKLIST -> Icons.Default.Check
                                            WidgetArchetype.TIMER -> Icons.Default.Schedule
                                            WidgetArchetype.QUOTE -> Icons.Default.FormatQuote
                                            WidgetArchetype.LIVE_METRIC -> Icons.Default.AutoAwesome
                                            else -> Icons.Default.Dashboard
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = bp.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = description,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Select",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// 3. SCREEN 3: INTERACTIVE STUDIO & CONVERSATIONAL CHAT
// (Back arrow, Voice equalizer bar, Live preview, Gemini orb, Send bar)
// =============================================================================
@Composable
fun StudioChatView(
    activeBlueprint: WidgetBlueprint,
    activeSlot: Int,
    isGenerating: Boolean,
    lastPrompt: String,
    promptInput: String,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onTryAgain: () -> Unit,
    onUpdateSize: (WidgetSize) -> Unit,
    onBlueprintUpdate: (WidgetBlueprint) -> Unit,
    onRefreshLiveMetric: () -> Unit,
    onAddToHomeScreen: () -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val starterChips = remember {
        listOf(
            "🌤️ Live Weather" to "Live weather temperature using Open-Meteo public API",
            "📜 Daily Stoic" to "Marcus Aurelius stoic mindset quote card",
            "⏱️ 25m Focus" to "25-minute Pomodoro study focus timer",
            "✅ Study Tasks" to "4 daily study priority tasks checklist"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header: Back Arrow, Title, Slot Badge, Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = "Widget Studio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Slot $activeSlot Active",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // 2. Chat Conversation Bubbles (Matching Dribbble layout)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // User Prompt Bubble (Dark Pill on Right)
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                color = Color(0xFF1B1A28),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = lastPrompt.ifBlank { "Create an inspiring custom widget" },
                    fontSize = 13.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // AI Response Bubble
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(0.92f)
            ) {
                Text(
                    text = "Here is your custom Material You widget blueprint. You can interact with it below, adjust its size, or pin it to your home screen.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Audio Equalizer Voice Note Player (Screen 3 Reference)
            AudioEqualizerPlayer(
                modifier = Modifier.fillMaxWidth(0.85f),
                initialPlaying = true
            )
        }

        // 3. Center Stage Live Interactive Widget Preview
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    GeminiFloatingOrb(statusText = "Synthesizing widget with Gemini 2.5 Flash...")
                } else {
                    LiveWidgetCard(
                        blueprint = activeBlueprint,
                        onBlueprintUpdate = onBlueprintUpdate,
                        onRefreshLiveMetric = onRefreshLiveMetric,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // 4. Exact 3 Controls Beneath Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Size Pill (2x2 / 4x2)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    listOf(WidgetSize.SIZE_2X2 to "2×2", WidgetSize.SIZE_4X2 to "4×2").forEach { (sz, label) ->
                        val isSelected = activeBlueprint.size == sz
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier.clickable { onUpdateSize(sz) }
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Try Again Pill Button
            OutlinedButton(
                onClick = onTryAgain,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Try again",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Primary Add to Home Screen Pill Button
            Button(
                onClick = onAddToHomeScreen,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Add to Home screen",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 5. Starter Chips Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(starterChips) { (chipLabel, chipPrompt) ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.clickable {
                        onPromptChange(chipPrompt)
                        onSubmitPrompt(chipPrompt)
                    }
                ) {
                    Text(
                        text = chipLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 6. Bottom Prompt Pill Bar (Matching Screen 3)
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = promptInput,
                    onValueChange = onPromptChange,
                    placeholder = {
                        Text(
                            text = "Describe your widget...",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        onSubmitPrompt(promptInput)
                    }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )

                // Token Badge "+ 45"
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFF6E6A),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "+ 45",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Send Button
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable(enabled = !isGenerating) {
                            onSubmitPrompt(promptInput)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Send",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 4. SLOTS MANAGEMENT VIEW
// =============================================================================
@Composable
fun SlotsManagementView(
    activeSlotNum: Int,
    slot1: WidgetBlueprint,
    slot2: WidgetBlueprint,
    slot3: WidgetBlueprint,
    onSelectSlot: (Int) -> Unit,
    onResetSlot: (Int) -> Unit,
    onPinSlot: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Glance Slots",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Each slot powers an independent Android Home Screen widget.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        listOf(
            Triple(1, slot1, activeSlotNum == 1),
            Triple(2, slot2, activeSlotNum == 2),
            Triple(3, slot3, activeSlotNum == 3)
        ).forEach { (sNum, bp, isActive) ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSlot(sNum) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "Slot $sNum ${if (isActive) "• Active" else ""}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onPinSlot(sNum) },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Pin to Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            IconButton(
                                onClick = { onResetSlot(sNum) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Reset",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = bp.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${bp.size.cellsText} • ${bp.archetype.displayName}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// =============================================================================
// 5. SLEEK BOTTOM NAVIGATION BAR (Screen 2 Reference)
// =============================================================================
@Composable
fun BottomNavigationBar(
    currentTab: AppNavTab,
    onTabSelected: (AppNavTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        AppNavTab.HOME to Icons.Default.Home,
                        AppNavTab.STUDIO to Icons.Default.ChatBubbleOutline,
                        AppNavTab.SLOTS to Icons.Default.Bookmark,
                        AppNavTab.SETTINGS to Icons.Default.Person
                    )

                    tabs.forEach { (tab, icon) ->
                        val isSelected = currentTab == tab
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier.clickable { onTabSelected(tab) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 6. GEMINI SETTINGS BOTTOM SHEET
// =============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeminiSettingsBottomSheet(
    currentKey: String,
    onDismiss: () -> Unit,
    onSaveKey: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var keyInput by remember { mutableStateOf(currentKey) }
    var passwordVisible by remember { mutableStateOf(false) }
    var isValidating by remember { mutableStateOf(false) }
    var validationFeedback by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Gemini AI Settings",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Model: gemini-2.5-flash with structured JSON responseSchema",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "Enter your Google AI Studio API key below. Stored securely in Preferences DataStore on device.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            OutlinedTextField(
                value = keyInput,
                onValueChange = {
                    keyInput = it
                    validationFeedback = null
                },
                label = { Text("Gemini API Key") },
                placeholder = { Text("AIzaSy...") },
                singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle visibility"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            validationFeedback?.let { feedback ->
                Text(
                    text = feedback,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (feedback.startsWith("✓")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (keyInput.isBlank()) {
                            validationFeedback = "Please enter an API key first."
                            return@OutlinedButton
                        }
                        isValidating = true
                        validationFeedback = null
                        scope.launch {
                            val res = AiWidgetEngine.validateApiKey(keyInput)
                            isValidating = false
                            validationFeedback = if (res.isSuccess) {
                                "✓ Key validated successfully with Gemini!"
                            } else {
                                "Validation failed: ${res.exceptionOrNull()?.localizedMessage}"
                            }
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isValidating) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Validate Key", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { onSaveKey(keyInput) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Key", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =============================================================================
// LAUNCHER PINNING HELPER
// =============================================================================
private fun pinWidgetToHomeScreen(context: Context, slotNum: Int) {
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val receiverClass = when (slotNum) {
        2 -> Slot2WidgetReceiver::class.java
        3 -> Slot3WidgetReceiver::class.java
        else -> Slot1WidgetReceiver::class.java
    }
    val provider = ComponentName(context, receiverClass)

    if (appWidgetManager.isRequestPinAppWidgetSupported) {
        val success = appWidgetManager.requestPinAppWidget(provider, null, null)
        if (success) {
            Toast.makeText(context, "Pinning Slot $slotNum widget to home screen...", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Launcher rejected pinning request.", Toast.LENGTH_SHORT).show()
        }
    } else {
        Toast.makeText(context, "Touch and hold home screen to add Slot $slotNum widget.", Toast.LENGTH_LONG).show()
    }
}
