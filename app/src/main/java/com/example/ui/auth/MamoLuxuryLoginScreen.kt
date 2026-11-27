package com.example.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.StaffRole
import com.example.data.local.StaffUserEntity
import com.example.ui.IntruderCaptureTrigger
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.IbmPlexArabicFontFamily
import com.example.ui.theme.ReemKufiFontFamily
import com.example.utils.IntruderCaptureManager
import com.example.utils.IntruderCaptureRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val MamoDeepMidnight = Color(0xFF050E1E)
private val MamoRoyalNavy = Color(0xFF0A1D3D)
private val MamoElectricBlue = Color(0xFF1E88FF)
private val MamoCyanGlow = Color(0xFF38BDF8)
private val MamoPearlWhite = Color(0xFFF8FAFC)
private val MamoGoldWarm = Color(0xFFE5B84B)
private val MamoOrangeAccent = Color(0xFFF59E0B)
private val MamoOrangeWarm = Color(0xFFFB923C)
private val MamoErrorRed = Color(0xFFEF4444)

private data class LoginStrings(
    val storeTitleAr: String,
    val storeTitleEn: String,
    val welcomeHeadline: String,
    val welcomeSubline: String,
    val identifierLabel: String,
    val passwordLabel: String,
    val rememberMe: String,
    val forgotPassword: String,
    val loginButton: String,
    val orDivider: String,
    val googleButton: String,
    val createAccount: String,
    val guestMode: String,
    val signaturePrefix: String,
    val signatureOwner: String,
    val signatureOwnerEn: String,
    val registeredHint: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MamoLuxuryLoginScreen(
    isDarkTheme: Boolean,
    savedIdentifier: String,
    rememberMeInitial: Boolean,
    loginError: String?,
    loginInfoMessage: String? = null,
    shakeTick: Int,
    googleEmail: String?,
    staffList: List<StaffUserEntity>,
    isLoginDataLoading: Boolean = false,
    startWithOpticalTransition: Boolean = false,
    credentialManager: CredentialManager? = null,
    intruderCameraEnabled: Boolean = true,
    wrongPasswordCaptureTrigger: Flow<IntruderCaptureTrigger>? = null,
    onIntruderPhotoCaptured: ((IntruderCaptureRecord) -> Unit)? = null,
    onToggleTheme: () -> Unit,
    onSelectTheme: ((com.example.ui.theme.Mamo3dThemeStyle) -> Unit)? = null,
    onCodeLogin: (staffId: Long?, code: String) -> Unit = { _, _ -> },
    onCredentialsLogin: (identifier: String, password: String, rememberMe: Boolean) -> Unit,
    onCreateAccount: (
        fullName: String,
        identifier: String,
        password: String,
        role: String,
        ownerVerifyPin: String?,
        onDone: () -> Unit
    ) -> Unit,
    onRecoverPassword: (
        identifier: String,
        newPassword: String,
        ownerVerifyPin: String?,
        onDone: () -> Unit
    ) -> Unit,
    onEnterGuestMode: () -> Unit,
    onGoogleAuthSuccess: () -> Unit,
    onGoogleAdminShaTrigger: ((selectedEmail: String?, statusMessage: String?, isError: Boolean) -> Unit)? = null,
    onClearError: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val activeCredentialManager = remember(context, credentialManager) {
        credentialManager ?: CredentialManager.create(context)
    }

    LaunchedEffect(wrongPasswordCaptureTrigger, intruderCameraEnabled, lifecycleOwner) {
        wrongPasswordCaptureTrigger?.collect { trigger ->
            if (intruderCameraEnabled && IntruderCaptureManager.hasCameraPermission(context)) {
                IntruderCaptureManager.captureWrongPasswordPhoto(
                    context = context,
                    lifecycleOwner = lifecycleOwner,
                    attemptedIdentifier = trigger.attemptedIdentifier,
                    reason = trigger.reason,
                    onCaptured = { record ->
                        onIntruderPhotoCaptured?.invoke(record)
                    }
                )
            }
        }
    }

    var isEnglish by remember { mutableStateOf(false) }
    var useCodeLoginMode by remember { mutableStateOf(false) }
    var accessCode by remember { mutableStateOf("") }
    var accessCodeVisible by remember { mutableStateOf(false) }
    var selectedCodeStaffId by remember { mutableStateOf<Long?>(null) }
    var identifier by remember(savedIdentifier) { mutableStateOf(savedIdentifier) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember(rememberMeInitial) { mutableStateOf(rememberMeInitial) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    var showCreateAccountSheet by remember { mutableStateOf(false) }
    var showForgotPasswordSheet by remember { mutableStateOf(false) }
    var showThemePickerDialog by remember { mutableStateOf(false) }

    // Cosmic 3D Splash -> Login Sequencer (preserves reduceMotion & error-state stay)
    var reduceMotion by remember { mutableStateOf(isSystemReduceMotionEnabled(context)) }
    var replayNonce by remember { mutableIntStateOf(0) }
    var showLogin by remember {
        mutableStateOf(
            reduceMotion || startWithOpticalTransition || shakeTick > 0 || !loginError.isNullOrBlank()
        )
    }

    LaunchedEffect(showLogin, replayNonce, reduceMotion) {
        if (!showLogin && !reduceMotion) {
            delay(WorkshopMotionDurations.OPENING_MS.toLong())
            showLogin = true
        } else if (reduceMotion) {
            showLogin = true
        }
    }

    val parallax by rememberWorkshopParallax(
        enabled = !reduceMotion,
        touchOffset = Offset.Zero
    )

    val shift by animateFloatAsState(
        targetValue = if (showLogin) 1f else 0f,
        animationSpec = tween(WorkshopMotionDurations.TIME_TRAVEL_WARP_MS, easing = FastOutSlowInEasing),
        label = "hardware_studio_shift"
    )

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeTick) {
        if (shakeTick > 0) {
            showLogin = true
            val pattern = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
            for (target in pattern) {
                shakeOffset.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 48, easing = LinearEasing)
                )
            }
        }
    }

    val strings = remember(isEnglish) {
        if (isEnglish) {
            LoginStrings(
                storeTitleAr = "AL-MAMO HARDWARE",
                storeTitleEn = "PRO TOOLS & INDUSTRIAL HARDWARE",
                welcomeHeadline = "Sign In",
                welcomeSubline = "Welcome back, access your workspace",
                identifierLabel = "Username or Phone",
                passwordLabel = "Password",
                rememberMe = "Remember me",
                forgotPassword = "Forgot password?",
                loginButton = "Sign In",
                orDivider = "OR",
                googleButton = "Continue with Google",
                createAccount = "Create Account",
                guestMode = "Guest Mode",
                signaturePrefix = "Managed by",
                signatureOwner = "Ahmad Nawwar Al-Mamo",
                signatureOwnerEn = "Managed by Ahmad Nawwar Al-Mamo",
                registeredHint = "Active accounts"
            )
        } else {
            LoginStrings(
                storeTitleAr = "متجر خردوات المامو",
                storeTitleEn = "عدد صناعية ومعدات ورش احترافية",
                welcomeHeadline = "تسجيل الدخول",
                welcomeSubline = "بوابة الإدارة والمبيعات والمستودع",
                identifierLabel = "اسم المستخدم أو رقم الهاتف",
                passwordLabel = "كلمة المرور",
                rememberMe = "تذكرني",
                forgotPassword = "نسيت كلمة المرور؟",
                loginButton = "دخول",
                orDivider = "أو",
                googleButton = "تسجيل الدخول بحساب Google",
                createAccount = "إنشاء حساب",
                guestMode = "الدخول كزائر",
                signaturePrefix = "بإدارة",
                signatureOwner = "أحمد نوار المامو",
                signatureOwnerEn = "بإدارة أحمد نوار المامو",
                registeredHint = "الحسابات المفعّلة"
            )
        }
    }

    val layoutDir = if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl
    val displayedError = loginError ?: googleError
    val mamoColors = com.example.ui.theme.LocalMamoColors.current

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SilverNavyPalette.NavyDeep)
        ) {
            AnimatedContent(
                targetState = showLogin,
                transitionSpec = {
                    (fadeIn(tween(640, 80)) + scaleIn(tween(640, 80), initialScale = 0.97f)) togetherWith
                        (fadeOut(tween(380)) + scaleOut(tween(380), targetScale = 1.03f))
                },
                label = "hardware_splash_to_silver_navy_login"
            ) { loginActive ->
                if (!loginActive) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AlMamoServicesStudioBackdrop(
                            shift = shift,
                            reduceMotion = reduceMotion,
                            parallax = parallax
                        )
                        AlMamoWelcomeSplashStage(
                            reduceMotion = reduceMotion,
                            isEnglish = isEnglish,
                            parallax = parallax,
                            onSkip = { showLogin = true }
                        )
                    }
                } else {
                    val enter = remember { Animatable(if (reduceMotion) 1f else 0f) }
                    LaunchedEffect(reduceMotion) {
                        if (reduceMotion) {
                            enter.snapTo(1f)
                        } else {
                            enter.snapTo(0f)
                            enter.animateTo(1f, tween(600, 60, FastOutSlowInEasing))
                        }
                    }

                    val staffActiveCount = staffList.count {
                        it.isActive && it.approvalStatus == com.example.data.local.ApprovalStatus.APPROVED
                    }

                    val handleGoogleSignIn: () -> Unit = {
                        googleError = null
                        isGoogleLoading = true
                        var selectedAccountEmail: String? = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = activeCredentialManager,
                            onAccountSelected = { email ->
                                selectedAccountEmail = email
                            },
                            onAuthSuccess = {
                                isGoogleLoading = false
                                onGoogleAuthSuccess()
                                onGoogleAdminShaTrigger?.invoke(
                                    selectedAccountEmail,
                                    if (isEnglish) {
                                        "Google admin sign-in verified. Ensure SHA-1 and SHA-256 below are added in Firebase Console."
                                    } else {
                                        "تم تسجيل دخول حساب الأدمن عبر Google. تأكد من إضافة بصمتي SHA-1 و SHA-256 أدناه في لوحة تحكم Firebase."
                                    },
                                    false
                                )
                            },
                            onAuthError = { msg ->
                                isGoogleLoading = false
                                googleError = msg
                                if (staffList.isEmpty()) {
                                    onGoogleAdminShaTrigger?.invoke(selectedAccountEmail, msg, true)
                                }
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isGoogleLoading = false
                                googleError = if (isEnglish) {
                                    "Google sign-in was cancelled."
                                } else {
                                    "تم إلغاء تسجيل الدخول بحساب Google."
                                }
                            }
                        )
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        // Two-tone Brushed Platinum-Silver to Midnight-Navy Steel Wave Backdrop
                        HardwareSilverNavyLoginBackdrop(
                            parallax = parallax,
                            reduceMotion = reduceMotion
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .safeDrawingPadding()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Subtle top utility controls bar (crisp dark-slate controls over light silver top)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 520.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Clean Language Switcher (AR / EN)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xCCEEF3F9),
                                        border = BorderStroke(1.dp, Color(0x2E1E293B)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { isEnglish = !isEnglish }
                                            .minimumInteractiveComponentSize()
                                            .testTag("login_lang_toggle")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Language,
                                                contentDescription = "تبديل اللغة",
                                                tint = SilverNavyPalette.HeaderTextDark,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isEnglish) "AR" else "EN",
                                                color = SilverNavyPalette.HeaderTextDark,
                                                fontFamily = CairoFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (onSelectTheme != null) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xCCEEF3F9),
                                            border = BorderStroke(1.dp, Color(0x2E1E293B))
                                        ) {
                                            IconButton(
                                                onClick = { showThemePickerDialog = true },
                                                modifier = Modifier.size(38.dp).testTag("login_3d_theme_picker_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Palette,
                                                    contentDescription = "اختيار المظهر",
                                                    tint = SilverNavyPalette.HeaderTextDark,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xCCEEF3F9),
                                        border = BorderStroke(1.dp, Color(0x2E1E293B))
                                    ) {
                                        IconButton(
                                            onClick = onToggleTheme,
                                            modifier = Modifier.size(38.dp).testTag("login_theme_toggle")
                                        ) {
                                            Icon(
                                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = "تبديل الوضع الليلي",
                                                tint = SilverNavyPalette.HeaderTextDark,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // English Welcome Header + Hardware Store Title
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.graphicsLayer {
                                    alpha = enter.value
                                    translationY = if (reduceMotion) 0f else (1f - enter.value) * 14.dp.toPx()
                                }
                            ) {
                                Text(
                                    text = "Welcome to Al-Mamo Hardware",
                                    color = SilverNavyPalette.HeaderTextDark,
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "خردوات المامو",
                                    color = SilverNavyPalette.HeaderTextDark,
                                    fontFamily = ReemKufiFontFamily,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Al-Mamo Hardware Store",
                                    color = SilverNavyPalette.HeaderTextSub,
                                    fontFamily = IbmPlexArabicFontFamily,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.4.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Photorealistic Open Stainless-Steel Toolbox Hero Centerpiece
                            FeatheredHardwareToolboxHero(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 380.dp)
                                    .graphicsLayer {
                                        alpha = enter.value
                                        val s = 0.94f + 0.06f * enter.value
                                        scaleX = s
                                        scaleY = s
                                        if (!reduceMotion) {
                                            translationX = parallax.x * 6.dp.toPx()
                                            translationY = parallax.y * 4.dp.toPx()
                                        }
                                    }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Lower Midnight-Navy Auth Controls Stack (exact mockup arrangement)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 420.dp)
                                    .alpha(enter.value)
                                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // 1) Crisp White Google Sign-In Button
                                HardwareGoogleContinueButton(
                                    text = if (googleEmail.isNullOrBlank()) {
                                        if (isEnglish) "Continue with Google" else "Continue with Google"
                                    } else {
                                        googleEmail
                                    },
                                    loading = isGoogleLoading,
                                    onClick = handleGoogleSignIn,
                                    modifier = Modifier.testTag("google_sign_in_button")
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // 2) Ornamental Silver Swirl "أو" Divider
                                OrnamentalSilverOrDivider(
                                    label = if (isEnglish) "OR" else "أو"
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                if (useCodeLoginMode) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SilverNavyPalette.FieldContainer,
                                        border = BorderStroke(1.dp, SilverNavyPalette.FieldBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(modifier = Modifier.padding(14.dp)) {
                                            Mamo3dCodeKeypadPanel(
                                                code = accessCode,
                                                codeVisible = accessCodeVisible,
                                                onToggleCodeVisible = { accessCodeVisible = !accessCodeVisible },
                                                staffList = staffList,
                                                selectedStaffId = selectedCodeStaffId,
                                                onSelectStaffId = { selectedCodeStaffId = it },
                                                onAppendDigit = { d ->
                                                    if (accessCode.length < 12) {
                                                        accessCode += d
                                                        googleError = null
                                                        onClearError()
                                                    }
                                                },
                                                onBackspace = {
                                                    if (accessCode.isNotEmpty()) {
                                                        accessCode = accessCode.dropLast(1)
                                                        googleError = null
                                                        onClearError()
                                                    }
                                                },
                                                onClearCode = {
                                                    accessCode = ""
                                                    googleError = null
                                                    onClearError()
                                                },
                                                onSubmitCode = { onCodeLogin(selectedCodeStaffId, accessCode) },
                                                isDarkTheme = true,
                                                isEnglish = isEnglish
                                            )
                                        }
                                    }
                                } else {
                                    // 3) Email / Username Field
                                    SilverNavyLoginField(
                                        value = identifier,
                                        onChange = {
                                            identifier = it
                                            googleError = null
                                            onClearError()
                                        },
                                        arabicLabel = "البريد الإلكتروني",
                                        englishHint = "Email Address",
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Email,
                                                contentDescription = null,
                                                tint = Color(0xFFDCE6F4),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next,
                                        modifier = Modifier.testTag("login_identifier_input")
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // 4) Password Field with Show/Hide Eye
                                    SilverNavyLoginField(
                                        value = password,
                                        onChange = {
                                            password = it
                                            googleError = null
                                            onClearError()
                                        },
                                        arabicLabel = "كلمة المرور",
                                        englishHint = "Password",
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = Color(0xFFDCE6F4),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { passwordVisible = !passwordVisible },
                                                modifier = Modifier.testTag("login_toggle_password_visibility")
                                            ) {
                                                Icon(
                                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                                                    tint = Color(0xFFDCE6F4),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        },
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done,
                                        onImeAction = { onCredentialsLogin(identifier, password, rememberMe) },
                                        visual = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        modifier = Modifier.testTag("login_password_input")
                                    )

                                    if (!loginInfoMessage.isNullOrBlank() && displayedError.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = loginInfoMessage,
                                            color = SilverNavyPalette.LinkIceBlue,
                                            fontFamily = IbmPlexArabicFontFamily,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.testTag("login_info_banner")
                                        )
                                    }

                                    if (!displayedError.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = displayedError,
                                            color = Color(0xFFFCA5A5),
                                            fontFamily = IbmPlexArabicFontFamily,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // 5) Brushed Metallic Steel-Blue Primary Sign In Button
                                    BrushedSteelPrimaryButton(
                                        primaryTitle = "تسجيل الدخول",
                                        secondarySubtitle = "Sign In",
                                        loading = isLoginDataLoading,
                                        onClick = {
                                            if (identifier.isBlank() || password.isBlank()) {
                                                googleError = if (isEnglish) {
                                                    "Please enter email/username and password"
                                                } else {
                                                    "الرجاء إدخال البريد الإلكتروني أو اسم المستخدم وكلمة المرور"
                                                }
                                            } else {
                                                onCredentialsLogin(identifier, password, rememberMe)
                                            }
                                        },
                                        modifier = Modifier.testTag("login_submit_3d_btn")
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // 6) Remember Me + Underlined Forgot Password Link
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { showForgotPasswordSheet = true },
                                            modifier = Modifier.testTag("login_forgot_password_link")
                                        ) {
                                            Text(
                                                text = if (isEnglish) "Forgot password?" else "نسيت كلمة المرور؟",
                                                color = SilverNavyPalette.LinkIceBlue,
                                                fontFamily = IbmPlexArabicFontFamily,
                                                fontSize = 13.sp,
                                                textDecoration = TextDecoration.Underline
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { rememberMe = !rememberMe }
                                                .padding(horizontal = 4.dp)
                                        ) {
                                            Checkbox(
                                                checked = rememberMe,
                                                onCheckedChange = { rememberMe = it },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = SilverNavyPalette.ButtonSteelCenter,
                                                    uncheckedColor = Color(0xFF94A3B8),
                                                    checkmarkColor = Color.White
                                                ),
                                                modifier = Modifier.testTag("login_remember_checkbox")
                                            )
                                            Text(
                                                text = strings.rememberMe,
                                                color = Color(0xFFCBD5E1),
                                                fontFamily = IbmPlexArabicFontFamily,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 7) Create Account Bilingual Prompt + Sleek Dark-Navy Sign Up Pill
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (isEnglish) "Don't have an account? " else "ليس لديك حساب؟ ",
                                        color = Color(0xFFE2E8F0),
                                        fontFamily = IbmPlexArabicFontFamily,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = if (isEnglish) "Create Account" else "إنشاء حساب",
                                        color = SilverNavyPalette.LinkIceBlue,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showCreateAccountSheet = true }
                                            .padding(horizontal = 4.dp, vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { showCreateAccountSheet = true },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = SilverNavyPalette.SignUpSurface,
                                        contentColor = Color.White
                                    ),
                                    border = BorderStroke(1.dp, Color(0x3893C5FD)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("login_create_account_btn")
                                ) {
                                    Text(
                                        text = if (isEnglish) "Sign Up" else "Sign Up • إنشاء حساب",
                                        color = Color.White,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // 8) Compact Secondary Action (Guest Mode)
                                OutlinedButton(
                                    onClick = onEnterGuestMode,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0x407CB2FF)),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("login_guest_mode_btn")
                                ) {
                                    Text(
                                        text = strings.guestMode,
                                        color = Color(0xFFDCE8FA),
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = strings.signatureOwnerEn,
                                        color = Color(0xFFA9BCD6),
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (staffActiveCount > 0) {
                                        Text(
                                            text = "• ${strings.registeredHint}: $staffActiveCount",
                                            color = Color(0xFF7D94B5),
                                            fontFamily = IbmPlexArabicFontFamily,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.navigationBarsPadding().height(8.dp))
                            }
                        }
                    }
                }
            }

            // Post-Splash Metallic Circular Progress Indicator fallback if login data is delayed
            if (showLogin && isLoginDataLoading) {
                WorkshopMetallicLoginLoadingOverlay(
                    statusText = if (isEnglish) "Loading account data..." else "جاري تحميل بيانات تسجيل الدخول...",
                    subtitleText = if (isEnglish) "Securing workspace credentials" else "يتم تجهيز الحسابات بأمان، يرجى الانتظار لحظة",
                    reduceMotion = reduceMotion,
                    showBackdrop = false
                )
            }
        }
    }

    if (showCreateAccountSheet) {
        CreateAccountModalSheet(
            hasExistingOwner = staffList.any {
                it.role == StaffRole.OWNER && it.isActive && it.approvalStatus == com.example.data.local.ApprovalStatus.APPROVED
            },
            onDismiss = { showCreateAccountSheet = false },
            onSubmit = { fullName, idText, pass, role, ownerPin ->
                onCreateAccount(fullName, idText, pass, role, ownerPin) {
                    showCreateAccountSheet = false
                }
            }
        )
    }

    if (showForgotPasswordSheet) {
        ForgotPasswordModalSheet(
            initialIdentifier = identifier,
            googleEmail = googleEmail,
            onDismiss = { showForgotPasswordSheet = false },
            onSubmit = { idText, newPass, ownerPin ->
                onRecoverPassword(idText, newPass, ownerPin) {
                    showForgotPasswordSheet = false
                }
            }
        )
    }

    if (showThemePickerDialog && onSelectTheme != null) {
        com.example.ui.components.Theme3dPickerDialog(
            currentTheme = mamoColors.themeStyle,
            onSelectTheme = onSelectTheme,
            onDismiss = { showThemePickerDialog = false }
        )
    }
}

@Composable
private fun Mamo3DHeroStage(
    compact: Boolean,
    isDarkTheme: Boolean
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
    }

    val infinite = rememberInfiniteTransition(label = "hero_float")
    val floatY by infinite.animateFloat(
        initialValue = -4.5f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_float_y"
    )
    val shimmerSweep by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_shimmer"
    )

    val slowStageZoom by infinite.animateFloat(
        initialValue = 1.00f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_slow_zoom"
    )
    val slowTiltX by infinite.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_slow_tilt"
    )

    val stageHeight = if (compact) 196.dp else 255.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(stageHeight),
        contentAlignment = Alignment.Center
    ) {
        // Volumetric light aura behind the 3D scene
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(stageHeight * 0.94f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MamoElectricBlue.copy(alpha = 0.45f),
                            MamoOrangeAccent.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        val context = LocalContext.current
        val densityPx = LocalDensity.current.density
        val heroRequest = remember(context) {
            ImageRequest.Builder(context)
                .data(R.drawable.img_mamo_3d_hero)
                .size(688, 384)
                .allowHardware(true)
                .crossfade(false)
                .build()
        }

        // Levitating 3D Metallic Hardware Showcase Card with Slow Time-Travel Zoom
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight - 10.dp)
                .graphicsLayer {
                    val p = entrance.value
                    alpha = 0.85f + 0.15f * p
                    cameraDistance = 14f * densityPx
                    scaleX = slowStageZoom
                    scaleY = slowStageZoom
                    rotationX = slowTiltX
                    translationY = (1f - p) * 14f + floatY
                },
            shape = RoundedCornerShape(28.dp),
            color = MamoRoyalNavy,
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MamoCyanGlow.copy(alpha = 0.90f),
                        MamoGoldWarm.copy(alpha = 0.85f),
                        MamoElectricBlue.copy(alpha = 0.65f)
                    )
                )
            )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = heroRequest,
                    contentDescription = "مشهد ثلاثي الأبعاد لصندوق أدوات متجر خردوات المامو",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Soft vignette + animated 3D diagonal golden light sweep
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val beamX = w * shimmerSweep
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                MamoGoldWarm.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            start = Offset(beamX - w * 0.28f, 0f),
                            end = Offset(beamX + w * 0.10f, h)
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    MamoDeepMidnight.copy(alpha = 0.68f)
                                )
                            )
                        )
                )

                // Floating 3D Metallic Hardware Badge - Top Start
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MamoDeepMidnight.copy(alpha = 0.74f),
                    border = BorderStroke(1.dp, MamoGoldWarm.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = MamoOrangeAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "PRO HARDWARE 3D",
                            color = MamoPearlWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                // Floating 3D Electric Glow Badge - Top End
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MamoElectricBlue.copy(alpha = 0.36f),
                    border = BorderStroke(1.dp, MamoCyanGlow.copy(alpha = 0.80f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Hardware,
                            contentDescription = null,
                            tint = MamoGoldWarm,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "MAMO ERP",
                            color = MamoPearlWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandTitlesBlock(
    strings: LoginStrings,
    isDarkTheme: Boolean,
    isEnglish: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "brand_text_anim")
    val shimmerShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "title_shimmer"
    )

    val rotatingPhrases = remember(isEnglish) {
        if (isEnglish) {
            listOf(
                "Welcome to the World of Al-Mamo • 3D Hardware ERP",
                "Tools, Bolts & Industrial Supplies in One Place",
                "Instant POS • Smart Inventory • Cloud Sync",
                "Precision Accounting & Real-Time Profit Tracking"
            )
        } else {
            listOf(
                "Welcome to Al-Mamo Hardware • Pro ERP",
                "كل ما تحتاجه من أدوات وخردوات ومعدات في مكان واحد",
                "نقطة بيع سريعة • مخزون دقيق • فواتير ومزامنة سحابية",
                "محاسبة احترافية وتقارير أرباح لحظية على مدار الساعة"
            )
        }
    }
    var phraseIdx by remember(isEnglish) { mutableIntStateOf(0) }
    LaunchedEffect(isEnglish) {
        while (true) {
            delay(3400)
            phraseIdx = (phraseIdx + 1) % rotatingPhrases.size
        }
    }

    val titleBrush = Brush.linearGradient(
        colors = listOf(
            MamoPearlWhite,
            MamoGoldWarm,
            MamoCyanGlow,
            MamoPearlWhite
        ),
        start = Offset(shimmerShift - 260f, 0f),
        end = Offset(shimmerShift + 140f, 80f)
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = strings.storeTitleAr,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 28.sp,
                brush = titleBrush
            ),
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = strings.storeTitleEn,
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.6.sp),
            color = MamoGoldWarm,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White.copy(alpha = if (isDarkTheme) 0.11f else 0.16f),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(MamoCyanGlow.copy(alpha = 0.55f), MamoGoldWarm.copy(alpha = 0.55f))
                )
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = strings.welcomeHeadline,
                    style = MaterialTheme.typography.titleSmall,
                    color = MamoCyanGlow,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                AnimatedContent(
                    targetState = rotatingPhrases[phraseIdx],
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(340))) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut(tween(260)))
                    },
                    label = "animated_login_slogan"
                ) { animatedLine ->
                    Text(
                        text = animatedLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MamoPearlWhite.copy(alpha = 0.92f),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassLoginCard(
    isDarkTheme: Boolean,
    isEnglish: Boolean,
    strings: LoginStrings,
    useCodeLoginMode: Boolean,
    onToggleLoginMode: (Boolean) -> Unit,
    accessCode: String,
    accessCodeVisible: Boolean,
    onToggleAccessCodeVisible: () -> Unit,
    staffList: List<StaffUserEntity>,
    selectedCodeStaffId: Long?,
    onSelectCodeStaffId: (Long?) -> Unit,
    onAppendCodeDigit: (String) -> Unit,
    onBackspaceCode: () -> Unit,
    onClearCode: () -> Unit,
    onSubmitCodeLogin: () -> Unit,
    identifier: String,
    onIdentifierChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    rememberMe: Boolean,
    onRememberMeChange: (Boolean) -> Unit,
    displayedError: String?,
    infoMessage: String?,
    isGoogleLoading: Boolean,
    googleEmail: String?,
    staffCount: Int,
    onForgotPassword: () -> Unit,
    onSubmitLogin: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onGuestClick: () -> Unit
) {
    var idFocused by remember { mutableStateOf(false) }
    var passFocused by remember { mutableStateOf(false) }

    val cardBg = if (isDarkTheme) {
        Color(0xD60C1A32)
    } else {
        Color(0xEBFFFFFF)
    }
    val textPrimary = if (isDarkTheme) MamoPearlWhite else MamoRoyalNavy
    val textSecondary = if (isDarkTheme) Color(0xFFB3C4DB) else Color(0xFF475569)

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            displayedError != null -> MamoErrorRed.copy(alpha = 0.85f)
            idFocused || passFocused -> MamoElectricBlue.copy(alpha = 0.85f)
            isDarkTheme -> MamoGoldWarm.copy(alpha = 0.42f)
            else -> Color.White.copy(alpha = 0.90f)
        },
        animationSpec = tween(260),
        label = "card_border_glow"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = cardBg,
        border = BorderStroke(1.4.dp, cardBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Login Mode Toggle: 3D Code Vault vs Username/Password
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = useCodeLoginMode,
                    onClick = { onToggleLoginMode(true) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (isEnglish) "3D Code Pad" else "كود الدخول 3D",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("login_mode_code_tab")
                )
                FilterChip(
                    selected = !useCodeLoginMode,
                    onClick = { onToggleLoginMode(false) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (isEnglish) "Username" else "الحساب وكلمة السر",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("login_mode_credentials_tab")
                )
            }

            if (useCodeLoginMode) {
                Mamo3dCodeKeypadPanel(
                    code = accessCode,
                    codeVisible = accessCodeVisible,
                    onToggleCodeVisible = onToggleAccessCodeVisible,
                    staffList = staffList,
                    selectedStaffId = selectedCodeStaffId,
                    onSelectStaffId = onSelectCodeStaffId,
                    onAppendDigit = onAppendCodeDigit,
                    onBackspace = onBackspaceCode,
                    onClearCode = onClearCode,
                    onSubmitCode = onSubmitCodeLogin,
                    isDarkTheme = isDarkTheme,
                    isEnglish = isEnglish
                )
            } else {
                // Focus-glowing Username / Email Field
                val idBorderColor by animateColorAsState(
                    targetValue = if (idFocused) MamoElectricBlue else textSecondary.copy(alpha = 0.35f),
                    label = "id_border"
                )
                OutlinedTextField(
                    value = identifier,
                    onValueChange = onIdentifierChange,
                    label = { Text(strings.identifierLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (idFocused) MamoElectricBlue else MamoGoldWarm
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MamoElectricBlue,
                        unfocusedBorderColor = idBorderColor,
                        focusedLabelColor = MamoElectricBlue,
                        unfocusedLabelColor = textSecondary,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedContainerColor = if (isDarkTheme) Color(0x40102547) else Color(0xFFF4F8FF),
                        unfocusedContainerColor = if (isDarkTheme) Color(0x28102547) else Color(0xFFF9FBFF)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { idFocused = it.isFocused }
                        .testTag("login_identifier_input")
                )

                // Focus-glowing Password Field with Visibility Toggle
                val passBorderColor by animateColorAsState(
                    targetValue = if (passFocused) MamoElectricBlue else textSecondary.copy(alpha = 0.35f),
                    label = "pass_border"
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    label = { Text(strings.passwordLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (passFocused) MamoElectricBlue else MamoGoldWarm
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onTogglePasswordVisible,
                            modifier = Modifier.testTag("login_toggle_password_visibility")
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                                tint = textSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmitLogin() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MamoElectricBlue,
                        unfocusedBorderColor = passBorderColor,
                        focusedLabelColor = MamoElectricBlue,
                        unfocusedLabelColor = textSecondary,
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedContainerColor = if (isDarkTheme) Color(0x40102547) else Color(0xFFF4F8FF),
                        unfocusedContainerColor = if (isDarkTheme) Color(0x28102547) else Color(0xFFF9FBFF)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { passFocused = it.isFocused }
                        .testTag("login_password_input")
                )

                // Remember Me + Forgot Password Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onRememberMeChange(!rememberMe) }
                            .padding(end = 6.dp)
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = onRememberMeChange,
                            colors = CheckboxDefaults.colors(
                                checkedColor = MamoElectricBlue,
                                uncheckedColor = textSecondary,
                                checkmarkColor = MamoPearlWhite
                            ),
                            modifier = Modifier.testTag("login_remember_checkbox")
                        )
                        Text(
                            text = strings.rememberMe,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    TextButton(
                        onClick = onForgotPassword,
                        modifier = Modifier.testTag("login_forgot_password_link")
                    ) {
                        Text(
                            text = strings.forgotPassword,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDarkTheme) MamoCyanGlow else MamoElectricBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Pending / Info Feedback Banner
            if (!infoMessage.isNullOrBlank() && displayedError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MamoGoldWarm.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MamoGoldWarm.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("login_info_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = MamoGoldWarm,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = infoMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkTheme) MamoPearlWhite else MamoRoyalNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Error Feedback Banner
            if (!displayedError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MamoErrorRed.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MamoErrorRed.copy(alpha = 0.50f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MamoErrorRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = displayedError,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkTheme) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (!useCodeLoginMode) {
                // Primary 3D Tactile Login Button
                Tactile3DPrimaryButton(
                    text = strings.loginButton,
                    onClick = onSubmitLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_submit_3d_btn")
                )
            }

            // Divider + Google Cloud Sign-In Option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = textSecondary.copy(alpha = 0.25f))
                Text(
                    text = strings.orDivider,
                    style = MaterialTheme.typography.labelSmall,
                    color = textSecondary
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = textSecondary.copy(alpha = 0.25f))
            }

            OutlinedButton(
                onClick = onGoogleSignIn,
                enabled = !isGoogleLoading,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (isDarkTheme) MamoGoldWarm.copy(alpha = 0.55f) else MamoRoyalNavy.copy(alpha = 0.30f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isDarkTheme) Color(0x22FFFFFF) else Color(0xFFF8FAFC),
                    contentColor = textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isGoogleLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MamoElectricBlue
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = MamoOrangeAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (googleEmail.isNullOrBlank()) strings.googleButton else "${strings.googleButton} ($googleEmail)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Create Account + Guest Mode Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCreateAccountClick,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MamoElectricBlue.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("login_create_account_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = if (isDarkTheme) MamoCyanGlow else MamoElectricBlue,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.createAccount,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDarkTheme) MamoCyanGlow else MamoElectricBlue,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onGuestClick,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MamoOrangeAccent.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("login_guest_mode_btn")
                ) {
                    Text(
                        text = strings.guestMode,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isDarkTheme) MamoGoldWarm else Color(0xFFB45309),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            if (staffCount > 0) {
                Text(
                    text = "${strings.registeredHint}: $staffCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = textSecondary.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun Tactile3DPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val topOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "3d_btn_press_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "3d_btn_scale"
    )

    Box(
        modifier = modifier
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 3D Extruded Bottom Depth Lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF061634), Color(0xFF0E3E8A), Color(0xFF9A6B12))
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
        )

        // Elevated Top Metallic-Electric Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .offset(y = topOffset)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MamoRoyalNavy,
                            MamoElectricBlue,
                            Color(0xFF0B5ED7)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MamoCyanGlow.copy(alpha = 0.85f),
                            MamoGoldWarm.copy(alpha = 0.9f),
                            MamoCyanGlow.copy(alpha = 0.85f)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle Top Glass Specular Highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(14.dp)
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    tint = MamoGoldWarm,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = text,
                    color = MamoPearlWhite,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun GoldSupervisorSignatureFooter(
    strings: LoginStrings,
    isDarkTheme: Boolean,
    isEnglish: Boolean
) {
    val labelColor = if (isDarkTheme) Color(0xFFCBD5E1) else MamoRoyalNavy.copy(alpha = 0.82f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        // Stylized golden decorative crest + sweeping gold flourish (symbolic visual emblem)
        Canvas(
            modifier = Modifier
                .width(190.dp)
                .height(22.dp)
        ) {
            val midX = size.width / 2f
            val midY = size.height / 2f
            val goldBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    MamoGoldWarm,
                    Color(0xFFFFE599),
                    MamoGoldWarm,
                    Color.Transparent
                )
            )
            val leftPath = Path().apply {
                moveTo(10f, midY + 2f)
                cubicTo(midX * 0.42f, midY - 12f, midX * 0.72f, midY + 10f, midX - 14f, midY)
            }
            val rightPath = Path().apply {
                moveTo(midX + 14f, midY)
                cubicTo(midX + midX * 0.28f, midY - 10f, midX + midX * 0.58f, midY + 12f, size.width - 10f, midY - 2f)
            }
            drawPath(leftPath, brush = goldBrush, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
            drawPath(rightPath, brush = goldBrush, style = Stroke(width = 2.6f, cap = StrokeCap.Round))

            // Central golden diamond emblem
            val diamond = Path().apply {
                moveTo(midX, midY - 6f)
                lineTo(midX + 7f, midY)
                lineTo(midX, midY + 6f)
                lineTo(midX - 7f, midY)
                close()
            }
            drawPath(diamond, color = MamoGoldWarm)
        }

        Text(
            text = strings.storeTitleAr,
            style = MaterialTheme.typography.titleSmall,
            color = labelColor,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = strings.signaturePrefix,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isEnglish) strings.signatureOwnerEn else strings.signatureOwner,
            style = MaterialTheme.typography.titleMedium,
            color = MamoGoldWarm,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        if (!isEnglish) {
            Text(
                text = strings.signatureOwnerEn,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = labelColor.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateAccountModalSheet(
    hasExistingOwner: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        fullName: String,
        identifier: String,
        password: String,
        role: String,
        ownerVerifyPin: String?
    ) -> Unit
) {
    var fullName by remember { mutableStateOf(if (!hasExistingOwner) "أحمد نوار المامو" else "") }
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedRole by remember {
        mutableStateOf(if (!hasExistingOwner) StaffRole.OWNER else StaffRole.CASHIER)
    }
    var ownerVerifyPin by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MamoElectricBlue)
                Text("إنشاء حساب جديد", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                text = if (!hasExistingOwner) {
                    "سيتم تسجيل هذا الحساب بصلاحية المدير العام لمتجر خردوات المامو."
                } else {
                    "سيتم إرسال طلبك إلى قائمة انتظار الأدمن لقبول تسجيل الدخول وتحديد طبيعة العمل والصلاحيات، أو أدخل رمز المدير العام للتفويض الفوري."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("الاسم الكامل") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_fullname_input")
            )

            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("اسم المستخدم أو البريد الإلكتروني") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_identifier_input")
            )

            if (hasExistingOwner) {
                Text("طبيعة العمل المطلوبة:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val roleOptions = listOf(
                        StaffRole.CASHIER to "كاشير / مبيعات",
                        StaffRole.ACCOUNTANT to "محاسب",
                        StaffRole.WAREHOUSE_KEEPER to "أمين مخزن",
                        StaffRole.AUDITOR to "مراقب فقط",
                        StaffRole.OWNER to "مدير"
                    )
                    items(roleOptions.size) { index ->
                        val (role, label) = roleOptions[index]
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(label) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("كلمة المرور (4 خانات على الأقل)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_password_input")
            )

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("تأكيد كلمة المرور") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("register_confirm_password_input")
            )

            if (hasExistingOwner) {
                OutlinedTextField(
                    value = ownerVerifyPin,
                    onValueChange = { ownerVerifyPin = it },
                    label = { Text("رمز المدير العام للتفويض الفوري (اختياري)") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("register_owner_pin_input")
                )
            }

            if (!localError.isNullOrBlank()) {
                Text(localError ?: "", color = MamoErrorRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        fullName.isBlank() -> localError = "يرجى إدخال الاسم الكامل"
                        password.length < 4 -> localError = "كلمة المرور يجب أن تكون 4 خانات على الأقل"
                        password != confirmPassword -> localError = "كلمتا المرور غير متطابقتين"
                        else -> {
                            localError = null
                            onSubmit(
                                fullName.trim(),
                                identifier.trim().ifBlank { fullName.trim() },
                                password,
                                selectedRole,
                                ownerVerifyPin.trim().takeIf { hasExistingOwner && it.isNotEmpty() }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("register_submit_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (hasExistingOwner && ownerVerifyPin.isBlank()) "إرسال طلب الانضمام للأدمن" else "إنشاء الحساب والدخول"
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForgotPasswordModalSheet(
    initialIdentifier: String,
    googleEmail: String?,
    onDismiss: () -> Unit,
    onSubmit: (identifier: String, newPassword: String, ownerVerifyPin: String?) -> Unit
) {
    var identifier by remember { mutableStateOf(initialIdentifier) }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var ownerVerifyPin by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Key, contentDescription = null, tint = MamoOrangeAccent)
                Text("استعادة كلمة المرور", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Text(
                text = if (!googleEmail.isNullOrBlank()) {
                    "أنت مرتبط بحساب Google ($googleEmail). يمكنك إعادة تعيين كلمة مرور المدير أو أي موظف."
                } else {
                    "لأمان البيانات المحاسبية، يتطلب تعيين كلمة مرور جديدة إدخال اعتماد المدير العام أو ربط حساب Google أولاً."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("اسم المستخدم أو البريد") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("كلمة المرور الجديدة") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("تأكيد كلمة المرور الجديدة") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (googleEmail.isNullOrBlank()) {
                OutlinedTextField(
                    value = ownerVerifyPin,
                    onValueChange = { ownerVerifyPin = it },
                    label = { Text("كلمة مرور المدير العام للتفويض") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!localError.isNullOrBlank()) {
                Text(localError ?: "", color = MamoErrorRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        identifier.isBlank() && googleEmail.isNullOrBlank() -> localError = "أدخل اسم المستخدم"
                        newPassword.length < 4 -> localError = "كلمة المرور يجب أن تكون 4 خانات على الأقل"
                        newPassword != confirmPassword -> localError = "كلمتا المرور غير متطابقتين"
                        else -> {
                            localError = null
                            onSubmit(identifier.trim(), newPassword, ownerVerifyPin.takeIf { it.isNotBlank() })
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("تحديث كلمة المرور")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
