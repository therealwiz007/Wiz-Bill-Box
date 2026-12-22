package com.wizlabs.billbox

import com.wizlabs.billbox.data.Codec
import com.wizlabs.billbox.data.DueCodec
import com.wizlabs.billbox.data.Fmt
import com.wizlabs.billbox.data.LocalBackup
import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.BillPhoto
import com.wizlabs.billbox.model.DueBill
import com.wizlabs.billbox.model.Payment
import com.wizlabs.billbox.model.Repeat
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class DueDataTest {
    private val due = DueBill(
        id = "d1", name = "Electricity", amount = 1840.5, dueDate = LocalDate.parse("2027-01-31"), repeat = Repeat.MONTHLY, anchorDay = 31,
        notes = "BESCOM", history = listOf(Payment(LocalDate.parse("2026-12-31"), LocalDate.parse("2026-12-30"), 1700.0)), createdAt = 10, updatedAt = 20,
    )

    @Test fun dueBillRoundTrips() = assertEquals(due, DueCodec.fromJson(DueCodec.toJson(due)))

    @Test fun appDataKeepsDueBillsCurrencyAndSwitch() {
        val back = Codec.decode(Codec.encode(AppData(dueBills = listOf(due), currency = "USD", dueRemindersOn = false, dueDriveId = "f1", dueDirty = true)))
        assertEquals(listOf(due), back.dueBills); assertEquals("USD", back.currency); assertFalse(back.dueRemindersOn)
        assertEquals("f1", back.dueDriveId); assertTrue(back.dueDirty)
    }

    /** Migration: a 2.3.0 bills.json has none of the new keys; it must open with safe defaults (additive only). */
    @Test fun oldFileWithoutDueKeysOpensWithDefaults() {
        val old = JSONObject().put("version", 1).put("theme", "DARK").put("warrantyReminderDays", 45).put("remind7", false).toString()
        val d = Codec.decode(old)
        assertTrue(d.dueBills.isEmpty()); assertEquals("INR", d.currency); assertTrue(d.dueRemindersOn); assertNull(d.dueDriveId)
        assertEquals(45, d.warrantyReminderDays); assertFalse(d.remind7)
    }

    @Test fun badDueEntryIsSkippedNotFatal() {
        val j = JSONObject().put("version", 1).put("dueBills", org.json.JSONArray().put(JSONObject().put("id", "x")).put(DueCodec.toJson(due)))
        assertEquals(listOf(due), Codec.decode(j.toString()).dueBills)
    }

    @Test fun driveFileRoundTripsAndIgnoresUnknownKeys() {
        val text = JSONObject(DueCodec.fileText(listOf(due))).put("futureKey", 1).toString()
        assertEquals(listOf(due), DueCodec.fromFileText(text))
    }

    /** The bill.json merge is untouched: unknown remote keys still survive and no due fields leak into bill.json. */
    @Test fun billJsonMergeIsUnchanged() {
        val remote = JSONObject().put("id", "b1").put("store", "S").put("product", "P").put("invoiceDate", "2027-01-01").put("newerField", "keep")
        val b = Bill(id = "b1", store = "S", product = "P", invoiceDate = LocalDate.parse("2027-01-01"))
        val out = Codec.mergeForPush(remote, b)
        assertEquals("keep", out.getString("newerField")); assertFalse(out.has("dueBills"))
    }

    // ---- currency ----
    @Test fun inrKeepsIndianGroupingAndOthersUsePhoneGrouping() {
        val saved = Locale.getDefault(); Locale.setDefault(Locale.US)
        try {
            assertEquals("₹12,34,567.50", Fmt.amount(1234567.5, "INR"))
            assertEquals("$1,234,567.50", Fmt.amount(1234567.5, "USD"))
            assertEquals("€1,299", Fmt.amount(1299.0, "EUR"))
            assertEquals("AED 99.99", Fmt.amount(99.99, "AED"))
            assertEquals("Rp 15,000", Fmt.amount(15000.0, "IDR"))
            assertEquals("-$5", Fmt.amount(-5.0, "USD"))
            assertEquals("₹1", Fmt.amount(1.0, "ZZZ")) // unknown code falls back to the first entry
        } finally { Locale.setDefault(saved) }
    }
    @Test fun parseAmountAcceptsAnySymbol() {
        assertEquals(1299.5, Fmt.parseAmount("₹1,299.50")!!, 0.0); assertEquals(5.0, Fmt.parseAmount("$ 5")!!, 0.0)
        assertEquals(12.0, Fmt.parseAmount("€12")!!, 0.0); assertNull(Fmt.parseAmount("abc"))
    }

    // ---- backup ZIP ----
    private fun tmp(): File = File.createTempFile("bbtest", "").let { it.delete(); it.mkdirs(); it }

    @Test fun backupRoundTripWithPhotosAndDueBills() {
        val src = tmp(); val dst = tmp()
        File(src, "p1.jpg").writeBytes(byteArrayOf(1, 2, 3))
        val bill = Bill(id = "b1", store = "Croma", product = "TV", invoiceDate = LocalDate.parse("2027-01-01"), photos = listOf(BillPhoto("p1", "p1.jpg", "drive-xyz")), driveJsonId = "j", driveFolderId = "f", dirty = false)
        val out = ByteArrayOutputStream()
        LocalBackup.write(out, AppData(bills = listOf(bill), dueBills = listOf(due)), { File(src, it) }, { File(src, it) }, now = 7)
        val r = LocalBackup.read(ByteArrayInputStream(out.toByteArray()), { File(dst, it) }, { File(dst, "d-$it") })
        assertEquals(1, r.bills.size); assertEquals(listOf(due), r.dueBills); assertEquals(1, r.files)
        assertEquals("p1.jpg", r.bills[0].photos[0].localName)
        assertNull(r.bills[0].photos[0].driveId); assertNull(r.bills[0].driveJsonId); assertTrue(r.bills[0].dirty)
        assertEquals(listOf<Byte>(1, 2, 3), File(dst, "p1.jpg").readBytes().toList())
    }

    @Test fun restoreNeverOverwritesAnExistingPhoto() {
        val src = tmp(); val dst = tmp()
        File(src, "p1.jpg").writeBytes(byteArrayOf(9)); File(dst, "p1.jpg").writeBytes(byteArrayOf(1))
        val bill = Bill(id = "b1", store = "S", product = "P", invoiceDate = LocalDate.parse("2027-01-01"), photos = listOf(BillPhoto("p1", "p1.jpg")))
        val out = ByteArrayOutputStream(); LocalBackup.write(out, AppData(bills = listOf(bill)), { File(src, it) }, { File(src, it) })
        LocalBackup.read(ByteArrayInputStream(out.toByteArray()), { File(dst, it) }, { File(dst, it) })
        assertEquals(1, File(dst, "p1.jpg").readBytes()[0].toInt())
    }

    @Test fun zipSlipNamesStayInsideTheTargetFolder() {
        val dst = tmp()
        val zip = ByteArrayOutputStream()
        ZipOutputStream(zip).use { z ->
            z.putNextEntry(ZipEntry(LocalBackup.JSON)); z.write("""{"app":"Wiz Bill Box","bills":[],"dueBills":[]}""".toByteArray()); z.closeEntry()
            z.putNextEntry(ZipEntry("photos/../../evil.txt")); z.write(1); z.closeEntry()
        }
        LocalBackup.read(ByteArrayInputStream(zip.toByteArray()), { File(dst, it) }, { File(dst, it) })
        assertTrue(File(dst, "evil.txt").exists()); assertFalse(File(dst.parentFile, "evil.txt").exists())
    }

    @Test fun nonBackupFilesAreRejected() {
        fun rejects(bytes: ByteArray) { try { LocalBackup.read(ByteArrayInputStream(bytes), { File(it) }, { File(it) }); fail("accepted") } catch (_: LocalBackup.BadBackup) { } }
        rejects("hello".toByteArray())
        val z1 = ByteArrayOutputStream(); ZipOutputStream(z1).use { it.putNextEntry(ZipEntry("x.txt")); it.write(1); it.closeEntry() }; rejects(z1.toByteArray())
        val z2 = ByteArrayOutputStream(); ZipOutputStream(z2).use { it.putNextEntry(ZipEntry(LocalBackup.JSON)); it.write("""{"app":"Other"}""".toByteArray()); it.closeEntry() }; rejects(z2.toByteArray())
    }
}
