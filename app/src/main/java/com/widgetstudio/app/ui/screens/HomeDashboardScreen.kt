package com.widgetstudio.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.data.DeviceTelemetryManager
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.ui.components.GradientSparkleEmblem
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.components.NebulaSparkleCardBackground
import com.widgetstudio.app.ui.components.NebulaVariant
import com.widgetstudio.app.ui.components.bounceClick
import com.widgetstudio.app.ui.theme.LocalStudioPalette
import com.widgetstudio.app.ui.theme.SuccessGreen
import com.widgetstudio.app.ui.theme.WarningAmber

private data class HeroSlide(
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val variant: NebulaVariant,
    val onClick: () -> Unit
)

private data class LibraryItem(
    val blueprint: WidgetBlueprint,
    val filterTag: String,
    val description: String,
    val isRecentAi: Boolean
)

@Composable
fun HomeDashboardScreen(
    hasApiKey: Boolean,
    activeSlotNum: Int,
    activeBlueprint: WidgetBlueprint,
    recentBlueprints: List<WidgetBlueprint>,
    onOpenStudio: () -> Unit,
    onOpenStudioWithPrompt: (String) -> Unit,
    onSelectBlueprint: (WidgetBlueprint) -> Unit,
    onOpenWidgetsTab: () -> Unit,
    onSyncLiveWidgets: () -> Unit,
    onReplayIntro: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val telemetry = remember { DeviceTelemetryManager.readRealTelemetry(context) }
    val palette = LocalStudioPalette.current

    var selectedFilter by remember { mutableStateOf("All") }
    val filters = remember(recentBlueprints.isNotEmpty()) {
        buildList {
            add("All")
            if (recentBlueprints.isNotEmpty()) add("My AI")
            add("Tasks")
            add("Focus")
            add("Live")
            add("Quotes")
            add("Device")
        }
    }

    val allItems = remember(recentBlueprints) {
        val recentMapped = recentBlueprints.map { bp ->
            LibraryItem(
                blueprint = bp,
                filterTag = "My AI",
                description = bp.lastPrompt.ifBlank { bp.subtitle.ifBlank { "AI-crafted widget" } },
                isRecentAi = true
            )
        }
        val starterMapped = WidgetStudioDataStore.STARTER_TEMPLATES.map { bp ->
            val tag = when (bp.archetype) {
                WidgetArchetype.CHECKLIST -> "Tasks"
                WidgetArchetype.TIMER -> "Focus"
                WidgetArchetype.LIVE_METRIC -> "Live"
                WidgetArchetype.QUOTE -> "Quotes"
                WidgetArchetype.DEVICE_STATS -> "Device"
                WidgetArchetype.COUNTER -> "Tasks"
            }
            val desc = when (bp.archetype) {
                WidgetArchetype.LIVE_METRIC -> bp.subtitle.ifBlank { "Real-time JSON API feed" }
                WidgetArchetype.CHECKLIST -> "Check off priorities from home screen"
                WidgetArchetype.TIMER -> "Interactive Pomodoro sprint ring"
                WidgetArchetype.QUOTE -> "Calm daily editorial quote"
                WidgetArchetype.COUNTER -> "Tap + and − to hit your target"
                WidgetArchetype.DEVICE_STATS -> "Live battery, storage & Wi-Fi"
            }
            LibraryItem(
                blueprint = bp,
                filterTag = tag,
                description = desc,
                isRecentAi = false
            )
        }
        recentMapped + starterMapped
    }

    val visibleItems = remember(allItems, selectedFilter) {
        if (selectedFilter == "All") allItems
        else allItems.filter { it.filterTag == selectedFilter }
    }

    val heroSlides = remember(activeSlotNum, hasApiKey) {
        listOf(
            HeroSlide(
                title = "Widget Studio",
                subtitle = if (hasApiKey) {
                    "Describe any widget idea and Gemini builds a crisp home screen layout in seconds."
                } else {
                    "Add your Gemini key in Settings to generate custom live widgets from a single sentence."
                },
                ctaLabel = if (hasApiKey) "Create widget" else "Add API key",
                variant = NebulaVariant.AURORA,
                onClick = if (hasApiKey) onOpenStudio else onOpenSettings
            ),
            HeroSlide(
                title = "3 Live Slots",
                subtitle = "Run independent widgets on your Galaxy home screen simultaneously — tap to customize Slot $activeSlotNum.",
                ctaLabel = "Manage slots",
                variant = NebulaVariant.INDIGO_MINT,
                onClick = onOpenWidgetsTab
            ),
            HeroSlide(
                title = "Live Weather",
                subtitle = "Fetch real-time temperature, crypto prices, or daily advice straight from public APIs.",
                ctaLabel = "Try weather",
                variant = NebulaVariant.SUNSET_PLUM,
                onClick = { onOpenStudioWithPrompt("Live weather widget for New Delhi using Open-Meteo") }
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { heroSlides.size })

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTabletWide = maxWidth >= 840.dp

        if (isTabletWide) {
            // Flagship Galaxy Tab S10 FE landscape 2-column Bento layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1140.dp)
                    .padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    DashboardHeader(
                        greeting = telemetry.greeting,
                        hasApiKey = hasApiKey,
                        activeSlotNum = activeSlotNum,
                        onReplayIntro = onReplayIntro,
                        onSync = onSyncLiveWidgets,
                        onOpenSettings = onOpenSettings
                    )

                    NebulaHeroCarousel(
                        slides = heroSlides,
                        pagerState = pagerState
                    )

                    // Active Slot live widget preview card for tablet richness
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active · Slot $activeSlotNum",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Edit",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.bounceClick(onClick = onOpenStudio)
                            )
                        }
                        LiveWidgetCard(
                            blueprint = activeBlueprint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(182.dp)
                                .bounceClick(onClick = onOpenStudio)
                        )
                    }
                    Spacer(modifier = Modifier.height(86.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LibrarySectionHeader(
                        title = if (recentBlueprints.isNotEmpty()) "Recent & Presets" else "Presets",
                        actionLabel = "View all",
                        onAction = onOpenWidgetsTab
                    )
                    FilterChipsRow(
                        filters = filters,
                        selectedFilter = selectedFilter,
                        onSelect = { selectedFilter = it }
                    )
                    LibraryCardList(
                        items = visibleItems,
                        onSelect = onSelectBlueprint
                    )
                    Spacer(modifier = Modifier.height(86.dp))
                }
            }
        } else {
            // Classic airy portrait / compact layout matching Screen 2 of the Dribbble reference
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                DashboardHeader(
                    greeting = telemetry.greeting,
                    hasApiKey = hasApiKey,
                    activeSlotNum = activeSlotNum,
                    onReplayIntro = onReplayIntro,
                    onSync = onSyncLiveWidgets,
                    onOpenSettings = onOpenSettings
                )

                NebulaHeroCarousel(
                    slides = heroSlides,
                    pagerState = pagerState
                )

                LibrarySectionHeader(
                    title = if (recentBlueprints.isNotEmpty()) "History & Presets" else "Starter Widgets",
                    actionLabel = "View all",
                    onAction = onOpenWidgetsTab
                )

                FilterChipsRow(
                    filters = filters,
                    selectedFilter = selectedFilter,
                    onSelect = { selectedFilter = it }
                )

                LibraryCardList(
                    items = visibleItems.take(6),
                    onSelect = onSelectBlueprint
                )

                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    greeting: String,
    hasApiKey: Boolean,
    activeSlotNum: Int,
    onReplayIntro: () -> Unit,
    onSync: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalStudioPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .bounceClick(onClick = onReplayIntro)
        ) {
            GradientSparkleEmblem(size = 44.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Slot $activeSlotNum active · Ready to create",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeaderCircleButton(
                onClick = onSync,
                contentDescription = "Refresh live widgets"
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh live widgets",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }

            Box {
                HeaderCircleButton(
                    onClick = onOpenSettings,
                    contentDescription = "Settings"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
                // Tiny real API key status dot with crisp cutout ring
                val ringColor = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ringColor)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(if (hasApiKey) SuccessGreen else WarningAmber)
                )
            }
        }
    }
}

