package com.wizlabs.billbox.model

import java.time.LocalDate
import java.util.UUID

enum class ThemeMode { SYSTEM, DARK, LIGHT }

enum class Category(val label: String) {
    ELECTRONICS("Electronics"),
    APPLIANCES("Appliances"),
    GROCERY("Grocery"),
    FUEL("Fuel"),
    MEDICAL("Medical"),
    CLOTHING("Clothing"),
    FURNITURE("Furniture"),
    VEHICLE("Vehicle"),
    UTILITIES("Utilities"),
    RESTAURANT("Food & dining"),
    TRAVEL("Travel"),
    OTHER("Other"),
    // Appended in 2.1.0: stored by name, so older files never contain them and older apps read them as "no category".
    PHONES("Phones"),
    JEWELLERY("Jewellery");

    companion object {
        fun of(name: String?): Category? = entries.firstOrNull { it.name == name }
    }
}

enum class PaymentMode(val label: String) {
    CASH("Cash"), UPI("UPI"), CARD("Card"), NET_BANKING("Net banking"), EMI("EMI"), OTHER("Other");

    companion object {
        fun of(name: String?): PaymentMode? = entries.firstOrNull { it.name == name }
    }
}

/**
 * One photo of a bill. [localName] is the JPEG inside the app's files (null until it has been
 * downloaded on a new phone). [driveId] is the Drive file (null until it has been uploaded).
 */
data class BillPhoto(
    val id: String = UUID.randomUUID().toString(),
    val localName: String? = null,
    val driveId: String? = null,
)

/**
 * A PDF kept with a bill (N4). [localName] is the file inside the app's `docs` folder (null until downloaded on
 * a new phone); [driveId] is the Drive file (null until uploaded).
 */
data class BillFile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mime: String = "application/pdf",
    val localName: String? = null,
    val driveId: String? = null,
)

data class Bill(
    val id: String = UUID.randomUUID().toString(),
    // Required
    val store: String,
    val product: String,
    val invoiceDate: LocalDate,
    // Optional
    val amount: Double? = null,
    val invoiceNumber: String = "",
    val category: Category? = null,
    val paymentMode: PaymentMode? = null,
    val warrantyUntil: LocalDate? = null,
    val gstin: String = "",
    val notes: String = "",
    /** 2.1.0: the warranty terms in the buyer's own words ("5 years or 50,000 km"), at most [ItemDetails.TERMS_MAX] characters. */
    val warrantyTerms: String = "",
    /** 2.1.0: item details by [DetailKey.key]. Unknown keys written by a newer app are kept so edits never drop them. */
    val details: Map<String, String> = emptyMap(),
    val photos: List<BillPhoto> = emptyList(),
    val files: List<BillFile> = emptyList(),
    /** 2.2.0: unknown top-level keys of bill.json (JSON text, "" when none), written back unchanged so newer fields are never lost. */
    val extras: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    // Drive bookkeeping (not shown to the user)
    val driveFolderId: String? = null,
    val driveJsonId: String? = null,
    /** True when this phone has changes Drive doesn't have yet. */
    val dirty: Boolean = true,
)

/** How a due bill comes back (2.4.0). Stored by name. */
enum class Repeat {
    NONE, MONTHLY, QUARTERLY, YEARLY;

    val months: Int get() = when (this) { NONE -> 0; MONTHLY -> 1; QUARTERLY -> 3; YEARLY -> 12 }

    companion object {
        fun of(name: String?): Repeat = entries.firstOrNull { it.name == name } ?: NONE
    }
}

/** One time a due bill was marked paid: [dueWas] is the date it was due, [paidOn] the day the user tapped Paid. */
data class Payment(val dueWas: LocalDate, val paidOn: LocalDate, val amount: Double? = null)

/**
 * A bill with a due date (electricity, rent, EMI, a subscription) that comes back or happens once (2.4.0).
 * [anchorDay] is the day of the month the first due date fell on, so a bill due on the 31st returns on the 28th/29th in
 * February and on the 31st again in March. A one-off bill marked paid has [done] = true. [deleted] is a tombstone so a
 * delete made on one phone reaches Drive and the others.
 */
data class DueBill(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: Double? = null,
    val dueDate: LocalDate,
    val repeat: Repeat = Repeat.NONE,
    val anchorDay: Int = dueDate.dayOfMonth,
    val notes: String = "",
    val done: Boolean = false,
    val deleted: Boolean = false,
    val history: List<Payment> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class Account(val email: String, val name: String = "")

data class AppData(
    val bills: List<Bill> = emptyList(),
    /** Bills deleted on this phone whose Drive folder still has to be moved to the bin. */
    val pendingDeletes: List<String> = emptyList(),
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val account: Account? = null,
    val rootFolderId: String? = null,
    val lastSyncAt: Long? = null,
    /** How far ahead Home calls a warranty "expiring" (7..90 days). */
    val warrantyReminderDays: Int = 30,
    /** N3: notify before a warranty ends. Master switch and the 30 / 7 / 1 day switches. */
    val remindersOn: Boolean = true,
    val remind30: Boolean = true,
    val remind7: Boolean = true,
    val remind1: Boolean = true,
    /** The notification permission has been asked once (first warranty save). */
    val notifAsked: Boolean = false,
    /** The user chose "Use without Google for now" on the welcome screen. */
    val skippedSignIn: Boolean = false,
    /** 2.4.0: bills with a due date, reminders for them (3 days, 1 day, on the day), and the currency shown for amounts. */
    val dueBills: List<DueBill> = emptyList(),
    val dueRemindersOn: Boolean = true,
    val currency: String = "INR",
    /** Drive file holding the due bills (null until the first upload / until found). */
    val dueDriveId: String? = null,
    /** True when this phone has due-bill changes Drive does not have yet. */
    val dueDirty: Boolean = false,
)

enum class SortBy(val label: String) { DATE("Invoice date"), ADDED("Recently added"), AMOUNT("Amount"), STORE("Store") }

/** Home segmented control (N5). */
enum class WarrantyFilter { ALL, ACTIVE, EXPIRING, EXPIRED }
