package com.widgetstudio.app.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.widget.Slot1Widget
import com.widgetstudio.app.widget.Slot1WidgetReceiver
import com.widgetstudio.app.widget.Slot2Widget
import com.widgetstudio.app.widget.Slot2WidgetReceiver
import com.widgetstudio.app.widget.Slot3Widget
import com.widgetstudio.app.widget.Slot3WidgetReceiver
import kotlinx.coroutines.launch

// Google Material 3 Organic Scalloped Shape
private val ScallopedFlowerShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseRadius = minOf(cx, cy) * 0.82f
    val amplitude = minOf(cx, cy) * 0.09f
    val lobes = 10
    val points = 180
    for (i in 0 until points) {
        val angle = (i * 2.0 * Math.PI / points)
        val r = baseRadius + amplitude * kotlin.math.cos(lobes * angle).toFloat()
        val x = cx + r * kotlin.math.cos(angle).toFloat()
        val y = cy + r * kotlin.math.sin(angle).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMyWidgetScreen(
    currentBlueprint: WidgetBlueprint,
    allBlueprints: List<WidgetBlueprint>,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onBlueprintChange: (WidgetBlueprint) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRefreshDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }

    val savedApiKey by WidgetStudioDataStore.getGeminiApiKey(context).collectAsState(initial = "")
    var showSettingsSheet by remember { mutableStateOf(false) }

    val activeSlot by WidgetStudioDataStore.getActiveSlot(context).collectAsState(initial = 1)
    val slotBlueprint by WidgetStudioDataStore.getSlotBlueprint(context, activeSlot).collectAsState(initial = currentBlueprint)

    var promptInput by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    val activeBp = slotBlueprint

    val archetypes = remember {
        listOf(
            WidgetArchetype.CHECKLIST,
            WidgetArchetype.TIMER,
            WidgetArchetype.QUOTE,
            WidgetArchetype.DEVICE_STATS,
            WidgetArchetype.COUNTER,
            WidgetArchetype.LIVE_METRIC
        )
    }

    val suggestionChips = listOf(
        "🌤️ Live Weather" to "Live weather temperature in Greater Noida India using Open-Meteo public API with frosted glass style",
        "📜 Stoic Quote" to "Marcus Aurelius stoic mindset quote with warm editorial quote layout",
        "⏱️ 30m Focus" to "30-minute deep study Pomodoro focus timer with tertiary accent",
        "✅ 4 Priorities" to "4 priority study goals checklist for today: Physics PYQs, Organic Revision, Calculus Drill, Mock Test",
        "₿ Bitcoin Price" to "Live Bitcoin price in USD using CoinGecko simple price public API",
        "💧 Water Tracker" to "Daily water hydration counter targeting 8 glasses with interactive plus and minus"
    )

    fun submitPrompt(prompt: String, isVariation: Boolean = false) {
        if (prompt.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Please describe your widget first.") }
            return
        }
        keyboardController?.hide()
        isGenerating = true

        scope.launch {
            try {
                val result = AiWidgetEngine.generateWidget(
                    prompt = prompt,
                    apiKey = savedApiKey,
                    isVariation = isVariation,
                    slot = activeSlot
                )
                val generatedBp = result.blueprint.copy(slot = activeSlot)
                WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, generatedBp)
                onBlueprintChange(generatedBp)
                snackbarHostState.showSnackbar("✨ Gemini 3.5 Flash designed your widget for Slot $activeSlot!")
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

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTabletLandscape = maxWidth >= 840.dp

            if (isTabletLandscape) {
                // Galaxy Tab S10 FE 2-Pane Minimalist Google Layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    // LEFT PANE: Minimalist Google "Create My Widget" Discovery Pane
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        // Top Bar: Slot Selector & Settings
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SlotPillSelector(
                                activeSlot = activeSlot,
                                onSelectSlot = { slotNum ->
                                    scope.launch { WidgetStudioDataStore.setActiveSlot(context, slotNum) }
                                },
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Gemini Settings",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Centered Google Minimalist Hero
                        MinimalistHeroHeader(
                            activeBp = activeBp,
                            slotNum = activeSlot
                        )

                        // "Make these your own" Category Section
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Make these your own",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            ArchetypeCardsGrid(
                                archetypes = archetypes,
                                selectedArchetype = activeBp.archetype,
                                onSelect = { arch ->
                                    val starter = WidgetStudioDataStore.STARTER_TEMPLATES.find { it.archetype == arch }
                                        ?: WidgetStudioDataStore.DEFAULT_SLOT_1
                                    val updated = starter.copy(slot = activeSlot)
                                    scope.launch {
                                        WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, updated)
                                    }
                                    onBlueprintChange(updated)
                                }
                            )
                        }

                        // Suggestion Chips with 20.dp horizontal padding
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(suggestionChips) { (chipLabel, chipPrompt) ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.clickable {
                                        promptInput = chipPrompt
                                        submitPrompt(chipPrompt)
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

                        // Minimalist Pill Prompt Dock
                        PillPromptDock(
                            prompt = promptInput,
                            isGenerating = isGenerating,
                            onPromptChange = { promptInput = it },
                            onSubmit = { submitPrompt(promptInput) }
                        )
                    }

                    // RIGHT PANE: "How's this?" Live Review Stage
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ReviewStageCard(
                            blueprint = activeBp,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            isGenerating = isGenerating,
                            onUpdateBlueprint = { updated ->
                                scope.launch {
                                    WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, updated)
                                }
                                onBlueprintChange(updated)
                            },
                            onTryAnother = {
                                submitPrompt(activeBp.lastPrompt.ifBlank { "A creative widget" }, isVariation = true)
                            },
                            onPinToLauncher = {
                                pinWidgetToHomeScreen(context, activeSlot)
                            },
                            onRefreshLiveMetric = {
                                if (activeBp.apiUrl != null) {
                                    scope.launch {
                                        val freshVal = AiWidgetEngine.fetchLiveApiMetric(activeBp.apiUrl, activeBp.apiJsonPath, activeBp.apiUnit)
                                        if (freshVal != null) {
                                            val updated = activeBp.copy(primaryMetric = freshVal, lastUpdated = "Just now")
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, updated)
                                            onBlueprintChange(updated)
                                            snackbarHostState.showSnackbar("Refreshed live API data: $freshVal")
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            } else {
                // Phone & Compact Portrait Minimalist Flow
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top Bar: Slot Selector & Settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SlotPillSelector(
                            activeSlot = activeSlot,
                            onSelectSlot = { slotNum ->
                                scope.launch { WidgetStudioDataStore.setActiveSlot(context, slotNum) }
                            },
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        IconButton(
                            onClick = { showSettingsSheet = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    // Minimalist Centered Hero matching Google screenshots
                    MinimalistHeroHeader(
                        activeBp = activeBp,
                        slotNum = activeSlot
                    )

                    // Suggestion Chips with 20.dp horizontal content padding
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(suggestionChips) { (chipLabel, chipPrompt) ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                modifier = Modifier.clickable {
                                    promptInput = chipPrompt
                                    submitPrompt(chipPrompt)
                                }
                            ) {
                                Text(
                                    text = chipLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Prompt Dock
                    PillPromptDock(
                        prompt = promptInput,
                        isGenerating = isGenerating,
                        onPromptChange = { promptInput = it },
                        onSubmit = { submitPrompt(promptInput) }
                    )

                    // Archetype Category Grid
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Make these your own",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        ArchetypeCardsGrid(
                            archetypes = archetypes,
                            selectedArchetype = activeBp.archetype,
                            onSelect = { arch ->
                                val starter = WidgetStudioDataStore.STARTER_TEMPLATES.find { it.archetype == arch }
                                    ?: WidgetStudioDataStore.DEFAULT_SLOT_1
                                val updated = starter.copy(slot = activeSlot)
                                scope.launch { WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, updated) }
                                onBlueprintChange(updated)
                            }
                        )
                    }

                    // Review Stage ("How's this?")
                    ReviewStageCard(
                        blueprint = activeBp,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        isGenerating = isGenerating,
                        onUpdateBlueprint = { updated ->
                            scope.launch { WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, updated) }
                            onBlueprintChange(updated)
                        },
                        onTryAnother = {
                            submitPrompt(activeBp.lastPrompt.ifBlank { "A creative widget" }, isVariation = true)
                        },
                        onPinToLauncher = { pinWidgetToHomeScreen(context, activeSlot) },
                        onRefreshLiveMetric = {
                            if (activeBp.apiUrl != null) {
                                scope.launch {
                                    val freshVal = AiWidgetEngine.fetchLiveApiMetric(activeBp.apiUrl, activeBp.apiJsonPath, activeBp.apiUnit)
                                    if (freshVal != null) {
                                        val updated = activeBp.copy(primaryMetric = freshVal, lastUpdated = "Just now")
                                        WidgetStudioDataStore.saveSlotBlueprint(context, activeSlot, updated)
                                        onBlueprintChange(updated)
                                        snackbarHostState.showSnackbar("Refreshed live API data: $freshVal")
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }

        // Material 3 Floating Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
        )

        // Material 3 Settings ModalBottomSheet for Gemini API Key
        if (showSettingsSheet) {
            GeminiSettingsBottomSheet(
                currentKey = savedApiKey,
                onDismiss = { showSettingsSheet = false },
                onSaveKey = { newKey ->
                    scope.launch {
                        WidgetStudioDataStore.saveGeminiApiKey(context, newKey)
                        showSettingsSheet = false
                        snackbarHostState.showSnackbar("Saved Gemini API Key securely.")
                    }
                }
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 1. MINIMALIST GOOGLE HERO HEADER (Directly Inspired by Google "Create My Widget")
// -----------------------------------------------------------------------------
@Composable
private fun MinimalistHeroHeader(
    activeBp: WidgetBlueprint,
    slotNum: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Delicate 4-pointed star icon
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Large clean headline
        Text(
            text = "Create your own\ncustom widget",
            textAlign = TextAlign.Center,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 32.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Muted subtitle
        Text(
            text = "Choose a suggestion, or describe your own",
            textAlign = TextAlign.Center,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Centerpiece Organic Scalloped Flower Badge (Floats freely without heavy outer card)
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(ScallopedFlowerShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Floating clean pill badge in center of flower
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeBp.archetype.iconSymbol,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeBp.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 2. 3-SLOT SELECTOR (Slot 1, Slot 2, Slot 3)
// -----------------------------------------------------------------------------
@Composable
private fun SlotPillSelector(
    activeSlot: Int,
    onSelectSlot: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(1, 2, 3).forEach { slotNum ->
                val isSelected = slotNum == activeSlot
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectSlot(slotNum) }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Slot $slotNum",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. ARCHETYPE CATEGORY CARDS ("Make these your own")
// -----------------------------------------------------------------------------
@Composable
private fun ArchetypeCardsGrid(
    archetypes: List<WidgetArchetype>,
    selectedArchetype: WidgetArchetype,
    onSelect: (WidgetArchetype) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in archetypes.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArchetypeCardItem(
                    archetype = archetypes[i],
                    isSelected = selectedArchetype == archetypes[i],
                    onClick = { onSelect(archetypes[i]) },
                    modifier = Modifier.weight(1f)
                )
                if (i + 1 < archetypes.size) {
                    ArchetypeCardItem(
                        archetype = archetypes[i + 1],
                        isSelected = selectedArchetype == archetypes[i + 1],
                        onClick = { onSelect(archetypes[i + 1]) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchetypeCardItem(
    archetype: WidgetArchetype,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.2.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = archetype.iconSymbol,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = archetype.displayName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = archetype.shortDesc,
                    fontSize = 10.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 4. PILL PROMPT DOCK (Single Clean Material Vector Icon)
// -----------------------------------------------------------------------------
@Composable
private fun PillPromptDock(
    prompt: String,
    isGenerating: Boolean,
    onPromptChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = prompt,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "Describe your widget for Gemini 3.5 Flash...",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .clickable(enabled = !isGenerating) { onSubmit() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Generate",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 5. "HOW'S THIS?" REVIEW STAGE CARD + QUICK CUSTOMIZERS + PIN CTA
// -----------------------------------------------------------------------------
@Composable
private fun ReviewStageCard(
    blueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    isGenerating: Boolean,
    onUpdateBlueprint: (WidgetBlueprint) -> Unit,
    onTryAnother: () -> Unit,
    onPinToLauncher: () -> Unit,
    onRefreshLiveMetric: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stage Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "How's this?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Add your widget now, or keep making changes",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Slot ${blueprint.slot} · ${blueprint.size.cellsText}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Simulated Wallpaper Stage (so frosted glass stands out)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            radius = 900f
                        )
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    PulsingShimmerLoading()
                } else {
                    LiveWidgetCard(
                        blueprint = blueprint,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        onBlueprintUpdate = onUpdateBlueprint,
                        onRefreshLiveMetric = onRefreshLiveMetric,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Style Customizer Row: Size (2x2/4x2), Surface (Solid/Glass), Tone, Try Another
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Size Toggle
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        listOf(WidgetSize.SIZE_2X2 to "2×2", WidgetSize.SIZE_4X2 to "4×2").forEach { (sz, label) ->
                            val selected = blueprint.size == sz
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier.clickable { onUpdateBlueprint(blueprint.copy(size = sz)) }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Surface Style Toggle
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        listOf("SOLID" to "Solid", "GLASS" to "Glass").forEach { (styleKey, label) ->
                            val selected = blueprint.surfaceStyle.equals(styleKey, ignoreCase = true)
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier.clickable { onUpdateBlueprint(blueprint.copy(surfaceStyle = styleKey)) }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Accent Tone Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tones = listOf(
                        "PRIMARY" to MaterialTheme.colorScheme.primary,
                        "SECONDARY" to MaterialTheme.colorScheme.secondary,
                        "TERTIARY" to MaterialTheme.colorScheme.tertiary,
                        "ERROR" to MaterialTheme.colorScheme.error
                    )
                    tones.forEach { (toneKey, toneColor) ->
                        val isSelected = blueprint.accentTone.equals(toneKey, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(toneColor)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateBlueprint(blueprint.copy(accentTone = toneKey)) }
                        )
                    }
                }

                // "Try Another" Variation Button
                OutlinedButton(
                    onClick = onTryAnother,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Try Another", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Full-Pill CTA: + Add to Home screen
            Button(
                onClick = onPinToLauncher,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add to Home screen (Slot ${blueprint.slot})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 6. SHIMMER LOADING PLACEHOLDER
// -----------------------------------------------------------------------------
@Composable
private fun PulsingShimmerLoading() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = alpha),
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Gemini 3.5 Flash is designing your widget...",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 7. GEMINI AI SETTINGS MODAL BOTTOM SHEET
// -----------------------------------------------------------------------------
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
                        text = "Gemini 3.5 Flash Settings",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Model: gemini-3.5-flash with structured JSON responseSchema",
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
                text = "Enter your Google AI Studio API key below. The key is encrypted locally in Android Preferences DataStore and used exclusively for generating custom widget blueprints.",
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
                                "✓ Key validated successfully with Gemini 3.5 Flash!"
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

// -----------------------------------------------------------------------------
// 8. LAUNCHER PINNING HELPER
// -----------------------------------------------------------------------------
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
        Toast.makeText(context, "Launcher does not support automated widget pinning. Long press home screen to place Slot $slotNum.", Toast.LENGTH_LONG).show()
    }
}
