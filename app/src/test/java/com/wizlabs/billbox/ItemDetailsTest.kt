package com.wizlabs.billbox

import com.wizlabs.billbox.data.Codec
import com.wizlabs.billbox.data.CsvExport
import com.wizlabs.billbox.model.Bill
import com.wizlabs.billbox.model.Category
import com.wizlabs.billbox.model.DetailGroup
import com.wizlabs.billbox.model.DetailKey
import com.wizlabs.billbox.model.ItemDetails
import com.wizlabs.billbox.ui.screens.BillQuery
import com.wizlabs.billbox.model.SortBy
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ItemDetailsTest {
    private val d = LocalDate.of(2026, 11, 15)
    private fun tyre(id: String = "t1", no: String = "MH12AB1234") = Bill(
        id = id, store = "Apollo Tyres dealer", product = "Front tyre", invoiceDate = d, category = Category.VEHICLE,
        warrantyTerms = "5 years or 50,000 km",
        details = mapOf("vehicleNo" to no, "partType" to "TYRE", "tyrePosition" to "FRONT_LEFT", "brand" to "Apollo", "size" to "195/55 R16", "odometerKm" to "42180", "fittedOn" to "2026-11-15"),
    )

    // ---- codec ----
    /** Exactly what 2.0.0 wrote to Drive: no details, no terms, no new categories. */
    private val v200 = """{"format":1,"app":"Wiz Bill Box","id":"b1","store":"Croma","product":"TV","invoiceDate":"2026-10-02","amount":32999.0,
        "invoiceNumber":"CR-1","category":"ELECTRONICS","paymentMode":"UPI","warrantyUntil":"2027-10-02","gstin":"","notes":"","createdAt":1,"updatedAt":2,
        "photos":[{"id":"p1","driveId":"d1"}],"files":[{"id":"f1","name":"a.pdf","mime":"application/pdf","driveId":"x"}]}"""

    @Test fun v200JsonReadsWithEmptyDetails() {
        val b = Codec.billFromJson(JSONObject(v200))
        assertTrue(b.details.isEmpty()); assertEquals("", b.warrantyTerms); assertEquals(Category.ELECTRONICS, b.category)
    }

    @Test fun detailsAndTermsRoundTrip() {
        val back = Codec.billFromJson(Codec.billToJson(tyre()))
        assertEquals(tyre().details, back.details); assertEquals("5 years or 50,000 km", back.warrantyTerms)
    }

    @Test fun unknownDetailKeysSurviveAnEdit() {
        val json = JSONObject(v200).put("details", JSONObject().put("brand", "LG").put("futureField", "keep me"))
        val read = Codec.billFromJson(json)
        val edited = read.copy(details = read.details + ("model" to "X1"))
        val again = Codec.billFromJson(Codec.billToJson(edited))
        assertEquals("keep me", again.details["futureField"]); assertEquals("X1", again.details["model"])
    }

    @Test fun unknownCategoryNameIsNullNotACrash() {
        val b = Codec.billFromJson(JSONObject(v200).put("category", "SPACESHIPS"))
        assertNull(b.category)
    }

    @Test fun newCategoriesAreStoredByNameAndAppended() {
        assertEquals(14, Category.entries.size)
        assertEquals(Category.PHONES, Category.entries[12]); assertEquals(Category.JEWELLERY, Category.entries[13])
        assertEquals(Category.JEWELLERY, Codec.billFromJson(Codec.billToJson(tyre().copy(category = Category.JEWELLERY))).category)
    }

    @Test fun billWithoutDetailsWritesNoNewFields() {
        val o = Codec.billToJson(Bill(store = "S", product = "P", invoiceDate = d))
        assertFalse(o.has("details")); assertFalse(o.has("warrantyTerms"))
    }

    @Test fun localStoreKeepsDetails() {
        val back = Codec.decode(Codec.encode(com.wizlabs.billbox.model.AppData(bills = listOf(tyre()))))
        assertEquals("195/55 R16", back.bills.single().details["size"])
    }

    // ---- validators ----
    @Test fun imeiChecksOnlyAllDigitText() {
        assertTrue(ItemDetails.imeiValid("356938035643809")); assertFalse(ItemDetails.imeiValid("35693803564380"))
        assertTrue(ItemDetails.imeiValid("SN-AB12345")); assertTrue(ItemDetails.imeiValid(""))
    }

    @Test fun huidIsSixAlphanumerics() {
        assertTrue(ItemDetails.huidValid("A1B2C3")); assertTrue(ItemDetails.huidValid(""))
        assertFalse(ItemDetails.huidValid("A1B2C")); assertFalse(ItemDetails.huidValid("A1B2C3D"))
        assertEquals("A1B2C3", ItemDetails.cleanHuid(" a1-b2 c3d "))
    }

    @Test fun weightAndOdometer() {
        assertEquals(10.5, ItemDetails.parseWeight("10,500")!!, 0.0); assertEquals("10.500", ItemDetails.weightText(10.5))
        assertFalse(ItemDetails.weightValid("1.2345")); assertTrue(ItemDetails.weightValid("")); assertFalse(ItemDetails.weightValid("abc"))
        assertEquals(42180L, ItemDetails.parseOdometer("42,180")); assertNull(ItemDetails.parseOdometer(""))
        assertEquals("42,180", ItemDetails.groupKm(42180)); assertEquals("1,25,000", ItemDetails.groupKm(125000)); assertEquals("999", ItemDetails.groupKm(999))
    }

    @Test fun vehicleNumberIsCleanedAndMatchedLoosely() {
        assertEquals("MH 12 AB 1234", ItemDetails.cleanVehicleNo("  mh  12 ab 1234 "))
        assertEquals(ItemDetails.vehicleKey("MH 12 AB-1234"), ItemDetails.vehicleKey("mh12ab1234"))
    }

    @Test fun groupsFollowTheCategory() {
        assertEquals(DetailGroup.VEHICLE, ItemDetails.groupOf(Category.VEHICLE)); assertEquals(DetailGroup.DEVICE, ItemDetails.groupOf(Category.PHONES))
        assertEquals(DetailGroup.DEVICE, ItemDetails.groupOf(Category.ELECTRONICS)); assertEquals(DetailGroup.JEWELLERY, ItemDetails.groupOf(Category.JEWELLERY))
        assertEquals(DetailGroup.NONE, ItemDetails.groupOf(Category.GROCERY)); assertEquals(DetailGroup.NONE, ItemDetails.groupOf(null))
    }

    @Test fun changingCategoryDropsFieldsOfTheOldGroupButKeepsUnknownKeys() {
        val raw = mapOf("vehicleNo" to "X", "huid" to "A1B2C3", "future" to "keep", "brand" to "")
        assertEquals(mapOf("huid" to "A1B2C3", "future" to "keep"), ItemDetails.cleaned(Category.JEWELLERY, raw))
    }

    // ---- same vehicle, search, CSV ----
    @Test fun sameVehicleListsOtherBillsOfThatVehicleNewestFirst() {
        val a = tyre("a"); val b = tyre("b", "mh-12-ab-1234").copy(invoiceDate = d.plusDays(5)); val c = tyre("c", "KA01XX0001")
        assertEquals(listOf("b"), ItemDetails.sameVehicle(listOf(a, b, c), a).map { it.id })
        assertTrue(ItemDetails.sameVehicle(listOf(a), Bill(store = "s", product = "p", invoiceDate = d)).isEmpty())
    }

    @Test fun searchHitsDetailValuesAndWarrantyTerms() {
        val phone = Bill(store = "Croma", product = "Phone", invoiceDate = d, category = Category.PHONES, details = mapOf("serial" to "356938035643809"))
        val gold = Bill(store = "Tanishq", product = "Chain", invoiceDate = d, category = Category.JEWELLERY, details = mapOf("huid" to "A1B2C3"))
        val all = listOf(tyre(), phone, gold)
        fun find(q: String) = BillQuery.apply(all, q, null, SortBy.DATE).map { it.store }
        assertEquals(listOf("Apollo Tyres dealer"), find("195/55")); assertEquals(listOf("Croma"), find("3569380"))
        assertEquals(listOf("Tanishq"), find("a1b2c3")); assertEquals(listOf("Apollo Tyres dealer"), find("50,000 km")); assertEquals(listOf("Apollo Tyres dealer"), find("mh12ab"))
    }

    @Test fun csvAppendsTwoColumnsAfterTheExistingOnes() {
        assertEquals(listOf("Invoice date", "Store", "Product"), CsvExport.HEADER.take(3))
        assertEquals("Added on", CsvExport.HEADER[12]); assertEquals(listOf("warranty_terms", "details"), CsvExport.HEADER.drop(13))
        val row = CsvExport.toCsv(listOf(tyre())).split("\r\n")[1]
        assertTrue(row.contains("5 years or 50,000 km")); assertTrue(row.contains("vehicleNo=MH12AB1234; partType=TYRE; tyrePosition=FRONT_LEFT; brand=Apollo; size=195/55 R16"))
    }

    @Test fun detailKeysAreStable() {
        // These strings are written to users' Drive files: renaming one would orphan data.
        assertEquals(listOf("vehicleNo", "partType", "tyrePosition", "brand", "size", "odometerKm", "fittedOn", "model", "serial", "item", "metal", "purity", "weightG", "huid"), DetailKey.entries.map { it.key })
    }
}
