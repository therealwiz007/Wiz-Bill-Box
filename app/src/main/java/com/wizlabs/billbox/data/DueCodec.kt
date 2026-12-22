package com.wizlabs.billbox.data

import com.wizlabs.billbox.model.DueBill
import com.wizlabs.billbox.model.Payment
import com.wizlabs.billbox.model.Repeat
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** JSON for due bills: one array used by the phone's file, the Drive file `due-bills.json` and the backup ZIP. */
object DueCodec {
    const val FORMAT = 1

    fun toJson(b: DueBill): JSONObject = JSONObject().apply {
        put("id", b.id); put("name", b.name)
        put("amount", b.amount ?: JSONObject.NULL)
        put("dueDate", b.dueDate.toString()); put("repeat", b.repeat.name); put("anchorDay", b.anchorDay)
        put("notes", b.notes); put("done", b.done); put("deleted", b.deleted)
        put("history", JSONArray().apply {
            b.history.forEach { put(JSONObject().put("dueWas", it.dueWas.toString()).put("paidOn", it.paidOn.toString()).put("amount", it.amount ?: JSONObject.NULL)) }
        })
        put("createdAt", b.createdAt); put("updatedAt", b.updatedAt)
    }

    fun fromJson(o: JSONObject): DueBill {
        val due = LocalDate.parse(o.getString("dueDate"))
        return DueBill(
            id = o.getString("id"), name = o.optString("name"),
            amount = if (o.isNull("amount") || !o.has("amount")) null else o.getDouble("amount"),
            dueDate = due, repeat = Repeat.of(o.optString("repeat")),
            anchorDay = o.optInt("anchorDay", due.dayOfMonth).coerceIn(1, 31),
            notes = o.optString("notes"), done = o.optBoolean("done", false), deleted = o.optBoolean("deleted", false),
            history = o.optJSONArray("history").objects().mapNotNull {
                runCatching { Payment(LocalDate.parse(it.getString("dueWas")), LocalDate.parse(it.getString("paidOn")), if (it.isNull("amount") || !it.has("amount")) null else it.getDouble("amount")) }.getOrNull()
            },
            createdAt = o.optLong("createdAt", System.currentTimeMillis()), updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )
    }

    fun listToJson(list: List<DueBill>): JSONArray = JSONArray().apply { list.forEach { put(toJson(it)) } }

    /** Bad entries are skipped, never fatal: an old or damaged file still opens. */
    fun listFromJson(a: JSONArray?): List<DueBill> = a.objects().mapNotNull { runCatching { fromJson(it) }.getOrNull() }

    /** The Drive file `due-bills.json`. */
    fun fileText(list: List<DueBill>): String = JSONObject().put("format", FORMAT).put("app", Codec.APP).put("dueBills", listToJson(list)).toString(2)

    fun fromFileText(text: String): List<DueBill> = listFromJson(JSONObject(text).optJSONArray("dueBills"))
}
