package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.Mamo3dBackground
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.LocalMamoColors
import com.example.utils.FirebaseFingerprintHelper
import kotlinx.coroutines.delay

@Composable
fun ShaFingerprintsDisplayScreen(
    isEmailAdmin: Boolean,
    googleEmail: String?,
    authStatusMessage: String? = null,
    isAuthError: Boolean = false,
    isSetupStep: Boolean = false,
    onContinue: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val mamoColors = LocalMamoColors.current

    if (!isEmailAdmin) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("sha_admin_restricted_card")
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "مقيد للأدمن",
                    tint = mamoColors.loss,
                    modifier = Modifier.size(42.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "الوصول مقيد بحساب الأدمن فقط",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "شاشة بصمات التوقيع (SHA-Fingerprints Display) تظهر حصرياً عند التسجيل أو تسجيل الدخول بحساب الأدمن (المدير العام) عبر Google.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = IbmPlexArabicFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val info = remember(context) { FirebaseFingerprintHelper.readAppFingerprints(context) }
    var copiedKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(copiedKey) {
        if (copiedKey != null) {
            delay(1800)
            copiedKey = null
        }
    }

    val content: @Composable () -> Unit = {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isSetupStep) Modifier.safeDrawingPadding() else Modifier)
                .testTag("sha_fingerprints_display_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Hero Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, Color(0x5938BDF8)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF0A192F),
                                    Color(0xFF102A43),
                                    Color(0xFF153859)
                                )
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x2E38BDF8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "SHA Fingerprints",
                                        tint = Color(0xFF67E8F9),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "SHA-Fingerprints Display",
                                        color = Color.White,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "بصمات التوقيع للمشروع وربط Firebase",
                                        color = Color(0xFF93C5FD),
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x2910B981),
                                border = BorderStroke(1.dp, Color(0x6634D399))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "حساب الأدمن",
                                        color = Color(0xFF6EE7B7),
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (!googleEmail.isNullOrBlank()) {
                            Text(
                                text = "حساب Google المرتبط: $googleEmail",
                                color = Color(0xFFE2E8F0),
                                fontFamily = IbmPlexArabicFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (info.isKnownRegisteredHash) Color(0x2410B981) else Color(0x28F59E0B),
                            border = BorderStroke(
                                1.dp,
                                if (info.isKnownRegisteredHash) Color(0x6634D399) else Color(0x66FBBF24)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (info.isKnownRegisteredHash) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (info.isKnownRegisteredHash) Color(0xFF34D399) else Color(0xFFFBBF24),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (info.isKnownRegisteredHash) {
                                        "البصمة الحالية متطابقة مع مشروع Firebase (${info.projectId}). إذا أصدرت نسخة APK بمفتاح جديد عبر GitHub فأضف البصمات أدناه."
                                    } else {
                                        "تنبيه للأدمن: أضف بصمتي SHA-1 و SHA-256 أدناه داخل لوحة تحكم Firebase (${info.projectId}) لتفعيل دخول Google دون أخطاء."
                                    },
                                    color = Color(0xFFF8FAFC),
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        if (!authStatusMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isAuthError) Color(0x33EF4444) else Color(0x2438BDF8),
                                border = BorderStroke(
                                    1.dp,
                                    if (isAuthError) Color(0x88F87171) else Color(0x6638BDF8)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authStatusMessage,
                                    color = Color.White,
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Primary SHA-1 Card
            item {
                ShaValueCard(
                    badge = "SHA-1",
                    title = "بصمة التوقيع SHA-1 (أساسية لتسجيل دخول Google)",
                    value = info.sha1,
                    accent = Color(0xFF38BDF8),
                    isCopied = copiedKey == "SHA-1",
                    cardTag = "sha1_fingerprint_card",
                    buttonTag = "copy_sha1_btn",
                    onCopy = {
                        FirebaseFingerprintHelper.copyToClipboard(context, "SHA-1", info.sha1)
                        copiedKey = "SHA-1"
                    }
                )
            }

            // 3. Primary SHA-256 Card
            item {
                ShaValueCard(
                    badge = "SHA-256",
                    title = "بصمة الأمان SHA-256 (التحقق والربط السحابي)",
                    value = info.sha256,
                    accent = Color(0xFF34D399),
                    isCopied = copiedKey == "SHA-256",
                    cardTag = "sha256_fingerprint_card",
                    buttonTag = "copy_sha256_btn",
                    onCopy = {
                        FirebaseFingerprintHelper.copyToClipboard(context, "SHA-256", info.sha256)
                        copiedKey = "SHA-256"
                    }
                )
            }

            // 4. Package Name & Web Client ID Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = mamoColors.gold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "معرفات التطبيق في Firebase",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    CompactIdentifierRow(
                        label = "اسم الحزمة (Package Name)",
                        value = info.packageName,
                        copied = copiedKey == "PKG",
                        buttonTag = "copy_package_name_btn",
                        onCopy = {
                            FirebaseFingerprintHelper.copyToClipboard(context, "Package Name", info.packageName)
                            copiedKey = "PKG"
                        }
                    )

                    if (info.webClientId.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        CompactIdentifierRow(
                            label = "معرف عميل الويب (Web Client ID)",
                            value = info.webClientId,
                            copied = copiedKey == "WEB",
                            buttonTag = "copy_web_client_id_btn",
                            onCopy = {
                                FirebaseFingerprintHelper.copyToClipboard(context, "Web Client ID", info.webClientId)
                                copiedKey = "WEB"
                            }
                        )
                    }
                }
            }

            // 5. Firebase Console Step-by-Step Guide Card
            item {
                GlassCard(
                    highlightGold = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = mamoColors.gold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "خطوات إضافة البصمات في لوحة تحكم Firebase",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val steps = listOf(
                        "افتح Firebase Console واختر المشروع (${info.projectId}).",
                        "اذهب إلى إعدادات المشروع (Project Settings) ← قسم تطبيقاتك (Your apps).",
                        "اختر تطبيق Android ذو الحزمة (${info.packageName}) واضغط (Add fingerprint).",
                        "الصق بصمة SHA-1 ثم أضف بصمة SHA-256 واضغط Save لتفعيل تسجيل دخول Google."
                    )
                    steps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = mamoColors.gold.copy(alpha = 0.22f),
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = mamoColors.gold
                                    )
                                }
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = IbmPlexArabicFontFamily,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 6. Action Buttons
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val bundle = buildString {
                                appendLine("Project ID: ${info.projectId}")
                                appendLine("Package Name: ${info.packageName}")
                                appendLine("SHA-1: ${info.sha1}")
                                appendLine("SHA-256: ${info.sha256}")
                                if (info.webClientId.isNotBlank()) {
                                    appendLine("Web Client ID: ${info.webClientId}")
                                }
                            }
                            FirebaseFingerprintHelper.copyToClipboard(context, "بصمات SHA-1 و SHA-256", bundle)
                            copiedKey = "ALL"
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0EA5E9),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("copy_all_sha_btn")
                    ) {
                        Icon(
                            imageVector = if (copiedKey == "ALL") Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (copiedKey == "ALL") "تم نسخ جميع البصمات" else "نسخ جميع البصمات (SHA-1 & SHA-256)",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (onContinue != null) {
                        OutlinedButton(
                            onClick = onContinue,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sha_screen_continue_btn")
                        ) {
                            Text(
                                text = if (isSetupStep) "متابعة تهيئة حساب الأدمن" else "العودة إلى لوحة التحكم",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (isSetupStep) {
        Mamo3dBackground(modifier = Modifier.fillMaxSize()) {
            content()
        }
    } else {
        content()
    }
}

@Composable
private fun ShaValueCard(
    badge: String,
    title: String,
    value: String,
    accent: Color,
    isCopied: Boolean,
    cardTag: String,
    buttonTag: String,
    onCopy: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .testTag(cardTag)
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = badge,
                        color = accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onCopy,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag(buttonTag)
            ) {
                Icon(
                    imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = "نسخ $badge",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isCopied) "تم النسخ" else "نسخ",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0C1422),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            SelectionContainer {
                Text(
                    text = value,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFF8FAFC),
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactIdentifierRow(
    label: String,
    value: String,
    copied: Boolean,
    buttonTag: String,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = IbmPlexArabicFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                SelectionContainer {
                    Text(
                        text = value,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag(buttonTag)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = "نسخ $label",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
