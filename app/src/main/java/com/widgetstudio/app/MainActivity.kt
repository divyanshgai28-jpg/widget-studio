package com.widgetstudio.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.screens.AiStudioScreen
import com.widgetstudio.app.ui.screens.BlueprintXmlViewer
import com.widgetstudio.app.ui.screens.EditorScreen
import com.widgetstudio.app.ui.screens.GalleryScreen
import com.widgetstudio.app.ui.screens.HomeGridSimulatorScreen
import com.widgetstudio.app.ui.screens.pinWidgetToHomeScreen
import com.widgetstudio.app.ui.theme.WidgetStudioTheme
import com.widgetstudio.app.worker.WidgetUpdateWorker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule periodic background update worker
        WidgetUpdateWorker.schedulePeriodicSync(this)

        setContent {
            WidgetStudioTheme {
                WidgetStudioApp()
            }
        }
    }
}

enum class StudioDestination(val title: String, val icon: ImageVector) {
    GALLERY("Gallery", Icons.Default.Dashboard),
    AI_STUDIO("AI Studio", Icons.Default.AutoAwesome),
    EDITOR("Editor", Icons.Default.Edit),
    SIMULATOR("Home Grid", Icons.Default.PushPin),
    BLUEPRINT("Blueprint", Icons.Default.Code)
}

