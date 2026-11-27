package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.LocalMamoColors
import com.example.utils.ArabicFormatters
import com.example.utils.ExportAndShareHelper
import com.example.utils.IntruderCaptureManager
import com.example.utils.IntruderCaptureRecord
import java.io.File

@Composable
fun IntruderSecuritySettingsCard(
    intruderCameraEnabled: Boolean,
    captures: List<IntruderCaptureRecord>,
    canManage: Boolean,
    datePattern: String = "yyyy/MM/dd",
    onToggleEnabled: (Boolean) -> Unit,
    onRefreshCaptures: () -> Unit,
    onDeleteCapture: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mamoColors = LocalMamoColors.current

    var hasCameraPermission by remember {
        mutableStateOf(IntruderCaptureManager.hasCameraPermission(context))
    }
    var permissionDeniedFeedback by remember { mutableStateOf(false) }
    var previewCapture by remember { mutableStateOf<IntruderCaptureRecord?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hasCameraPermission = IntruderCaptureManager.hasCameraPermission(context)
        onRefreshCaptures()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionDeniedFeedback = !granted
        if (granted && !intruderCameraEnabled) {
            onToggleEnabled(true)
        }
    }

    GlassCard(
        highlightGold = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("intruder_security_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraFront,
                    contentDescription = "كاميرا الحماية الأمنية",
                    tint = mamoColors.gold,
                    modifier = Modifier.size(26.dp)
                )
                Column {
                    Text(
                        text = "كاميرا الحماية عند كلمة السر الخاطئة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "تصوير تلقائي بالكاميرا الأمامية وحفظ محلي آمن عند أي محاولة دخول خاطئة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = intruderCameraEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && !hasCameraPermission) {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                    onToggleEnabled(enabled)
                },
                enabled = canManage,
                modifier = Modifier.testTag("intruder_camera_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Permission & active state badge
        val isReady = intruderCameraEnabled && hasCameraPermission
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = when {
                isReady -> mamoColors.profitContainer.copy(alpha = 0.55f)
                !hasCameraPermission -> mamoColors.warningContainer.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = when {
                    isReady -> mamoColors.profit.copy(alpha = 0.45f)
                    !hasCameraPermission -> mamoColors.warning.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isReady) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isReady) mamoColors.profit else mamoColors.warning,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isReady -> "الحماية نشطة وجاهزة للالتقاط التلقائي"
                            !hasCameraPermission -> "مطلوب إذن الكاميرا لتفعيل الالتقاط عند الخطأ"
                            else -> "الميزة متوقفة مؤقتاً من الإعدادات"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (permissionDeniedFeedback && !hasCameraPermission) {
                        Text(
                            text = "تم رفض إذن الكاميرا. يمكنك منحه من الزر أدناه أو من إعدادات التطبيق.",
                            style = MaterialTheme.typography.labelSmall,
                            color = mamoColors.loss
                        )
                    }
                }
            }
        }

        if (!hasCameraPermission) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("intruder_grant_camera_btn")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("منح إذن الكاميرا للحماية")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "سجل محاولات الدخول المرفوضة (${captures.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (captures.isNotEmpty() && canManage) {
                TextButton(
                    onClick = { showClearConfirm = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = mamoColors.loss),
                    modifier = Modifier.testTag("intruder_clear_all_btn")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مسح السجل")
                }
            }
        }

        if (captures.isEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "لا توجد محاولات دخول بكلمة سر خاطئة مسجلة حتى الآن.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(captures, key = { it.id }) { record ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, mamoColors.loss.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .width(164.dp)
                            .clickable { previewCapture = record }
                            .testTag("intruder_capture_card_${record.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            val imgFile = remember(record.filePath) { File(record.filePath) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                if (imgFile.exists()) {
                                    AsyncImage(
                                        model = imgFile,
                                        contentDescription = "صورة محاولة دخول خاطئة للمستخدم ${record.attemptedIdentifier}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.matchParentSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CameraFront,
                                        contentDescription = "صورة غير متوفرة",
                                        modifier = Modifier
                                            .size(36.dp)
                                            .align(Alignment.Center),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "الحساب: ${record.attemptedIdentifier}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ArabicFormatters.formatDateTime(record.capturedAtMs, datePattern),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (record.cameraFacing == "FRONT") "أمامية" else "خلفية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mamoColors.warning
                                )
                                if (canManage) {
                                    IconButton(
                                        onClick = { onDeleteCapture(record.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "حذف هذه الصورة",
                                            tint = mamoColors.loss,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewCapture?.let { rec ->
        val imgFile = remember(rec.filePath) { File(rec.filePath) }
        AlertDialog(
            onDismissRequest = { previewCapture = null },
            title = {
                Text(
                    text = "تنبيه محاولة دخول خاطئة",
                    color = mamoColors.loss,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (imgFile.exists()) {
                        AsyncImage(
                            model = imgFile,
                            contentDescription = "معاينة صورة محاولة الدخول الخاطئة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Text("المعرف المُدخل: ${rec.attemptedIdentifier}", fontWeight = FontWeight.SemiBold)
                    Text("السبب: ${rec.reason}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "التوقيت: ${ArabicFormatters.formatDateTime(rec.capturedAtMs, datePattern)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "الكاميرا: ${if (rec.cameraFacing == "FRONT") "الأمامية" else "الخلفية"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                if (imgFile.exists()) {
                    Button(
                        onClick = {
                            ExportAndShareHelper.shareFile(
                                context = context,
                                file = imgFile,
                                mimeType = "image/jpeg",
                                chooserTitle = "مشاركة صورة التنبيه الأمني"
                            )
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مشاركة")
                    }
                } else {
                    TextButton(onClick = { previewCapture = null }) { Text("إغلاق") }
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (canManage) {
                        OutlinedButton(
                            onClick = {
                                onDeleteCapture(rec.id)
                                previewCapture = null
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = mamoColors.loss)
                        ) {
                            Text("حذف")
                        }
                    }
                    TextButton(onClick = { previewCapture = null }) { Text("إغلاق") }
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("مسح سجل كاميرا الحماية", color = mamoColors.loss) },
            text = { Text("هل تريد حذف جميع الصور المسجلة لمحاولات كلمة السر الخاطئة نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAll()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = mamoColors.loss)
                ) { Text("حذف الكل") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("إلغاء") }
            }
        )
    }
}
