package com.example

import com.example.data.local.StaffRole
import com.example.data.local.StaffUserEntity
import com.example.ui.theme.Mamo3dThemeStyle
import com.example.ui.theme.fontPairingFor
import com.example.ui.theme.mamoIconsFor
import com.example.ui.theme.mamoShapesFor
import com.example.ui.theme.mamoTypographyFor
import com.example.ui.theme.shapeStyleLabelAr
import com.example.utils.DeviceLocalBackupManager
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class ThemeAndVaultAndPdfBoxTest {

    @Test
    fun everyThemeHasMatchingFontShapesAndIcons() {
        val fontLabels = mutableSetOf<String>()
        val shapeLabels = mutableSetOf<String>()
        val iconLabels = mutableSetOf<String>()
        val storeIcons = mutableSetOf<Any>()

        Mamo3dThemeStyle.entries.forEach { style ->
            val pairing = fontPairingFor(style)
            val typography = mamoTypographyFor(style)
            val shapes = mamoShapesFor(style)
            val icons = mamoIconsFor(style)

            assertEquals(pairing.headingFamily, typography.headlineMedium.fontFamily)
            assertEquals(pairing.bodyFamily, typography.bodyMedium.fontFamily)
            assertTrue(shapes.medium != null)
            assertTrue(pairing.displayLabelAr.isNotBlank())
            assertTrue(icons.styleLabelAr.isNotBlank())

            fontLabels += pairing.displayLabelAr
            shapeLabels += shapeStyleLabelAr(style)
            iconLabels += icons.styleLabelAr
            storeIcons += icons.store
        }

        assertEquals(Mamo3dThemeStyle.entries.size, fontLabels.size)
        assertEquals(Mamo3dThemeStyle.entries.size, shapeLabels.size)
        assertEquals(Mamo3dThemeStyle.entries.size, iconLabels.size)
        assertEquals(Mamo3dThemeStyle.entries.size, storeIcons.size)
    }

    @Test
    fun accountVaultKeysIsolateAdminAndEveryUserOnDevice() {
        val admin = StaffUserEntity(
            id = 1L,
            name = "أحمد المامو",
            role = StaffRole.OWNER,
            pinHash = "hash1",
            canViewProfits = true,
            canCancelInvoices = true,
            canManageInventory = true,
            canManageExpenses = true,
            canManageSettings = true
        )
        val cashier = StaffUserEntity(
            id = 2L,
            name = "خالد الكاشير",
            role = StaffRole.CASHIER,
            pinHash = "hash2",
            canViewProfits = false,
            canCancelInvoices = false,
            canManageInventory = false,
            canManageExpenses = false,
            canManageSettings = false
        )
        val accountant = StaffUserEntity(
            id = 3L,
            name = "سارة المحاسبة",
            role = StaffRole.ACCOUNTANT,
            pinHash = "hash3",
            canViewProfits = true,
            canCancelInvoices = false,
            canManageInventory = true,
            canManageExpenses = true,
            canManageSettings = false
        )

        val adminKey = DeviceLocalBackupManager.resolveAccountVaultKey(admin, "admin@almamo.com")
        val cashierKey = DeviceLocalBackupManager.resolveAccountVaultKey(cashier, "admin@almamo.com")
        val accountantKey = DeviceLocalBackupManager.resolveAccountVaultKey(accountant, null)
        val guestKey = DeviceLocalBackupManager.resolveAccountVaultKey(null, null)

        assertTrue(adminKey.startsWith("admin_1_"))
        assertTrue(cashierKey.startsWith("user_2_"))
        assertTrue(accountantKey.startsWith("user_3_"))
        assertEquals("guest_local", guestKey)
        assertNotEquals(adminKey, cashierKey)
        assertNotEquals(cashierKey, accountantKey)
        assertNotEquals(adminKey, guestKey)
    }

    @Test
    fun pdfBoxCreatesValidA4DocumentBytes() {
        val out = ByteArrayOutputStream()
        PDDocument().use { doc ->
            doc.addPage(PDPage(PDRectangle.A4))
            doc.documentInformation.title = "Mamo Room Invoices"
            doc.save(out)
        }
        val bytes = out.toByteArray()
        assertTrue(bytes.size > 100)
        val header = String(bytes, 0, 5, Charsets.US_ASCII)
        assertEquals("%PDF-", header)
    }
}
