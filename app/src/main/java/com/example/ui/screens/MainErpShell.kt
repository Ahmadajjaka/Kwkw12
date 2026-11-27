package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ApprovalStatus
import com.example.data.local.StaffRole
import com.example.ui.MamoMainUiState
import com.example.ui.MamoViewModel
import com.example.ui.UiMessage
import com.example.ui.components.Mamo3dBackground
import com.example.ui.theme.LocalMamoColors
import com.example.ui.theme.LocalMamoIcons
import com.example.ui.theme.MamoThemeIcons
import com.example.utils.IntruderCaptureManager

private val PosHeaderDark = Color(0xFF1C262B)
private val PosLimeGreen = Color(0xFF9CE02A)
private val PosNavInactive = Color(0xFFB0BEC5)
private val PosAlertDot = Color(0xFFF59E2D)

enum class ErpSection(
    val title: String,
    val icon: ImageVector
) {
    DASHBOARD("الرئيسية", Icons.Default.Dashboard),
    SALES("المبيعات", Icons.AutoMirrored.Filled.ReceiptLong),
    PURCHASES("المشتريات", Icons.Default.AddShoppingCart),
    INVENTORY("المخزون", Icons.Default.Inventory2),
    PARTIES("الأطراف والديون", Icons.Default.People),
    CASH_EXPENSES("الصندوق والمصاريف", Icons.Default.AccountBalance),
    REPORTS("التقارير", Icons.Default.Assessment),
    AI_ASSISTANT("المساعد الذكي", Icons.Default.AutoAwesome),
    SETTINGS("الإعدادات", Icons.Default.Settings),
    SHA_FINGERPRINTS("بصمات SHA", Icons.Default.Fingerprint),
    DATABASE_ADMIN("قاعدة البيانات", Icons.Default.Storage);

    fun themedIcon(icons: MamoThemeIcons): ImageVector = when (this) {
        DASHBOARD -> icons.dashboard
        SALES -> icons.sales
        PURCHASES -> icons.purchases
        INVENTORY -> icons.inventory
        PARTIES -> icons.parties
        CASH_EXPENSES -> icons.cash
        REPORTS -> icons.reports
        AI_ASSISTANT -> icons.aiAssistant
        SETTINGS -> icons.settings
        SHA_FINGERPRINTS -> icons.security
        DATABASE_ADMIN -> Icons.Default.Storage
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainErpShell(
    state: MamoMainUiState,
    viewModel: MamoViewModel,
    googleEmail: String?,
    isGuestMode: Boolean = false,
    autoOpenShaFingerprints: Boolean = false,
    shaStatusMessage: String? = null,
    onShaScreenConsumed: () -> Unit = {},
    onLockStaff: () -> Unit,
    onSignOutGoogle: () -> Unit
) {
    var currentSection by remember { mutableStateOf(ErpSection.DASHBOARD) }
    var openSaleCreator by remember { mutableStateOf(false) }
    var openPurchaseCreator by remember { mutableStateOf(false) }
    var openExpenseDialog by remember { mutableStateOf(false) }
    var openInventoryNewItem by remember { mutableStateOf(false) }
    var openInventoryStocktake by remember { mutableStateOf(false) }
    var partiesInitialTab by remember { mutableIntStateOf(0) }
    var cashInitialTab by remember { mutableIntStateOf(0) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var focusSecurityCameraNonce by remember { mutableIntStateOf(0) }

    val context = LocalContext.current
    val intruderCameraEnabled by viewModel.intruderCameraEnabled.collectAsStateWithLifecycle()
    val intruderCaptures by viewModel.intruderCaptures.collectAsStateWithLifecycle()
    val isSecurityCameraActive = intruderCameraEnabled && IntruderCaptureManager.hasCameraPermission(context)

    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = currentSection != ErpSection.DASHBOARD) {
        currentSection = ErpSection.DASHBOARD
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            when (msg) {
                is UiMessage.Info -> snackbarHostState.showSnackbar(msg.text)
                is UiMessage.Error -> snackbarHostState.showSnackbar("تنبيه: ${msg.text}")
            }
        }
    }

    val isEmailAdmin = !isGuestMode && !googleEmail.isNullOrBlank() && state.activeStaff?.role == StaffRole.OWNER
    LaunchedEffect(autoOpenShaFingerprints, isEmailAdmin, isGuestMode, state.activeStaff?.id) {
        if (autoOpenShaFingerprints) {
            if (isEmailAdmin) {
                currentSection = ErpSection.SHA_FINGERPRINTS
                onShaScreenConsumed()
            } else if (isGuestMode || state.activeStaff != null) {
                onShaScreenConsumed()
            }
        }
    }
    val pendingApprovalsCount = remember(state.staffUsers) {
        state.staffUsers.count { it.approvalStatus == ApprovalStatus.PENDING }
    }
    val totalAlertsCount = state.dashboardMetrics.lowStockCount +
        state.dashboardMetrics.overdueDebtsCount +
        pendingApprovalsCount

    val overflowTabs = buildList {
        add(ErpSection.PURCHASES)
        add(ErpSection.REPORTS)
        add(ErpSection.PARTIES)
        add(ErpSection.CASH_EXPENSES)
        add(ErpSection.AI_ASSISTANT)
        add(ErpSection.SETTINGS)
        if (isEmailAdmin) {
            add(ErpSection.SHA_FINGERPRINTS)
            add(ErpSection.DATABASE_ADMIN)
        }
    }

    val density = LocalDensity.current
    var isWide by remember { mutableStateOf(false) }

    val storeTitle = state.settings.storeName.trim().ifBlank { "خردوات المامو" }
    val mamoIcons = LocalMamoIcons.current
    val mamoColors = LocalMamoColors.current
    val topBarColor = if (mamoColors.isDark) mamoColors.backdropTop else PosHeaderDark
    val topAccent = if (mamoColors.isDark) mamoColors.gold else PosLimeGreen

    Mamo3dBackground(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                val wide = with(density) { size.width.toDp() >= 840.dp }
                if (wide != isWide) isWide = wide
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = mamoIcons.store,
                                contentDescription = storeTitle,
                                tint = topAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = storeTitle,
                                color = topAccent,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentSection != ErpSection.DASHBOARD) {
                                Text(
                                    text = "• ${currentSection.title}",
                                    color = Color(0xFFD5E0E6),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarColor,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    actions = {
                        // Notification bell with alert indicator
                        IconButton(
                            onClick = {
                                currentSection = when {
                                    state.dashboardMetrics.lowStockCount > 0 -> ErpSection.INVENTORY
                                    state.dashboardMetrics.overdueDebtsCount > 0 -> {
                                        partiesInitialTab = 2
                                        ErpSection.PARTIES
                                    }
                                    pendingApprovalsCount > 0 && isEmailAdmin -> ErpSection.DATABASE_ADMIN
                                    else -> ErpSection.INVENTORY
                                }
                            },
                            modifier = Modifier.testTag("topbar_notifications_btn")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "التنبيهات",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (totalAlertsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 1.dp, y = (-1).dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(PosAlertDot)
                                    )
                                }
                            }
                        }

                        // Security Camera icon inside the app (opens Security Camera card in Settings)
                        IconButton(
                            onClick = {
                                currentSection = ErpSection.SETTINGS
                                focusSecurityCameraNonce++
                            },
                            modifier = Modifier.testTag("topbar_security_camera_btn")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Default.CameraFront,
                                    contentDescription = "كاميرا الحماية الأمنية",
                                    tint = if (isSecurityCameraActive) PosLimeGreen else Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (intruderCaptures.isNotEmpty() || isSecurityCameraActive) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 1.dp, y = (-1).dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (intruderCaptures.isNotEmpty()) PosAlertDot else PosLimeGreen
                                            )
                                    )
                                }
                            }
                        }

                        // Settings gear icon
                        IconButton(
                            onClick = { currentSection = ErpSection.SETTINGS },
                            modifier = Modifier.testTag("topbar_settings_btn")
                        ) {
                            Icon(
                                imageVector = mamoIcons.settings,
                                contentDescription = "الإعدادات",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        if (!isWide) {
                            Box {
                                IconButton(
                                    onClick = { moreMenuExpanded = true },
                                    modifier = Modifier.testTag("more_sections_menu")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "القائمة",
                                        tint = Color.White
                                    )
                                }
                                DropdownMenu(
                                    expanded = moreMenuExpanded,
                                    onDismissRequest = { moreMenuExpanded = false }
                                ) {
                                    overflowTabs.forEach { sec ->
                                        val label = if (sec == ErpSection.DATABASE_ADMIN && pendingApprovalsCount > 0) {
                                            "${sec.title} ($pendingApprovalsCount)"
                                        } else sec.title
                                        DropdownMenuItem(
                                            text = { Text(label, style = MaterialTheme.typography.titleSmall) },
                                            leadingIcon = { Icon(sec.themedIcon(mamoIcons), contentDescription = null) },
                                            onClick = {
                                                currentSection = sec
                                                moreMenuExpanded = false
                                            }
                                        )
                                    }
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (state.isDarkTheme) "الوضع النهاري" else "الوضع الليلي",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (state.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            viewModel.toggleDarkTheme()
                                            moreMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWide) {
                    PosHardwareBottomBar(
                        currentSection = currentSection,
                        onSelectSection = { currentSection = it }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = topBarColor,
                        contentColor = Color.White
                    ) {
                        ErpSection.entries
                            .filter {
                                (it != ErpSection.DATABASE_ADMIN && it != ErpSection.SHA_FINGERPRINTS) || isEmailAdmin
                            }
                            .forEach { sec ->
                                val selected = currentSection == sec
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentSection = sec },
                                    icon = {
                                        Icon(
                                            imageVector = sec.themedIcon(mamoIcons),
                                            contentDescription = sec.title,
                                            tint = if (selected) topAccent else PosNavInactive
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = sec.title,
                                            color = if (selected) topAccent else PosNavInactive,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (isGuestMode) {
                        Surface(
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "وضع الزائر (تصفح محلي فقط)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PosHeaderDark,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = onLockStaff) {
                                    Text("تسجيل الدخول", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (currentSection) {
                            ErpSection.DASHBOARD -> DashboardScreen(
                                state = state,
                                viewModel = viewModel,
                                onQuickNewSale = {
                                    openSaleCreator = true
                                    currentSection = ErpSection.SALES
                                },
                                onQuickNewPurchase = {
                                    openPurchaseCreator = true
                                    currentSection = ErpSection.PURCHASES
                                },
                                onQuickAddItem = {
                                    openInventoryNewItem = true
                                    currentSection = ErpSection.INVENTORY
                                },
                                onQuickStocktake = {
                                    openInventoryStocktake = true
                                    currentSection = ErpSection.INVENTORY
                                },
                                onQuickNewExpense = {
                                    cashInitialTab = 1
                                    openExpenseDialog = true
                                    currentSection = ErpSection.CASH_EXPENSES
                                },
                                onQuickDebtPayment = {
                                    partiesInitialTab = 2
                                    currentSection = ErpSection.PARTIES
                                },
                                onNavigateInventoryAlerts = {
                                    currentSection = ErpSection.INVENTORY
                                },
                                onNavigateDebts = {
                                    partiesInitialTab = 2
                                    currentSection = ErpSection.PARTIES
                                },
                                onOpenSales = {
                                    currentSection = ErpSection.SALES
                                },
                                onOpenPurchases = {
                                    currentSection = ErpSection.PURCHASES
                                },
                                onOpenReports = {
                                    currentSection = ErpSection.REPORTS
                                }
                            )
                            ErpSection.SALES -> SalesScreen(
                                state = state,
                                viewModel = viewModel,
                                openCreatorInitially = openSaleCreator,
                                onCreatorHandled = { openSaleCreator = false }
                            )
                            ErpSection.PURCHASES -> PurchasesScreen(
                                state = state,
                                viewModel = viewModel,
                                openCreatorInitially = openPurchaseCreator,
                                onCreatorHandled = { openPurchaseCreator = false }
                            )
                            ErpSection.INVENTORY -> InventoryScreen(
                                state = state,
                                viewModel = viewModel,
                                openNewProductInitially = openInventoryNewItem,
                                onNewProductHandled = { openInventoryNewItem = false },
                                openStocktakeInitially = openInventoryStocktake,
                                onStocktakeHandled = { openInventoryStocktake = false }
                            )
                            ErpSection.PARTIES -> PartiesAndDebtsScreen(
                                state = state,
                                viewModel = viewModel,
                                initialTab = partiesInitialTab
                            )
                            ErpSection.CASH_EXPENSES -> CashAndExpensesScreen(
                                state = state,
                                viewModel = viewModel,
                                initialTab = cashInitialTab,
                                openExpenseDialogInitially = openExpenseDialog,
                                onExpenseDialogHandled = { openExpenseDialog = false }
                            )
                            ErpSection.REPORTS -> ReportsScreen(state = state, viewModel = viewModel)
                            ErpSection.AI_ASSISTANT -> AiAssistantScreen(state = state, viewModel = viewModel)
                            ErpSection.SETTINGS -> SettingsAndSecurityScreen(
                                state = state,
                                viewModel = viewModel,
                                googleEmail = googleEmail,
                                focusSecurityCameraNonce = focusSecurityCameraNonce,
                                onOpenDatabaseAdmin = if (isEmailAdmin) {
                                    { currentSection = ErpSection.DATABASE_ADMIN }
                                } else null,
                                onOpenShaFingerprints = if (isEmailAdmin) {
                                    { currentSection = ErpSection.SHA_FINGERPRINTS }
                                } else null,
                                onLockStaff = onLockStaff,
                                onSignOutGoogle = onSignOutGoogle
                            )
                            ErpSection.SHA_FINGERPRINTS -> ShaFingerprintsDisplayScreen(
                                isEmailAdmin = isEmailAdmin,
                                googleEmail = googleEmail,
                                authStatusMessage = shaStatusMessage,
                                isAuthError = false,
                                isSetupStep = false,
                                onContinue = { currentSection = ErpSection.DASHBOARD }
                            )
                            ErpSection.DATABASE_ADMIN -> DatabaseAdminScreen(
                                state = state,
                                viewModel = viewModel,
                                googleEmail = googleEmail
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class PosNavTabSpec(
    val label: String,
    val icon: ImageVector,
    val targetSection: ErpSection,
    val matchesSections: Set<ErpSection>,
    val tag: String
)

@Composable
private fun PosHardwareBottomBar(
    currentSection: ErpSection,
    onSelectSection: (ErpSection) -> Unit
) {
    val mamoIcons = LocalMamoIcons.current
    val mamoColors = LocalMamoColors.current
    val barColor = if (mamoColors.isDark) mamoColors.backdropTop else PosHeaderDark
    val activeAccent = if (mamoColors.isDark) mamoColors.gold else PosLimeGreen

    val tabs = listOf(
        PosNavTabSpec(
            label = "الرئيسية",
            icon = mamoIcons.dashboard,
            targetSection = ErpSection.DASHBOARD,
            matchesSections = setOf(ErpSection.DASHBOARD),
            tag = "bottom_nav_dashboard"
        ),
        PosNavTabSpec(
            label = "الفواتير",
            icon = mamoIcons.sales,
            targetSection = ErpSection.SALES,
            matchesSections = setOf(ErpSection.SALES, ErpSection.PURCHASES),
            tag = "bottom_nav_invoices"
        ),
        PosNavTabSpec(
            label = "المخزون",
            icon = mamoIcons.inventory,
            targetSection = ErpSection.INVENTORY,
            matchesSections = setOf(ErpSection.INVENTORY),
            tag = "bottom_nav_inventory"
        ),
        PosNavTabSpec(
            label = "الحسابات",
            icon = mamoIcons.cash,
            targetSection = ErpSection.CASH_EXPENSES,
            matchesSections = setOf(ErpSection.CASH_EXPENSES, ErpSection.PARTIES, ErpSection.REPORTS),
            tag = "bottom_nav_accounts"
        )
    )

    Surface(
        color = barColor,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = currentSection in tab.matchesSections
                val tint = if (isSelected) activeAccent else PosNavInactive
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelectSection(tab.targetSection) }
                        .minimumInteractiveComponentSize()
                        .testTag(tab.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        color = tint,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(3.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(if (isSelected) activeAccent else Color.Transparent)
                    )
                }
            }
        }
    }
}
