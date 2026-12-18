package com.wizlabs.billbox.engine

import java.time.LocalDate
import java.time.Month
import java.util.Locale

data class ParsedReceipt(val amount: Double?, val date: LocalDate?) {
    val isEmpty get() = amount == null && date == null
}

/** Finds the total and the invoice date in text read from a receipt photo. Pure Kotlin; the user always confirms the result. */
object ReceiptParser {
    private val strongKeys = Regex("(grand\\s*total|total\\s*amount|net\\s*(amount|payable)|amount\\s*(payable|due|paid)|total\\s*payable|balance\\s*due|total\\s*due|invoice\\s*total|bill\\s*amount)", RegexOption.IGNORE_CASE)
    private val weakKeys = Regex("\\b(total|amount|amt|paid|payable|net)\\b", RegexOption.IGNORE_CASE)
    private val skipKeys = Regex("(sub\\s*-?\\s*total|tax|gst|cgst|sgst|igst|vat|discount|saving|change|tender|round|mrp|qty|quantity|points|gstin|invoice\\s*(no|number)|order\\s*(no|id)|card|upi\\s*ref)", RegexOption.IGNORE_CASE)
    private val number = Regex("(?<![\\d.,])(\\d{1,3}(?:,\\d{2,3})+(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)(?![\\d])")
    private val currency = Regex("(₹|rs\\.?|inr|\\$|€|£)\\s*", RegexOption.IGNORE_CASE)

    fun parse(text: String, today: LocalDate = LocalDate.now()): ParsedReceipt =
        ParsedReceipt(amount(text), date(text, today))

    private fun numbersIn(line: String): List<Double> =
        number.findAll(line).mapNotNull { it.groupValues[1].replace(",", "").toDoubleOrNull() }.filter { it > 0 && it < 100_000_000 }.toList()

    fun amount(text: String): Double? {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        fun valueFor(i: Int): Double? {
            numbersIn(lines[i]).lastOrNull()?.let { return it }
            // "TOTAL" on one line, the number on the next
            return lines.getOrNull(i + 1)?.takeIf { skipKeys.find(it) == null }?.let { numbersIn(it).lastOrNull() }
        }
        // The biggest number that is marked as money or has paise.
        fun biggestMoney(): Double? = lines.filter { skipKeys.find(it) == null }.flatMap { l ->
            val marked = currency.containsMatchIn(l)
            number.findAll(l).filter { marked || it.groupValues[1].contains('.') }.mapNotNull { it.groupValues[1].replace(",", "").toDoubleOrNull() }.toList()
        }.filter { it > 0 }.maxOrNull()

        for (keys in listOf(strongKeys, weakKeys)) {
            val hits = lines.indices.filter { keys.containsMatchIn(lines[it]) && (keys === strongKeys || skipKeys.find(lines[it]) == null) }
            // The last "total" on a receipt is usually the final one.
            hits.reversed().forEach { i -> valueFor(i)?.let { return it } }
            // A "Grand total" label with no number beside it: text readers often return the labels as one column and the numbers as another.
            // The grand total is the biggest amount on the bill, so do not let a weak word like "paid" pick the first number of that column.
            if (keys === strongKeys && hits.isNotEmpty()) biggestMoney()?.let { return it }
        }
        return biggestMoney()
    }

    private val monthNames = Month.entries.associateBy { it.getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH).lowercase().trimEnd('.') } +
        Month.entries.associateBy { it.getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH).lowercase() } + mapOf("sept" to Month.SEPTEMBER)
    private val numeric = Regex("(?<!\\d)(\\d{1,2})[/\\-.](\\d{1,2})[/\\-.](\\d{4}|\\d{2})(?!\\d)")
    private val iso = Regex("(?<!\\d)(\\d{4})[/\\-.](\\d{1,2})[/\\-.](\\d{1,2})(?!\\d)")
    private val dMonY = Regex("(?<!\\d)(\\d{1,2})(?:st|nd|rd|th)?[\\s\\-/,.]*([A-Za-z]{3,9})\\.?[\\s\\-/,.]*(\\d{4}|\\d{2})(?!\\d)")
    private val monDY = Regex("([A-Za-z]{3,9})\\.?\\s+(\\d{1,2})(?:st|nd|rd|th)?,?\\s+(\\d{4})(?!\\d)")
    private val dateKeys = Regex("(date|dated|invoice|bill|inv)", RegexOption.IGNORE_CASE)

    private fun mk(y: Int, m: Int, d: Int, today: LocalDate): LocalDate? {
        val year = if (y < 100) 2000 + y else y
        return runCatching { LocalDate.of(year, m, d) }.getOrNull()?.takeIf { it.year >= 2000 && !it.isAfter(today.plusDays(1)) }
    }

    /** Day first (Indian bills). The line with "date"/"invoice" wins, otherwise the first valid date in the text. */
    fun date(text: String, today: LocalDate = LocalDate.now()): LocalDate? {
        fun inLine(l: String): List<LocalDate> {
            val out = mutableListOf<Pair<Int, LocalDate>>()
            iso.findAll(l).forEach { m -> mk(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt(), today)?.let { out += m.range.first to it } }
            numeric.findAll(l).forEach { m -> mk(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1].toInt(), today)?.let { out += m.range.first to it } }
            dMonY.findAll(l).forEach { m ->
                val mon = monthNames[m.groupValues[2].lowercase()] ?: return@forEach
                mk(m.groupValues[3].toInt(), mon.value, m.groupValues[1].toInt(), today)?.let { out += m.range.first to it }
            }
            monDY.findAll(l).forEach { m ->
                val mon = monthNames[m.groupValues[1].lowercase()] ?: return@forEach
                mk(m.groupValues[3].toInt(), mon.value, m.groupValues[2].toInt(), today)?.let { out += m.range.first to it }
            }
            return out.sortedBy { it.first }.map { it.second }
        }
        val lines = text.lines()
        lines.filter { dateKeys.containsMatchIn(it) }.forEach { l -> inLine(l).firstOrNull()?.let { return it } }
        lines.forEach { l -> inLine(l).firstOrNull()?.let { return it } }
        return null
    }
}
