package com.example.ui.auth

import android.content.Context
import android.provider.Settings
import androidx.compose.ui.graphics.Color

/**
 * Centralized colors and animation timings for the Mamo Hardware Store
 * Photorealistic Studio Splash, Metallic Loading Guard & Glassmorphism Login experience.
 */
object WorkshopMotionPalette {
    val BackgroundDark = Color(0xFF16181D)
    val BackgroundDeepMetal = Color(0xFF0C0E12)
    val BackgroundGunmetal = Color(0xFF21252E)
    val SurfaceGlassDark = Color(0xC8181B22)
    val SurfaceGlassField = Color(0x9912151B)

    val IndustrialOrange = Color(0xFFFF6A00)
    val IndustrialOrangeBright = Color(0xFFFF8F3F)
    val IndustrialOrangeDeep = Color(0xFFCC4B00)

    val MetallicSilver = Color(0xFFD0D7E2)
    val MetallicChrome = Color(0xFFF1F5F9)
    val MetallicSteel = Color(0xFF6B7280)
    val MetallicDarkSteel = Color(0xFF2B303B)

    val ChromaticCyan = Color(0xFF22D3EE)
    val ChromaticWarm = Color(0xFFFF5500)
    val ErrorRed = Color(0xFFEF4444)
    val SparkAmber = Color(0xFFFFB020)
}

object WorkshopMotionDurations {
    const val BOOT_WARMUP_SPLASH_MS = 380L
    const val OPENING_MS = 4200
    const val SKIP_APPEAR_DELAY_MS = 1000L
    const val TIME_TRAVEL_WARP_MS = 1600
    const val ARRIVAL_FLASH_MS = 380
    const val STAGGER_STEP_MS = 70L
    const val STAGGER_ITEM_DURATION_MS = 360
}

enum class WorkshopMotionStage {
    OPENING,
    TIME_TRAVEL,
    ARRIVED_LOGIN
}

fun isSystemReduceMotionEnabled(context: Context): Boolean {
    return runCatching {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    }.getOrDefault(false)
}
