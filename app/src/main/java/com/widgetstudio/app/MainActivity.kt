package com.widgetstudio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.widgetstudio.app.ui.screens.BlueprintXmlViewer
import com.widgetstudio.app.ui.screens.CreateMyWidgetScreen
import com.widgetstudio.app.ui.screens.GalleryScreen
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
    CREATE("Create", Icons.Default.AutoAwesome),
    MY_WIDGETS("My Widgets", Icons.Default.Dashboard),
    ANDROID("Android", Icons.Default.Code)
}

@Composable
fun WidgetStudioApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val slot1Blueprint by WidgetStudioDataStore.getSlotBlueprint(context, 1)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_1)

    val slot2Blueprint by WidgetStudioDataStore.getSlotBlueprint(context, 2)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_2)

    val slot3Blueprint by WidgetStudioDataStore.getSlotBlueprint(context, 3)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_SLOT_3)

    val activeSlotNum by WidgetStudioDataStore.getActiveSlot(context)
        .collectAsState(initial = 1)

    val allBlueprints by WidgetStudioDataStore.getAllBlueprints(context)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_BLUEPRINTS)

    val tasks by WidgetStudioDataStore.getTasks(context)
        .collectAsState(initial = WidgetStudioDataStore.DEFAULT_TASKS)

    val timerState by WidgetStudioDataStore.getTimerState(context)
        .collectAsState(initial = FocusTimerState())

    val dashboardState by WidgetStudioDataStore.getDashboardState(context)
        .collectAsState(initial = WidgetStudioDataStore.buildCurrentDashboardState())

    var activeDestination by remember { mutableStateOf(StudioDestination.CREATE) }

    val currentSlotBlueprint = when (activeSlotNum) {
        2 -> slot2Blueprint
        3 -> slot3Blueprint
        else -> slot1Blueprint
    }

    var activeBlueprint by remember(currentSlotBlueprint) {
        mutableStateOf(currentSlotBlueprint)
    }

    // Local in-app timer ticker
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

    androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 840.dp

        if (isTablet) {
            // Samsung Galaxy Tab S10 FE Responsive Navigation Rail
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 20.dp, bottom = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Widget Studio",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                ) {
                    StudioDestination.entries.forEach { dest ->
                        val isSelected = activeDestination == dest
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { activeDestination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.title) },
                            label = {
                                Text(
                                    text = dest.title,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (activeDestination) {
                        StudioDestination.CREATE -> CreateMyWidgetScreen(
                            currentBlueprint = activeBlueprint,
                            allBlueprints = allBlueprints,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onBlueprintChange = { newBp ->
                                activeBlueprint = newBp
                                scope.launch {
                                    WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, newBp)
                                }
                            },
                            onToggleTask = { scope.launch { WidgetStudioDataStore.toggleTask(context, it) } },
                            onToggleTimer = { scope.launch { WidgetStudioDataStore.toggleTimerRunning(context) } },
                            onResetTimer = { scope.launch { WidgetStudioDataStore.resetTimer(context) } },
                            onRefreshDashboard = { WidgetUpdateWorker.enqueueImmediateSync(context) }
                        )

                        StudioDestination.MY_WIDGETS -> GalleryScreen(
                            slot1Blueprint = slot1Blueprint,
                            slot2Blueprint = slot2Blueprint,
                            slot3Blueprint = slot3Blueprint,
                            activeSlotNum = activeSlotNum,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onEditSlot = { slotNum ->
                                scope.launch {
                                    WidgetStudioDataStore.setActiveSlot(context, slotNum)
                                    activeDestination = StudioDestination.CREATE
                                }
                            },
                            onRefreshSlot = { _ ->
                                WidgetUpdateWorker.enqueueImmediateSync(context)
                            },
                            onResetSlot = { slotNum ->
                                scope.launch {
                                    WidgetStudioDataStore.resetSlot(context, slotNum)
                                }
                            },
                            onSelectTemplate = { tmpl ->
                                scope.launch {
                                    WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, tmpl)
                                    activeDestination = StudioDestination.CREATE
                                }
                            },
                            onOpenAiStudio = {
                                activeDestination = StudioDestination.CREATE
                            }
                        )

                        StudioDestination.ANDROID -> BlueprintXmlViewer(
                            blueprint = currentSlotBlueprint,
                            onResetDefaults = {
                                scope.launch {
                                    WidgetStudioDataStore.resetSlot(context, activeSlotNum)
                                }
                            }
                        )
                    }
                }
            }
        } else {
            // Android Phone & Compact Screen (Material 3 Dynamic Surface Bottom Bar)
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        StudioDestination.entries.forEach { dest ->
                            val isSelected = activeDestination == dest
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { activeDestination = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.title) },
                                label = {
                                    Text(
                                        text = dest.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeDestination) {
                        StudioDestination.CREATE -> CreateMyWidgetScreen(
                            currentBlueprint = activeBlueprint,
                            allBlueprints = allBlueprints,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onBlueprintChange = { newBp ->
                                activeBlueprint = newBp
                                scope.launch {
                                    WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, newBp)
                                }
                            },
                            onToggleTask = { scope.launch { WidgetStudioDataStore.toggleTask(context, it) } },
                            onToggleTimer = { scope.launch { WidgetStudioDataStore.toggleTimerRunning(context) } },
                            onResetTimer = { scope.launch { WidgetStudioDataStore.resetTimer(context) } },
                            onRefreshDashboard = { WidgetUpdateWorker.enqueueImmediateSync(context) }
                        )

                        StudioDestination.MY_WIDGETS -> GalleryScreen(
                            slot1Blueprint = slot1Blueprint,
                            slot2Blueprint = slot2Blueprint,
                            slot3Blueprint = slot3Blueprint,
                            activeSlotNum = activeSlotNum,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onEditSlot = { slotNum ->
                                scope.launch {
                                    WidgetStudioDataStore.setActiveSlot(context, slotNum)
                                    activeDestination = StudioDestination.CREATE
                                }
                            },
                            onRefreshSlot = { _ ->
                                WidgetUpdateWorker.enqueueImmediateSync(context)
                            },
                            onResetSlot = { slotNum ->
                                scope.launch {
                                    WidgetStudioDataStore.resetSlot(context, slotNum)
                                }
                            },
                            onSelectTemplate = { tmpl ->
                                scope.launch {
                                    WidgetStudioDataStore.saveSlotBlueprint(context, activeSlotNum, tmpl)
                                    activeDestination = StudioDestination.CREATE
                                }
                            },
                            onOpenAiStudio = {
                                activeDestination = StudioDestination.CREATE
                            }
                        )

                        StudioDestination.ANDROID -> BlueprintXmlViewer(
                            blueprint = currentSlotBlueprint,
                            onResetDefaults = {
                                scope.launch {
                                    WidgetStudioDataStore.resetSlot(context, activeSlotNum)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
