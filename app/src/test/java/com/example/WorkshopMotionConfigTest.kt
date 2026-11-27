package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.auth.WorkshopMotionDurations
import com.example.ui.auth.WorkshopMotionPalette
import com.example.ui.auth.WorkshopMotionStage
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkshopMotionConfigTest {

    @Test
    fun motionDurationsMatchSpecification() {
        assertEquals(380L, WorkshopMotionDurations.BOOT_WARMUP_SPLASH_MS)
        assertEquals(4200, WorkshopMotionDurations.OPENING_MS)
        assertEquals(1000L, WorkshopMotionDurations.SKIP_APPEAR_DELAY_MS)
        assertEquals(1600, WorkshopMotionDurations.TIME_TRAVEL_WARP_MS)
    }

    @Test
    fun workshopBrandPaletteMatchesIdentity() {
        assertEquals(Color(0xFF16181D), WorkshopMotionPalette.BackgroundDark)
        assertEquals(Color(0xFFFF6A00), WorkshopMotionPalette.IndustrialOrange)
    }

    @Test
    fun motionStagesAreOrderedSequentially() {
        val expected = listOf(
            WorkshopMotionStage.OPENING,
            WorkshopMotionStage.TIME_TRAVEL,
            WorkshopMotionStage.ARRIVED_LOGIN
        )
        assertEquals(expected, WorkshopMotionStage.entries)
    }
}
