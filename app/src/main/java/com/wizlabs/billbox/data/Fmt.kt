package com.wizlabs.billbox.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object Fmt {

    fun date(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
    fun month(d: LocalDate): String = d.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    /** Indian digit grouping: 12,34,567.50. Paise are shown only when present. */
    fun money(v: Double): String {
        val neg = v < 0
        val paise = (abs(v) * 100).roundToLong()
        val rupees = paise / 100
        val rem = paise % 100
        val digits = rupees.toString()
        val grouped = if (digits.length <= 3) digits else {
            val last3 = digits.takeLast(3)
            val rest = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
            "$rest,$last3"
        }
        val s = if (rem == 0L) grouped else "$grouped.${rem.toString().padStart(2, '0')}"
        return if (neg) "-$s" else s
    }

    /** The currency amounts are shown in (Settings). A label only: nothing is converted. Set from the saved settings. */
    @Volatile var currency: String = "INR"

    data class Cur(val code: String, val symbol: String, val label: String)

    /** Shown in Settings, in this order. Symbols that clash ("$", "kr") use the code so nobody misreads them. */
    val CURRENCIES = listOf(
        Cur("INR", "₹", "Indian rupee"), Cur("USD", "$", "US dollar"), Cur("EUR", "€", "Euro"), Cur("GBP", "£", "Pound sterling"),
        Cur("AED", "AED ", "UAE dirham"), Cur("SAR", "SAR ", "Saudi riyal"), Cur("IDR", "Rp ", "Indonesian rupiah"),
        Cur("BRL", "R$ ", "Brazilian real"), Cur("PKR", "Rs ", "Pakistani rupee"), Cur("BDT", "৳", "Bangladeshi taka"),
    )

    fun cur(code: String = currency): Cur = CURRENCIES.firstOrNull { it.code == code } ?: CURRENCIES.first()

    /** Amount without a symbol: Indian grouping for INR, the phone's own grouping for everything else (no conversion). */
    fun money(v: Double, code: String): String {
        if (code == "INR") return money(v)
        val nf = java.text.NumberFormat.getNumberInstance(Locale.getDefault())
        val digits = if (code == "IDR") 0 else 2
        // Like the rupee format: cents only when there are some ("1,299" or "1,299.50").
        nf.minimumFractionDigits = if (digits == 0 || (abs(v) * 100).roundToLong() % 100 == 0L) 0 else 2
        nf.maximumFractionDigits = digits
        return nf.format(v)
    }

    /** Symbol + amount in the chosen currency ("₹1,299.50", "$1,299.50", "AED 1,299.50"). */
    fun amount(v: Double, code: String = currency): String {
        val body = money(v, code)
        return if (body.startsWith("-")) "-" + cur(code).symbol + body.drop(1) else cur(code).symbol + body
    }

    /** "Warranty ends in 12 days", "Warranty ended 3 months ago". */
    fun warranty(until: LocalDate, today: LocalDate = LocalDate.now()): String {
        val days = ChronoUnit.DAYS.between(today, until)
        return when {
            days == 0L -> "Warranty ends today"
            days > 0 -> "Warranty ends in ${span(days)}"
            else -> "Warranty ended ${span(-days)} ago"
        }
    }

    private fun span(days: Long): String = when {
        days < 45 -> "$days day${if (days == 1L) "" else "s"}"
        days < 365 * 2 -> "${(days / 30.4).roundToLong()} months"
        else -> "${days / 365} years"
    }

    fun ago(millis: Long, now: Long = System.currentTimeMillis()): String {
        val s = (now - millis) / 1000
        return when {
            s < 60 -> "just now"
            s < 3600 -> "${s / 60} min ago"
            s < 86400 -> "${s / 3600} h ago"
            else -> "${s / 86400} d ago"
        }
    }

    /** Parses what the user typed in the amount box ("1,299.50", "₹ 499"). */
    fun parseAmount(s: String): Double? = s.replace(Regex("[^0-9.\\-]"), "").takeIf { it.isNotEmpty() }?.toDoubleOrNull()
}
