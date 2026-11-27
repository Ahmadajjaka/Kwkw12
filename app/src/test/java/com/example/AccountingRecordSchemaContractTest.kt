package com.example

import com.example.data.local.PaymentMethod
import com.example.data.local.ProductEntity
import com.example.data.local.PurchaseEntity
import com.example.data.local.SaleEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountingRecordSchemaContractTest {

    @Test
    fun purchaseEntity_initializesSyncIdAndTotalsCorrectly() {
        val purchase = PurchaseEntity(
            purchaseNumber = "PUR-1001",
            supplierName = "مؤسسة التوريد",
            productId = 7L,
            productName = "قفازات حماية المامو",
            quantity = 10.0,
            unitCost = 12.5,
            totalAmount = 125.0,
            paidAmount = 100.0,
            remainingAmount = 25.0,
            paymentMethod = PaymentMethod.CASH
        )
        assertTrue(purchase.syncId.startsWith("pur_"))
        assertEquals(125.0, purchase.paidAmount + purchase.remainingAmount, 0.001)
    }

    @Test
    fun saleEntity_initializesSyncIdAndMarginTotalsCorrectly() {
        val sale = SaleEntity(
            saleNumber = "SAL-2001",
            customerName = "عميل متجر المامو",
            productId = 7L,
            productName = "طقم مفاتيح المامو",
            quantity = 4.0,
            unitPrice = 45.0,
            discountAmount = 10.0,
            netTotal = 170.0,
            paidAmount = 170.0,
            remainingAmount = 0.0,
            costTotal = 95.0,
            paymentMethod = PaymentMethod.CASH
        )
        assertTrue(sale.syncId.startsWith("sal_"))
        assertEquals(170.0, (sale.quantity * sale.unitPrice) - sale.discountAmount, 0.001)
        assertEquals(75.0, sale.netTotal - sale.costTotal, 0.001)
    }

    @Test
    fun productEntity_maintainsDefaultPricingAndSyncId() {
        val product = ProductEntity(
            name = "صاروخ جلخ احترافي",
            category = "خدمات المامو",
            averageCost = 18.0,
            lastPurchaseCost = 18.0,
            sellingPrice = 35.0,
            quantity = 20.0,
            minStockLevel = 5.0
        )
        assertTrue(product.syncId.startsWith("prod_"))
        assertEquals(35.0, product.wholesalePrice, 0.001)
        assertEquals(18.0, product.minSellingPrice, 0.001)
    }
}
