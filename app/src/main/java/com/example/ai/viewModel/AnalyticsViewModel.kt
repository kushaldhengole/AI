package com.example.ai.viewModel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.data.dao.TransactionDao
import com.example.ai.ui.categoryColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CategoryExpense(
    val category: String,
    val amount: Double,
    val percentage: Float,
    val color: Color,
    val count: Int
)

data class MonthAnalyticsState(
    val selectedMonth: String = "All Months",
    val availableMonths: List<String> = emptyList(),
    val totalExpense: Double = 0.0,
    val categoryExpenses: List<CategoryExpense> = emptyList(),
    val topCategory: String = "None",
    val topCategoryAmount: Double = 0.0
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    transactionDao: TransactionDao
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow("All Months")

    val uiState: StateFlow<MonthAnalyticsState> = combine(
        transactionDao.observeAllTransactions(),
        _selectedMonth
    ) { transactions, monthFilter ->
        val debits = transactions.filter { it.transactionType.equals("DEBIT", ignoreCase = true) }

        val months = debits.map {
            if (it.date.length >= 7) it.date.substring(0, 7) else "Other"
        }.distinct().sortedDescending()

        val availableMonths = listOf("All Months") + months

        val filteredDebits = if (monthFilter == "All Months") {
            debits
        } else {
            debits.filter { it.date.startsWith(monthFilter) }
        }

        val totalExp = filteredDebits.sumOf { it.amount }
        val groupedByCategory = filteredDebits.groupBy { it.category }

        val categoryList = groupedByCategory.map { (cat, list) ->
            val sum = list.sumOf { it.amount }
            val pct = if (totalExp > 0) (sum / totalExp).toFloat() else 0f
            CategoryExpense(
                category = cat,
                amount = sum,
                percentage = pct,
                color = categoryColors[cat] ?: Color(0xFF78909C),
                count = list.size
            )
        }.sortedByDescending { it.amount }

        val top = categoryList.firstOrNull()

        MonthAnalyticsState(
            selectedMonth = monthFilter,
            availableMonths = availableMonths,
            totalExpense = totalExp,
            categoryExpenses = categoryList,
            topCategory = top?.category ?: "None",
            topCategoryAmount = top?.amount ?: 0.0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonthAnalyticsState()
    )

    fun selectMonth(month: String) {
        _selectedMonth.value = month
    }
}
