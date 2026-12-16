package com.example.ai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale

data class PieChartSection(
    val category: String,
    val amount: Double,
    val color: Color
)

@Composable
fun CategoryPieChart(
    sections: List<PieChartSection>,
    totalAmount: Double,
    centerLabel: String = "Total Debits",
    modifier: Modifier = Modifier,
    chartSize: Dp = 190.dp,
    strokeWidth: Dp = 16.dp
) {
    val total = if (totalAmount > 0) totalAmount else sections.sumOf { it.amount }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(chartSize)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = strokeWidth.toPx()
            var startAngle = -90f

            if (sections.isEmpty() || total <= 0.0) {
                // Background empty ring
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            } else {
                sections.forEach { section ->
                    val sweepAngle = ((section.amount / total) * 360f).toFloat()
                    if (sweepAngle > 0f) {
                        drawArc(
                            color = section.color,
                            startAngle = startAngle,
                            sweepAngle = (sweepAngle - 3f).coerceAtLeast(1f), // Small gap between slices
                            useCenter = false,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                        )
                        startAngle += sweepAngle
                    }
                }
            }
        }

        // Center Text Box without overlapping
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = strokeWidth + 12.dp)
        ) {
            Text(
                text = "₹ ${String.format(Locale.getDefault(), "%.2f", totalAmount)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}
