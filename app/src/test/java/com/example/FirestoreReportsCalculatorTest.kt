package com.example

import com.example.data.remote.SyncedInvoiceDoc
import com.example.ui.MamoReportCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class FirestoreReportsCalculatorTest {

    private fun calMs(year: Int, month: Int, day: Int, hour: Int = 10, min: Int = 0): Long {
        return Calendar.getInstance().apply {
            set(year, month, day, hour, min, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun intradayRangeBucketsSalesPurchasesAndIgnoresCancelled() {
        val startMs = calMs(2026, Calendar.MARCH, 15, 0, 0)
        val endMs = calMs(2026, Calendar.MARCH, 15, 23, 59)

        val docs = listOf(
            SyncedInvoiceDoc(
                syncId = "s1",
                invoiceNumber = "INV-1",
                invoiceType = "SALE",
                status = "POSTED",
                netTotal = 1200.0,
                paidAmount = 1000.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 15, 8, 30)
            ),
            SyncedInvoiceDoc(
                syncId = "s2",
                invoiceNumber = "INV-2",
                invoiceType = "SALE",
                status = "CANCELLED",
                netTotal = 9999.0,
                paidAmount = 9999.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 15, 9, 0)
            ),
            SyncedInvoiceDoc(
                syncId = "p1",
                invoiceNumber = "PUR-1",
                invoiceType = "PURCHASE",
                status = "POSTED",
                netTotal = 500.0,
                paidAmount = 500.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 15, 19, 15)
            )
        )

        val report = MamoReportCalculators.buildFirestoreSalesPurchasesReport(
            docs = docs,
            startMs = startMs,
            endMs = endMs,
            nowMs = endMs
        )

        assertEquals(4, report.buckets.size)
        assertEquals(1200.0, report.totalSales, 0.01)
        assertEquals(500.0, report.totalPurchases, 0.01)
        assertEquals(700.0, report.netMargin, 0.01)
        assertEquals(1, report.salesInvoiceCount)
        assertEquals(1, report.purchasesInvoiceCount)
        assertEquals(1200.0, report.buckets[1].salesTotal, 0.01) // morning 06-12
        assertEquals(500.0, report.buckets[3].purchasesTotal, 0.01) // evening 18-24
    }

    @Test
    fun weeklyRangeProducesDailyBucketsAndExcludesOutOfRange() {
        val startMs = calMs(2026, Calendar.MARCH, 10, 0, 0)
        val endMs = calMs(2026, Calendar.MARCH, 14, 23, 59)

        val docs = listOf(
            SyncedInvoiceDoc(
                syncId = "out-before",
                invoiceType = "SALE",
                status = "POSTED",
                netTotal = 5000.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 9, 14, 0)
            ),
            SyncedInvoiceDoc(
                syncId = "day1",
                invoiceType = "SALE",
                status = "POSTED",
                netTotal = 800.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 10, 14, 0)
            ),
            SyncedInvoiceDoc(
                syncId = "day3",
                invoiceType = "PURCHASE",
                status = "POSTED",
                netTotal = 350.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 12, 16, 0)
            )
        )

        val report = MamoReportCalculators.buildFirestoreSalesPurchasesReport(
            docs = docs,
            startMs = startMs,
            endMs = endMs,
            nowMs = endMs
        )

        assertEquals(5, report.buckets.size)
        assertEquals(800.0, report.totalSales, 0.01)
        assertEquals(350.0, report.totalPurchases, 0.01)
        assertEquals(800.0, report.buckets[0].salesTotal, 0.01)
        assertEquals(350.0, report.buckets[2].purchasesTotal, 0.01)
    }

    @Test
    fun multiMonthRangeAggregatesMonthly() {
        val startMs = calMs(2026, Calendar.JANUARY, 1, 0, 0)
        val endMs = calMs(2026, Calendar.MARCH, 31, 23, 59)

        val docs = listOf(
            SyncedInvoiceDoc(
                syncId = "jan",
                invoiceType = "SALE",
                status = "POSTED",
                netTotal = 1500.0,
                invoiceDateMs = calMs(2026, Calendar.JANUARY, 20, 12, 0)
            ),
            SyncedInvoiceDoc(
                syncId = "mar",
                invoiceType = "PURCHASE",
                status = "POSTED",
                netTotal = 900.0,
                invoiceDateMs = calMs(2026, Calendar.MARCH, 5, 11, 0)
            )
        )

        val report = MamoReportCalculators.buildFirestoreSalesPurchasesReport(
            docs = docs,
            startMs = startMs,
            endMs = endMs,
            nowMs = endMs
        )

        assertEquals(3, report.buckets.size)
        assertEquals(1500.0, report.buckets[0].salesTotal, 0.01)
        assertEquals(900.0, report.buckets[2].purchasesTotal, 0.01)
    }

    @Test
    fun emptyRangeReturnsValidZeroBuckets() {
        val startMs = calMs(2026, Calendar.APRIL, 1, 0, 0)
        val endMs = calMs(2026, Calendar.APRIL, 7, 23, 59)

        val report = MamoReportCalculators.buildFirestoreSalesPurchasesReport(
            docs = emptyList(),
            startMs = startMs,
            endMs = endMs,
            nowMs = endMs
        )

        assertEquals(7, report.buckets.size)
        assertEquals(0.0, report.totalSales, 0.0)
        assertEquals(0.0, report.totalPurchases, 0.0)
        assertTrue(report.buckets.all { it.salesTotal == 0.0 && it.purchasesTotal == 0.0 })
    }
}
