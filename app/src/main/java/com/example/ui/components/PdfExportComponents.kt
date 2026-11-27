package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MamoViewModel
import com.example.ui.theme.LocalMamoColors
import com.example.utils.PdfExportScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun suggestedPdfFileName(scope: PdfExportScope): String {
    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
    return "${scope.filePrefix}_$stamp.pdf"
}

private fun scopeIcon(scope: PdfExportScope): ImageVector = when (scope) {
    PdfExportScope.FULL_ALL -> Icons.Default.PictureAsPdf
    PdfExportScope.SALES_ONLY -> Icons.Default.PointOfSale
    PdfExportScope.OPERATIONS_ONLY -> Icons.AutoMirrored.Filled.ReceiptLong
    PdfExportScope.DATABASE_SNAPSHOT -> Icons.Default.Storage
}

@Composable
fun PdfExportCenterDialog(
    viewModel: MamoViewModel,
    initialScope: PdfExportScope = PdfExportScope.FULL_ALL,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val mamoColors = LocalMamoColors.current
    val isPdfExporting by viewModel.isPdfExporting.collectAsStateWithLifecycle()
    var selectedScope by remember(initialScope) { mutableStateOf(initialScope) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            viewModel.saveOperationsAndDatabasePdfToUri(
                context = context,
                uri = uri,
                scope = selectedScope
            )
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isPdfExporting) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = mamoColors.gold
                )
                Text(
                    text = "حفظ وتصدير بصيغة PDF",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "اختر المحتوى المطلوب حفظه كملف PDF منسق ومتعدد الصفحات:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                PdfExportScope.entries.forEach { scope ->
                    val isSelected = selectedScope == scope
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            mamoColors.gold.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.4.dp else 0.7.dp,
                            color = if (isSelected) mamoColors.gold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isPdfExporting) { selectedScope = scope }
                            .testTag("pdf_scope_${scope.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { if (!isPdfExporting) selectedScope = scope }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = scopeIcon(scope),
                                contentDescription = null,
                                tint = if (isSelected) mamoColors.gold else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = scope.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = scope.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (isPdfExporting) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.exportRoomInvoicesPdf(
                            context = context,
                            includeSales = true,
                            includePurchases = selectedScope != PdfExportScope.SALES_ONLY,
                            printDirectly = true
                        )
                        onDismiss()
                    },
                    enabled = !isPdfExporting,
                    modifier = Modifier.fillMaxWidth().testTag("pdf_dialog_room_pdfbox_print_btn")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("طباعة فواتير Room مباشرة (PDFBox A4)")
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        viewModel.shareOperationsAndDatabasePdf(context, selectedScope)
                        onDismiss()
                    },
                    enabled = !isPdfExporting,
                    modifier = Modifier.testTag("pdf_dialog_share_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مشاركة / طباعة")
                }
                Button(
                    onClick = { savePdfLauncher.launch(suggestedPdfFileName(selectedScope)) },
                    enabled = !isPdfExporting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = mamoColors.gold,
                        contentColor = Color(0xFF0B192C)
                    ),
                    modifier = Modifier.testTag("pdf_dialog_save_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حفظ بالجهاز", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isPdfExporting
            ) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
fun PdfArchiveShowcaseCard(
    viewModel: MamoViewModel,
    defaultScope: PdfExportScope = PdfExportScope.FULL_ALL,
    title: String = "حفظ العمليات والمبيعات وقاعدة البيانات (PDF)",
    subtitle: String = "أنشئ ملف PDF احترافياً شاملاً لكل الفواتير، المبيعات، الصندوق، المخزون وسجلات قاعدة البيانات واحفظه في ذاكرة الجهاز أو شاركه للطباعة.",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mamoColors = LocalMamoColors.current
    val isPdfExporting by viewModel.isPdfExporting.collectAsStateWithLifecycle()
    var showPickerDialog by remember { mutableStateOf(false) }

    val quickSavePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            viewModel.saveOperationsAndDatabasePdfToUri(
                context = context,
                uri = uri,
                scope = defaultScope
            )
        }
    }

    GlassCard(
        highlightGold = true,
        modifier = modifier.fillMaxWidth().testTag("pdf_archive_showcase_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = mamoColors.gold.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    tint = mamoColors.gold,
                    modifier = Modifier.padding(10.dp).size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isPdfExporting) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("جاري تجهيز وإنشاء صفحات PDF...", style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { quickSavePdfLauncher.launch(suggestedPdfFileName(defaultScope)) },
                enabled = !isPdfExporting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = mamoColors.gold,
                    contentColor = Color(0xFF0B192C)
                ),
                modifier = Modifier.weight(1f).testTag("quick_save_full_pdf_btn")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("حفظ PDF بالجهاز", fontWeight = FontWeight.Bold, maxLines = 1)
            }
            OutlinedButton(
                onClick = { showPickerDialog = true },
                enabled = !isPdfExporting,
                modifier = Modifier.weight(1f).testTag("open_pdf_options_btn")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("خيارات / مشاركة PDF", maxLines = 1)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                viewModel.exportRoomInvoicesPdf(
                    context = context,
                    includeSales = true,
                    includePurchases = true,
                    printDirectly = false
                )
            },
            enabled = !isPdfExporting,
            modifier = Modifier.fillMaxWidth().testTag("export_room_pdfbox_invoices_btn")
        ) {
            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("تصدير فواتير المبيعات والمشتريات من Room (PDFBox)", maxLines = 1)
        }
    }

    if (showPickerDialog) {
        PdfExportCenterDialog(
            viewModel = viewModel,
            initialScope = defaultScope,
            onDismiss = { showPickerDialog = false }
        )
    }
}
