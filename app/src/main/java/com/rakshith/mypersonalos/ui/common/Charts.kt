package com.rakshith.mypersonalos.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class ChartBar(
    val label: String,
    val primaryPaise: Long,
    val secondaryPaise: Long
)

/**
 * A lightweight grouped bar chart used by Insights. Values are integer paise,
 * so the chart never introduces floating-point money errors.
 */
@Composable
fun GroupedBarChart(
    bars: List<ChartBar>,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val maxValue = bars.maxOfOrNull { maxOf(it.primaryPaise, it.secondaryPaise) }?.coerceAtLeast(1L) ?: 1L
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
        ) {
            if (bars.isEmpty()) return@Canvas
            val slot = size.width / bars.size
            val barWidth = slot * 0.22f
            val gap = slot * 0.06f
            val bottom = size.height
            bars.forEachIndexed { index, bar ->
                val center = slot * (index + 0.5f)
                val primaryHeight = (bar.primaryPaise.toFloat() / maxValue) * (size.height * 0.92f)
                val secondaryHeight = (bar.secondaryPaise.toFloat() / maxValue) * (size.height * 0.92f)
                val baseRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                if (secondaryHeight > 0f) {
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(center - barWidth - gap / 2, bottom - secondaryHeight),
                        size = Size(barWidth, secondaryHeight),
                        cornerRadius = baseRadius
                    )
                } else {
                    drawRoundRect(
                        color = primaryColor.copy(alpha = 0.18f),
                        topLeft = Offset(center - barWidth - gap / 2, bottom - 3f),
                        size = Size(barWidth, 3f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
                if (primaryHeight > 0f) {
                    drawRoundRect(
                        color = secondaryColor,
                        topLeft = Offset(center + gap / 2, bottom - primaryHeight),
                        size = Size(barWidth, primaryHeight),
                        cornerRadius = baseRadius
                    )
                } else {
                    drawRoundRect(
                        color = secondaryColor.copy(alpha = 0.18f),
                        topLeft = Offset(center + gap / 2, bottom - 3f),
                        size = Size(barWidth, 3f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            bars.forEach { bar ->
                Text(
                    bar.label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MiniBarChart(
    values: List<Long>,
    labels: List<String>,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val maxValue = values.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    Column(modifier = modifier) {
        Row(
            Modifier.fillMaxWidth().height(86.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEachIndexed { index, value ->
                val fraction = value.toFloat() / maxValue
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((8 + (fraction * 66)).dp)
                            .background(
                                color = if (value == 0L) tint.copy(alpha = 0.14f) else tint.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp)
                            )
                    )
                    Text(
                        labels.getOrNull(index).orEmpty(),
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
