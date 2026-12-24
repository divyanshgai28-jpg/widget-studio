package com.widgetstudio.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.ai.AiWidgetResult
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.worker.WidgetUpdateWorker
import kotlinx.coroutines.launch

@Composable
fun AiStudioScreen(
    currentBlueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onBlueprintGenerated: (WidgetBlueprint) -> Unit,
    onOpenInEditor: (WidgetBlueprint) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRefreshDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var promptText by remember {
        mutableStateOf("Create a 4x2 frosted glass widget called 'Hydration Hero' with 4 glasses of water tasks and mint emerald theme")
    }
    var isGenerating by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf<AiWidgetResult?>(null) }
    var showApiKeyDialog by remember { mutableStateOf(false) }

    val savedApiKey by WidgetStudioDataStore.getGeminiApiKey(context).collectAsState(initial = "")
    var useGeminiCloud by remember { mutableStateOf(false) }

    val inspirationPrompts = listOf(
        "💧 Hydration Hero" to "Create a 4x2 frosted glass widget called 'Hydration Hero' with 4 glasses of water tasks in mint emerald theme",
        "🧘 Stoic Wisdom" to "A 2x2 sunset amber quote widget with Marcus Aurelius stoic mindset saying and rounded corners",
        "⏱️ Deep Focus" to "A 2x2 violet neon focus timer for 45 minutes study session with flow state subtitle",
        "🏋️ Daily Workout" to "A 4x2 frosted glass workout planner with Bench Press, Barbell Squats, and Protein Shake",
        "⚡ Cyber Matrix" to "A 4x2 midnight slate cyber dashboard showing system battery, storage and performance stats",
        "☕ Coffee & Code" to "A 2x2 compact focus widget with 50 minutes deep coding interval and hacker motto"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Hero Header
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Create My Widget with AI",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Describe your dream widget in plain English. The AI will write the text, tasks, timer, and design it live.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Prompt Input Area
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "What kind of widget would you like to create?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    placeholder = {
                        Text(
                            text = "e.g. A 4x2 frosted glass widget called 'Hydration Hero' with 4 glasses of water tasks in emerald mint...",
                            fontSize = 13.sp
                        )
                    },
                    trailingIcon = {
                        if (promptText.isNotBlank()) {
                            IconButton(onClick = { promptText = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Prompt Inspiration Chips
                Text(
                    text = "Quick Inspiration Chips (Tap to fill):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    inspirationPrompts.forEach { (label, prompt) ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.clickable {
                                promptText = prompt
                            }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Engine mode & Gemini Key Options
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = !useGeminiCloud,
                            onClick = { useGeminiCloud = false },
                            label = { Text("Built-in Neural (Fast & Offline)", fontSize = 11.sp) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = useGeminiCloud,
                            onClick = { useGeminiCloud = true },
                            label = { Text("Gemini Cloud LLM", fontSize = 11.sp) }
                        )
                    }

                    if (useGeminiCloud) {
                        OutlinedButton(
                            onClick = { showApiKeyDialog = true },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (savedApiKey.isNotBlank()) "Key Saved" else "Set API Key",
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Button: Generate
                Button(
                    onClick = {
                        if (promptText.isBlank()) return@Button
                        isGenerating = true
                        scope.launch {
                            try {
                                val keyToUse = if (useGeminiCloud) savedApiKey.ifBlank { null } else null
                                val result = AiWidgetEngine.generateWidget(promptText, keyToUse)
                                aiResult = result
                                onBlueprintGenerated(result.blueprint)

                                // Persist automatically to DataStore and update active widgets
                                WidgetStudioDataStore.addAndSelectBlueprint(context, result.blueprint)
                                result.tasks?.let { WidgetStudioDataStore.saveTasks(context, it) }
                                result.timerState?.let { WidgetStudioDataStore.saveTimerState(context, it) }
                                WidgetUpdateWorker.enqueueImmediateSync(context)

                                Toast.makeText(context, "AI Widget Created and Saved!", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Generation error: ${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                isGenerating = false
                            }
                        }
                    },
                    enabled = !isGenerating && promptText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("AI is writing and designing your widget...", fontSize = 14.sp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("✨ Generate My Widget", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // AI Generation Output & Live Preview
        AnimatedVisibility(
            visible = aiResult != null,
            enter = fadeIn() + slideInVertically()
        ) {
            aiResult?.let { result ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    // AI Thought Explanation Card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI Architect Summary • ${result.engineUsed}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = result.explanation,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Live Interactive Widget Preview",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "This widget is running live with the exact copy and items written by AI.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Interactive Card
                    val previewTasks = result.tasks ?: tasks
                    val previewTimer = result.timerState ?: timerState

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    ) {
                        LiveWidgetCard(
                            blueprint = result.blueprint,
                            tasks = previewTasks,
                            timerState = previewTimer,
                            dashboardState = dashboardState,
                            onToggleTask = onToggleTask,
                            onToggleTimer = onToggleTimer,
                            onResetTimer = onResetTimer,
                            onRefreshDashboard = onRefreshDashboard,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                pinWidgetToHomeScreen(context, result.blueprint)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pin to Launcher", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                onOpenInEditor(result.blueprint)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit in Studio", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Gemini API Key Input Dialog
    if (showApiKeyDialog) {
        var tempKey by remember { mutableStateOf(savedApiKey) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showApiKeyDialog = false },
            title = { Text("Google Gemini API Key", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "Enter your Google Gemini API key to use cloud LLM generation. If left blank, Widget Studio automatically uses its built-in neural synthesis engine.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        placeholder = { Text("AIzaSy...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            WidgetStudioDataStore.saveGeminiApiKey(context, tempKey)
                            showApiKeyDialog = false
                            Toast.makeText(context, "API Key Saved", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save Key")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showApiKeyDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
