package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.StaffUserEntity
import kotlinx.coroutines.delay

/**
 * Staggered bottom-up + fade entrance animation for Stage 5 arrival UI elements.
 */
@Composable
fun StaggeredEntranceItem(
    index: Int,
    active: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(if (!active || reduceMotion) 1f else 0f) }

    LaunchedEffect(active, reduceMotion) {
        if (!active) {
            progress.snapTo(0f)
        } else if (reduceMotion) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            delay(index * WorkshopMotionDurations.STAGGER_STEP_MS)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = WorkshopMotionDurations.STAGGER_ITEM_DURATION_MS,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = if (reduceMotion) 0f else (1f - p) * 28.dp.toPx()
        }
    ) {
        content()
    }
}

/**
 * Top overlay controls during the 3D Splash & Time-Travel stages:
 * - Mute / Unmute sound FX
 * - Reduce Motion toggle
 * - Small "تخطي" (Skip) button appearing after 1 second
 */
@Composable
fun WorkshopSplashTopControls(
    showSkip: Boolean,
    isMuted: Boolean,
    reduceMotion: Boolean,
    isEnglish: Boolean,
    onToggleMute: () -> Unit,
    onToggleReduceMotion: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = WorkshopMotionPalette.SurfaceGlassDark,
                border = BorderStroke(1.dp, WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.28f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleMute)
                    .minimumInteractiveComponentSize()
                    .testTag("workshop_splash_mute_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isMuted) "تشغيل الصوت" else "كتم الصوت",
                        tint = if (isMuted) WorkshopMotionPalette.MetallicSteel else WorkshopMotionPalette.IndustrialOrangeBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isMuted) (if (isEnglish) "Muted" else "صامت") else (if (isEnglish) "Sound" else "صوت"),
                        color = WorkshopMotionPalette.MetallicChrome,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (reduceMotion) {
                    WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.22f)
                } else {
                    WorkshopMotionPalette.SurfaceGlassDark
                },
                border = BorderStroke(
                    1.dp,
                    if (reduceMotion) {
                        WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.72f)
                    } else {
                        WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.25f)
                    }
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleReduceMotion)
                    .minimumInteractiveComponentSize()
                    .testTag("workshop_splash_reduce_motion_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "تقليل الحركة",
                        tint = if (reduceMotion) WorkshopMotionPalette.IndustrialOrangeBright else WorkshopMotionPalette.MetallicSilver,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isEnglish) "Reduce Motion" else "تقليل الحركة",
                        color = WorkshopMotionPalette.MetallicChrome,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showSkip,
            enter = fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.88f),
            exit = fadeOut(tween(150))
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, WorkshopMotionPalette.IndustrialOrangeBright.copy(alpha = 0.72f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onSkip)
                    .minimumInteractiveComponentSize()
                    .testTag("workshop_skip_splash_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Skip" else "تخطي",
                        color = WorkshopMotionPalette.MetallicChrome,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "تخطي العرض",
                        tint = WorkshopMotionPalette.IndustrialOrangeBright,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact metallic top emblem for Stage 5 (Arrival Glassmorphism Login Screen).
 */
@Composable
fun WorkshopCompactLogoBadge(
    isDarkTheme: Boolean,
    isEnglish: Boolean,
    modifier: Modifier = Modifier
) {
    val titleColor = if (isDarkTheme) WorkshopMotionPalette.MetallicChrome else Color(0xFF0F172A)
    val subtitleColor = if (isDarkTheme) WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.78f) else Color(0xFF475569)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = WorkshopMotionPalette.BackgroundGunmetal,
            shadowElevation = 10.dp,
            border = BorderStroke(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WorkshopMotionPalette.IndustrialOrangeBright,
                        WorkshopMotionPalette.MetallicChrome,
                        WorkshopMotionPalette.IndustrialOrange
                    )
                )
            ),
            modifier = Modifier
                .size(62.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = WorkshopMotionPalette.IndustrialOrange,
                    spotColor = WorkshopMotionPalette.IndustrialOrange
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "M",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 24.sp,
                        letterSpacing = 0.8.sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = WorkshopMotionPalette.MetallicChrome
                )
            }
        }

        Text(
            text = if (isEnglish) "AL-MAMO HARDWARE" else "خردوات المامو",
            style = MaterialTheme.typography.headlineSmall,
            color = titleColor,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isEnglish) "Managed by Ahmad Nawwar Al-Mamo" else "متجر العدد والأدوات • بإدارة أحمد نوار المامو",
            style = MaterialTheme.typography.labelMedium,
            color = subtitleColor,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Stage 5: Glassmorphism Login Card with Industrial Orange glowing CTA,
 * Phone/Email + Password (with eye toggle), Forgot Password, Create Account,
 * and preserved 3D Code Keypad + Google Sign-In + Guest options.
 */
