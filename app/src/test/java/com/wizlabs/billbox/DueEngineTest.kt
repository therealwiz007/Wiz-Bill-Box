package com.wizlabs.billbox

import com.wizlabs.billbox.engine.DueEngine
import com.wizlabs.billbox.engine.DueKind
import com.wizlabs.billbox.model.DueBill
import com.wizlabs.billbox.model.Repeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DueEngineTest {
    private fun d(s: String) = LocalDate.parse(s)
    private fun bill(due: String, repeat: Repeat = Repeat.MONTHLY, id: String = "b", amount: Double? = 1200.0, anchor: Int? = null) =
        DueBill(id = id, name = "Power", amount = amount, dueDate = d(due), repeat = repeat, anchorDay = anchor ?: d(due).dayOfMonth, createdAt = 1, updatedAt = 1)

    // ---- next-due maths ----
    @Test fun monthEndJan31GoesToFeb28() = assertEquals(d("2027-02-28"), DueEngine.addMonths(d("2027-01-31"), 1, 31))
    @Test fun monthEndJan31GoesToFeb29InLeapYear() = assertEquals(d("2028-02-29"), DueEngine.addMonths(d("2028-01-31"), 1, 31))
    @Test fun anchorBringsTheDayBackAfterAShortMonth() {
        val feb = DueEngine.nextDue(bill("2027-01-31"))!!
        assertEquals(d("2027-02-28"), feb)
        assertEquals(d("2027-03-31"), DueEngine.nextDue(bill("2027-02-28", anchor = 31))!!)
    }
    @Test fun monthlyDecemberRollsIntoNextYear() = assertEquals(d("2027-01-15"), DueEngine.nextDue(bill("2026-12-15")))
    @Test fun quarterlyAddsThreeMonths() = assertEquals(d("2027-04-10"), DueEngine.nextDue(bill("2027-01-10", Repeat.QUARTERLY)))
    @Test fun quarterlyNov30GoesToFeb28() = assertEquals(d("2027-02-28"), DueEngine.nextDue(bill("2026-11-30", Repeat.QUARTERLY)))
    @Test fun yearlyKeepsTheDate() = assertEquals(d("2028-06-05"), DueEngine.nextDue(bill("2027-06-05", Repeat.YEARLY)))
    @Test fun yearlyFeb29FallsBackThenReturns() {
        val a = bill("2028-02-29", Repeat.YEARLY)
        val y1 = DueEngine.nextDue(a)!!
        assertEquals(d("2029-02-28"), y1)
        assertEquals(d("2032-02-29"), DueEngine.addMonths(d("2028-02-29"), 48, 29))
    }
    @Test fun oneOffHasNoNextDue() = assertNull(DueEngine.nextDue(bill("2027-01-10", Repeat.NONE)))

    // ---- Paid ----
    @Test fun markPaidRollsRepeatingBillAndKeepsHistory() {
        val p = DueEngine.markPaid(bill("2027-01-31"), d("2027-01-29"), now = 5)
        assertEquals(d("2027-02-28"), p.dueDate)
        assertFalse(p.done)
        assertEquals(1, p.history.size)
        assertEquals(d("2027-01-31"), p.history[0].dueWas)
        assertEquals(d("2027-01-29"), p.history[0].paidOn)
        assertEquals(1200.0, p.history[0].amount!!, 0.0)
        assertEquals(5L, p.updatedAt)
    }
    @Test fun markPaidOnOneOffFinishesIt() {
        val p = DueEngine.markPaid(bill("2027-01-10", Repeat.NONE), d("2027-01-10"))
        assertTrue(p.done); assertEquals(d("2027-01-10"), p.dueDate)
    }
    @Test fun undoPaidRestoresDateAndHistory() {
        val b = bill("2027-01-31")
        val back = DueEngine.undoPaid(DueEngine.markPaid(b, d("2027-01-30")))
        assertEquals(b.dueDate, back.dueDate); assertTrue(back.history.isEmpty()); assertFalse(back.done)
    }
    @Test fun undoWithNothingPaidChangesNothing() { val b = bill("2027-01-31"); assertEquals(b, DueEngine.undoPaid(b)) }
    @Test fun anchorSurvivesSeveralRolls() {
        var b = bill("2027-01-31")
        repeat(3) { b = DueEngine.markPaid(b, d("2027-01-01")) }
        assertEquals(d("2027-04-30"), b.dueDate)
        b = DueEngine.markPaid(b, d("2027-04-01"))
        assertEquals(d("2027-05-31"), b.dueDate)
    }

    // ---- status + lists ----
    @Test fun statusKinds() {
        val today = d("2027-03-10")
        assertEquals(DueKind.OVERDUE, DueEngine.status(bill("2027-03-09"), today).kind)
        assertEquals(-1, DueEngine.status(bill("2027-03-09"), today).days)
        assertEquals(DueKind.TODAY, DueEngine.status(bill("2027-03-10"), today).kind)
        assertEquals(DueKind.SOON, DueEngine.status(bill("2027-03-17"), today).kind)
        assertEquals(DueKind.LATER, DueEngine.status(bill("2027-03-18"), today).kind)
        assertEquals(DueKind.PAID, DueEngine.status(bill("2027-03-10", Repeat.NONE).copy(done = true), today).kind)
    }
    @Test fun openSortsByDateAndSkipsPaidAndDeleted() {
        val list = listOf(bill("2027-03-20", id = "c"), bill("2027-03-01", id = "a"), bill("2027-03-10", id = "b").copy(done = true), bill("2027-03-05", id = "d").copy(deleted = true))
        assertEquals(listOf("a", "c"), DueEngine.open(list).map { it.id })
    }
    @Test fun dueSoonIncludesOverdueAndWindowOnly() {
        val today = d("2027-03-10")
        val list = listOf(bill("2027-03-01", id = "old"), bill("2027-03-24", id = "in14"), bill("2027-03-25", id = "in15"))
        assertEquals(listOf("old", "in14"), DueEngine.dueSoon(list, today).map { it.id })
    }
    @Test fun dueSoonLimit() {
        val list = (1..12).map { bill("2027-03-${10 + it % 5}", id = "x$it") }
        assertEquals(8, DueEngine.dueSoon(list, d("2027-03-10")).size)
    }
    @Test fun totalOpenIgnoresMissingAmountsAndPaid() {
        val list = listOf(bill("2027-03-20", amount = 100.0, id = "a"), bill("2027-03-21", amount = null, id = "b"), bill("2027-03-22", amount = 50.0, id = "c").copy(done = true))
        assertEquals(100.0, DueEngine.totalOpen(list), 0.0)
    }

    // ---- reminders 3 / 1 / 0 ----
    @Test fun threeDaysBeforeFiresOffset3() {
        val r = DueEngine.dueToday(listOf(bill("2027-03-13")), d("2027-03-10"), emptySet())
        assertEquals(1, r.due.size); assertEquals(3, r.due[0].offset); assertEquals(3, r.due[0].daysLeft)
    }
    @Test fun fourDaysBeforeFiresNothing() = assertTrue(DueEngine.dueToday(listOf(bill("2027-03-14")), d("2027-03-10"), emptySet()).due.isEmpty())
    @Test fun dayBeforeAndOnTheDay() {
        assertEquals(1, DueEngine.dueToday(listOf(bill("2027-03-11")), d("2027-03-10"), emptySet()).due[0].offset)
        assertEquals(0, DueEngine.dueToday(listOf(bill("2027-03-10")), d("2027-03-10"), emptySet()).due[0].offset)
    }
    @Test fun twoDaysLeftFiresTheThreeDayReminderOnce() {
        val b = bill("2027-03-12")
        val r = DueEngine.dueToday(listOf(b), d("2027-03-10"), emptySet())
        assertEquals(1, r.due.size); assertEquals(3, r.due[0].offset); assertEquals(2, r.due[0].daysLeft)
        assertEquals(setOf(DueEngine.key(b, 3)), r.mark)
    }
    @Test fun billAddedOnTheDayMarksEveryOffsetSoNobodyGetsThree() {
        val b = bill("2027-03-10")
        val r = DueEngine.dueToday(listOf(b), d("2027-03-10"), emptySet())
        assertEquals(1, r.due.size); assertEquals(3, r.mark.size)
    }
    @Test fun nothingRepeatsOnceNotified() {
        val b = bill("2027-03-13")
        val first = DueEngine.dueToday(listOf(b), d("2027-03-10"), emptySet())
        assertTrue(DueEngine.dueToday(listOf(b), d("2027-03-10"), first.mark).due.isEmpty())
    }
    @Test fun nextReminderStillFiresAfterTheFirst() {
        val b = bill("2027-03-13")
        val first = DueEngine.dueToday(listOf(b), d("2027-03-10"), emptySet())
        assertEquals(1, DueEngine.dueToday(listOf(b), d("2027-03-12"), first.mark).due[0].offset)
    }
    @Test fun overdueAndPaidAndDeletedAreSkipped() {
        val list = listOf(bill("2027-03-09", id = "a"), bill("2027-03-10", id = "b").copy(done = true), bill("2027-03-10", id = "c").copy(deleted = true))
        assertTrue(DueEngine.dueToday(list, d("2027-03-10"), emptySet()).due.isEmpty())
    }
    @Test fun rolledBillRemindsAgainBecauseTheKeyHasTheDate() {
        val b = bill("2027-03-10")
        val done = DueEngine.dueToday(listOf(b), d("2027-03-10"), emptySet()).mark
        val rolled = DueEngine.markPaid(b, d("2027-03-10"))
        assertTrue(DueEngine.dueToday(listOf(rolled), d("2027-04-10"), done).due.isNotEmpty())
    }
    @Test fun pruneDropsKeysOfMovedOrMissingBills() {
        val b = bill("2027-03-10")
        val keys = setOf(DueEngine.key(b, 3), "gone:2027-01-01:0", "b:2020-01-01:0")
        assertEquals(setOf(DueEngine.key(b, 3)), DueEngine.prune(keys, listOf(b)))
    }
    @Test fun twoBillsAreSortedByDaysLeft() {
        val r = DueEngine.dueToday(listOf(bill("2027-03-13", id = "a"), bill("2027-03-11", id = "b")), d("2027-03-10"), emptySet())
        assertEquals(listOf("b", "a"), r.due.map { it.billId })
    }

    // ---- merge ----
    @Test fun mergeKeepsTheNewerCopyAndTombstones() {
        val a1 = bill("2027-03-10", id = "a").copy(updatedAt = 1); val a2 = a1.copy(name = "New", updatedAt = 9)
        val gone = bill("2027-03-10", id = "g").copy(updatedAt = 3); val goneT = gone.copy(deleted = true, updatedAt = 8)
        val m = DueEngine.merge(listOf(a1, gone), listOf(a2, goneT, bill("2027-04-01", id = "n")))
        assertEquals("New", m.first { it.id == "a" }.name)
        assertTrue(m.first { it.id == "g" }.deleted)
        assertEquals(3, m.size)
    }
    @Test fun mergeTieKeepsLocal() {
        val l = bill("2027-03-10", id = "a").copy(name = "L", updatedAt = 5); val r = l.copy(name = "R")
        assertEquals("L", DueEngine.merge(listOf(l), listOf(r)).single().name)
    }
}