@Composable
private fun HeaderCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit
) {
    val palette = LocalStudioPalette.current
    Surface(
        shape = CircleShape,
        color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = Modifier
            .size(42.dp)
            .shadow(
                elevation = if (palette.isDark) 0.dp else 4.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.06f)
            )
            .bounceClick(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun NebulaHeroCarousel(
    slides: List<HeroSlide>,
    pagerState: androidx.compose.foundation.pager.PagerState
) {
    val palette = LocalStudioPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF1A1533),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .shadow(
                        elevation = if (palette.isDark) 0.dp else 14.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color(0xFF6B4EFF).copy(alpha = 0.25f),
                        spotColor = Color(0xFFE93B81).copy(alpha = 0.28f)
                    )
                    .bounceClick(onClick = slide.onClick)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    NebulaSparkleCardBackground(
                        variant = slide.variant,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.68f)) {
                            Text(
                                text = slide.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                color = Color.White.copy(alpha = 0.80f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.bounceClick(onClick = slide.onClick)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = slide.ctaLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF171426)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFF171426),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated expanding dot indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val isCurrent = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (isCurrent) 20.dp else 6.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                    label = "PagerDotWidth"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isCurrent) {
                        MaterialTheme.colorScheme.primary
                    } else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    label = "PagerDotColor"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(dotWidth)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

@Composable
private fun LibrarySectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.bounceClick(onClick = onAction)
        )
    }
}

