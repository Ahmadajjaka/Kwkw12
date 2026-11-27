package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.utils.IntruderCaptureManager
import com.example.utils.IntruderCaptureRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IntruderCaptureManagerTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        IntruderCaptureManager.clearAllCaptures(context)
    }

    @Test
    fun savesLoadsDeletesAndClearsCapturesInInternalStorage() {
        assertFalse(IntruderCaptureManager.hasCameraPermission(context))

        val dir = IntruderCaptureManager.capturesDir(context)
        val file1 = File(dir, "intruder_1000.jpg").apply { writeText("img1") }
        val file2 = File(dir, "intruder_2000.jpg").apply { writeText("img2") }

        IntruderCaptureManager.saveCaptureMetadata(
            context,
            IntruderCaptureRecord(
                id = "rec-1",
                filePath = file1.absolutePath,
                attemptedIdentifier = "ahmad",
                reason = "كلمة مرور خاطئة",
                capturedAtMs = 1000L,
                cameraFacing = "FRONT"
            )
        )
        val afterSecond = IntruderCaptureManager.saveCaptureMetadata(
            context,
            IntruderCaptureRecord(
                id = "rec-2",
                filePath = file2.absolutePath,
                attemptedIdentifier = "guest",
                reason = "رمز PIN غير صحيح",
                capturedAtMs = 2000L,
                cameraFacing = "FRONT"
            )
        )

        assertEquals(2, afterSecond.size)
        assertEquals("rec-2", afterSecond.first().id)

        val loaded = IntruderCaptureManager.loadCaptures(context)
        assertEquals(2, loaded.size)
        assertEquals("guest", loaded[0].attemptedIdentifier)
        assertEquals("ahmad", loaded[1].attemptedIdentifier)

        val afterDelete = IntruderCaptureManager.deleteCapture(context, "rec-1")
        assertEquals(1, afterDelete.size)
        assertFalse(file1.exists())
        assertTrue(file2.exists())

        val afterClear = IntruderCaptureManager.clearAllCaptures(context)
        assertTrue(afterClear.isEmpty())
        assertFalse(file2.exists())
    }
}
