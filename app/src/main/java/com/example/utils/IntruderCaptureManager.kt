package com.example.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

data class IntruderCaptureRecord(
    val id: String,
    val filePath: String,
    val attemptedIdentifier: String,
    val reason: String,
    val capturedAtMs: Long,
    val cameraFacing: String = "FRONT"
)

object IntruderCaptureManager {
    private const val TAG = "IntruderCaptureManager"
    private const val DIR_NAME = "intruder_captures"
    private const val INDEX_FILE_NAME = "captures_index.json"
    private const val MAX_CAPTURES = 40
    private const val COOLDOWN_MS = 1200L

    private val indexLock = Any()
    private val captureInFlight = AtomicBoolean(false)
    private val lastCaptureAtMs = AtomicLong(0L)

    fun hasCameraPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun capturesDir(context: Context): File {
        return File(context.filesDir, DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    private fun indexFile(context: Context): File {
        return File(capturesDir(context), INDEX_FILE_NAME)
    }

    fun loadCaptures(context: Context): List<IntruderCaptureRecord> {
        synchronized(indexLock) {
            val file = indexFile(context)
            if (!file.exists()) return emptyList()
            val raw = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return emptyList()
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        val filePath = obj.optString("filePath")
                        val attemptedIdentifier = obj.optString("attemptedIdentifier")
                        val reason = obj.optString("reason")
                        val capturedAtMs = obj.optLong("capturedAtMs", 0L)
                        val cameraFacing = obj.optString("cameraFacing", "FRONT")
                        if (id.isNotBlank() && filePath.isNotBlank()) {
                            add(
                                IntruderCaptureRecord(
                                    id = id,
                                    filePath = filePath,
                                    attemptedIdentifier = attemptedIdentifier,
                                    reason = reason,
                                    capturedAtMs = capturedAtMs,
                                    cameraFacing = cameraFacing
                                )
                            )
                        }
                    }
                }.sortedByDescending { it.capturedAtMs }
            }.getOrElse { emptyList() }
        }
    }

    fun saveCaptureMetadata(
        context: Context,
        record: IntruderCaptureRecord
    ): List<IntruderCaptureRecord> {
        synchronized(indexLock) {
            val existing = loadCaptures(context)
                .filterNot { it.id == record.id }
            val combined = (listOf(record) + existing)
                .sortedByDescending { it.capturedAtMs }
            val kept = combined.take(MAX_CAPTURES)
            val pruned = combined.drop(MAX_CAPTURES)
            pruned.forEach { old ->
                runCatching { File(old.filePath).delete() }
            }
            writeIndexLocked(context, kept)
            return kept
        }
    }

    fun deleteCapture(context: Context, id: String): List<IntruderCaptureRecord> {
        synchronized(indexLock) {
            val existing = loadCaptures(context)
            val target = existing.firstOrNull { it.id == id }
            if (target != null) {
                runCatching { File(target.filePath).delete() }
            }
            val updated = existing.filterNot { it.id == id }
            writeIndexLocked(context, updated)
            return updated
        }
    }

    fun clearAllCaptures(context: Context): List<IntruderCaptureRecord> {
        synchronized(indexLock) {
            val existing = loadCaptures(context)
            existing.forEach { rec ->
                runCatching { File(rec.filePath).delete() }
            }
            val dir = capturesDir(context)
            dir.listFiles()?.forEach { child ->
                if (child.name.endsWith(".jpg", ignoreCase = true)) {
                    runCatching { child.delete() }
                }
            }
            writeIndexLocked(context, emptyList())
            return emptyList()
        }
    }

    private fun writeIndexLocked(context: Context, records: List<IntruderCaptureRecord>) {
        val arr = JSONArray()
        records.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("filePath", rec.filePath)
                    put("attemptedIdentifier", rec.attemptedIdentifier)
                    put("reason", rec.reason)
                    put("capturedAtMs", rec.capturedAtMs)
                    put("cameraFacing", rec.cameraFacing)
                }
            )
        }
        runCatching {
            indexFile(context).writeText(arr.toString(), Charsets.UTF_8)
        }.onFailure {
            Log.e(TAG, "Failed writing intruder capture index", it)
        }
    }

    fun captureWrongPasswordPhoto(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        attemptedIdentifier: String,
        reason: String,
        onCaptured: (IntruderCaptureRecord) -> Unit,
        onSkippedOrError: (String) -> Unit = {}
    ) {
        val appContext = context.applicationContext
        if (!hasCameraPermission(appContext)) {
            onSkippedOrError("permission_denied")
            return
        }
        if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            onSkippedOrError("lifecycle_not_started")
            return
        }
        val now = System.currentTimeMillis()
        if (now - lastCaptureAtMs.get() < COOLDOWN_MS) {
            onSkippedOrError("cooldown")
            return
        }
        if (!captureInFlight.compareAndSet(false, true)) {
            onSkippedOrError("in_flight")
            return
        }

        val mainExecutor = ContextCompat.getMainExecutor(appContext)
        val providerFuture = try {
            ProcessCameraProvider.getInstance(appContext)
        } catch (e: Exception) {
            captureInFlight.set(false)
            onSkippedOrError(e.localizedMessage ?: "camera_provider_init_failed")
            return
        }

        providerFuture.addListener({
            val cameraProvider = try {
                providerFuture.get()
            } catch (e: Exception) {
                captureInFlight.set(false)
                onSkippedOrError(e.localizedMessage ?: "camera_provider_unavailable")
                return@addListener
            }

            if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                captureInFlight.set(false)
                onSkippedOrError("lifecycle_stopped")
                return@addListener
            }

            val hasFront = runCatching {
                cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
            }.getOrDefault(false)
            val hasBack = runCatching {
                cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
            }.getOrDefault(false)

            val (selector, facingLabel) = when {
                hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA to "FRONT"
                hasBack -> CameraSelector.DEFAULT_BACK_CAMERA to "BACK"
                else -> {
                    captureInFlight.set(false)
                    onSkippedOrError("no_camera_available")
                    return@addListener
                }
            }

            val imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, imageCapture)
            } catch (e: Exception) {
                runCatching { cameraProvider.unbindAll() }
                captureInFlight.set(false)
                onSkippedOrError(e.localizedMessage ?: "camera_bind_failed")
                return@addListener
            }

            val captureTime = System.currentTimeMillis()
            val outFile = File(capturesDir(appContext), "intruder_${captureTime}.jpg")
            val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()

            imageCapture.takePicture(
                outputOptions,
                mainExecutor,
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        runCatching { cameraProvider.unbindAll() }
                        lastCaptureAtMs.set(System.currentTimeMillis())
                        captureInFlight.set(false)

                        val record = IntruderCaptureRecord(
                            id = UUID.randomUUID().toString(),
                            filePath = outFile.absolutePath,
                            attemptedIdentifier = attemptedIdentifier.ifBlank { "غير محدد" },
                            reason = reason,
                            capturedAtMs = captureTime,
                            cameraFacing = facingLabel
                        )
                        saveCaptureMetadata(appContext, record)
                        onCaptured(record)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        runCatching { cameraProvider.unbindAll() }
                        runCatching { outFile.delete() }
                        captureInFlight.set(false)
                        Log.w(TAG, "Intruder capture failed: ${exception.message}", exception)
                        onSkippedOrError(exception.message ?: "image_capture_error")
                    }
                }
            )
        }, mainExecutor)
    }
}
