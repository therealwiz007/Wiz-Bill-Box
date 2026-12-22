package com.wizlabs.billbox.data

import com.wizlabs.billbox.model.Account
import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.BillFile
import com.wizlabs.billbox.model.BillPhoto
import com.wizlabs.billbox.model.Category
import com.wizlabs.billbox.model.ItemDetails
import com.wizlabs.billbox.model.PaymentMode
import com.wizlabs.billbox.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** JSON encoding shared by the local store and the bill.json files kept in Google Drive. */
object Codec {
    const val FORMAT = 1
    const val APP = "Wiz Bill Box"

    /** The portable form of a bill: what goes into Drive. No phone-specific file names. */
    fun billToJson(b: Bill): JSONObject = JSONObject().apply {
        // 2.2.0: keys written by a newer app that this version does not know are carried through untouched.
        // Known keys are written after them, so an extra can never shadow a real field.
        if (b.extras.isNotBlank()) runCatching {
            val x = JSONObject(b.extras)
            x.keys().forEach { k -> if (k !in KNOWN_KEYS) put(k, x.get(k)) }
        }
        put("format", FORMAT)
        put("app", APP)
        put("id", b.id)
        put("store", b.store)
        put("product", b.product)
        put("invoiceDate", b.invoiceDate.toString())
        put("amount", b.amount ?: JSONObject.NULL)
        put("invoiceNumber", b.invoiceNumber)
        put("category", b.category?.name ?: JSONObject.NULL)
        put("paymentMode", b.paymentMode?.name ?: JSONObject.NULL)
        put("warrantyUntil", b.warrantyUntil?.toString() ?: JSONObject.NULL)
        put("gstin", b.gstin)
        put("notes", b.notes)
        // Optional (2.1.0): older app versions ignore both fields; files from 2.0.0 and earlier simply have none.
        if (b.warrantyTerms.isNotBlank()) put("warrantyTerms", b.warrantyTerms)
        if (b.details.isNotEmpty()) put("details", JSONObject().apply { b.details.forEach { (k, v) -> put(k, v) } })
        put("createdAt", b.createdAt)
        put("updatedAt", b.updatedAt)
        put("photos", JSONArray().apply {
            b.photos.forEach { p -> put(JSONObject().put("id", p.id).put("driveId", p.driveId ?: JSONObject.NULL)) }
        })
        // Optional (2.0.0): PDF bills. Older app versions ignore this field; files from 1.x simply have none.
        if (b.files.isNotEmpty()) put("files", JSONArray().apply {
            b.files.forEach { f -> put(JSONObject().put("id", f.id).put("name", f.name).put("mime", f.mime).put("driveId", f.driveId ?: JSONObject.NULL)) }
        })
    }

    fun billFromJson(o: JSONObject): Bill = Bill(
        id = o.getString("id"),
        store = o.optString("store"),
        product = o.optString("product"),
        invoiceDate = LocalDate.parse(o.getString("invoiceDate")),
        amount = if (o.isNull("amount") || !o.has("amount")) null else o.getDouble("amount"),
        invoiceNumber = o.optString("invoiceNumber"),
        category = Category.of(o.optStringOrNull("category")),
        paymentMode = PaymentMode.of(o.optStringOrNull("paymentMode")),
        warrantyUntil = o.optStringOrNull("warrantyUntil")?.let { LocalDate.parse(it) },
        gstin = o.optString("gstin"),
        notes = o.optString("notes"),
        warrantyTerms = o.optString("warrantyTerms").take(ItemDetails.TERMS_MAX),
        details = detailsFrom(o.optJSONObject("details")),
        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        photos = o.optJSONArray("photos").objects().map {
            BillPhoto(id = it.getString("id"), localName = it.optStringOrNull("localName"), driveId = it.optStringOrNull("driveId"))
        },
        files = o.optJSONArray("files").objects().map {
            BillFile(
                id = it.optStringOrNull("id") ?: java.util.UUID.randomUUID().toString(),
                name = it.optString("name", "bill.pdf"), mime = it.optString("mime", "application/pdf"),
                localName = it.optStringOrNull("localName"), driveId = it.optStringOrNull("driveId"),
            )
        },
        driveFolderId = o.optStringOrNull("driveFolderId"),
        driveJsonId = o.optStringOrNull("driveJsonId"),
        dirty = o.optBoolean("dirty", false),
        extras = extrasFrom(o),
    )

    /** Every top-level key this version writes or keeps locally. Anything else is somebody else's field. */
    val KNOWN_KEYS: Set<String> = setOf(
        "format", "app", "id", "store", "product", "invoiceDate", "amount", "invoiceNumber", "category", "paymentMode",
        "warrantyUntil", "gstin", "notes", "warrantyTerms", "details", "createdAt", "updatedAt", "photos", "files",
        "driveFolderId", "driveJsonId", "dirty",
    )

    private fun extrasFrom(o: JSONObject): String {
        val x = JSONObject()
        o.keys().forEach { k -> if (k !in KNOWN_KEYS) x.put(k, o.get(k)) }
        return if (x.length() == 0) "" else x.toString()
    }

