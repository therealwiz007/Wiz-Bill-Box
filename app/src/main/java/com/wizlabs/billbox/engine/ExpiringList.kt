package com.wizlabs.billbox.engine

import com.wizlabs.billbox.model.Bill
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Bucket { EXPIRED, WITHIN_30, WITHIN_90 }

/** "Warranties ending soon": ended, ending in 30 days, ending in 31 to 90 days. Sorted by end date inside each group. */
object ExpiringList {
    fun bucketOf(until: LocalDate, today: LocalDate): Bucket? {
        val d = ChronoUnit.DAYS.between(today, until)
        return when {
            d < 0 -> Bucket.EXPIRED
            d <= 30 -> Bucket.WITHIN_30
            d <= 90 -> Bucket.WITHIN_90
            else -> null
        }
    }

    /** [expiredDays] limits how far back "expired" goes (default one year), so the list stays about what needs a look. */
    fun group(bills: List<Bill>, today: LocalDate = LocalDate.now(), expiredDays: Long = 365): Map<Bucket, List<Bill>> {
        val withDate = bills.filter { it.warrantyUntil != null }
        fun inB(b: Bucket) = withDate.filter { bucketOf(it.warrantyUntil!!, today) == b }
        val expired = inB(Bucket.EXPIRED).filter { ChronoUnit.DAYS.between(it.warrantyUntil, today) <= expiredDays }
            .sortedByDescending { it.warrantyUntil }
        return linkedMapOf(
            Bucket.WITHIN_30 to inB(Bucket.WITHIN_30).sortedBy { it.warrantyUntil },
            Bucket.WITHIN_90 to inB(Bucket.WITHIN_90).sortedBy { it.warrantyUntil },
            Bucket.EXPIRED to expired,
        )
    }

    /** The bill whose warranty ends next (today or later), for the widget. */
    fun next(bills: List<Bill>, today: LocalDate = LocalDate.now()): Bill? =
        bills.filter { it.warrantyUntil?.let { d -> !d.isBefore(today) } == true }.minByOrNull { it.warrantyUntil!! }

    fun count(bills: List<Bill>, today: LocalDate = LocalDate.now()): Int =
        bills.count { b -> b.warrantyUntil?.let { bucketOf(it, today) == Bucket.WITHIN_30 || bucketOf(it, today) == Bucket.WITHIN_90 } == true }
}
