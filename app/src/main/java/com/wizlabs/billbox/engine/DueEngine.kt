package com.wizlabs.billbox.engine

import com.wizlabs.billbox.model.DueBill
import com.wizlabs.billbox.model.Payment
import com.wizlabs.billbox.model.Repeat
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

enum class DueKind { OVERDUE, TODAY, SOON, LATER, PAID }

/** Where a due bill stands today. [days] is days until due (negative = overdue by that many). */
data class DueStatus(val kind: DueKind, val days: Int)

/** Pure maths for bills with a due date (2.4.0). No Android types. */
object DueEngine {
    const val SOON_DAYS = 7
    /** Reminders: three days before, the day before and on the day. */
    val OFFSETS = listOf(3, 1, 0)

    /** The date [months] months after [from], on [anchorDay] or the last day of that month when it is shorter. */
    fun addMonths(from: LocalDate, months: Int, anchorDay: Int): LocalDate {
        val ym = YearMonth.from(from).plusMonths(months.toLong())
        return ym.atDay(anchorDay.coerceIn(1, ym.lengthOfMonth()))
    }

    /** The due date that follows [b]'s current one. A one-off bill has none. */
    fun nextDue(b: DueBill): LocalDate? =
        if (b.repeat == Repeat.NONE) null else addMonths(b.dueDate, b.repeat.months, b.anchorDay)

    /**
     * Marks [b] paid on [today]: the payment goes into the history; a repeating bill rolls to its next due date, a one-off
     * bill becomes done. [paidAmount] defaults to the bill's amount.
     */
    fun markPaid(b: DueBill, today: LocalDate, now: Long = System.currentTimeMillis(), paidAmount: Double? = b.amount): DueBill {
        val pay = Payment(dueWas = b.dueDate, paidOn = today, amount = paidAmount)
        val next = nextDue(b)
        return b.copy(
            history = b.history + pay, dueDate = next ?: b.dueDate, done = next == null, updatedAt = now,
        )
    }

    /** Undoes the last Paid tap: the bill goes back to the date it was due and the payment leaves the history. */
    fun undoPaid(b: DueBill, now: Long = System.currentTimeMillis()): DueBill {
        val last = b.history.lastOrNull() ?: return b
        return b.copy(history = b.history.dropLast(1), dueDate = last.dueWas, done = false, updatedAt = now)
    }

    fun status(b: DueBill, today: LocalDate): DueStatus {
        if (b.done) return DueStatus(DueKind.PAID, 0)
        val d = ChronoUnit.DAYS.between(today, b.dueDate).toInt()
        val kind = when {
            d < 0 -> DueKind.OVERDUE
            d == 0 -> DueKind.TODAY
            d <= SOON_DAYS -> DueKind.SOON
            else -> DueKind.LATER
        }
        return DueStatus(kind, d)
    }

    fun live(all: List<DueBill>): List<DueBill> = all.filter { !it.deleted }

    /** Unpaid bills, most urgent first (overdue, then by date). */
    fun open(all: List<DueBill>): List<DueBill> = live(all).filter { !it.done }.sortedWith(compareBy({ it.dueDate }, { it.name.lowercase() }))

    /** The "Due soon" strip: overdue plus anything due within [days], at most [limit]. */
    fun dueSoon(all: List<DueBill>, today: LocalDate, days: Int = 14, limit: Int = 8): List<DueBill> =
        open(all).filter { ChronoUnit.DAYS.between(today, it.dueDate) <= days }.take(limit)

    fun paidOneOffs(all: List<DueBill>): List<DueBill> = live(all).filter { it.done }.sortedByDescending { it.history.lastOrNull()?.paidOn }

    /** Total still to pay among [open] bills with an amount. */
    fun totalOpen(all: List<DueBill>): Double = open(all).sumOf { it.amount ?: 0.0 }

    // ---- Reminders ----

    data class Due(val billId: String, val offset: Int, val daysLeft: Int)
    data class Result(val due: List<Due>, val mark: Set<String>)

    /** The key includes the due date, so a bill that rolled to its next month reminds again without any clean-up. */
    fun key(b: DueBill, offset: Int) = "${b.id}:${b.dueDate}:$offset"

    /**
     * Reminders to post today (3 days / 1 day / on the day). Overdue and paid bills are skipped. A bill added with 2 days
     * left only gets the 1-day reminder (the larger one is marked at the same time), so nobody gets two at once.
     */
    fun dueToday(all: List<DueBill>, today: LocalDate, notified: Set<String>): Result {
        val due = mutableListOf<Due>()
        val mark = mutableSetOf<String>()
        for (b in open(all)) {
            val left = ChronoUnit.DAYS.between(today, b.dueDate).toInt()
            if (left < 0) continue
            val reached = OFFSETS.filter { left <= it }
            if (reached.isEmpty()) continue
            if (reached.none { key(b, it) !in notified }) continue
            due += Due(b.id, reached.min(), left)
            reached.forEach { mark += key(b, it) }
        }
        return Result(due.sortedBy { it.daysLeft }, mark)
    }

    /** Keeps only keys of bills that still exist, are unpaid and still have that due date. */
    fun prune(notified: Set<String>, all: List<DueBill>): Set<String> {
        val live = open(all).associate { it.id to it.dueDate.toString() }
        return notified.filter { k ->
            val parts = k.split(':')
            parts.size == 3 && live[parts[0]] == parts[1]
        }.toSet()
    }

    // ---- Sync merge ----

    /** Union by id; the copy with the newer [DueBill.updatedAt] wins (ties keep the local one). Tombstones travel too. */
    fun merge(local: List<DueBill>, remote: List<DueBill>): List<DueBill> {
        val byId = LinkedHashMap<String, DueBill>()
        local.forEach { byId[it.id] = it }
        remote.forEach { r -> val l = byId[r.id]; if (l == null || r.updatedAt > l.updatedAt) byId[r.id] = r }
        return byId.values.toList()
    }
}
