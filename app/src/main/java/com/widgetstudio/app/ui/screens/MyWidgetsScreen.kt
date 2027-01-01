package com.widgetstudio.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widgetstudio.app.model.WidgetArchetype
import com.widgetstudio.app.model.WidgetBlueprint
import com.widgetstudio.app.ui.components.LiveWidgetCard
import com.widgetstudio.app.ui.components.bounceClick
import com.widgetstudio.app.ui.theme.LocalStudioPalette

@Composable
fun MyWidgetsScreen(
    activeSlotNum: Int,
    slot1: WidgetBlueprint,
    slot2: WidgetBlueprint,
    slot3: WidgetBlueprint,
    favorites: List<WidgetBlueprint>,
    onEditSlot: (Int) -> Unit,
    onPinSlot: (Int) -> Unit,
    onRefreshSlot: (Int) -> Unit,
    onResetSlot: (Int) -> Unit,
    onLoadFavorite: (WidgetBlueprint) -> Unit,
    onRemoveFavorite: (WidgetBlueprint) -> Unit
) {
    val palette = LocalStudioPalette.current
    val slots = listOf(1 to slot1, 2 to slot2, 3 to slot3)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val wideLayout = maxWidth >= 860.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (wideLayout) 1140.dp else 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column {
                Text(
                    text = "My Widgets",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Manage 3 live home screen slots and saved AI creations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (wideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    slots.forEach { (slotNum, bp) ->
                        SlotManagerCard(
                            slotNum = slotNum,
                            blueprint = bp,
                            isActive = activeSlotNum == slotNum,
                            onEdit = { onEditSlot(slotNum) },
                            onPin = { onPinSlot(slotNum) },
                            onRefresh = { onRefreshSlot(slotNum) },
                            onReset = { onResetSlot(slotNum) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                slots.forEach { (slotNum, bp) ->
                    SlotManagerCard(
                        slotNum = slotNum,
                        blueprint = bp,
                        isActive = activeSlotNum == slotNum,
                        onEdit = { onEditSlot(slotNum) },
                        onPin = { onPinSlot(slotNum) },
                        onRefresh = { onRefreshSlot(slotNum) },
                        onReset = { onResetSlot(slotNum) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            FavoritesSection(
                favorites = favorites,
                isDark = palette.isDark,
                cardBorder = palette.cardBorder,
                heartColor = palette.accentMid,
                onLoad = onLoadFavorite,
                onRemove = onRemoveFavorite
            )

            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
private fun FavoritesSection(
    favorites: List<WidgetBlueprint>,
    isDark: Boolean,
    cardBorder: Color,
    heartColor: Color,
    onLoad: (WidgetBlueprint) -> Unit,
    onRemove: (WidgetBlueprint) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Saved Favorites",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (favorites.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "No favorites yet",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap the heart in Studio to bookmark designs here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            favorites.forEach { fav ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.White,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick { onLoad(fav) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fav.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${fav.size.cellsText} · ${fav.archetype.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        RoundIconBtn(
                            icon = Icons.Rounded.Favorite,
                            tint = heartColor,
                            contentDescription = "Remove favorite",
                            onClick = { onRemove(fav) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotManagerCard(
    slotNum: Int,
    blueprint: WidgetBlueprint,
    isActive: Boolean,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onRefresh: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStudioPalette.current

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = if (palette.isDark) MaterialTheme.colorScheme.surfaceContainerLow else Color.White,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else palette.cardBorder
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isActive) palette.navBarActivePill
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isActive) "SLOT $slotNum · ACTIVE" else "SLOT $slotNum",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) palette.navBarActiveContent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (blueprint.archetype == WidgetArchetype.LIVE_METRIC || blueprint.archetype == WidgetArchetype.DEVICE_STATS) {
                        RoundIconBtn(
                            icon = Icons.Rounded.Refresh,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            contentDescription = "Refresh slot",
                            onClick = onRefresh
                        )
                    }
                    RoundIconBtn(
                        icon = Icons.Rounded.RestartAlt,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        contentDescription = "Reset slot",
                        onClick = onReset
                    )
                }
            }

            LiveWidgetCard(
                blueprint = blueprint,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .bounceClick(onClick = onEdit)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SlotActionPill(
                    icon = Icons.Rounded.Edit,
                    label = "Edit",
                    container = MaterialTheme.colorScheme.surfaceContainerHigh,
                    content = MaterialTheme.colorScheme.onSurface,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                )
                SlotActionPill(
                    icon = Icons.Rounded.PushPin,
                    label = "Pin",
                    container = palette.navBarActivePill,
                    content = palette.navBarActiveContent,
                    onClick = onPin,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SlotActionPill(
    icon: ImageVector,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = container,
        modifier = modifier
            .height(40.dp)
            .bounceClick(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = content)
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = content)
        }
    }
}

@Composable
private fun RoundIconBtn(
    icon: ImageVector,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .size(32.dp)
            .bounceClick(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
