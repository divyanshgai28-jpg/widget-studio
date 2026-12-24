package com.widgetstudio.app.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.widgetstudio.app.data.WidgetStudioDataStore
import com.widgetstudio.app.model.WidgetStyle
import kotlinx.coroutines.flow.first

class QuoteWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val blueprint = WidgetStudioDataStore.getSelectedBlueprint(context).first()

        provideContent {
            GlanceTheme {
                val cornerRadius = blueprint.cornerRadiusDp.coerceIn(12, 36).dp
                val primaryAccent = try {
                    Color(android.graphics.Color.parseColor(blueprint.accent.primaryHex))
                } catch (e: Exception) {
                    Color(0xFFF96A4A) // Expressive Peach
                }

                val (bgColor, surfaceColor, textColor, subtextColor) = when (blueprint.style) {
                    WidgetStyle.SOLID_MATERIAL_YOU -> Quadruple(
                        Color(0xFFFFF0EA), // Soft Peach Cloud
                        Color(0xFFFFDBCF), // Peach Container
                        Color(0xFF3E150A), // Deep Terracotta
                        Color(0xFF7A4A3C)  // Warm Subtitle
                    )
                    WidgetStyle.ONE_UI_FROSTED_GLASS -> Quadruple(
                        Color(0xF2FFFFFF), // Frosted Glass
                        Color(0x33FFCCBA), // Warm Peach Highlight
                        Color(0xFF2E1309),
                        Color(0xFF6B3D30)
                    )
                }

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(cornerRadius)
                        .background(bgColor)
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize()
                    ) {
                        // Title / Header
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(10.dp)
                                .background(surfaceColor)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = blueprint.title.ifBlank { "Daily Insight" },
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(primaryAccent),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = GlanceModifier.height(10.dp))

                        // Custom Text / Quote / Written message
                        Text(
                            text = blueprint.customText.ifBlank {
                                "“Simplicity is the ultimate sophistication. Form follows thought.”"
                            },
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(textColor),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            maxLines = 4,
                            modifier = GlanceModifier.defaultWeight()
                        )

                        Spacer(modifier = GlanceModifier.height(6.dp))

                        // Subtitle / Attribution footer
                        RowFooter(
                            subtitle = blueprint.subtitle.ifBlank { "— Studio Wisdom" },
                            subtextColor = subtextColor
                        )
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun RowFooter(
    subtitle: String,
    subtextColor: Color
) {
    androidx.glance.layout.Row(
        modifier = GlanceModifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = subtitle,
            style = TextStyle(
                color = androidx.glance.unit.ColorProvider(subtextColor),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

class QuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuoteWidget()
}
