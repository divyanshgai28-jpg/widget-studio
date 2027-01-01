package com.widgetstudio.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.model.ChatEntry
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.model.WidgetSize
import com.widgetstudio.app.ui.components.GeminiMorphCore
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.components.bounceClick
import com.widgetstudio.app.ui.theme.LocalStudioPalette
import com.widgetstudio.app.ui.theme.ToneCoralLight
import com.widgetstudio.app.ui.theme.ToneIrisLight
import com.widgetstudio.app.ui.theme.ToneMintLight

@Composable
fun CreateStudioScreen(
    activeBlueprint: WidgetBlueprint,
    activeSlotNum: Int,
    isFavorite: Boolean,
    isGenerating: Boolean,
    isRefreshingLive: Boolean,
    chatMessages: List<ChatEntry>,
    promptInput: String,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onVoiceInput: () -> Unit,
    onTryAgain: () -> Unit,
    onSelectSlot: (Int) -> Unit,
    onUpdateSize: (WidgetSize) -> Unit,
    onUpdateTone: (String) -> Unit,
    onBlueprintUpdate: (WidgetBlueprint) -> Unit,
    onRefreshLiveMetric: () -> Unit,
    onAddToHomeScreen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalStudioPalette.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    var showPromptTray by remember { mutableStateOf(chatMessages.size <= 1) }

    val starterPrompts = remember {
        listOf(
            "Weather in Mumbai" to "Live weather temperature in Mumbai using Open-Meteo API",
            "25m focus sprint" to "Compact 25-minute deep focus Pomodoro timer",
            "Daily study plan" to "4 daily study priority tasks checklist",
            "Stoic quote" to "Minimal stoic mindset quote by Marcus Aurelius",
            "Water tracker" to "Daily hydration counter targeting 8 glasses",
            "Bitcoin live" to "Live Bitcoin USD price using CoinGecko API",
            "Device status" to "Live battery, storage, and Wi-Fi status widget"
        )
    }

    LaunchedEffect(chatMessages.size, isGenerating) {
        if (isGenerating || chatMessages.size > 1) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideTablet = maxWidth >= 880.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideTablet) 1140.dp else 640.dp)
        ) {
            // 1. Minimalist Centered Header (Back + Title + Favorite Heart)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .size(40.dp)
                        .bounceClick(onClick = onBack)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = activeBlueprint.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Slot $activeSlotNum · ${activeBlueprint.size.cellsText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .size(40.dp)
                        .bounceClick {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleFavorite()
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from favorites" else "Save to favorites",
                            tint = if (isFavorite) palette.accentMid else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            if (isWideTablet) {
                // Tablet Landscape: Stage pinned left, Conversation + Composer on right
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        WidgetStageAndControls(
                            activeBlueprint = activeBlueprint,
                            activeSlotNum = activeSlotNum,
                            isGenerating = isGenerating,
                            isRefreshingLive = isRefreshingLive,
                            onSelectSlot = onSelectSlot,
                            onUpdateSize = onUpdateSize,
                            onUpdateTone = onUpdateTone,
                            onBlueprintUpdate = onBlueprintUpdate,
                            onRefreshLiveMetric = onRefreshLiveMetric,
                            onTryAgain = onTryAgain,
                            onAddToHomeScreen = onAddToHomeScreen
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Column(
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(scrollState)
                                .padding(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ConversationThread(
                                messages = chatMessages,
                                isGenerating = isGenerating
                            )
                        }

                        PromptComposerSection(
                            showTray = showPromptTray,
                            onToggleTray = { showPromptTray = !showPromptTray },
                            starterPrompts = starterPrompts,
                            promptInput = promptInput,
                            isGenerating = isGenerating,
                            onPromptChange = onPromptChange,
                            onSubmitPrompt = onSubmitPrompt,
                            onVoiceInput = onVoiceInput
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            } else {
                // Portrait / Compact: Airy unified scroll + docked floating pill composer
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    WidgetStageAndControls(
                        activeBlueprint = activeBlueprint,
                        activeSlotNum = activeSlotNum,
                        isGenerating = isGenerating,
                        isRefreshingLive = isRefreshingLive,
                        onSelectSlot = onSelectSlot,
                        onUpdateSize = onUpdateSize,
                        onUpdateTone = onUpdateTone,
                        onBlueprintUpdate = onBlueprintUpdate,
                        onRefreshLiveMetric = onRefreshLiveMetric,
                        onTryAgain = onTryAgain,
                        onAddToHomeScreen = onAddToHomeScreen
                    )

                    ConversationThread(
                        messages = chatMessages,
                        isGenerating = isGenerating
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    PromptComposerSection(
                        showTray = showPromptTray,
                        onToggleTray = { showPromptTray = !showPromptTray },
                        starterPrompts = starterPrompts,
                        promptInput = promptInput,
                        isGenerating = isGenerating,
                        onPromptChange = onPromptChange,
                        onSubmitPrompt = onSubmitPrompt,
                        onVoiceInput = onVoiceInput
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetStageAndControls(
    activeBlueprint: WidgetBlueprint,
    activeSlotNum: Int,
    isGenerating: Boolean,
    isRefreshingLive: Boolean,
    onSelectSlot: (Int) -> Unit,
    onUpdateSize: (WidgetSize) -> Unit,
    onUpdateTone: (String) -> Unit,
    onBlueprintUpdate: (WidgetBlueprint) -> Unit,
    onRefreshLiveMetric: () -> Unit,
    onTryAgain: () -> Unit,
    onAddToHomeScreen: () -> Unit
) {
    val palette = LocalStudioPalette.current
    val haptic = LocalHapticFeedback.current
    val isWide = activeBlueprint.size == WidgetSize.SIZE_4X2
    val targetWidth by animateDpAsState(
        targetValue = if (isWide) 356.dp else 204.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "PreviewWidth"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Wallpaper-tinted Live Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.stageBackdropTop, palette.stageBackdropBottom)
                    )
                )
                .border(1.dp, palette.cardBorder.copy(alpha = 0.6f), RoundedCornerShape(30.dp))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isGenerating,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.94f)) },
                label = "StageContent"
            ) { generating ->
                if (generating) {
                    GeminiMorphCore()
                } else {
                    LiveWidgetCard(
                        blueprint = activeBlueprint,
                        isRefreshing = isRefreshingLive,
                        onBlueprintUpdate = onBlueprintUpdate,
                        onRefreshLiveMetric = onRefreshLiveMetric,
                        modifier = Modifier
                            .widthIn(max = targetWidth)
                            .fillMaxWidth()
                            .height(178.dp)
                    )
                }
            }
        }

        // Sleek Customization Strip: Size + Tone Dots + Slot Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact Size Segmented Pill
            Surface(
                shape = CircleShape,
                color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    listOf(WidgetSize.SIZE_2X2 to "2×2", WidgetSize.SIZE_4X2 to "4×2").forEach { (sz, label) ->
                        val selected = activeBlueprint.size == sz
                        val bg by animateColorAsState(
                            targetValue = if (selected) palette.navBarActivePill else Color.Transparent,
                            label = "SizeBg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) palette.navBarActiveContent else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "SizeFg"
                        )
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            modifier = Modifier.bounceClick {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateSize(sz)
                            }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 4 High-Contrast Accent Tone Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tones = listOf(
                    "PRIMARY" to ToneIrisLight,
                    "SECONDARY" to MaterialTheme.colorScheme.onSurface,
                    "TERTIARY" to ToneMintLight,
                    "ERROR" to ToneCoralLight
                )
                tones.forEach { (toneKey, dotColor) ->
                    val selected = activeBlueprint.accentTone.equals(toneKey, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(if (selected) 24.dp else 18.dp)
                            .clip(CircleShape)
                            .then(
                                if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f), CircleShape).padding(3.dp)
                                else Modifier
                            )
                            .clip(CircleShape)
                            .background(dotColor)
                            .bounceClick {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateTone(toneKey)
                            }
                    )
                }
            }

            // Slot Selector Pill (1 · 2 · 3)
            Surface(
                shape = CircleShape,
                color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    (1..3).forEach { s ->
                        val selected = activeSlotNum == s
                        Surface(
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier.bounceClick {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectSlot(s)
                            }
                        ) {
                            Text(
                                text = "$s",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Primary Actions: Try again + Add to Home screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .height(46.dp)
                    .bounceClick(enabled = !isGenerating) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTryAgain()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Try again",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.navBarActivePill,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .shadow(
                        elevation = if (palette.isDark) 0.dp else 8.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.14f),
                        spotColor = Color.Black.copy(alpha = 0.14f)
                    )
                    .bounceClick {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onAddToHomeScreen()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = palette.navBarActiveContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add to Home",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.navBarActiveContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationThread(
    messages: List<ChatEntry>,
    isGenerating: Boolean
) {
    val palette = LocalStudioPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        messages.forEach { msg ->
            if (msg.isUser) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Surface(
                        shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                        color = palette.userBubbleBg
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.userBubbleText,
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .padding(horizontal = 15.dp, vertical = 10.dp)
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    Surface(
                        shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
                        color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 360.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 19.sp
                            )
                            msg.modelTag?.let { tag ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = palette.accentMid,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isGenerating) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Refining your widget…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PromptComposerSection(
    showTray: Boolean,
    onToggleTray: () -> Unit,
    starterPrompts: List<Pair<String, String>>,
    promptInput: String,
    isGenerating: Boolean,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    onVoiceInput: () -> Unit
) {
    val palette = LocalStudioPalette.current
    val hasText = promptInput.isNotBlank()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AnimatedVisibility(
            visible = showTray,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(starterPrompts) { (label, fullPrompt) ->
                    Surface(
                        shape = CircleShape,
                        color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.bounceClick(enabled = !isGenerating) {
                            onPromptChange("")
                            onSubmitPrompt(fullPrompt)
                        }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Floating Pill Prompt Composer (Matching Screen 3)
        Surface(
            shape = CircleShape,
            color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (palette.isDark) 0.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.07f),
                    spotColor = Color.Black.copy(alpha = 0.07f)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Toggle Starter Suggestions Button
                Surface(
                    shape = CircleShape,
                    color = if (showTray) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(38.dp)
                        .bounceClick(onClick = onToggleTray)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Prompt ideas",
                            tint = if (showTray) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (promptInput.isEmpty()) {
                        Text(
                            text = "Describe or refine your widget…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = promptInput,
                        onValueChange = onPromptChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (promptInput.isNotBlank() && !isGenerating) {
                                val toSend = promptInput
                                onPromptChange("")
                                onSubmitPrompt(toSend)
                            }
                        }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Real Mic button smoothly morphing into Luminous Send button
                val actionBg = if (hasText) {
                    Brush.linearGradient(listOf(palette.accentStart, palette.accentMid, palette.accentEnd))
                } else {
                    Brush.linearGradient(listOf(palette.navBarActivePill, palette.navBarActivePill))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(actionBg)
                        .bounceClick(enabled = !isGenerating) {
                            if (hasText) {
                                val toSend = promptInput
                                onPromptChange("")
                                onSubmitPrompt(toSend)
                            } else {
                                onVoiceInput()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isGenerating -> CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        hasText -> Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Generate widget",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice prompt",
                            tint = palette.navBarActiveContent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
