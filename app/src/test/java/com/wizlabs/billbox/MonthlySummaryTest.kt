package com.wizlabs.billbox

import com.wizlabs.billbox.engine.Bucket
import com.wizlabs.billbox.engine.ExpiringList
import com.wizlabs.billbox.engine.MonthlySummary
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthlySummaryTest {
    private fun b(date: String, amt: Double?, cat: Category? = null, warranty: String? = null, id: String = date + amt) =
        Bill(id = id, store = "S", product = "P", invoiceDate = LocalDate.parse(date), amount = amt, category = cat, warrantyUntil = warranty?.let { LocalDate.parse(it) })

    private val today = LocalDate.of(2026, 12, 12)
    private val bills = listOf(
        b("2026-12-01", 1000.0, Category.ELECTRONICS), b("2026-12-10", 250.5, Category.GROCERY), b("2026-12-11", 3000.0, Category.ELECTRONICS),
        b("2026-12-12", null, Category.FUEL), b("2026-11-30", 99.0, Category.OTHER), b("2025-12-20", 500.0), b("2025-11-01", 700.0),
    )

    @Test fun thisMonthTotalCountAndTopCategory() {
        val m = MonthlySummary.thisMonth(bills, today)
        assertEquals(4250.5, m.total, 0.001); assertEquals(4, m.count); assertEquals(Category.ELECTRONICS, m.top?.category)
    }
    @Test fun billWithoutAmountCountsButAddsNothing() {
        val m = MonthlySummary.thisMonth(bills, today)
        assertEquals(1, m.byCategory.first { it.category == Category.FUEL }.count); assertEquals(0.0, m.byCategory.first { it.category == Category.FUEL }.total, 0.0)
    }
    @Test fun emptyMonthHasNoTop() { assertNull(MonthlySummary.month(bills, YearMonth.of(2026, 5)).top) }
    @Test fun lastTwelveMonthsNewestFirstWithHoles() {
        val l = MonthlySummary.last(bills, 12, today)
        assertEquals(12, l.size); assertEquals(YearMonth.of(2026, 12), l.first().month); assertEquals(YearMonth.of(2026, 1), l.last().month)
        assertEquals(99.0, l[1].total, 0.0); assertEquals(0, l[2].count)
    }
    @Test fun monthsOutsideTheWindowAreLeftOut() { assertTrue(MonthlySummary.last(bills, 12, today).none { it.month == YearMonth.of(2025, 12) }) }
    @Test fun fractionIsRelativeToBiggestMonth() {
        val l = MonthlySummary.last(bills, 12, today)
        assertEquals(1f, MonthlySummary.fraction(l.first(), l), 0f); assertEquals(0f, MonthlySummary.fraction(l[2], l), 0f)
    }
    @Test fun yearBoundary() {
        val m = MonthlySummary.last(bills, 3, LocalDate.of(2026, 1, 15))
        assertEquals(listOf(YearMonth.of(2026, 1), YearMonth.of(2025, 12), YearMonth.of(2025, 11)), m.map { it.month })
        assertEquals(500.0, m[1].total, 0.0)
    }

    @Test fun expiringBuckets() {
        val l = listOf(
            b("2026-01-01", 1.0, warranty = "2026-12-12", id = "today"), b("2026-01-01", 1.0, warranty = "2027-01-11", id = "d30"),
            b("2026-01-01", 1.0, warranty = "2027-01-12", id = "d31"), b("2026-01-01", 1.0, warranty = "2027-03-12", id = "d90"),
            b("2026-01-01", 1.0, warranty = "2027-03-13", id = "d91"), b("2026-01-01", 1.0, warranty = "2026-12-11", id = "ended"),
            b("2024-01-01", 1.0, warranty = "2025-01-01", id = "old"), b("2026-01-01", 1.0, id = "none"),
        )
        val g = ExpiringList.group(l, today)
        assertEquals(listOf("today", "d30"), g[Bucket.WITHIN_30]!!.map { it.id })
        assertEquals(listOf("d31", "d90"), g[Bucket.WITHIN_90]!!.map { it.id })
        assertEquals(listOf("ended"), g[Bucket.EXPIRED]!!.map { it.id })
        assertEquals(4, ExpiringList.count(l, today))
    }
    @Test fun sortedByEndDate() {
        val l = listOf(b("2026-01-01", 1.0, warranty = "2026-12-30", id = "b"), b("2026-01-01", 1.0, warranty = "2026-12-20", id = "a"))
        assertEquals(listOf("a", "b"), ExpiringList.group(l, today)[Bucket.WITHIN_30]!!.map { it.id })
    }
    @Test fun nextWarrantyForWidget() {
        val l = listOf(b("2026-01-01", 1.0, warranty = "2026-12-01", id = "past"), b("2026-01-01", 1.0, warranty = "2027-05-01", id = "far"), b("2026-01-01", 1.0, warranty = "2026-12-20", id = "near"))
        assertEquals("near", ExpiringList.next(l, today)?.id); assertNull(ExpiringList.next(emptyList(), today))
    }
}
