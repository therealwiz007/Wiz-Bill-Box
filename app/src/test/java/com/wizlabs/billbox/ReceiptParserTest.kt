package com.wizlabs.billbox

import com.wizlabs.billbox.engine.ReceiptParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReceiptParserTest {
    private val today = LocalDate.of(2026, 12, 12)

    @Test fun croma() {
        val t = "CROMA\nInvoice No: CR-123\nDate: 05/11/2026\nLG TV 43\nSub Total 31,355.00\nGST 18% 5,644.00\nGrand Total ₹ 36,999.00\nPaid by UPI"
        val r = ReceiptParser.parse(t, today)
        assertEquals(36999.0, r.amount!!, 0.001); assertEquals(LocalDate.of(2026, 11, 5), r.date)
    }
    @Test fun totalOnNextLine() {
        assertEquals(1299.5, ReceiptParser.amount("Items 2\nTOTAL\n1,299.50\nThank you")!!, 0.001)
    }
    @Test fun lastTotalWins() {
        assertEquals(500.0, ReceiptParser.amount("Total 450.00\nService 50\nTotal 500.00")!!, 0.001)
    }
    @Test fun ignoresSubtotalAndTax() {
        assertEquals(118.0, ReceiptParser.amount("Subtotal 100.00\nGST 18.00\nTotal 118.00")!!, 0.001)
    }
    @Test fun noKeywordUsesBiggestMoneyMarkedNumber() {
        assertEquals(2499.0, ReceiptParser.amount("Phone case Rs. 499\nScreen guard Rs 2,499\nPh 9876543210")!!, 0.001)
    }
    @Test fun nothingUseful() { assertNull(ReceiptParser.amount("hello world")) ; assertNull(ReceiptParser.date("hello world", today)) }
    @Test fun dateFormats() {
        assertEquals(LocalDate.of(2026, 3, 7), ReceiptParser.date("Bill date 07-03-2026", today))
        assertEquals(LocalDate.of(2026, 3, 7), ReceiptParser.date("7 Mar 2026", today))
        assertEquals(LocalDate.of(2026, 3, 7), ReceiptParser.date("March 7, 2026", today))
        assertEquals(LocalDate.of(2026, 3, 7), ReceiptParser.date("2026-03-07", today))
        assertEquals(LocalDate.of(2026, 3, 7), ReceiptParser.date("07.03.26", today))
        assertEquals(LocalDate.of(2026, 9, 1), ReceiptParser.date("01 Sept 2026", today))
    }
    @Test fun futureAndAncientDatesAreRejected() {
        assertNull(ReceiptParser.date("Date 01/01/2030", today)); assertNull(ReceiptParser.date("01/01/1999", today))
    }
    @Test fun dateLineBeatsOtherDates() {
        assertEquals(LocalDate.of(2026, 10, 2), ReceiptParser.date("Warranty valid till 02/10/2027\nInvoice date 02/10/2026", today))
    }
    @Test fun invalidDayIsSkipped() { assertNull(ReceiptParser.date("31/02/2026", today)) }
    @Test fun phoneNumbersAreNotAmounts() { assertNull(ReceiptParser.amount("Tel 9876543210\nGSTIN 22AAAAA0000A1Z5")) }
    @Test fun emptyIsEmpty() { assertTrue(ReceiptParser.parse("", today).isEmpty) }

    @Test fun columnLayoutLabelsThenNumbersPicksTheGrandTotal() {
        // What the on-device reader returned for a real two-column bill: labels first, numbers after.
        val text = "CROMA ELECTRONICS\nGSTIN 27ABCDE1234F1Z5\nInvoice No: INV-20458\nDate: 12/11/2026\nSamsung 55in TV\nCGST 9%\nSGST 9%\nDiscount\nGrand Total\nPaid by UPI\n58,990.00\n5,309.10\n5,309.10\n-500.00\nRs. 69,108.20"
        val r = ReceiptParser.parse(text, java.time.LocalDate.of(2026, 12, 18))
        assertEquals(69108.20, r.amount!!, 0.001)
        assertEquals(java.time.LocalDate.of(2026, 11, 12), r.date)
    }
}
