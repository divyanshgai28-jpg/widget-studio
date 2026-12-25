package com.widgetstudio.app

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.theme.WidgetStudioTheme
import com.widgetstudio.app.widget.Slot1Widget
import com.widgetstudio.app.widget.Slot1WidgetReceiver
import com.widgetstudio.app.widget.Slot2Widget
import com.widgetstudio.app.widget.Slot2WidgetReceiver
import com.widgetstudio.app.widget.Slot3Widget
import com.widgetstudio.app.widget.Slot3WidgetReceiver
import com.widgetstudio.app.worker.WidgetUpdateWorker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Periodic background worker for system stats & telemetry
        WidgetUpdateWorker.schedulePeriodicSync(this)

        setContent {
            WidgetStudioTheme {
                WidgetStudioMainScreen()
            }
        }
    }
}

/**
 * Clean, single-screen experience modeled after Google's official "Create My Widget".
 * Features generous whitespace, centered 640.dp tablet constraint, and 100% solid Material You tokens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetStudioMainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }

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

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showMyWidgetsSheet by remember { mutableStateOf(false) }

    // 4 Short Starter Prompt Chips
    val starterChips = remember {
        listOf(
            "🌤️ Live Weather" to "Live weather temperature using Open-Meteo public API",
            "📜 Daily Stoic" to "Marcus Aurelius stoic mindset quote card",
            "⏱️ 25m Focus" to "25-minute Pomodoro study focus timer",
            "✅ Study Tasks" to "4 daily study priority tasks checklist"
        )
    }

    fun submitPrompt(prompt: String, isVariation: Boolean = false) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Please describe your widget first.") }
            return
        }
        keyboardController?.hide()
        isGenerating = true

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
                snackbarHostState.showSnackbar("Designed your widget for Slot $activeSlotNum!")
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

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            // Centered Tablet-Friendly Column (Max Width 640.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // =============================================================
                // 1. TOP BAR
                // =============================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Widget Studio",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "My Widgets" pill button
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.clickable { showMyWidgetsSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "My Widgets",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Settings Icon Button
                        IconButton(
                            onClick = { showSettingsSheet = true },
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
                }

                // =============================================================
                // 2. CENTER STAGE: LIVE PREVIEW IN ROUNDED 28.DP CARD
                // =============================================================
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
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Designing your widget with Gemini...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LiveWidgetCard(
                                blueprint = activeBlueprint,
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
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // =============================================================
                // 3. EXACTLY 3 SIMPLE CONTROLS BENEATH THE PREVIEW
                // =============================================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Control 1: Compact Size Pill (2x2 / 4x2)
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
                                    modifier = Modifier.clickable {
                                        activeBlueprint = activeBlueprint.copy(size = sz)
                                        scope.launch {
                                            WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, activeBlueprint)
                                        }
                                    }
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

                    // Control 2: Try Again Button (Re-prompts Gemini)
                    OutlinedButton(
                        onClick = {
                            val prompt = activeBlueprint.lastPrompt.ifBlank { "Create an inspiring widget" }
                            submitPrompt(prompt, isVariation = true)
                        },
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

                    // Control 3: One Primary Pill Button: + Add to Home screen
                    Button(
                        onClick = {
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

                Spacer(modifier = Modifier.height(10.dp))

                // =============================================================
                // 4. BOTTOM INPUT AREA: 4 PROMPT CHIPS + SINGLE PROMPT PILL
                // =============================================================
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row of 4 short starter prompt chips (Horizontal content padding 20.dp so nothing clips)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(starterChips) { (chipLabel, chipPrompt) ->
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

                    // Single Pill-Shaped Prompt Input ("Describe your widget...") with send button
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
                                onValueChange = { promptInput = it },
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
                                    submitPrompt(promptInput)
                                }),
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
                                    .size(38.dp)
                                    .clickable(enabled = !isGenerating) {
                                        submitPrompt(promptInput)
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
        }

        // =====================================================================
        // 5. "MY WIDGETS" BOTTOM SHEET (SLOTS 1, 2, 3 MANAGEMENT)
        // =====================================================================
        if (showMyWidgetsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMyWidgetsSheet = false },
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Widgets (Glance Slots)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { showMyWidgetsSheet = false }) {
                            Icon(Icons.Default.Check, contentDescription = "Close")
                        }
                    }

                    // Slots 1, 2, 3 Cards
                    listOf(
                        Triple(1, slot1Blueprint, activeSlotNum == 1),
                        Triple(2, slot2Blueprint, activeSlotNum == 2),
                        Triple(3, slot3Blueprint, activeSlotNum == 3)
                    ).forEach { (sNum, bp, isActive) ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (isActive) 2.dp else 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch {
                                        WidgetStudioDataStore.setActiveSlot(context, sNum)
                                        showMyWidgetsSheet = false
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = "Slot $sNum",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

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
                                            text = "${bp.size.cellsText} • ${bp.archetype.name.replace("_", " ")}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                WidgetStudioDataStore.resetSlot(context, sNum)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = "Reset",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 6. GEMINI SETTINGS BOTTOM SHEET
        // =====================================================================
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
// GEMINI SETTINGS BOTTOM SHEET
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

// -----------------------------------------------------------------------------
// LAUNCHER PINNING HELPER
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
        Toast.makeText(context, "Touch and hold home screen to add Slot $slotNum widget.", Toast.LENGTH_LONG).show()
    }
}
