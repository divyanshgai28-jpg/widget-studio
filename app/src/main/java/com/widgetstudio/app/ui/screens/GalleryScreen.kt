package com.widgetstudio.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.ui.components.LiveWidgetCard
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    slot1Blueprint: WidgetBlueprint,
    slot2Blueprint: WidgetBlueprint,
    slot3Blueprint: WidgetBlueprint,
    activeSlotNum: Int,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onEditSlot: (Int) -> Unit,
    onRefreshSlot: (Int) -> Unit,
    onResetSlot: (Int) -> Unit,
    onSelectTemplate: (WidgetBlueprint) -> Unit,
    onOpenAiStudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Live Clock & Date for the One UI Home Grid
    var timeString by remember {
        mutableStateOf(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
    }
    var dateString by remember {
        mutableStateOf(SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date()))
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(10_000L)
            val now = Date()
            timeString = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            dateString = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // =====================================================================
        // 1. LIVE INTERACTIVE SAMSUNG ONE UI TABLET HOME SCREEN SIMULATOR
        // =====================================================================
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            radius = 1100f
                        )
                    )
                    .border(
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        RoundedCornerShape(32.dp)
                    )
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header: Live Clock & Date + "Ask AI" Button (Single Vector Icon)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = timeString,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = (-1).sp
                            )
                            Text(
                                text = "$dateString • One UI Tablet Home",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = onOpenAiStudio,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ask AI",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Live Interactive Widgets Placed on the Tablet Wallpaper
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Slot 1 (Default: Checklist / Daily Priorities)
                        HomeSlotItem(
                            slotNum = 1,
                            blueprint = slot1Blueprint,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onEdit = { onEditSlot(1) }
                        )

                        // Slot 2 & Slot 3 Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                HomeSlotItem(
                                    slotNum = 2,
                                    blueprint = slot2Blueprint,
                                    tasks = tasks,
                                    timerState = timerState,
                                    dashboardState = dashboardState,
                                    onEdit = { onEditSlot(2) }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                HomeSlotItem(
                                    slotNum = 3,
                                    blueprint = slot3Blueprint,
                                    tasks = tasks,
                                    timerState = timerState,
                                    dashboardState = dashboardState,
                                    onEdit = { onEditSlot(3) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 2. YOUR ACTIVE SLOTS (SLOT 1, SLOT 2, SLOT 3 MANAGEMENT)
        // =====================================================================
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Your Active Slots",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Synced to Android DataStore & Glance Launcher Receivers",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3 Active Slot Cards
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActiveSlotManagementCard(
                        slotNum = 1,
                        blueprint = slot1Blueprint,
                        isActive = activeSlotNum == 1,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        onEdit = { onEditSlot(1) },
                        onRefresh = { onRefreshSlot(1) },
                        onReset = { onResetSlot(1) }
                    )

                    ActiveSlotManagementCard(
                        slotNum = 2,
                        blueprint = slot2Blueprint,
                        isActive = activeSlotNum == 2,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        onEdit = { onEditSlot(2) },
                        onRefresh = { onRefreshSlot(2) },
                        onReset = { onResetSlot(2) }
                    )

                    ActiveSlotManagementCard(
                        slotNum = 3,
                        blueprint = slot3Blueprint,
                        isActive = activeSlotNum == 3,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        onEdit = { onEditSlot(3) },
                        onRefresh = { onRefreshSlot(3) },
                        onReset = { onResetSlot(3) }
                    )
                }
            }
        }

        // =====================================================================
        // 3. FEATURED STARTER TEMPLATES (2-COLUMN GRID)
        // =====================================================================
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Featured Starter Templates",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to load into your active slot (Slot $activeSlotNum)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2-column grid of templates
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val templates = WidgetStudioDataStore.STARTER_TEMPLATES
                    val pairs = templates.chunked(2)
                    for (pair in pairs) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            for (tmpl in pair) {
                                Box(modifier = Modifier.weight(1f)) {
                                    StarterTemplateCard(
                                        blueprint = tmpl,
                                        tasks = tasks,
                                        timerState = timerState,
                                        dashboardState = dashboardState,
                                        onLoad = { onSelectTemplate(tmpl) }
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// SUB-COMPONENTS
// =============================================================================

@Composable
private fun HomeSlotItem(
    slotNum: Int,
    blueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onEdit: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(blueprint.cornerRadiusDp.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (blueprint.size == WidgetSize.SIZE_4X2) 160.dp else 140.dp)
            ) {
                LiveWidgetCard(
                    blueprint = blueprint,
                    tasks = tasks,
                    timerState = timerState,
                    dashboardState = dashboardState,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ActiveSlotManagementCard(
    slotNum: Int,
    blueprint: WidgetBlueprint,
    isActive: Boolean,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onEdit: () -> Unit,
    onRefresh: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Slot Top Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isActive) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Slot $slotNum",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = blueprint.archetype.name.replace("_", " "),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = blueprint.size.cellsText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = blueprint.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Widget Render
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                LiveWidgetCard(
                    blueprint = blueprint,
                    tasks = tasks,
                    timerState = timerState,
                    dashboardState = dashboardState,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons Row: Edit in Studio, Refresh, Reset
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEdit,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Edit in Studio", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Slot",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onReset,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset Slot",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterTemplateCard(
    blueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    onLoad: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLoad() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Live Widget Render preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                LiveWidgetCard(
                    blueprint = blueprint,
                    tasks = tasks,
                    timerState = timerState,
                    dashboardState = dashboardState,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = blueprint.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${blueprint.size.cellsText} • ${blueprint.archetype.name.replace("_", " ")}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onLoad,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Use", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