    /**
     * What to upload when bill.json already exists in Drive: start from the remote file, overwrite the fields this
     * version owns with the phone's values (removing optional ones the phone does not have), and keep every other key
     * of the remote file. A writer that does not know a newer field therefore never wipes it.
     */
    fun mergeForPush(remote: JSONObject?, b: Bill): JSONObject {
        val mine = billToJson(b)
        if (remote == null) return mine
        val out = JSONObject(remote.toString())
        listOf("warrantyTerms", "details", "files").forEach { out.remove(it) }
        mine.keys().forEach { k -> out.put(k, mine.get(k)) }
        // Nested unknown keys: a photo or file entry keeps the fields of the remote entry it replaces.
        listOf("photos", "files").forEach { arrKey ->
            val remoteArr = remote.optJSONArray(arrKey) ?: return@forEach
            val outArr = out.optJSONArray(arrKey) ?: return@forEach
            for (i in 0 until outArr.length()) {
                val mineObj = outArr.optJSONObject(i) ?: continue
                val before = remoteArr.objects().firstOrNull { it.optString("id") == mineObj.optString("id") } ?: continue
                before.keys().forEach { k -> if (!mineObj.has(k)) mineObj.put(k, before.get(k)) }
            }
        }
        return out
    }

    /** Every key is kept (even ones this version does not know) so a later field survives an edit here. */
    private fun detailsFrom(d: JSONObject?): Map<String, String> {
        if (d == null) return emptyMap()
        val out = LinkedHashMap<String, String>()
        d.keys().forEach { k -> val v = d.opt(k); if (v != null && v != JSONObject.NULL && v.toString().isNotEmpty()) out[k] = v.toString() }
        return out
    }

    /** Local form: the portable form plus the phone's own bookkeeping. */
    internal fun billToLocalJson(b: Bill): JSONObject = billToJson(b).apply {
        put("driveFolderId", b.driveFolderId ?: JSONObject.NULL)
        put("driveJsonId", b.driveJsonId ?: JSONObject.NULL)
        put("dirty", b.dirty)
        put("photos", JSONArray().apply {
            b.photos.forEach { p ->
                put(JSONObject().put("id", p.id).put("driveId", p.driveId ?: JSONObject.NULL).put("localName", p.localName ?: JSONObject.NULL))
            }
        })
        if (b.files.isNotEmpty()) put("files", JSONArray().apply {
            b.files.forEach { f ->
                put(JSONObject().put("id", f.id).put("name", f.name).put("mime", f.mime)
                    .put("driveId", f.driveId ?: JSONObject.NULL).put("localName", f.localName ?: JSONObject.NULL))
            }
        })
    }

    fun encode(d: AppData): String = JSONObject().apply {
        put("version", FORMAT)
        put("theme", d.theme.name)
        put("account", d.account?.let { JSONObject().put("email", it.email).put("name", it.name) } ?: JSONObject.NULL)
        put("rootFolderId", d.rootFolderId ?: JSONObject.NULL)
        put("lastSyncAt", d.lastSyncAt ?: JSONObject.NULL)
        put("warrantyReminderDays", d.warrantyReminderDays)
        put("remindersOn", d.remindersOn); put("remind30", d.remind30); put("remind7", d.remind7); put("remind1", d.remind1)
        put("notifAsked", d.notifAsked)
        put("skippedSignIn", d.skippedSignIn)
        put("pendingDeletes", JSONArray(d.pendingDeletes))
        put("dueBills", DueCodec.listToJson(d.dueBills))
        put("dueRemindersOn", d.dueRemindersOn); put("currency", d.currency)
        put("dueDriveId", d.dueDriveId ?: JSONObject.NULL); put("dueDirty", d.dueDirty)
        put("bills", JSONArray().apply { d.bills.forEach { put(billToLocalJson(it)) } })
    }.toString()

    fun decode(text: String): AppData {
        val o = JSONObject(text)
        return AppData(
            bills = o.optJSONArray("bills").objects().map { billFromJson(it) },
            pendingDeletes = o.optJSONArray("pendingDeletes")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
            theme = runCatching { ThemeMode.valueOf(o.optString("theme")) }.getOrDefault(ThemeMode.SYSTEM),
            account = o.optJSONObject("account")?.let { Account(it.getString("email"), it.optString("name")) },
            rootFolderId = o.optStringOrNull("rootFolderId"),
            lastSyncAt = if (o.isNull("lastSyncAt") || !o.has("lastSyncAt")) null else o.getLong("lastSyncAt"),
            warrantyReminderDays = o.optInt("warrantyReminderDays", 30),
            remindersOn = o.optBoolean("remindersOn", true), remind30 = o.optBoolean("remind30", true),
            remind7 = o.optBoolean("remind7", true), remind1 = o.optBoolean("remind1", true),
            notifAsked = o.optBoolean("notifAsked", false),
            skippedSignIn = o.optBoolean("skippedSignIn", false),
            dueBills = DueCodec.listFromJson(o.optJSONArray("dueBills")),
            dueRemindersOn = o.optBoolean("dueRemindersOn", true),
            currency = o.optString("currency", "INR").ifBlank { "INR" },
            dueDriveId = o.optStringOrNull("dueDriveId"),
            dueDirty = o.optBoolean("dueDirty", false),
        )
    }
}

internal fun JSONObject.optStringOrNull(key: String): String? =
    if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }

internal fun JSONArray?.objects(): List<JSONObject> =
    if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }
