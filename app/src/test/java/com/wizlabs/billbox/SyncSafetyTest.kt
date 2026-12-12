package com.wizlabs.billbox

import com.wizlabs.billbox.data.Codec
import com.wizlabs.billbox.model.AppData
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.Category
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** 2.2.0: a bill.json field this version does not know must survive every read, edit and write. */
class SyncSafetyTest {
    private val future = """
        {"format":1,"app":"Wiz Bill Box","id":"b1","store":"Croma","product":"TV","invoiceDate":"2026-10-02","amount":100.0,
         "invoiceNumber":"","category":"PHONES","paymentMode":null,"warrantyUntil":"2027-10-02","gstin":"","notes":"",
         "warrantyTerms":"5 years","details":{"imei":"123","futureKey":"x"},"serial":{"a":1},"tags":["x","y"],
         "createdAt":1,"updatedAt":2,"photos":[{"id":"p1","driveId":"d1","caption":"front"}]}
    """.trimIndent()

    @Test fun unknownTopLevelKeysRoundTrip() {
        val b = Codec.billFromJson(JSONObject(future))
        val o = Codec.billToJson(b)
        assertEquals(1, o.getJSONObject("serial").getInt("a"))
        assertEquals("y", o.getJSONArray("tags").getString(1))
        assertEquals("x", o.getJSONObject("details").getString("futureKey"))
    }

    @Test fun extrasSurviveTheLocalStore() {
        val b = Codec.billFromJson(JSONObject(future))
        val back = Codec.decode(Codec.encode(AppData(bills = listOf(b)))).bills.single()
        assertTrue(Codec.billToJson(back).has("serial"))
        assertFalse(back.extras.contains("driveFolderId"))
    }

    @Test fun extrasNeverShadowKnownFields() {
        val b = Bill(id = "x", store = "S", product = "P", invoiceDate = LocalDate.of(2027, 1, 1), extras = """{"store":"EVIL","zzz":1}""")
        val o = Codec.billToJson(b)
        assertEquals("S", o.getString("store")); assertEquals(1, o.getInt("zzz"))
    }

    @Test fun olderWriterPushKeepsNewerRemoteFields() {
        // A 2.1.0-style model (no extras, no knowledge of "serial") pushes over a remote file that has them.
        val remote = JSONObject(future)
        val old = Bill(id = "b1", store = "Croma", product = "TV", invoiceDate = LocalDate.of(2026, 10, 2), category = Category.PHONES,
            warrantyTerms = "5 years", details = mapOf("imei" to "123", "futureKey" to "x"), updatedAt = 5)
        val merged = Codec.mergeForPush(remote, old)
        assertEquals(1, merged.getJSONObject("serial").getInt("a"))
        assertEquals("5 years", merged.getString("warrantyTerms"))
        assertEquals("PHONES", merged.getString("category"))
        assertEquals(5L, merged.getLong("updatedAt"))
    }

    @Test fun pushKeepsPhotoSubKeysOfTheRemoteEntry() {
        val remote = JSONObject(future)
        val b = Bill(id = "b1", store = "Croma", product = "TV", invoiceDate = LocalDate.of(2026, 10, 2),
            photos = listOf(com.wizlabs.billbox.model.BillPhoto(id = "p1", driveId = "d1")))
        val merged = Codec.mergeForPush(remote, b)
        assertEquals("front", merged.getJSONArray("photos").getJSONObject(0).getString("caption"))
    }

    @Test fun clearedOptionalFieldsAreRemovedFromTheRemote() {
        val b = Bill(id = "b1", store = "Croma", product = "TV", invoiceDate = LocalDate.of(2026, 10, 2))
        val merged = Codec.mergeForPush(JSONObject(future), b)
        assertFalse(merged.has("warrantyTerms")); assertFalse(merged.has("details"))
    }

    @Test fun noRemoteMeansPlainJson() {
        val b = Bill(id = "b1", store = "S", product = "P", invoiceDate = LocalDate.of(2026, 10, 2))
        assertEquals(Codec.billToJson(b).toString(), Codec.mergeForPush(null, b).toString())
    }

    @Test fun v210ReaderStyleReadKeepsDetailsTermsAndPhones() {
        val b = Codec.billFromJson(JSONObject(future))
        assertEquals(Category.PHONES, b.category); assertEquals("5 years", b.warrantyTerms); assertEquals("123", b.details["imei"])
    }

    @Test fun dirtyAndUpdatedAtAreNotInExtras() {
        val b = Codec.billFromJson(JSONObject(future).put("dirty", true).put("driveJsonId", "j"))
        assertTrue(b.dirty); assertFalse(b.extras.contains("dirty")); assertFalse(b.extras.contains("updatedAt"))
    }
}
