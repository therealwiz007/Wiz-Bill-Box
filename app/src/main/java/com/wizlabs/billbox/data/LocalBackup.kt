package com.wizlabs.billbox.data

import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.DueBill
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Offline backup (2.4.0): one ZIP with `backup.json` (bills + due bills), `photos/` and `docs/`. Written and read through
 * the system file picker, so it needs no sign-in and no network. Drive stays optional.
 */
object LocalBackup {
    const val FORMAT = 1
    const val JSON = "backup.json"
    private const val MAX_ENTRY = 40L * 1024 * 1024
    private const val MAX_TOTAL = 400L * 1024 * 1024

    class BadBackup(msg: String) : Exception(msg)

    data class Restored(val bills: List<Bill>, val dueBills: List<DueBill>, val files: Int)

    fun write(out: OutputStream, data: AppData, photoFile: (String) -> File, docFile: (String) -> File, now: Long = System.currentTimeMillis()) {
        ZipOutputStream(out).use { zip ->
            val meta = JSONObject().put("format", FORMAT).put("app", Codec.APP).put("exportedAt", now)
                .put("bills", JSONArray().apply { data.bills.forEach { put(Codec.billToLocalJson(it)) } })
                .put("dueBills", DueCodec.listToJson(data.dueBills))
            zip.putNextEntry(ZipEntry(JSON)); zip.write(meta.toString(2).toByteArray(Charsets.UTF_8)); zip.closeEntry()
            val seen = HashSet<String>()
            data.bills.forEach { b ->
                b.photos.forEach { p -> p.localName?.let { n -> add(zip, "photos/", n, photoFile(n), seen) } }
                b.files.forEach { f -> f.localName?.let { n -> add(zip, "docs/", n, docFile(n), seen) } }
            }
        }
    }

    private fun add(zip: ZipOutputStream, dir: String, name: String, f: File, seen: MutableSet<String>) {
        val safe = File(name).name
        if (!f.isFile || !seen.add(dir + safe)) return
        zip.putNextEntry(ZipEntry(dir + safe)); f.inputStream().use { it.copyTo(zip) }; zip.closeEntry()
    }

    /**
     * Reads a backup: media goes to [photoFile] / [docFile] (existing files are kept), bills come back with Drive ids removed
     * and `dirty` set, so the next sign-in uploads them to whichever Drive is connected. Anything else raises [BadBackup].
     */
    fun read(input: InputStream, photoFile: (String) -> File, docFile: (String) -> File): Restored {
        var json: JSONObject? = null
        var files = 0
        var total = 0L
        ZipInputStream(input).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                if (e.isDirectory) continue
                val base = File(e.name).name // never trust a path from inside the file
                when {
                    e.name == JSON -> {
                        val bytes = zip.readBounded(MAX_ENTRY); total += bytes.size
                        json = try { JSONObject(bytes.toString(Charsets.UTF_8)) } catch (x: Exception) { throw BadBackup("unreadable") }
                    }
                    e.name.startsWith("photos/") || e.name.startsWith("docs/") -> {
                        val dest = if (e.name.startsWith("photos/")) photoFile(base) else docFile(base)
                        val bytes = zip.readBounded(MAX_ENTRY); total += bytes.size
                        if (total > MAX_TOTAL) throw BadBackup("too big")
                        if (!dest.exists()) { dest.parentFile?.mkdirs(); dest.writeBytes(bytes); files++ }
                    }
                }
            }
        }
        val j = json ?: throw BadBackup("no backup.json")
        if (j.optString("app") != Codec.APP) throw BadBackup("not a Wiz Bill Box backup")
        val bills = j.optJSONArray("bills").objects().mapNotNull { runCatching { Codec.billFromJson(it) }.getOrNull() }.map { b ->
            b.copy(
                driveFolderId = null, driveJsonId = null, dirty = true,
                photos = b.photos.map { it.copy(driveId = null) }, files = b.files.map { it.copy(driveId = null) },
            )
        }
        return Restored(bills, DueCodec.listFromJson(j.optJSONArray("dueBills")), files)
    }

    private fun ZipInputStream.readBounded(limit: Long): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var n: Int
        while (read(buf).also { n = it } > 0) {
            out.write(buf, 0, n)
            if (out.size() > limit) throw BadBackup("entry too big")
        }
        return out.toByteArray()
    }
}
