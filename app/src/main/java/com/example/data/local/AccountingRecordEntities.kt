package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Local Room entity representing a Purchase accounting record.
 * Works alongside [SaleEntity] and [ProductEntity] in [MamoDatabase].
 */
@Entity(
    tableName = "purchases",
    indices = [
        Index(value = ["syncId"], unique = true),
        Index(value = ["purchaseNumber"], unique = true),
        Index(value = ["productId"])
    ]
)
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val syncId: String = "pur_${UUID.randomUUID().toString().replace("-", "")}",
    val purchaseNumber: String,
    val supplierId: Long? = null,
    val supplierName: String,
    val productId: Long? = null,
    val productName: String,
    val quantity: Double,
    val unitCost: Double,
    val discountAmount: Double = 0.0,
    val totalAmount: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val paymentMethod: String = PaymentMethod.CASH,
    val notes: String = "",
    val staffName: String = "",
    val purchaseDateMs: Long = System.currentTimeMillis(),
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

/**
 * Local Room entity representing a Sale accounting record.
 * Works alongside [PurchaseEntity] and [ProductEntity] in [MamoDatabase].
 */
@Entity(
    tableName = "sales",
    indices = [
        Index(value = ["syncId"], unique = true),
        Index(value = ["saleNumber"], unique = true),
        Index(value = ["productId"])
    ]
)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val syncId: String = "sal_${UUID.randomUUID().toString().replace("-", "")}",
    val saleNumber: String,
    val customerId: Long? = null,
    val customerName: String,
    val productId: Long? = null,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val discountAmount: Double = 0.0,
    val netTotal: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val costTotal: Double = 0.0,
    val paymentMethod: String = PaymentMethod.CASH,
    val notes: String = "",
    val staffName: String = "",
    val saleDateMs: Long = System.currentTimeMillis(),
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