@Composable
fun WorkshopGlassLoginCard(
    arrivalActive: Boolean,
    reduceMotion: Boolean,
    isDarkTheme: Boolean,
    isEnglish: Boolean,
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
    onGuestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var idFocused by remember { mutableStateOf(false) }
    var passFocused by remember { mutableStateOf(false) }

    val glassSurfaceColor = if (isDarkTheme) {
        WorkshopMotionPalette.SurfaceGlassDark
    } else {
        Color(0xE8FFFFFF)
    }
    val textPrimary = if (isDarkTheme) WorkshopMotionPalette.MetallicChrome else Color(0xFF0F172A)
    val textSecondary = if (isDarkTheme) WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.78f) else Color(0xFF475569)

    val borderColor by animateColorAsState(
        targetValue = when {
            displayedError != null -> WorkshopMotionPalette.ErrorRed.copy(alpha = 0.85f)
            idFocused || passFocused -> WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.90f)
            isDarkTheme -> WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.28f)
            else -> WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.35f)
        },
        animationSpec = tween(240),
        label = "glass_border_color"
    )

    val cardBorderBrush = Brush.linearGradient(
        colors = listOf(
            WorkshopMotionPalette.MetallicChrome.copy(alpha = if (isDarkTheme) 0.42f else 0.75f),
            borderColor,
            WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.55f)
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 22.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.25f),
                spotColor = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.35f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = glassSurfaceColor,
        border = BorderStroke(1.3.dp, cardBorderBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 0) Segmented Login Mode Toggle (Account Credentials vs 3D Code Vault)
            StaggeredEntranceItem(index = 0, active = arrivalActive, reduceMotion = reduceMotion) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                                text = if (isEnglish) "Phone / Email" else "تسجيل الدخول",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.22f),
                            selectedLabelColor = if (isDarkTheme) WorkshopMotionPalette.MetallicChrome else WorkshopMotionPalette.IndustrialOrangeDeep,
                            selectedLeadingIconColor = WorkshopMotionPalette.IndustrialOrangeBright
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("login_mode_credentials_tab")
                    )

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
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.22f),
                            selectedLabelColor = if (isDarkTheme) WorkshopMotionPalette.MetallicChrome else WorkshopMotionPalette.IndustrialOrangeDeep,
                            selectedLeadingIconColor = WorkshopMotionPalette.IndustrialOrangeBright
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("login_mode_code_tab")
                    )
                }
            }

            if (useCodeLoginMode) {
                StaggeredEntranceItem(index = 1, active = arrivalActive, reduceMotion = reduceMotion) {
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
                }
            } else {
                // 1) Phone / Email Field
                StaggeredEntranceItem(index = 1, active = arrivalActive, reduceMotion = reduceMotion) {
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = onIdentifierChange,
                        label = {
                            Text(
                                text = if (isEnglish) "Phone Number or Email" else "رقم الهاتف أو البريد الإلكتروني"
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = if (idFocused) WorkshopMotionPalette.IndustrialOrange else WorkshopMotionPalette.MetallicSilver
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WorkshopMotionPalette.IndustrialOrange,
                            unfocusedBorderColor = textSecondary.copy(alpha = 0.35f),
                            focusedLabelColor = WorkshopMotionPalette.IndustrialOrangeBright,
                            unfocusedLabelColor = textSecondary,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedContainerColor = if (isDarkTheme) WorkshopMotionPalette.SurfaceGlassField else Color(0xFFF8FAFC),
                            unfocusedContainerColor = if (isDarkTheme) Color(0x6614171D) else Color(0xFFF1F5F9)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { idFocused = it.isFocused }
                            .testTag("login_identifier_input")
                    )
                }

                // 2) Password Field with Show/Hide Eye Toggle
                StaggeredEntranceItem(index = 2, active = arrivalActive, reduceMotion = reduceMotion) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = {
                            Text(
                                text = if (isEnglish) "Password" else "كلمة المرور"
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (passFocused) WorkshopMotionPalette.IndustrialOrange else WorkshopMotionPalette.MetallicSilver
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
                                    tint = if (passFocused) WorkshopMotionPalette.IndustrialOrangeBright else textSecondary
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
                            focusedBorderColor = WorkshopMotionPalette.IndustrialOrange,
                            unfocusedBorderColor = textSecondary.copy(alpha = 0.35f),
                            focusedLabelColor = WorkshopMotionPalette.IndustrialOrangeBright,
                            unfocusedLabelColor = textSecondary,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedContainerColor = if (isDarkTheme) WorkshopMotionPalette.SurfaceGlassField else Color(0xFFF8FAFC),
                            unfocusedContainerColor = if (isDarkTheme) Color(0x6614171D) else Color(0xFFF1F5F9)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { passFocused = it.isFocused }
                            .testTag("login_password_input")
                    )
                }

                // 3) Remember Me + Forgot Password Link
                StaggeredEntranceItem(index = 3, active = arrivalActive, reduceMotion = reduceMotion) {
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
                                    checkedColor = WorkshopMotionPalette.IndustrialOrange,
                                    uncheckedColor = textSecondary,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier.testTag("login_remember_checkbox")
                            )
                            Text(
                                text = if (isEnglish) "Remember me" else "تذكرني",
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
                                text = if (isEnglish) "Forgot password?" else "نسيت كلمة المرور؟",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WorkshopMotionPalette.IndustrialOrangeBright,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 4) Glowing Industrial Orange Primary Login Button
                StaggeredEntranceItem(index = 4, active = arrivalActive, reduceMotion = reduceMotion) {
                    WorkshopGlowingOrangeButton(
                        text = if (isEnglish) "Sign In" else "تسجيل الدخول",
                        onClick = onSubmitLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_submit_3d_btn")
                    )
                }
            }

            // Info / Pending Feedback Banner
            if (!infoMessage.isNullOrBlank() && displayedError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WorkshopMotionPalette.SparkAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, WorkshopMotionPalette.SparkAmber.copy(alpha = 0.65f)),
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
                            tint = WorkshopMotionPalette.SparkAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = infoMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Error Feedback Banner
            if (!displayedError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WorkshopMotionPalette.ErrorRed.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, WorkshopMotionPalette.ErrorRed.copy(alpha = 0.55f)),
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
                            tint = WorkshopMotionPalette.ErrorRed,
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

            // 5) Secondary Actions: Google Sign-In + Create Account + Guest Mode
            StaggeredEntranceItem(index = 5, active = arrivalActive, reduceMotion = reduceMotion) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = textSecondary.copy(alpha = 0.25f))
                        Text(
                            text = if (isEnglish) "OR" else "أو",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = textSecondary.copy(alpha = 0.25f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCreateAccountClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.1.dp, WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("login_create_account_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = WorkshopMotionPalette.IndustrialOrangeBright,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEnglish) "Create Account" else "إنشاء حساب",
                                style = MaterialTheme.typography.labelMedium,
                                color = textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onGuestClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.35f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("login_guest_mode_btn")
                        ) {
                            Text(
                                text = if (isEnglish) "Guest Mode" else "الدخول كزائر",
                                style = MaterialTheme.typography.labelMedium,
                                color = textSecondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onGoogleSignIn,
                        enabled = !isGoogleLoading,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.32f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isDarkTheme) Color(0x16FFFFFF) else Color(0xFFF8FAFC),
                            contentColor = textPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isGoogleLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = WorkshopMotionPalette.IndustrialOrange
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = WorkshopMotionPalette.IndustrialOrangeBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (googleEmail.isNullOrBlank()) {
                                    if (isEnglish) "Continue with Google" else "تسجيل الدخول بحساب Google"
                                } else {
                                    googleEmail
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    if (staffCount > 0) {
                        Text(
                            text = if (isEnglish) "Active accounts: $staffCount" else "الحسابات المفعّلة: $staffCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary.copy(alpha = 0.78f),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Glowing Industrial Orange #FF6A00 CTA button with tactile depth & ambient glow shadow.
 */
@Composable
fun WorkshopGlowingOrangeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val topOffset by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "orange_btn_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "orange_btn_scale"
    )

    Box(
        modifier = modifier
            .height(58.dp)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 18.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = WorkshopMotionPalette.IndustrialOrange,
                spotColor = WorkshopMotionPalette.IndustrialOrange
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Deep Industrial Orange 3D Lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF7A2A00),
                            WorkshopMotionPalette.IndustrialOrangeDeep,
                            Color(0xFF8C3200)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
        )

        // Glowing Orange Metallic Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .offset(y = topOffset)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            WorkshopMotionPalette.IndustrialOrangeDeep,
                            WorkshopMotionPalette.IndustrialOrange,
                            WorkshopMotionPalette.IndustrialOrangeBright,
                            WorkshopMotionPalette.IndustrialOrange
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            WorkshopMotionPalette.MetallicChrome.copy(alpha = 0.65f),
                            WorkshopMotionPalette.IndustrialOrangeBright,
                            WorkshopMotionPalette.MetallicChrome.copy(alpha = 0.65f)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Full-screen metallic loading fallback shown after Splash finishes whenever
 * login/session data is still loading, preventing any blank screen state.
 */
@Composable
fun WorkshopMetallicLoginLoadingOverlay(
    statusText: String = "جاري تحميل بيانات تسجيل الدخول...",
    subtitleText: String = "يتم تجهيز الحسابات بأمان، يرجى الانتظار لحظة",
    reduceMotion: Boolean = false,
    showBackdrop: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("login_metallic_loading_overlay"),
        contentAlignment = Alignment.Center
    ) {
        if (showBackdrop) {
            HardwareStudioBackdrop(
                shift = 0f,
                reduceMotion = reduceMotion
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x550B0D11))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WorkshopMotionPalette.BackgroundDeepMetal.copy(alpha = 0.72f))
            )
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = WorkshopMotionPalette.SurfaceGlassDark,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WorkshopMotionPalette.MetallicChrome.copy(alpha = 0.42f),
                        WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.72f),
                        WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.28f)
                    )
                )
            ),
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 28.dp)
                .widthIn(max = 360.dp)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.25f),
                    spotColor = WorkshopMotionPalette.IndustrialOrange.copy(alpha = 0.35f)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MetallicCircularProgressIndicator(
                    size = 84.dp,
                    reduceMotion = reduceMotion,
                    contentDescriptionText = statusText
                )

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkshopMotionPalette.MetallicChrome,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopMotionPalette.MetallicSilver.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

