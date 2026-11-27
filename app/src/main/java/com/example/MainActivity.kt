package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.StaffRole
import com.example.ui.MamoAppDependencies
import com.example.ui.MamoStartupContainer
import com.example.ui.MamoViewModel
import com.example.ui.auth.AlMamoServicesStudioBackdrop
import com.example.ui.auth.AlMamoWelcomeSplashStage
import com.example.ui.auth.MamoLuxuryLoginScreen
import com.example.ui.auth.OwnerSetupScreen
import com.example.ui.auth.WorkshopMetallicLoginLoadingOverlay
import com.example.ui.auth.WorkshopMotionDurations
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.isSystemReduceMotionEnabled
import com.example.ui.auth.rememberWorkshopParallax
import com.example.ui.auth.signOutGoogle
import com.example.ui.screens.MainErpShell
import com.example.ui.screens.ShaFingerprintsDisplayScreen
import com.example.ui.theme.LocalMamoColors
import com.example.ui.theme.MamoTheme
import com.example.utils.DeviceLocalBackupManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MamoAppRoot()
        }
    }

    override fun onStop() {
        super.onStop()
        val deps = MamoStartupContainer.currentOrNull() ?: return
        val appCtx = applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                DeviceLocalBackupManager.persistInstantDeviceSnapshot(
                    context = appCtx,
                    repo = deps.repo,
                    triggerReason = "حفظ تلقائي عند الخروج أو تصغير التطبيق"
                )
            }
        }
    }
}

@Composable
fun MamoAppRoot() {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    var deps by remember { mutableStateOf(MamoStartupContainer.currentOrNull()) }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(appContext) {
        launch {
            val splashDurationMs = if (isSystemReduceMotionEnabled(appContext)) {
                1200L
            } else {
                WorkshopMotionDurations.OPENING_MS.toLong()
            }
            delay(splashDurationMs)
            showSplash = false
        }
        if (deps == null) {
            deps = MamoStartupContainer.warmUp(appContext)
        }
    }

    val loadedDeps = deps
    if (loadedDeps == null) {
        MamoTheme(darkTheme = true) {
            if (showSplash) {
                MamoSplashScreen(onSkip = { showSplash = false })
            } else {
                WorkshopMetallicLoginLoadingOverlay(
                    reduceMotion = isSystemReduceMotionEnabled(context)
                )
            }
        }
        return
    }

    MamoLoadedRoot(
        deps = loadedDeps,
        showSplash = showSplash,
        onSkipSplash = { showSplash = false }
    )
}

