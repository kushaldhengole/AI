package com.example.ai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class DualLineDataPoint(
    val dayLabel: String,
    val incomeAmount: Double,
    val expenseAmount: Double
)

@Composable
fun IncomeExpenseLineChart(
    dataPoints: List<DualLineDataPoint>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 190.dp
) {
    if (dataPoints.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.size(chartHeight)
        ) {
            Text("No daily trend data", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    val maxVal = (dataPoints.flatMap { listOf(it.incomeAmount, it.expenseAmount) }.maxOrNull() ?: 1.0).coerceAtLeast(100.0)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Income & Expense Trend Lines",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .padding(horizontal = 16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height - 20.dp.toPx()
                val stepX = width / (dataPoints.size - 1).coerceAtLeast(1)

                val incomePath = Path()
                val expensePath = Path()

                dataPoints.forEachIndexed { index, point ->
                    val x = index * stepX
                    val incomeY = height - ((point.incomeAmount / maxVal) * height).toFloat()
                    val expenseY = height - ((point.expenseAmount / maxVal) * height).toFloat()

                    if (index == 0) {
                        incomePath.moveTo(x, incomeY)
                        expensePath.moveTo(x, expenseY)
                    } else {
                        incomePath.lineTo(x, incomeY)
                        expensePath.lineTo(x, expenseY)
                    }

                    // Green Income Dot
                    drawCircle(color = Color(0xFF2E7D32), radius = 5.dp.toPx(), center = Offset(x, incomeY))
                    // Red Expense Dot
                    drawCircle(color = Color(0xFFD32F2F), radius = 5.dp.toPx(), center = Offset(x, expenseY))
                }

                drawPath(path = incomePath, color = Color(0xFF2E7D32), style = Stroke(width = 4.dp.toPx()))
                drawPath(path = expensePath, color = Color(0xFFD32F2F), style = Stroke(width = 4.dp.toPx()))
            }
        }
    }
}
