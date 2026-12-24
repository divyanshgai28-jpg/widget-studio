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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

// Material 3 Organic Scalloped Shape
private val ScallopedFlowerShape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseRadius = minOf(cx, cy) * 0.80f
    val amplitude = minOf(cx, cy) * 0.08f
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

    // Synchronize local active blueprint with slot blueprint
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
        "🌤️ Noida Weather" to "Live weather temperature in Greater Noida India using Open-Meteo public API with frosted glass style",
        "📜 Stoic Quote" to "Marcus Aurelius stoic mindset quote with warm editorial quote layout",
        "⏱️ 30m Focus" to "30-minute deep study Pomodoro focus timer with tertiary accent",
        "✅ 4 Study Goals" to "4 priority study goals checklist for today: Physics PYQs, Organic Revision, Calculus Drill, Mock Test",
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
                snackbarHostState.showSnackbar("✨ Gemini 2.5 Flash designed your widget for Slot $activeSlot!")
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
                // Galaxy Tab S10 FE 2-Pane Layout (50% Discovery / 50% Live Stage)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // LEFT PANE: Scalloped Hero, 3-Slot Selector, Archetypes & Prompt Dock
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            // Top Bar: Header & Settings Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Create your own custom widget",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Gemini 2.5 Flash • Tablet Studio",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { showSettingsSheet = true },
                                    modifier = Modifier
                                        .size(40.dp)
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

                            Spacer(modifier = Modifier.height(16.dp))

                            // 3-Slot Pill Selector (Slot 1, Slot 2, Slot 3)
                            SlotPillSelector(
                                activeSlot = activeSlot,
                                onSelectSlot = { slotNum ->
                                    scope.launch {
                                        WidgetStudioDataStore.setActiveSlot(context, slotNum)
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Scalloped Hero Badge
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                ScallopedActiveBadge(blueprint = activeBp)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Archetype Selector Cards ("Make these your own")
                            Text(
                                text = "Make these your own",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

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

                            Spacer(modifier = Modifier.height(16.dp))

                            // Prompt Suggestions with Horizontal Content Padding (20.dp) so edge never clips
                            Text(
                                text = "Try a live prompt",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(suggestionChips) { (chipLabel, chipPrompt) ->
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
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
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Pill Prompt Dock
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            PillPromptDock(
                                prompt = promptInput,
                                isGenerating = isGenerating,
                                onPromptChange = { promptInput = it },
                                onSubmit = { submitPrompt(promptInput) }
                            )
                        }
                    }

                    // RIGHT PANE: "How's this?" Interactive Review Stage + Customizer + Pin Button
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
                // Phone & Compact Portrait Stream
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Create your own custom widget",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pick an archetype or describe anything",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showSettingsSheet = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3-Slot Selector
                    SlotPillSelector(
                        activeSlot = activeSlot,
                        onSelectSlot = { slotNum ->
                            scope.launch { WidgetStudioDataStore.setActiveSlot(context, slotNum) }
                        }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ScallopedActiveBadge(blueprint = activeBp)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Suggestion Chips with 20.dp horizontal padding
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(suggestionChips) { (chipLabel, chipPrompt) ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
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

                    Spacer(modifier = Modifier.height(14.dp))

                    // Prompt Dock
                    PillPromptDock(
                        prompt = promptInput,
                        isGenerating = isGenerating,
                        onPromptChange = { promptInput = it },
                        onSubmit = { submitPrompt(promptInput) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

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
// 3-SLOT SELECTOR (Slot 1, Slot 2, Slot 3)
// -----------------------------------------------------------------------------
@Composable
private fun SlotPillSelector(
    activeSlot: Int,
    onSelectSlot: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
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
                        modifier = Modifier.padding(vertical = 8.dp),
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
// SCALLOPED ACTIVE BADGE (High-Contrast Material 3 Expressive Container)
// -----------------------------------------------------------------------------
@Composable
private fun ScallopedActiveBadge(blueprint: WidgetBlueprint) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(ScallopedFlowerShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = blueprint.archetype.iconSymbol,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = blueprint.size.cellsText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = blueprint.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = blueprint.subtitle.ifBlank { blueprint.archetype.displayName },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Slot ${blueprint.slot} · ${blueprint.size.cellsText} · ${blueprint.surfaceStyle}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// ARCHETYPE CARDS GRID ("Make these your own" with onPrimaryContainer contrast)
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
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.5.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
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
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh),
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
// PILL PROMPT DOCK (Single Clean Material Vector Icon, Never Double Sparkle)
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
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = prompt,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "Describe your widget for Gemini 2.5 Flash...",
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
                    .size(42.dp)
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
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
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
// "HOW'S THIS?" REVIEW STAGE CARD + STYLE CUSTOMIZER + PIN CTA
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
                        text = "Add your widget now, or customize style & tone",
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
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                            )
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

                // Tone Selector Dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        "PRIMARY" to MaterialTheme.colorScheme.primary,
                        "SECONDARY" to MaterialTheme.colorScheme.secondary,
                        "TERTIARY" to MaterialTheme.colorScheme.tertiary,
                        "ERROR" to MaterialTheme.colorScheme.error
                    ).forEach { (toneKey, color) ->
                        val selected = blueprint.accentTone.equals(toneKey, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    if (selected) 2.dp else 0.dp,
                                    MaterialTheme.colorScheme.onSurface,
                                    CircleShape
                                )
                                .clickable { onUpdateBlueprint(blueprint.copy(accentTone = toneKey)) }
                        )
                    }
                }

                // Try Another Button
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.clickable { onTryAnother() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Try Another",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full-Width CTA: Add to Home Screen (Slot X)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clickable { onPinToLauncher() }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add to Home screen (Slot ${blueprint.slot})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SHIMMER LOADING STATE
// -----------------------------------------------------------------------------
@Composable
private fun PulsingShimmerLoading() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .scale(alpha)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Gemini 2.5 Flash is designing your widget...",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// -----------------------------------------------------------------------------
// GEMINI SETTINGS MODAL BOTTOM SHEET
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
    var isSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Gemini AI Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Model: gemini-2.5-flash with structured JSON responseSchema",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Google AI Studio API Key",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Stored privately in local Android Preferences DataStore. Required for real-time widget generation.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = keyInput,
                onValueChange = {
                    keyInput = it
                    validationFeedback = null
                },
                singleLine = true,
                placeholder = { Text("AIzaSy...") },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle key visibility"
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (validationFeedback != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = validationFeedback!!,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Test Key Button
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(enabled = !isValidating && keyInput.isNotBlank()) {
                            isValidating = true
                            validationFeedback = null
                            scope.launch {
                                val res = AiWidgetEngine.validateApiKey(keyInput)
                                isValidating = false
                                if (res.isSuccess) {
                                    isSuccess = true
                                    validationFeedback = "✓ Key validated successfully with Gemini 2.5 Flash!"
                                } else {
                                    isSuccess = false
                                    validationFeedback = "✕ Error: ${res.exceptionOrNull()?.message}"
                                }
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isValidating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Test Key", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                // Save Key Button
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .clickable { onSaveKey(keyInput) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Save Key", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// -----------------------------------------------------------------------------
// LAUNCHER PINNING HELPER
// -----------------------------------------------------------------------------
private fun pinWidgetToHomeScreen(context: Context, slotNum: Int) {
    val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
    if (appWidgetManager == null || !appWidgetManager.isRequestPinAppWidgetSupported) {
        Toast.makeText(context, "Launcher pinning not supported by your launcher.", Toast.LENGTH_SHORT).show()
        return
    }

    val receiverClass = when (slotNum) {
        2 -> Slot2WidgetReceiver::class.java
        3 -> Slot3WidgetReceiver::class.java
        else -> Slot1WidgetReceiver::class.java
    }

    val provider = ComponentName(context, receiverClass)
    appWidgetManager.requestPinAppWidget(provider, null, null)
    Toast.makeText(context, "Pinned Slot $slotNum to Home screen!", Toast.LENGTH_SHORT).show()
}
