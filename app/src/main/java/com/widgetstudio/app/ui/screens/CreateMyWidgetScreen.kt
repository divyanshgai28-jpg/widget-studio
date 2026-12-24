package com.widgetstudio.app.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.ai.AiWidgetEngine
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.AccentPalette
import com.widgetstudio.app.model.DeviceDashboardState
import com.widgetstudio.app.model.FocusTimerState
import com.widgetstudio.app.model.TaskItem
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.model.WidgetStyle
import com.widgetstudio.app.model.WidgetType
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.theme.ExpressivePeach
import com.widgetstudio.app.ui.theme.ExpressivePeachBackground
import com.widgetstudio.app.ui.theme.ExpressivePeachBorder
import com.widgetstudio.app.ui.theme.ExpressivePeachContainer
import com.widgetstudio.app.ui.theme.ExpressivePeachHover
import com.widgetstudio.app.ui.theme.ExpressivePeachLight
import com.widgetstudio.app.ui.theme.ExpressivePeachSurfaceVariant
import kotlinx.coroutines.launch

data class CategoryTemplate(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val type: WidgetType,
    val defaultPrompt: String,
    val blueprint: WidgetBlueprint
)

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

    var promptInput by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    val categories = remember {
        listOf(
            CategoryTemplate(
                title = "Daily Brief",
                subtitle = "Quotes & Affirmations",
                icon = Icons.Default.FormatQuote,
                type = WidgetType.DAILY_QUOTE,
                defaultPrompt = "A peach quote widget with daily stoic wisdom and morning affirmation",
                blueprint = WidgetBlueprint(
                    id = "cat_daily_brief",
                    type = WidgetType.DAILY_QUOTE,
                    title = "Daily Insight",
                    subtitle = "Mindset & Growth",
                    size = WidgetSize.SIZE_2X2,
                    style = WidgetStyle.SOLID_MATERIAL_YOU,
                    accent = AccentPalette.EXPRESSIVE_PEACH,
                    cornerRadiusDp = 28,
                    customText = "Simplicity is the ultimate sophistication. Form follows thought."
                )
            ),
            CategoryTemplate(
                title = "Focus & Flow",
                subtitle = "Study & Routine Timers",
                icon = Icons.Default.Timer,
                type = WidgetType.FOCUS_TIMER,
                defaultPrompt = "A 25-minute Pomodoro study focus timer in warm coral peach style",
                blueprint = WidgetBlueprint(
                    id = "cat_focus",
                    type = WidgetType.FOCUS_TIMER,
                    title = "Focus Session",
                    subtitle = "Deep Work Mode",
                    size = WidgetSize.SIZE_2X2,
                    style = WidgetStyle.SOLID_MATERIAL_YOU,
                    accent = AccentPalette.WARM_CORAL,
                    cornerRadiusDp = 28,
                    customText = "25 min focus interval"
                )
            ),
            CategoryTemplate(
                title = "Tasks & Goals",
                subtitle = "Interactive Checklist",
                icon = Icons.Default.CheckCircle,
                type = WidgetType.TASKS,
                defaultPrompt = "A 4x2 priority goals widget with 4 daily milestones in apricot cream",
                blueprint = WidgetBlueprint(
                    id = "cat_tasks",
                    type = WidgetType.TASKS,
                    title = "Daily Priorities",
                    subtitle = "Today's Checklist",
                    size = WidgetSize.SIZE_4X2,
                    style = WidgetStyle.SOLID_MATERIAL_YOU,
                    accent = AccentPalette.APRICOT_CREAM,
                    cornerRadiusDp = 28,
                    customText = "5 goals tracked today"
                )
            ),
            CategoryTemplate(
                title = "Device Glance",
                subtitle = "Battery & Live Clock",
                icon = Icons.Default.BatteryChargingFull,
                type = WidgetType.DEVICE_DASHBOARD,
                defaultPrompt = "A 4x2 tablet dashboard showing battery percentage, clock, and storage",
                blueprint = WidgetBlueprint(
                    id = "cat_device",
                    type = WidgetType.DEVICE_DASHBOARD,
                    title = "Galaxy Tab S10 FE",
                    subtitle = "Battery & Clock Glance",
                    size = WidgetSize.SIZE_4X2,
                    style = WidgetStyle.ONE_UI_FROSTED_GLASS,
                    accent = AccentPalette.EXPRESSIVE_PEACH,
                    cornerRadiusDp = 28,
                    customText = "Battery 88% • All systems optimal"
                )
            )
        )
    }

    val quickInspirations = listOf(
        "✨ Marcus Aurelius stoic mindset quote",
        "⏱️ 30-minute deep study focus timer",
        "🎯 4 priority goals for today",
        "🔋 Battery, clock & tablet performance",
        "🌿 Hydration reminder with water goals"
    )

    fun submitPrompt(prompt: String) {
        if (prompt.isBlank()) return
        keyboardController?.hide()
        isGenerating = true
        scope.launch {
            try {
                val result = AiWidgetEngine.generateWidget(prompt)
                onBlueprintChange(result.blueprint)
                WidgetStudioDataStore.saveSelectedBlueprint(context, result.blueprint)
                Toast.makeText(context, "✨ Widget created in Expressive Peach!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Could not generate widget: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isGenerating = false
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ExpressivePeachBackground)
    ) {
        val isTabletLandscape = maxWidth >= 840.dp

        if (isTabletLandscape) {
            // Tablet 2-Pane Responsive Expressive Layout (Galaxy Tab S10 FE)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Left Pane: Discovery, Categories & Prompt Bar (50%)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        HeaderBranding()

                        Spacer(modifier = Modifier.height(16.dp))

                        // Expressive Scalloped Hero Centerpiece
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            ScallopedArchetypeHero(blueprint = currentBlueprint)
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Make these your own",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        CategoryCardsGrid(
                            categories = categories,
                            selectedBlueprint = currentBlueprint,
                            onSelect = { template ->
                                onBlueprintChange(template.blueprint)
                                scope.launch {
                                    WidgetStudioDataStore.saveSelectedBlueprint(context, template.blueprint)
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Inspirations",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        InspirationChipsRow(
                            chips = quickInspirations,
                            onChipClick = { chipPrompt ->
                                promptInput = chipPrompt
                                submitPrompt(chipPrompt)
                            }
                        )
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

                // Right Pane: "How's this?" Stage + Action Controls (50%)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    HowsThisStage(
                        blueprint = currentBlueprint,
                        tasks = tasks,
                        timerState = timerState,
                        dashboardState = dashboardState,
                        isGenerating = isGenerating,
                        onToggleTask = onToggleTask,
                        onToggleTimer = onToggleTimer,
                        onResetTimer = onResetTimer,
                        onRefreshDashboard = onRefreshDashboard,
                        onUpdateBlueprint = { updated ->
                            onBlueprintChange(updated)
                            scope.launch {
                                WidgetStudioDataStore.saveSelectedBlueprint(context, updated)
                            }
                        },
                        onPinToLauncher = { pinWidgetToHomeScreen(context, currentBlueprint) }
                    )
                }
            }
        } else {
            // Phone & Portrait Tablet Layout: Smooth unified vertical stream
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HeaderBranding()

                Spacer(modifier = Modifier.height(14.dp))

                // Expressive Scalloped Hero Centerpiece
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ScallopedArchetypeHero(blueprint = currentBlueprint)
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Curated Category Carousel
                Text(
                    text = "Make these your own",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                CategoryCardsRow(
                    categories = categories,
                    selectedBlueprint = currentBlueprint,
                    onSelect = { template ->
                        onBlueprintChange(template.blueprint)
                        scope.launch {
                            WidgetStudioDataStore.saveSelectedBlueprint(context, template.blueprint)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // "How's this?" Live Interactive Stage
                HowsThisStage(
                    blueprint = currentBlueprint,
                    tasks = tasks,
                    timerState = timerState,
                    dashboardState = dashboardState,
                    isGenerating = isGenerating,
                    onToggleTask = onToggleTask,
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer,
                    onRefreshDashboard = onRefreshDashboard,
                    onUpdateBlueprint = { updated ->
                        onBlueprintChange(updated)
                        scope.launch {
                            WidgetStudioDataStore.saveSelectedBlueprint(context, updated)
                        }
                    },
                    onPinToLauncher = { pinWidgetToHomeScreen(context, currentBlueprint) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Quick Inspiration Chips
                InspirationChipsRow(
                    chips = quickInspirations,
                    onChipClick = { chipPrompt ->
                        promptInput = chipPrompt
                        submitPrompt(chipPrompt)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Pill Prompt Dock
                PillPromptDock(
                    prompt = promptInput,
                    isGenerating = isGenerating,
                    onPromptChange = { promptInput = it },
                    onSubmit = { submitPrompt(promptInput) }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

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

@Composable
private fun HeaderBranding(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Expressive Star Badge in Warm Peach
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ExpressivePeachLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = ExpressivePeach,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Create your own custom widget",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Choose an archetype, or describe your own",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ScallopedArchetypeHero(
    blueprint: WidgetBlueprint,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(136.dp)
            .shadow(elevation = 10.dp, shape = ScallopedFlowerShape, spotColor = ExpressivePeach.copy(alpha = 0.35f))
            .clip(ScallopedFlowerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ExpressivePeachLight, ExpressivePeachContainer)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = when (blueprint.type) {
                    WidgetType.DAILY_QUOTE -> Icons.Default.FormatQuote
                    WidgetType.FOCUS_TIMER -> Icons.Default.Timer
                    WidgetType.TASKS -> Icons.Default.CheckCircle
                    WidgetType.DEVICE_DASHBOARD -> Icons.Default.BatteryChargingFull
                },
                contentDescription = null,
                tint = ExpressivePeach,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = blueprint.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = blueprint.size.cellsText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ExpressivePeach
            )
        }
    }
}

@Composable
private fun CategoryCardsRow(
    categories: List<CategoryTemplate>,
    selectedBlueprint: WidgetBlueprint,
    onSelect: (CategoryTemplate) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        categories.forEach { cat ->
            CategoryCardItem(
                category = cat,
                isSelected = selectedBlueprint.type == cat.type,
                onClick = { onSelect(cat) }
            )
        }
    }
}

@Composable
private fun CategoryCardsGrid(
    categories: List<CategoryTemplate>,
    selectedBlueprint: WidgetBlueprint,
    onSelect: (CategoryTemplate) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (i in categories.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryCardItem(
                    category = categories[i],
                    isSelected = selectedBlueprint.type == categories[i].type,
                    onClick = { onSelect(categories[i]) },
                    modifier = Modifier.weight(1f)
                )
                if (i + 1 < categories.size) {
                    CategoryCardItem(
                        category = categories[i + 1],
                        isSelected = selectedBlueprint.type == categories[i + 1].type,
                        onClick = { onSelect(categories[i + 1]) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCardItem(
    category: CategoryTemplate,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Bouncy spring animation on press
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else if (isSelected) 1.02f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "card_scale"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (isSelected) ExpressivePeachContainer else ExpressivePeachSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) ExpressivePeach else ExpressivePeachBorder.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge in Warm Peach
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) ExpressivePeach else ExpressivePeachLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else ExpressivePeach,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = category.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = category.subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HowsThisStage(
    blueprint: WidgetBlueprint,
    tasks: List<TaskItem>,
    timerState: FocusTimerState,
    dashboardState: DeviceDashboardState,
    isGenerating: Boolean,
    onToggleTask: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onRefreshDashboard: () -> Unit,
    onUpdateBlueprint: (WidgetBlueprint) -> Unit,
    onPinToLauncher: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            ExpressivePeachBorder.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(32.dp), spotColor = ExpressivePeach.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // "How's this?" Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(ExpressivePeach)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How's this?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Add your widget now, or keep making changes",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Widget Type Pill
                Surface(
                    shape = CircleShape,
                    color = ExpressivePeachLight
                ) {
                    Text(
                        text = "${blueprint.size.cellsText} • ${blueprint.type.displayName}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ExpressivePeach,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Animated Widget Preview Container
            AnimatedContent(
                targetState = blueprint,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)))
                        .togetherWith(fadeOut(animationSpec = tween(200)))
                },
                label = "preview_transition"
            ) { targetBlueprint ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGenerating) {
                        PulsingGenerationAnimation()
                    } else {
                        LiveWidgetCard(
                            blueprint = targetBlueprint,
                            tasks = tasks,
                            timerState = timerState,
                            dashboardState = dashboardState,
                            onToggleTask = onToggleTask,
                            onToggleTimer = onToggleTimer,
                            onResetTimer = onResetTimer,
                            onRefreshDashboard = onRefreshDashboard,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Expressive Refine Chips (Quick 1-tap toggles: Size, Style, Palette)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Size Toggle Pill
                ExpressivePillToggle(
                    label = if (blueprint.size == WidgetSize.SIZE_2X2) "2x2 Compact" else "4x2 Wide",
                    isActive = blueprint.size == WidgetSize.SIZE_4X2,
                    onClick = {
                        val nextSize = if (blueprint.size == WidgetSize.SIZE_2X2) WidgetSize.SIZE_4X2 else WidgetSize.SIZE_2X2
                        onUpdateBlueprint(blueprint.copy(size = nextSize))
                    }
                )

                // Style Toggle Pill
                ExpressivePillToggle(
                    label = if (blueprint.style == WidgetStyle.SOLID_MATERIAL_YOU) "Peach Solid" else "Frosted Glass",
                    isActive = blueprint.style == WidgetStyle.SOLID_MATERIAL_YOU,
                    onClick = {
                        val nextStyle = if (blueprint.style == WidgetStyle.SOLID_MATERIAL_YOU) {
                            WidgetStyle.ONE_UI_FROSTED_GLASS
                        } else {
                            WidgetStyle.SOLID_MATERIAL_YOU
                        }
                        onUpdateBlueprint(blueprint.copy(style = nextStyle))
                    }
                )

                // Try Another Variation
                ExpressivePillToggle(
                    label = "Try Another ↻",
                    isActive = false,
                    onClick = {
                        val accents = listOf(
                            AccentPalette.EXPRESSIVE_PEACH,
                            AccentPalette.WARM_CORAL,
                            AccentPalette.APRICOT_CREAM,
                            AccentPalette.EMERALD_MINT,
                            AccentPalette.LAVENDER_DREAM
                        )
                        val nextAccent = accents[(accents.indexOf(blueprint.accent) + 1).coerceAtLeast(0) % accents.size]
                        onUpdateBlueprint(blueprint.copy(accent = nextAccent))
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Big Pill Action Button: "Add to Home Screen"
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val buttonScale by animateFloatAsState(
                targetValue = if (isPressed) 0.95f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "pin_button_scale"
            )

            Surface(
                shape = CircleShape,
                color = ExpressivePeach,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .scale(buttonScale)
                    .shadow(elevation = 8.dp, shape = CircleShape, spotColor = ExpressivePeach.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onPinToLauncher
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add to Home screen",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressivePillToggle(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (isActive) ExpressivePeachContainer else ExpressivePeachLight.copy(alpha = 0.6f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isActive) ExpressivePeach else ExpressivePeachBorder.copy(alpha = 0.5f)
        ),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) ExpressivePeach else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun InspirationChipsRow(
    chips: List<String>,
    onChipClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { chipText ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, ExpressivePeachBorder.copy(alpha = 0.5f)),
                modifier = Modifier.clickable { onChipClick(chipText) }
            ) {
                Text(
                    text = chipText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun PillPromptDock(
    prompt: String,
    isGenerating: Boolean,
    onPromptChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, ExpressivePeach),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .shadow(elevation = 10.dp, shape = CircleShape, spotColor = ExpressivePeach.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = ExpressivePeach,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            TextField(
                value = prompt,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        text = "Describe your widget...",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )

            // Bouncy Circular Send Button in Vibrant Peach
            val sendInteraction = remember { MutableInteractionSource() }
            val sendPressed by sendInteraction.collectIsPressedAsState()
            val sendScale by animateFloatAsState(
                targetValue = if (sendPressed) 0.88f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "send_button_scale"
            )

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .scale(sendScale)
                    .clip(CircleShape)
                    .background(ExpressivePeach)
                    .clickable(
                        interactionSource = sendInteraction,
                        indication = null,
                        onClick = onSubmit
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Create",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PulsingGenerationAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_transition")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(ExpressivePeachContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = ExpressivePeach,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Weaving your widget in Expressive Peach...",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ExpressivePeach
        )
    }
}
