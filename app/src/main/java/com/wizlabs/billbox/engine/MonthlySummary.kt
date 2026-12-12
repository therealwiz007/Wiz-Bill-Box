package com.wizlabs.billbox.engine

import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.Category
import java.time.LocalDate
import java.time.YearMonth

/** One month of bills by invoice date. Bills without an amount count as bills but add nothing to the total. */
data class MonthStat(
    val month: YearMonth,
    val total: Double,
    val count: Int,
    /** Spent per category, biggest first; bills with no category are filed under null. */
    val byCategory: List<CategoryStat>,
) {
    val top: CategoryStat? get() = byCategory.firstOrNull { it.total > 0 }
}

data class CategoryStat(val category: Category?, val total: Double, val count: Int)

/** Pure engine for the "This month" card and the month picker screen. */
object MonthlySummary {
    fun month(bills: List<Bill>, ym: YearMonth): MonthStat {
        val inMonth = bills.filter { YearMonth.from(it.invoiceDate) == ym }
        val cats = inMonth.groupBy { it.category }
            .map { (c, l) -> CategoryStat(c, l.sumOf { it.amount ?: 0.0 }, l.size) }
            .sortedWith(compareByDescending<CategoryStat> { it.total }.thenByDescending { it.count }.thenBy { it.category?.ordinal ?: Int.MAX_VALUE })
        return MonthStat(ym, inMonth.sumOf { it.amount ?: 0.0 }, inMonth.size, cats)
    }

    fun thisMonth(bills: List<Bill>, today: LocalDate = LocalDate.now()): MonthStat = month(bills, YearMonth.from(today))

    /** The last [n] months, newest first, including empty ones so the list has no holes. */
    fun last(bills: List<Bill>, n: Int = 12, today: LocalDate = LocalDate.now()): List<MonthStat> {
        val now = YearMonth.from(today)
        return (0 until n).map { month(bills, now.minusMonths(it.toLong())) }
    }

    /** Share of the biggest month, for the bar widths (0..1). */
    fun fraction(stat: MonthStat, all: List<MonthStat>): Float {
        val max = all.maxOfOrNull { it.total } ?: 0.0
        return if (max <= 0.0) 0f else (stat.total / max).toFloat().coerceIn(0f, 1f)
    }
}
