package com.wizlabs.billbox.model

import java.time.LocalDate

/** Keys of the optional item details (2.1.0). The [key] is what is written to bill.json, so never rename one. */
enum class DetailKey(val key: String, val mono: Boolean = false) {
    VEHICLE_NO("vehicleNo", true), PART_TYPE("partType"), TYRE_POSITION("tyrePosition"), BRAND("brand"), SIZE("size", true),
    ODOMETER("odometerKm", true), FITTED_ON("fittedOn", true),
    MODEL("model"), SERIAL("serial", true),
    ITEM("item"), METAL("metal"), PURITY("purity", true), WEIGHT_G("weightG", true), HUID("huid", true);

    companion object {
        fun of(key: String): DetailKey? = entries.firstOrNull { it.key == key }
    }
}

/** Which group of detail fields a category shows in the editor. */
enum class DetailGroup { NONE, VEHICLE, DEVICE, JEWELLERY }

/** Chip values are stored as these codes (never translated text) so every locale reads the same file. */
enum class PartType { TYRE, BATTERY, SERVICE, OTHER }
enum class TyrePosition { FRONT_LEFT, FRONT_RIGHT, REAR_LEFT, REAR_RIGHT, SPARE, ALL_FOUR }
enum class Metal { GOLD, SILVER, PLATINUM, DIAMOND, OTHER }

/** Pure helpers for item details: grouping, validation, normalising and "same vehicle" matching. */
object ItemDetails {
    const val TERMS_MAX = 200

    fun groupOf(c: Category?): DetailGroup = when (c) {
        Category.VEHICLE -> DetailGroup.VEHICLE
        Category.ELECTRONICS, Category.PHONES -> DetailGroup.DEVICE
        Category.JEWELLERY -> DetailGroup.JEWELLERY
        else -> DetailGroup.NONE
    }

    fun keysOf(g: DetailGroup): List<DetailKey> = when (g) {
        DetailGroup.NONE -> emptyList()
        DetailGroup.VEHICLE -> listOf(DetailKey.VEHICLE_NO, DetailKey.PART_TYPE, DetailKey.TYRE_POSITION, DetailKey.BRAND, DetailKey.SIZE, DetailKey.ODOMETER, DetailKey.FITTED_ON)
        DetailGroup.DEVICE -> listOf(DetailKey.BRAND, DetailKey.MODEL, DetailKey.SERIAL)
        DetailGroup.JEWELLERY -> listOf(DetailKey.ITEM, DetailKey.METAL, DetailKey.PURITY, DetailKey.WEIGHT_G, DetailKey.HUID)
    }

    /** Upper-case, trimmed, inner spaces collapsed. What is stored and shown. */
    fun cleanVehicleNo(s: String): String = s.trim().uppercase().replace(Regex("\\s+"), " ")

    /** Letters and digits only, upper-case: "MH 12 AB-1234" and "mh12ab1234" match. */
    fun vehicleKey(s: String?): String = s.orEmpty().filter { it.isLetterOrDigit() }.uppercase()

    /** A 15-digit IMEI is checked only when the text is all digits; anything else is free text (a serial number). */
    fun imeiValid(s: String): Boolean {
        val t = s.trim()
        if (t.isEmpty() || !t.all { it in '0'..'9' }) return true
        return t.length == 15
    }

    fun cleanHuid(s: String): String = s.trim().uppercase().filter { it.isLetterOrDigit() }.take(6)

    /** HUID is 6 letters or digits. Empty is allowed. */
    fun huidValid(s: String): Boolean = s.isEmpty() || (s.length == 6 && s.all { it.isLetterOrDigit() })

    /** Whole kilometres from what was typed ("42,180", "42 180"); null when empty or too long. */
    fun parseOdometer(s: String): Long? = s.filter { it.isDigit() }.takeIf { it.isNotEmpty() && it.length <= 9 }?.toLongOrNull()

    /** Indian grouping for the odometer: 42,180 and 1,25,000. */
    fun groupKm(km: Long): String {
        val d = km.toString()
        if (d.length <= 3) return d
        return d.dropLast(3).reversed().chunked(2).joinToString(",").reversed() + "," + d.takeLast(3)
    }

    /** Grams as typed (comma or dot), up to 3 decimals; null when empty or invalid. */
    fun parseWeight(s: String): Double? = if (weightValid(s) && s.isNotBlank()) s.replace(',', '.').trim().toDouble() else null

    fun weightText(v: Double): String = java.math.BigDecimal.valueOf(v).setScale(3, java.math.RoundingMode.HALF_UP).toPlainString()

    fun weightValid(s: String): Boolean {
        if (s.isBlank()) return true
        val d = s.replace(',', '.').trim()
        val v = d.toDoubleOrNull() ?: return false
        return v >= 0 && d.substringAfter('.', "").length <= 3
    }

    fun fittedOn(b: Bill): LocalDate? = b.details[DetailKey.FITTED_ON.key]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    /** Removes empty values and keys of another category group; keys this app does not know are kept. */
    fun cleaned(category: Category?, raw: Map<String, String>): Map<String, String> {
        val own = keysOf(groupOf(category)).map { it.key }.toSet()
        val known = DetailKey.entries.map { it.key }.toSet()
        return raw.filter { (k, v) -> v.isNotBlank() && (k in own || k !in known) }
    }

    /** Every searchable detail value plus the warranty terms. */
    fun searchText(b: Bill): List<String> = b.details.values.toList() + b.warrantyTerms

    /** Other bills with the same (normalised) vehicle number, newest first. */
    fun sameVehicle(all: List<Bill>, b: Bill): List<Bill> {
        val k = vehicleKey(b.details[DetailKey.VEHICLE_NO.key])
        if (k.isEmpty()) return emptyList()
        return all.filter { it.id != b.id && vehicleKey(it.details[DetailKey.VEHICLE_NO.key]) == k }.sortedByDescending { it.invoiceDate }
    }

    /** "key=value; key=value" for the CSV. Known keys in enum order, unknown keys after. */
    fun csv(d: Map<String, String>): String {
        val order = DetailKey.entries.map { it.key }
        val keys = d.keys.sortedWith(compareBy({ order.indexOf(it).let { i -> if (i < 0) Int.MAX_VALUE else i } }, { it }))
        return keys.filter { d.getValue(it).isNotBlank() }.joinToString("; ") { "$it=${d.getValue(it)}" }
    }
}
