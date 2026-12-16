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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class IncomeExpenseBarItem(
    val label: String,
    val income: Double,
    val expense: Double
)

@Composable
fun IncomeExpenseBarChart(
    items: List<IncomeExpenseBarItem>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 190.dp
) {
    if (items.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.size(chartHeight)
        ) {
            Text("No monthly data available", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    val maxVal = (items.flatMap { listOf(it.income, it.expense) }.maxOrNull() ?: 1.0).coerceAtLeast(100.0)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Income vs Expense Comparison",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .padding(horizontal = 16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val singleBarWidth = 18.dp.toPx()
                val gapBetweenPair = 4.dp.toPx()
                val groupWidth = singleBarWidth * 2 + gapBetweenPair
                val availableWidth = size.width
                val availableHeight = size.height - 20.dp.toPx()
                val spacing = (availableWidth - (items.size * groupWidth)) / (items.size + 1).coerceAtLeast(1)

                items.forEachIndexed { index, item ->
                    val groupX = spacing + index * (groupWidth + spacing)

                    // Green Income Bar
                    val incomeHeight = ((item.income / maxVal) * availableHeight).toFloat()
                    val incomeY = availableHeight - incomeHeight
                    drawRoundRect(
                        color = Color(0xFF2E7D32),
                        topLeft = Offset(groupX, incomeY),
                        size = Size(singleBarWidth, incomeHeight.coerceAtLeast(6f)),
                        cornerRadius = CornerRadius(8f, 8f)
                    )

                    // Red Expense Bar
                    val expenseHeight = ((item.expense / maxVal) * availableHeight).toFloat()
                    val expenseY = availableHeight - expenseHeight
                    drawRoundRect(
                        color = Color(0xFFD32F2F),
                        topLeft = Offset(groupX + singleBarWidth + gapBetweenPair, expenseY),
                        size = Size(singleBarWidth, expenseHeight.coerceAtLeast(6f)),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }
    }
}
