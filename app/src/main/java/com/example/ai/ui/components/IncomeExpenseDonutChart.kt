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

@Composable
fun IncomeExpenseDonutChart(
    totalIncome: Double,
    totalExpenses: Double,
    modifier: Modifier = Modifier,
    chartSize: Dp = 190.dp,
    strokeWidth: Dp = 16.dp,
    incomeColor: Color = Color(0xFF2E7D32),
    expenseColor: Color = Color(0xFFD32F2F)
) {
    val total = totalIncome + totalExpenses
    val netBalance = totalIncome - totalExpenses

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(chartSize)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = strokeWidth.toPx()

            if (total <= 0.0) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            } else {
                val incomeSweep = ((totalIncome / total) * 360f).toFloat()
                val expenseSweep = ((totalExpenses / total) * 360f).toFloat()

                var startAngle = -90f

                // Draw Income arc (Green)
                if (incomeSweep > 0f) {
                    drawArc(
                        color = incomeColor,
                        startAngle = startAngle,
                        sweepAngle = (incomeSweep - 4f).coerceAtLeast(2f),
                        useCenter = false,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                    )
                    startAngle += incomeSweep
                }

                // Draw Expense arc (Red)
                if (expenseSweep > 0f) {
                    drawArc(
                        color = expenseColor,
                        startAngle = startAngle,
                        sweepAngle = (expenseSweep - 4f).coerceAtLeast(2f),
                        useCenter = false,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                    )
                }
            }
        }

        // Center Box showing Net Savings/Balance
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = strokeWidth + 12.dp)
        ) {
            Text(
                text = "₹ ${String.format(Locale.getDefault(), "%.2f", netBalance)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (netBalance >= 0) Color(0xFF2E7D32) else Color(0xFFD32F2F)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Net Balance",
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}