@Composable
fun WidgetStudioApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentBlueprint by WidgetStudioDataStore.getSelectedBlueprint(context)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_BLUEPRINTS[0])

    val allBlueprints by WidgetStudioDataStore.getAllBlueprints(context)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_BLUEPRINTS)

    val tasks by WidgetStudioDataStore.getTasks(context)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_TASKS)

    val timerState by WidgetStudioDataStore.getTimerState(context)
        .collectAsState(initial = FocusTimerState())

    val dashboardState by WidgetStudioDataStore.getDashboardState(context)
        .collectAsState(initial = WidgetStudioDataStore.buildCurrentDashboardState())

    var activeDestination by remember { mutableStateOf(StudioDestination.GALLERY) }
    var activeBlueprint by remember { mutableStateOf(currentBlueprint) }

    // Keep activeBlueprint synchronized when currentBlueprint changes initially
    LaunchedEffect(currentBlueprint) {
        activeBlueprint = currentBlueprint
    }

    // Local in-app timer ticker when isRunning is true
    LaunchedEffect(timerState.isRunning) {
        while (timerState.isRunning && timerState.remainingSeconds > 0) {
            delay(1000L)
            val nextSec = timerState.remainingSeconds - 1
            WidgetStudioDataStore.saveTimerState(
                context,
                timerState.copy(
                    remainingSeconds = nextSec,
                    isRunning = nextSec > 0
                )
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 720.dp

        if (isTablet) {
            // Responsive Tablet Layout for Galaxy Tab S10 FE (Navigation Rail + Content + Persistent Preview)
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "WS",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                ) {
                    StudioDestination.entries.forEach { dest ->
                        NavigationRailItem(
                            selected = activeDestination == dest,
                            onClick = { activeDestination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.title) },
                            label = { Text(dest.title, fontSize = 11.sp) }
                        )
                    }
                }

                // Two-pane main layout
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Main Work Area (60% width)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1.3f)
                            .fillMaxHeight()
                    ) {
                        WorkAreaContent(
                            destination = activeDestination,
                            blueprint = activeBlueprint,
                            allBlueprints = allBlueprints,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onBlueprintChange = { activeBlueprint = it },
                            onSelectTemplate = {
                                activeBlueprint = it
                                activeDestination = StudioDestination.EDITOR
                            },
                            onNavigateTo = { activeDestination = it },
                            onToggleTask = { scope.launch { WidgetStudioDataStore.toggleTask(context, it) } },
                            onToggleTimer = { scope.launch { WidgetStudioDataStore.toggleTimerRunning(context) } },
                            onResetTimer = { scope.launch { WidgetStudioDataStore.resetTimer(context) } },
                            onRefreshDashboard = { WidgetUpdateWorker.enqueueImmediateSync(context) },
                            onSave = {
                                scope.launch {
                                    WidgetStudioDataStore.saveSelectedBlueprint(context, activeBlueprint)
                                    Toast.makeText(context, "Blueprint Saved to DataStore!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onResetDefaults = {
                                scope.launch {
                                    activeBlueprint = WidgetStudioDataStore.DEFAULT_BLUEPRINTS[0]
                                    WidgetStudioDataStore.saveSelectedBlueprint(context, activeBlueprint)
                                    Toast.makeText(context, "Reset to default blueprint.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }

                    // Right Tablet Inspector & Quick Launcher Pin Pane (40% width)
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Galaxy Tab Quick View",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Inspect live interactive widget behavior before pinning.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                ) {
                                    LiveWidgetCard(
                                        blueprint = activeBlueprint,
                                        tasks = tasks,
                                        timerState = timerState,
                                        dashboardState = dashboardState,
                                        onToggleTask = { scope.launch { WidgetStudioDataStore.toggleTask(context, it) } },
                                        onToggleTimer = { scope.launch { WidgetStudioDataStore.toggleTimerRunning(context) } },
                                        onResetTimer = { scope.launch { WidgetStudioDataStore.resetTimer(context) } },
                                        onRefreshDashboard = { WidgetUpdateWorker.enqueueImmediateSync(context) },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            // Pin Button
                            androidx.compose.material3.Button(
                                onClick = { pinWidgetToHomeScreen(context, activeBlueprint) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Add to Home Screen")
                            }
                        }
                    }
                }
            }
        } else {
            // Phone / Compact Layout (Bottom Navigation Bar)
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        StudioDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = activeDestination == dest,
                                onClick = { activeDestination = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.title) },
                                label = { Text(dest.title, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    WorkAreaContent(
                        destination = activeDestination,
                        blueprint = activeBlueprint,
                        allBlueprints = allBlueprints,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        onBlueprintChange = { activeBlueprint = it },
                        onSelectTemplate = {
                            activeBlueprint = it
                            activeDestination = StudioDestination.EDITOR
                        },
                        onNavigateTo = { activeDestination = it },
                        onToggleTask = { scope.launch { WidgetStudioDataStore.toggleTask(context, it) } },
                        onToggleTimer = { scope.launch { WidgetStudioDataStore.toggleTimerRunning(context) } },
                        onResetTimer = { scope.launch { WidgetStudioDataStore.resetTimer(context) } },
                        onRefreshDashboard = { WidgetUpdateWorker.enqueueImmediateSync(context) },
                        onSave = {
                            scope.launch {
                                WidgetStudioDataStore.saveSelectedBlueprint(context, activeBlueprint)
                                Toast.makeText(context, "Blueprint Saved to DataStore!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onResetDefaults = {
                            scope.launch {
                                activeBlueprint = WidgetStudioDataStore.DEFAULT_BLUEPRINTS[0]
                                WidgetStudioDataStore.saveSelectedBlueprint(context, activeBlueprint)
                                Toast.makeText(context, "Reset to default blueprint.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkAreaContent(
    destination: StudioDestination,
    blueprint: WidgetBlueprint,
    allBlueprints: List<WidgetBlueprint>,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onBlueprintChange: (WidgetBlueprint) -> Unit,
    onSelectTemplate: (WidgetBlueprint) -> Unit,
    onNavigateTo: (StudioDestination) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRefreshDashboard: () -> Unit,
    onSave: () -> Unit,
    onResetDefaults: () -> Unit
) {
    when (destination) {
        StudioDestination.GALLERY -> GalleryScreen(
            blueprints = allBlueprints,
            tasks = tasks,
            timerState = timerState,
            dashboardState = dashboardState,
            onSelectBlueprint = onSelectTemplate,
            onOpenAiStudio = { onNavigateTo(StudioDestination.AI_STUDIO) }
        )
        StudioDestination.AI_STUDIO -> AiStudioScreen(
            currentBlueprint = blueprint,
            tasks = tasks,
            timerState = timerState,
            dashboardState = dashboardState,
            onBlueprintGenerated = onBlueprintChange,
            onOpenInEditor = { generated ->
                onBlueprintChange(generated)
                onNavigateTo(StudioDestination.EDITOR)
            },
            onToggleTask = onToggleTask,
            onToggleTimer = onToggleTimer,
            onResetTimer = onResetTimer,
            onRefreshDashboard = onRefreshDashboard
        )
        StudioDestination.EDITOR -> EditorScreen(
            blueprint = blueprint,
            tasks = tasks,
            timerState = timerState,
            dashboardState = dashboardState,
            onBlueprintChange = onBlueprintChange,
            onToggleTask = onToggleTask,
            onToggleTimer = onToggleTimer,
            onResetTimer = onResetTimer,
            onRefreshDashboard = onRefreshDashboard,
            onSave = onSave
        )
        StudioDestination.SIMULATOR -> HomeGridSimulatorScreen(
            currentBlueprint = blueprint,
            tasks = tasks,
            timerState = timerState,
            dashboardState = dashboardState,
            onToggleTask = onToggleTask,
            onToggleTimer = onToggleTimer,
            onResetTimer = onResetTimer,
            onRefreshDashboard = onRefreshDashboard
        )
        StudioDestination.BLUEPRINT -> BlueprintXmlViewer(
            blueprint = blueprint,
            onResetDefaults = onResetDefaults
        )
    }
}