@Composable
private fun FilterChipsRow(
    filters: List<String>,
    selectedFilter: String,
    onSelect: (String) -> Unit
) {
    val palette = LocalStudioPalette.current

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(filters, key = { it }) { filterTag ->
            val selected = filterTag == selectedFilter
            val bg by animateColorAsState(
                targetValue = if (selected) {
                    palette.navBarActivePill
                } else {
                    if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White
                },
                label = "FilterBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) palette.navBarActiveContent else MaterialTheme.colorScheme.onSurface,
                label = "FilterFg"
            )

            Surface(
                shape = CircleShape,
                color = bg,
                border = if (selected) null else BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.bounceClick { onSelect(filterTag) }
            ) {
                Text(
                    text = filterTag,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun LibraryCardList(
    items: List<LibraryItem>,
    onSelect: (WidgetBlueprint) -> Unit
) {
    val palette = LocalStudioPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEach { item ->
            val bp = item.blueprint
            val iconVec: ImageVector = when {
                item.isRecentAi -> Icons.Rounded.AutoAwesome
                bp.archetype == WidgetArchetype.LIVE_METRIC && bp.title.contains("Weather", true) -> Icons.Rounded.WbSunny
                bp.archetype == WidgetArchetype.LIVE_METRIC -> Icons.Rounded.Insights
                bp.archetype == WidgetArchetype.CHECKLIST -> Icons.Rounded.CheckCircleOutline
                bp.archetype == WidgetArchetype.TIMER -> Icons.Rounded.Schedule
                bp.archetype == WidgetArchetype.QUOTE -> Icons.Rounded.FormatQuote
                bp.archetype == WidgetArchetype.COUNTER -> Icons.Rounded.TrackChanges
                else -> Icons.Rounded.Memory
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (palette.isDark) 0.dp else 4.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color.Black.copy(alpha = 0.04f),
                        spotColor = Color.Black.copy(alpha = 0.04f)
                    )
                    .bounceClick { onSelect(bp) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (item.isRecentAi) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = iconVec,
                            contentDescription = null,
                            tint = if (item.isRecentAi) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(13.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bp.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