@Composable
private fun MamoLoadedRoot(
    deps: MamoAppDependencies,
    showSplash: Boolean,
    onSkipSplash: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by deps.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = deps.auth.currentUser)

    var showSetupShaScreen by remember { mutableStateOf(false) }
    var pendingAdminShaAfterGoogle by remember { mutableStateOf(false) }
    var shaScreenEmail by remember { mutableStateOf<String?>(null) }
    var shaScreenStatus by remember { mutableStateOf<String?>(null) }
    var shaScreenIsError by remember { mutableStateOf(false) }

    val sessionKey = currentUser?.uid ?: "local"
    Box(modifier = Modifier.fillMaxSize()) {
        key(sessionKey) {
        val viewModel: MamoViewModel = viewModel(
            key = sessionKey,
            factory = MamoViewModel.provideFactory(context, sessionKey)
        )
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val isSessionReady by viewModel.isSessionReady.collectAsStateWithLifecycle()
        val rememberMe by viewModel.rememberMe.collectAsStateWithLifecycle()
        val savedIdentifier by viewModel.savedLoginIdentifier.collectAsStateWithLifecycle()
        val isGuestSession by viewModel.isGuestSession.collectAsStateWithLifecycle()
        val loginError by viewModel.loginError.collectAsStateWithLifecycle()
        val loginInfoMessage by viewModel.loginInfoMessage.collectAsStateWithLifecycle()
        val shakeTick by viewModel.loginShakeTick.collectAsStateWithLifecycle()
        val welcomeMessage by viewModel.loginWelcomeMessage.collectAsStateWithLifecycle()
        val intruderCameraEnabled by viewModel.intruderCameraEnabled.collectAsStateWithLifecycle()

        LaunchedEffect(uiState.activeStaff?.id) {
            if (uiState.activeStaff != null) {
                viewModel.runDailyAutoBackupCheck(context)
            }
        }

        val handleGoogleSignOut: () -> Unit = {
            showSetupShaScreen = false
            pendingAdminShaAfterGoogle = false
            viewModel.lockStaffSession()
            if (currentUser != null) {
                signOutGoogle(deps.credentialManager, scope)
            }
        }

        val activeThemeStyle = if (!isSessionReady || showSplash) deps.initialThemeStyle else uiState.themeStyle
        MamoTheme(themeStyle = activeThemeStyle) {
            when {
                showSplash -> {
                    MamoSplashScreen(onSkip = onSkipSplash)
                }
                !isSessionReady -> {
                    WorkshopMetallicLoginLoadingOverlay(
                        reduceMotion = isSystemReduceMotionEnabled(context)
                    )
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when {
                            currentUser != null && uiState.staffUsers.isEmpty() && !isGuestSession -> {
                                OwnerSetupScreen(
                                    googleEmail = currentUser?.email,
                                    onCreateOwner = { name, pin -> viewModel.createOwner(name, pin) },
                                    onSignOutGoogle = handleGoogleSignOut
                                )
                            }
                            uiState.activeStaff == null && !isGuestSession -> {
                                MamoLuxuryLoginScreen(
                                    isDarkTheme = uiState.isDarkTheme,
                                    savedIdentifier = savedIdentifier,
                                    rememberMeInitial = rememberMe,
                                    loginError = loginError,
                                    loginInfoMessage = loginInfoMessage,
                                    shakeTick = shakeTick,
                                    googleEmail = currentUser?.email,
                                    staffList = uiState.staffUsers,
                                    isLoginDataLoading = !isSessionReady,
                                    startWithOpticalTransition = true,
                                    credentialManager = deps.credentialManager,
                                intruderCameraEnabled = intruderCameraEnabled,
                                wrongPasswordCaptureTrigger = viewModel.wrongPasswordCaptureTrigger,
                                onIntruderPhotoCaptured = { viewModel.onIntruderPhotoCaptured(it) },
                                onToggleTheme = { viewModel.toggleDarkTheme() },
                                onSelectTheme = { style -> viewModel.selectThemeStyle(style) },
                                onCodeLogin = { staffId, code ->
                                    viewModel.loginWithAccessCode(staffId, code)
                                },
                                onCredentialsLogin = { id, pass, rem ->
                                    viewModel.loginWithCredentials(id, pass, rem, currentUser?.email)
                                },
                                onCreateAccount = { fullName, id, pass, role, ownerPin, onDone ->
                                    viewModel.registerNewAccount(
                                        fullName = fullName,
                                        identifier = id,
                                        password = pass,
                                        role = role,
                                        ownerVerifyPin = ownerPin,
                                        onSuccess = onDone
                                    )
                                },
                                onRecoverPassword = { id, newPass, ownerPin, onDone ->
                                    viewModel.recoverPassword(
                                        identifier = id,
                                        newPassword = newPass,
                                        ownerVerifyPin = ownerPin,
                                        googleEmail = currentUser?.email,
                                        onSuccess = onDone
                                    )
                                },
                                onEnterGuestMode = { viewModel.enterGuestMode() },
                                onGoogleAuthSuccess = {
                                    val singleOwner = uiState.staffUsers.singleOrNull {
                                        it.isActive && it.role == StaffRole.OWNER && it.approvalStatus == com.example.data.local.ApprovalStatus.APPROVED
                                    }
                                    if (singleOwner != null) {
                                        viewModel.exitGuestMode()
                                    }
                                },
                                onGoogleAdminShaTrigger = { email, status, isError ->
                                    shaScreenEmail = email
                                    shaScreenStatus = status
                                    shaScreenIsError = isError
                                    if (isError || uiState.staffUsers.isEmpty()) {
                                        showSetupShaScreen = true
                                    } else {
                                        pendingAdminShaAfterGoogle = true
                                    }
                                },
                                onClearError = { viewModel.clearLoginError() }
                            )
                        }
                        else -> {
                            MainErpShell(
                                state = uiState,
                                viewModel = viewModel,
                                googleEmail = currentUser?.email,
                                isGuestMode = isGuestSession,
                                autoOpenShaFingerprints = pendingAdminShaAfterGoogle,
                                shaStatusMessage = shaScreenStatus,
                                onShaScreenConsumed = { pendingAdminShaAfterGoogle = false },
                                onLockStaff = { viewModel.lockStaffSession() },
                                onSignOutGoogle = handleGoogleSignOut
                            )
                        }
                    }

                    // Elegant animated Welcome Toast Banner after successful login
                    LaunchedEffect(welcomeMessage) {
                        if (!welcomeMessage.isNullOrBlank()) {
                            delay(3400)
                            viewModel.consumeWelcomeMessage()
                        }
                    }
                    AnimatedVisibility(
                        visible = !welcomeMessage.isNullOrBlank(),
                        enter = fadeIn() + slideInVertically { -it },
                        exit = fadeOut() + slideOutVertically { -it },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .safeDrawingPadding()
                            .padding(top = 12.dp, start = 18.dp, end = 18.dp)
                    ) {
                        val mamoColors = LocalMamoColors.current
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0A1D3D),
                            border = BorderStroke(1.2.dp, mamoColors.gold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = mamoColors.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = welcomeMessage.orEmpty(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
        }
        }

        if (showSetupShaScreen) {
            BackHandler(enabled = true) { showSetupShaScreen = false }
            MamoTheme(darkTheme = true) {
                ShaFingerprintsDisplayScreen(
                    isEmailAdmin = true,
                    googleEmail = shaScreenEmail ?: currentUser?.email,
                    authStatusMessage = shaScreenStatus,
                    isAuthError = shaScreenIsError,
                    isSetupStep = true,
                    onContinue = { showSetupShaScreen = false }
                )
            }
        }
    }
}

@Composable
private fun MamoSplashScreen(onSkip: () -> Unit) {
    val context = LocalContext.current
    val reduceMotion = remember(context) { isSystemReduceMotionEnabled(context) }
    val parallax by rememberWorkshopParallax(
        enabled = !reduceMotion,
        touchOffset = androidx.compose.ui.geometry.Offset.Zero
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1014)),
        contentAlignment = Alignment.Center
    ) {
        AlMamoServicesStudioBackdrop(
            shift = 0f,
            reduceMotion = reduceMotion,
            parallax = parallax
        )
        AlMamoWelcomeSplashStage(
            reduceMotion = reduceMotion,
            isEnglish = false,
            parallax = parallax,
            onSkip = onSkip
        )
    }
}
