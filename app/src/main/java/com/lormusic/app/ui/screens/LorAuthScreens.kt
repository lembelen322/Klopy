package com.lormusic.app.ui.screens

import com.lormusic.app.ui.icons.Icon
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.lormusic.app.ui.components.ColoredNicknameText
import com.lormusic.app.ui.components.IosBackChevron
import com.lormusic.app.ui.components.LocalMaterialArrows
import com.lormusic.app.ui.components.LorUserBadgesRow
import com.lormusic.app.ui.components.NicknameColorPickerDialog
import com.lormusic.app.ui.components.QrCodeImage
import com.lormusic.app.ui.components.liquidGlassBubble
import com.lormusic.app.ui.components.topBackdropBlur
import com.lormusic.app.ui.components.ImageAreaCropDialog
import com.lormusic.app.ui.components.LorBannerMediaView
import com.lormusic.app.ui.components.ProfileFavTrackPill
import com.lormusic.app.ui.components.trimVideoTo30Seconds
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lormusic.app.R
import com.lormusic.app.RemoteUrlImage
import com.lormusic.app.data.LorAccountManager
import com.lormusic.app.data.LorUser
import com.lormusic.app.model.AppIconOption
import com.lormusic.app.ui.components.AppIconVectorPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 6 GitHub-style 5x5 symmetric pixel identicons matching reference (2). */
private val IDENTICON_PATTERNS = listOf(
    // #1 Green
    Color(0xFF2ECC71) to arrayOf(
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(0, 1, 1, 1, 0),
        intArrayOf(1, 0, 1, 0, 1),
        intArrayOf(0, 1, 1, 1, 0),
        intArrayOf(1, 0, 0, 0, 1)
    ),
    // #2 Blue
    Color(0xFF3B82F6) to arrayOf(
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(1, 0, 0, 0, 1)
    ),
    // #3 Purple
    Color(0xFF9333EA) to arrayOf(
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(0, 1, 1, 1, 0),
        intArrayOf(1, 0, 1, 0, 1),
        intArrayOf(0, 1, 1, 1, 0),
        intArrayOf(1, 0, 0, 0, 1)
    ),
    // #4 Orange
    Color(0xFFF97316) to arrayOf(
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(0, 1, 0, 1, 0),
        intArrayOf(1, 1, 0, 1, 1),
        intArrayOf(1, 0, 1, 0, 1),
        intArrayOf(0, 1, 0, 1, 0)
    ),
    // #5 Cyan
    Color(0xFF06B6D4) to arrayOf(
        intArrayOf(0, 1, 0, 1, 0),
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(1, 1, 1, 1, 1),
        intArrayOf(0, 1, 0, 1, 0)
    ),
    // #6 Pink
    Color(0xFFEC4899) to arrayOf(
        intArrayOf(1, 0, 0, 0, 1),
        intArrayOf(0, 1, 0, 1, 0),
        intArrayOf(1, 0, 1, 0, 1),
        intArrayOf(1, 1, 0, 1, 1),
        intArrayOf(1, 0, 0, 0, 1)
    )
)

@Composable
fun IdenticonAvatar(
    identiconId: Int,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val idx = (identiconId - 1).coerceIn(0, IDENTICON_PATTERNS.lastIndex)
    val (color, grid) = IDENTICON_PATTERNS[idx]
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF1A1B1E)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val cell = this.size.width / 5f
            for (r in 0 until 5) {
                for (c in 0 until 5) {
                    if (grid[r][c] == 1) {
                        val shade = if ((r + c) % 2 == 0) color else color.copy(alpha = 0.78f)
                        drawRect(
                            color = shade,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell + 0.5f, cell + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LorUserAvatar(
    user: LorUser?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    if (user != null && user.avatarUrl.isNotBlank()) {
        RemoteUrlImage(
            url = user.avatarUrl,
            contentDescription = user.displayName,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(CircleShape)
        )
    } else {
        IdenticonAvatar(
            identiconId = user?.identiconId ?: 1,
            size = size,
            modifier = modifier
        )
    }
}

enum class LorAuthStep {
    RECOMMEND,
    LOGIN,
    REGISTER_METHOD,
    EMAIL_INPUT,
    EMAIL_CODE,
    CREATE_PASSWORD,
    CREATE_PROFILE
}

@Composable
fun LorAuthFlowScreen(
    initialStep: LorAuthStep = LorAuthStep.RECOMMEND,
    allowSkip: Boolean = true,
    onAuthenticated: () -> Unit,
    onSkip: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by remember(initialStep) { mutableStateOf(initialStep) }
    var emailPurpose by remember { mutableStateOf("register") } // "register" or "reset"
    var email by remember { mutableStateOf("") }
    var verifyToken by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    // React to OAuth deep-link completion
    val authNonce = LorAccountManager.authEventNonce
    val loggedIn = LorAccountManager.isLoggedIn
    val needsProfile = LorAccountManager.pendingProfileSetup
    LaunchedEffect(authNonce, loggedIn, needsProfile) {
        if (loggedIn) {
            if (needsProfile && step != LorAuthStep.CREATE_PROFILE) {
                step = LorAuthStep.CREATE_PROFILE
            } else if (!needsProfile && step != LorAuthStep.CREATE_PROFILE) {
                onAuthenticated()
            }
        }
    }

    val onBackStep: () -> Unit = {
        errorMsg = null
        when (step) {
            LorAuthStep.LOGIN, LorAuthStep.REGISTER_METHOD -> step = LorAuthStep.RECOMMEND
            LorAuthStep.EMAIL_INPUT -> step = if (emailPurpose == "reset") LorAuthStep.LOGIN else LorAuthStep.REGISTER_METHOD
            LorAuthStep.EMAIL_CODE -> step = LorAuthStep.EMAIL_INPUT
            LorAuthStep.CREATE_PASSWORD -> step = LorAuthStep.EMAIL_CODE
            LorAuthStep.CREATE_PROFILE -> if (allowSkip) onAuthenticated() else step = LorAuthStep.RECOMMEND
            LorAuthStep.RECOMMEND -> if (allowSkip) onSkip()
        }
    }
    BackHandler(enabled = step != LorAuthStep.RECOMMEND || allowSkip, onBack = onBackStep)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0F12))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState.ordinal >= initialState.ordinal) {
                    (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(220)))
                        .togetherWith(slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(260)) { -it / 3 } + fadeIn(tween(220)))
                        .togetherWith(slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "lorAuthStep"
        ) { current ->
            when (current) {
                LorAuthStep.RECOMMEND -> AuthRecommendView(
                    allowSkip = allowSkip,
                    onLogin = { errorMsg = null; step = LorAuthStep.LOGIN },
                    onCreateAccount = { errorMsg = null; step = LorAuthStep.REGISTER_METHOD },
                    onSkip = onSkip
                )
                LorAuthStep.LOGIN -> AuthLoginView(
                    busy = busy,
                    error = errorMsg,
                    onSubmit = { login, pass ->
                        scope.launch {
                            busy = true; errorMsg = null
                            val res = LorAccountManager.loginWithPassword(context, login, pass)
                            busy = false
                            res.onSuccess { user ->
                                if (!user.profileCompleted) step = LorAuthStep.CREATE_PROFILE
                                else onAuthenticated()
                            }.onFailure { errorMsg = it.message }
                        }
                    },
                    onForgotPassword = {
                        errorMsg = null
                        emailPurpose = "reset"
                        step = LorAuthStep.EMAIL_INPUT
                    },
                    onGoogle = { LorAccountManager.openOAuth(context, "google") },
                    onGitHub = { LorAccountManager.openOAuth(context, "github") },
                    onCreateAccount = { errorMsg = null; step = LorAuthStep.REGISTER_METHOD },
                    onBack = onBackStep
                )
                LorAuthStep.REGISTER_METHOD -> AuthRegisterMethodView(
                    onGoogle = { LorAccountManager.openOAuth(context, "google") },
                    onGitHub = { LorAccountManager.openOAuth(context, "github") },
                    onEmail = {
                        errorMsg = null
                        emailPurpose = "register"
                        step = LorAuthStep.EMAIL_INPUT
                    },
                    onHaveAccount = { errorMsg = null; step = LorAuthStep.LOGIN },
                    onBack = onBackStep
                )
                LorAuthStep.EMAIL_INPUT -> AuthEmailInputView(
                    initialEmail = email,
                    isReset = emailPurpose == "reset",
                    busy = busy,
                    error = errorMsg,
                    onNext = { addr ->
                        email = addr.trim()
                        scope.launch {
                            busy = true; errorMsg = null
                            val res = LorAccountManager.sendEmailCode(email, emailPurpose)
                            busy = false
                            res.onSuccess { step = LorAuthStep.EMAIL_CODE }
                                .onFailure { errorMsg = it.message }
                        }
                    },
                    onBack = onBackStep
                )
                LorAuthStep.EMAIL_CODE -> AuthEmailCodeView(
                    email = email,
                    busy = busy,
                    error = errorMsg,
                    onVerify = { code ->
                        scope.launch {
                            busy = true; errorMsg = null
                            val res = LorAccountManager.verifyEmailCode(email, code, emailPurpose)
                            busy = false
                            res.onSuccess { tok ->
                                verifyToken = tok
                                step = LorAuthStep.CREATE_PASSWORD
                            }.onFailure { errorMsg = it.message }
                        }
                    },
                    onResend = {
                        scope.launch {
                            errorMsg = null
                            LorAccountManager.sendEmailCode(email, emailPurpose)
                                .onFailure { errorMsg = it.message }
                        }
                    },
                    onBack = onBackStep
                )
                LorAuthStep.CREATE_PASSWORD -> AuthCreatePasswordView(
                    isReset = emailPurpose == "reset",
                    busy = busy,
                    error = errorMsg,
                    onSubmit = { pass ->
                        scope.launch {
                            busy = true; errorMsg = null
                            val res = if (emailPurpose == "reset") {
                                LorAccountManager.resetPassword(context, email, verifyToken, pass)
                            } else {
                                LorAccountManager.registerWithEmail(context, email, verifyToken, pass)
                            }
                            busy = false
                            res.onSuccess {
                                if (emailPurpose == "reset") onAuthenticated()
                                else step = LorAuthStep.CREATE_PROFILE
                            }.onFailure { errorMsg = it.message }
                        }
                    },
                    onBack = onBackStep
                )
                LorAuthStep.CREATE_PROFILE -> AuthCreateProfileView(
                    initialUser = LorAccountManager.currentUser,
                    busy = busy,
                    error = errorMsg,
                    onSubmit = { nick, uname, bio, identicon, avatarBytes, bannerBytes ->
                        scope.launch {
                            busy = true; errorMsg = null
                            val res = LorAccountManager.updateProfile(
                                context = context,
                                nickname = nick,
                                username = uname,
                                bio = bio,
                                identiconId = identicon,
                                avatarBytes = avatarBytes,
                                bannerBytes = bannerBytes
                            )
                            busy = false
                            res.onSuccess { onAuthenticated() }
                                .onFailure { errorMsg = it.message }
                        }
                    },
                    onBack = onBackStep
                )
            }
        }
    }
}

@Composable
private fun AuthWhitePillButton(
    text: String,
    enabled: Boolean = true,
    busy: Boolean = false,
    trailingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF0E0F12),
            disabledContainerColor = Color.White.copy(alpha = 0.4f),
            disabledContentColor = Color(0xFF0E0F12).copy(alpha = 0.6f)
        )
    ) {
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.2.dp, color = Color(0xFF0E0F12))
        } else {
            Text(text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun AuthOutlinedButton(
    text: String,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xFF17181C),
            contentColor = Color.White
        )
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Text(text, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }
}

@Composable
private fun GoogleGIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.21f
        val inset = strokeWidth / 2f
        val arcSize = androidx.compose.ui.geometry.Size(w - strokeWidth, h - strokeWidth)
        val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)

        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Blue right arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )
        // Blue horizontal bar
        drawLine(
            color = Color(0xFF4285F4),
            start = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.50f),
            end = androidx.compose.ui.geometry.Offset(w * 0.96f, h * 0.50f),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
private fun AuthBackLink(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Назад", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
    }
}

@Composable
private fun AuthRecommendView(
    allowSkip: Boolean,
    onLogin: () -> Unit,
    onCreateAccount: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            AppIconVectorPreview(AppIconOption.REGULAR, size = 96.dp, cornerRadius = 24.dp)
            Spacer(Modifier.height(22.dp))
            Text(
                "Для больших возможностей",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Войдите или создайте аккаунт, чтобы получить полный доступ к функциям LorMusic",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1A1B1F),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FeatureRow(Icons.Filled.Sync, "Синхронизация медиатеки", "Плейлисты и любимые треки на всех устройствах")
                    FeatureRow(Icons.Filled.Star, "Персональные рекомендации", "Подборки под ваш вкус")
                    FeatureRow(Icons.Filled.AutoAwesome, "Нейросеть Lorraine", "Умный ИИ-помощник и персональные плейлисты")
                    FeatureRow(Icons.Filled.CloudUpload, "Облачное резервное копирование", "Ваша музыка не потеряется")
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AuthWhitePillButton("Войти", onClick = onLogin)
            AuthOutlinedButton("Создать аккаунт", onClick = onCreateAccount)
            if (allowSkip) {
                TextButton(onClick = onSkip) {
                    Text("Продолжить без аккаунта", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF2A2C32)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(21.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun AuthLoginView(
    busy: Boolean,
    error: String?,
    onSubmit: (String, String) -> Unit,
    onForgotPassword: () -> Unit,
    onGoogle: () -> Unit,
    onGitHub: () -> Unit,
    onCreateAccount: () -> Unit,
    onBack: () -> Unit
) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(14.dp))
        AppIconVectorPreview(AppIconOption.REGULAR, size = 88.dp, cornerRadius = 22.dp)
        Spacer(Modifier.height(20.dp))
        Text("Вход в аккаунт", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Войдите, чтобы продолжить в LorMusic", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = login,
            onValueChange = { login = it },
            singleLine = true,
            placeholder = { Text("Имя пользователя или email") },
            leadingIcon = { Icon(Icons.Filled.Person, null) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            singleLine = true,
            placeholder = { Text("Пароль") },
            leadingIcon = { Icon(Icons.Filled.Lock, null) },
            trailingIcon = {
                IconButton(onClick = { showPass = !showPass }) {
                    Icon(if (showPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
                }
            },
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onForgotPassword) {
                Text("Забыли пароль?", color = Color(0xFF60A5FA), fontSize = 13.sp)
            }
        }
        if (!error.isNullOrBlank()) {
            Text(error, color = Color(0xFFF87171), fontSize = 13.sp, modifier = Modifier.padding(bottom = 10.dp))
        }
        AuthWhitePillButton("Войти", enabled = login.isNotBlank() && password.isNotBlank(), busy = busy) {
            onSubmit(login, password)
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.12f))
            Text("  или через  ", color = Color.White.copy(alpha = 0.55f), fontSize = 13.sp)
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.12f))
        }
        Spacer(Modifier.height(16.dp))
        AuthOutlinedButton("Войти через Google", leading = { GoogleGIcon() }, onClick = onGoogle)
        Spacer(Modifier.height(10.dp))
        AuthOutlinedButton("Войти через GitHub", leading = {
            Icon(painterResource(R.drawable.ic_github_mark), null, tint = Color.White, modifier = Modifier.size(20.dp))
        }, onClick = onGitHub)
        Spacer(Modifier.height(10.dp))
        var showQrLoginDialog by remember { mutableStateOf(false) }
        AuthOutlinedButton("Войти по QR-коду", leading = {
            Icon(Icons.Filled.QrCode2, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }, onClick = { showQrLoginDialog = true })
        if (showQrLoginDialog) {
            QrLoginShowDialog(
                onDismiss = { showQrLoginDialog = false },
                onApproved = { showQrLoginDialog = false }
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Нет аккаунта? ", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
            Text("Создать", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.clickable(onClick = onCreateAccount))
        }
        Spacer(Modifier.height(10.dp))
        AuthBackLink(onBack)
    }
}

@Composable
private fun AuthRegisterMethodView(
    onGoogle: () -> Unit,
    onGitHub: () -> Unit,
    onEmail: () -> Unit,
    onHaveAccount: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            AppIconVectorPreview(AppIconOption.REGULAR, size = 92.dp, cornerRadius = 24.dp)
            Spacer(Modifier.height(22.dp))
            Text("Создание аккаунта", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Выберите способ регистрации", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp)
            Spacer(Modifier.height(28.dp))
            AuthOutlinedButton("Продолжить через Google", leading = { GoogleGIcon() }, onClick = onGoogle)
            Spacer(Modifier.height(12.dp))
            AuthOutlinedButton("Продолжить через GitHub", leading = {
                Icon(painterResource(R.drawable.ic_github_mark), null, tint = Color.White, modifier = Modifier.size(20.dp))
            }, onClick = onGitHub)
            Spacer(Modifier.height(12.dp))
            AuthOutlinedButton("Продолжить через Email", leading = {
                Icon(Icons.Filled.Email, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }, onClick = onEmail)
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Уже есть аккаунт? ", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                Text("Войти", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.clickable(onClick = onHaveAccount))
            }
        }
        AuthBackLink(onBack)
    }
}

@Composable
private fun AuthEmailInputView(
    initialEmail: String,
    isReset: Boolean,
    busy: Boolean,
    error: String?,
    onNext: (String) -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(54.dp))
            Box(
                modifier = Modifier.size(110.dp).clip(CircleShape).background(Color(0xFF26272B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Email, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                if (isReset) "Восстановление пароля" else "Введите email",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "На этот адрес будет отправлен код подтверждения",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                singleLine = true,
                placeholder = { Text("Электронная почта") },
                leadingIcon = { Icon(Icons.Filled.Email, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFF87171), fontSize = 13.sp)
            }
            Spacer(Modifier.height(18.dp))
            AuthWhitePillButton("Далее", enabled = email.contains("@"), busy = busy, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward) {
                onNext(email)
            }
        }
        AuthBackLink(onBack)
    }
}

@Composable
private fun AuthEmailCodeView(
    email: String,
    busy: Boolean,
    error: String?,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(60) }
    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(50.dp))
            Box(
                modifier = Modifier.size(110.dp).clip(CircleShape).background(Color(0xFF26272B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Введите код", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Мы отправили 6-значный код на $email",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            BasicTextField(
                value = code,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(6)
                    code = digits
                    if (digits.length == 6 && !busy) onVerify(digits)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                cursorBrush = SolidColor(Color.Transparent),
                textStyle = TextStyle(color = Color.Transparent),
                decorationBox = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        for (i in 0 until 6) {
                            val ch = code.getOrNull(i)?.toString().orEmpty()
                            val focused = code.length == i
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1A1B1F))
                                    .border(
                                        width = if (focused) 2.dp else 1.dp,
                                        color = if (focused) Color.White else Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ch, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            )
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(error, color = Color(0xFFF87171), fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
            AuthWhitePillButton("Подтвердить", enabled = code.length == 6, busy = busy) { onVerify(code) }
            Spacer(Modifier.height(14.dp))
            if (secondsLeft > 0) {
                Text(
                    "Отправить код повторно через 0:${secondsLeft.toString().padStart(2, '0')}",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 13.sp
                )
            } else {
                TextButton(onClick = { secondsLeft = 60; onResend() }) {
                    Text("Отправить код повторно", color = Color(0xFF60A5FA))
                }
            }
        }
        AuthBackLink(onBack)
    }
}

@Composable
private fun AuthCreatePasswordView(
    isReset: Boolean,
    busy: Boolean,
    error: String?,
    onSubmit: (String) -> Unit,
    onBack: () -> Unit
) {
    var pass1 by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var show1 by remember { mutableStateOf(false) }
    var show2 by remember { mutableStateOf(false) }
    val mismatch = pass2.isNotEmpty() && pass1 != pass2
    val valid = pass1.length >= 8 && pass1 == pass2

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(46.dp))
            Box(
                modifier = Modifier.size(110.dp).clip(CircleShape).background(Color(0xFF26272B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lock, null, tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(22.dp))
            Text(
                if (isReset) "Новый пароль" else "Создайте пароль",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Придумайте надёжный пароль для защиты аккаунта",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            OutlinedTextField(
                value = pass1,
                onValueChange = { pass1 = it },
                singleLine = true,
                placeholder = { Text("Новый пароль") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { show1 = !show1 }) {
                        Icon(if (show1) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
                    }
                },
                visualTransformation = if (show1) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = pass2,
                onValueChange = { pass2 = it },
                singleLine = true,
                placeholder = { Text("Повторите пароль") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { show2 = !show2 }) {
                        Icon(if (show2) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
                    }
                },
                visualTransformation = if (show2) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (mismatch) "Пароли не совпадают" else "Минимум 8 символов",
                color = if (mismatch) Color(0xFFF87171) else Color.White.copy(alpha = 0.55f),
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
            if (!error.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFF87171), fontSize = 13.sp)
            }
            Spacer(Modifier.height(18.dp))
            AuthWhitePillButton("Далее", enabled = valid, busy = busy, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward) {
                onSubmit(pass1)
            }
        }
        AuthBackLink(onBack)
    }
}

@Composable
private fun AuthCreateProfileView(
    initialUser: LorUser?,
    busy: Boolean,
    error: String?,
    onSubmit: (String, String, String, Int, ByteArray?, ByteArray?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nickname by remember(initialUser) { mutableStateOf(initialUser?.nickname.orEmpty()) }
    var username by remember(initialUser) { mutableStateOf(initialUser?.username.orEmpty()) }
    var bio by remember(initialUser) { mutableStateOf(initialUser?.bio.orEmpty()) }
    var identiconId by remember(initialUser) { mutableIntStateOf(initialUser?.identiconId ?: 1) }
    var avatarBytes by remember { mutableStateOf<ByteArray?>(null) }
    var bannerBytes by remember { mutableStateOf<ByteArray?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch(Dispatchers.IO) {
            runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }
                .getOrNull()?.takeIf { it.size <= 3_500_000 }?.let { avatarBytes = it }
        }
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch(Dispatchers.IO) {
            runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }
                .getOrNull()?.takeIf { it.size <= 3_500_000 }?.let { bannerBytes = it }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Banner + overlapping circular avatar (matching reference 8)
        Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF1A1B1F))
                    .clickable { bannerPicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val bBmp = remember(bannerBytes) { bannerBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
                if (bBmp != null) {
                    Image(bBmp.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else if (!initialUser?.bannerUrl.isNullOrBlank()) {
                    RemoteUrlImage(initialUser!!.bannerUrl, null, Modifier.fillMaxSize(), ContentScale.Crop)
                } else {
                    Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.22f),
                            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(32f, 32f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.AddPhotoAlternate, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Выбрать баннер (необязательно)", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                        Text("+ Добавить баннер", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(92.dp)
                    .clickable { avatarPicker.launch("image/*") }
            ) {
                val aBmp = remember(avatarBytes) { avatarBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
                if (aBmp != null) {
                    Image(
                        aBmp.asImageBitmap(),
                        null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape).border(3.dp, Color(0xFF0E0F12), CircleShape)
                    )
                } else if (!initialUser?.avatarUrl.isNullOrBlank()) {
                    RemoteUrlImage(
                        initialUser!!.avatarUrl,
                        null,
                        Modifier.fillMaxSize().clip(CircleShape).border(3.dp, Color(0xFF0E0F12), CircleShape),
                        ContentScale.Crop
                    )
                } else {
                    IdenticonAvatar(
                        identiconId = identiconId,
                        size = 92.dp,
                        modifier = Modifier.border(3.dp, Color(0xFF0E0F12), CircleShape)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, null, tint = Color(0xFF0E0F12), modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text("Фото профиля (необязательно)", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        // 6 default GitHub-style identicons picker (reference 2)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            for (id in 1..6) {
                val selected = avatarBytes == null && identiconId == id
                IdenticonAvatar(
                    identiconId = id,
                    size = 40.dp,
                    modifier = Modifier
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.14f),
                            shape = CircleShape
                        )
                        .clickable {
                            avatarBytes = null
                            identiconId = id
                        }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Создание профиля", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Расскажите о себе, чтобы завершить регистрацию", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            singleLine = true,
            placeholder = { Text("Никнейм (обязательно)") },
            leadingIcon = { Icon(Icons.Filled.Badge, null) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c in "_.-" }.take(32) },
            singleLine = true,
            placeholder = { Text("Юзернейм @username (от 4 символов)") },
            leadingIcon = { Icon(Icons.Filled.AlternateEmail, null) },
            isError = username.trim().length in 1..3,
            supportingText = if (username.trim().length in 1..3) { { Text("Минимум 4 символа") } } else null,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it.take(200) },
            minLines = 2,
            maxLines = 3,
            placeholder = { Text("О себе / любимые жанры (необязательно)") },
            leadingIcon = { Icon(Icons.Filled.QueueMusic, null) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (!error.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = Color(0xFFF87171), fontSize = 13.sp)
        }
        Spacer(Modifier.height(18.dp))
        AuthWhitePillButton(
            "Готово",
            enabled = nickname.trim().isNotEmpty() && (username.trim().isEmpty() || username.trim().length >= 4),
            busy = busy,
            trailingIcon = Icons.Filled.Check
        ) {
            onSubmit(nickname, username, bio, identiconId, avatarBytes, bannerBytes)
        }
        Spacer(Modifier.height(8.dp))
        AuthBackLink(onBack)
    }
}

/** Final onboarding screen matching reference (9): "Приятного использования!" */
@Composable
fun OnboardingEnjoyStep(
    isSignedIn: Boolean,
    onStartListening: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0F12))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(32.dp))
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                    Icon(Icons.Filled.MusicNote, null, tint = Color.White.copy(alpha = 0.28f), modifier = Modifier.align(Alignment.CenterStart).size(22.dp))
                    Icon(Icons.Filled.AutoAwesome, null, tint = Color.White.copy(alpha = 0.35f), modifier = Modifier.align(Alignment.TopEnd).size(24.dp))
                    AppIconVectorPreview(AppIconOption.REGULAR, size = 100.dp, cornerRadius = 26.dp)
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    "Приятного использования!",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Настройка завершена. Всё готово к прослушиванию музыки в LorMusic",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF1A1B1F),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF4ADE80), modifier = Modifier.size(22.dp))
                            Text(
                                if (isSignedIn) "Аккаунт успешно подключён" else "Гостевой режим активирован",
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            if (isSignedIn) "Ваша медиатека теперь синхронизирована" else "Вы можете войти в аккаунт в любой момент в настройках",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 34.dp)
                        )
                        Text(
                            if (isSignedIn) "Доступны все возможности и нейросеть Lorraine" else "Войдите в аккаунт, чтобы открыть нейросеть Lorraine и облако",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 34.dp)
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AuthWhitePillButton("Начать прослушивание", onClick = onStartListening)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Вы всегда можете изменить настройки в профиле",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QrLoginShowDialog(
    onDismiss: () -> Unit,
    onApproved: () -> Unit
) {
    val context = LocalContext.current
    var qrPayload by remember { mutableStateOf<String?>(null) }
    var qrCode by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val created = LorAccountManager.createQrLogin()
        created.onSuccess { (code, payload) ->
            qrCode = code
            qrPayload = payload
        }.onFailure {
            errorMsg = "Не удалось создать QR-код"
        }
    }

    LaunchedEffect(qrCode) {
        val code = qrCode ?: return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(2000L)
            val status = LorAccountManager.pollQrLogin(context, code)
            if (status == "approved") {
                onApproved()
                break
            } else if (status == "expired") {
                errorMsg = "QR-код истёк"
                break
            }
        }
    }

    com.lormusic.app.ui.components.BlurredAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Вход по QR-коду", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Откройте LorMusic на другом устройстве -> Настройки -> Устройства -> QR -> Сканировать",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (qrPayload != null) {
                    QrCodeImage(payload = qrPayload!!, size = 200.dp)
                } else if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                } else {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        }
    )
}

@Composable
fun LorProfileEditScreen(
    enableBlur: Boolean = true,
    useLiquidGlass: Boolean = false,
    materialArrows: Boolean = false,
    currentPlayingSongId: String? = null,
    isCurrentlyPlaying: Boolean = false,
    onPlayFavTrack: (com.lormusic.app.data.LorFavTrack) -> Unit = {},
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    onSyncNow: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val haze = remember { HazeState() }
    val user = LorAccountManager.currentUser
    var nickname by remember(user?.id) { mutableStateOf(user?.nickname.orEmpty()) }
    var username by remember(user?.id) { mutableStateOf(user?.username.orEmpty()) }
    var bio by remember(user?.id) { mutableStateOf(user?.bio.orEmpty()) }
    var nickColorStart by remember(user?.id, user?.nickColorStart) { mutableStateOf(user?.nickColorStart.orEmpty()) }
    var nickColorEnd by remember(user?.id, user?.nickColorEnd) { mutableStateOf(user?.nickColorEnd.orEmpty()) }
    var selectedIdenticon by remember(user?.id) { mutableIntStateOf((user?.identiconId ?: 1).coerceIn(1, 6)) }
    var avatarBytes by remember { mutableStateOf<ByteArray?>(null) }
    var avatarBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var bannerBytes by remember { mutableStateOf<ByteArray?>(null) }
    var bannerExt by remember { mutableStateOf("") }
    var bannerBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var pendingCropAvatar by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var pendingCropBanner by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var clearAvatar by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }

    val pickAvatar = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { ins ->
                        val bmp = android.graphics.BitmapFactory.decodeStream(ins) ?: return@use
                        withContext(Dispatchers.Main) { pendingCropAvatar = bmp }
                    }
                }
            }
        }
    }

    val pickBanner = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
                    when {
                        mime.startsWith("video/") -> {
                            withContext(Dispatchers.Main) {
                                isError = false
                                statusText = "Обработка видео (до 30 сек)..."
                            }
                            val trimmed = trimVideoTo30Seconds(context, uri)
                            withContext(Dispatchers.Main) {
                                if (trimmed != null) {
                                    bannerBitmap = null
                                    bannerBytes = trimmed
                                    bannerExt = "mp4"
                                    statusText = "Видео-баннер готов, нажмите «Сохранить изменения»"
                                } else {
                                    isError = true
                                    statusText = "Не удалось обработать видео (макс. 15 МБ)"
                                }
                            }
                        }
                        mime == "image/gif" -> {
                            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            withContext(Dispatchers.Main) {
                                if (bytes != null && bytes.size <= 15_500_000) {
                                    bannerBitmap = null
                                    bannerBytes = bytes
                                    bannerExt = "gif"
                                    isError = false
                                    statusText = "GIF-баннер выбран"
                                } else {
                                    isError = true
                                    statusText = "GIF слишком большой (макс. 15 МБ)"
                                }
                            }
                        }
                        else -> {
                            context.contentResolver.openInputStream(uri)?.use { ins ->
                                val bmp = android.graphics.BitmapFactory.decodeStream(ins) ?: return@use
                                withContext(Dispatchers.Main) { pendingCropBanner = bmp }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCropAvatar?.let { srcBmp ->
        ImageAreaCropDialog(
            sourceBitmap = srcBmp,
            isCircle = true,
            aspectRatio = 1f,
            onConfirm = { cropped ->
                pendingCropAvatar = null
                scope.launch(Dispatchers.IO) {
                    val baos = java.io.ByteArrayOutputStream()
                    cropped.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, baos)
                    val bytes = baos.toByteArray()
                    withContext(Dispatchers.Main) {
                        avatarBitmap = cropped
                        avatarBytes = bytes
                        clearAvatar = false
                    }
                }
            },
            onDismiss = { pendingCropAvatar = null }
        )
    }

    pendingCropBanner?.let { srcBmp ->
        ImageAreaCropDialog(
            sourceBitmap = srcBmp,
            isCircle = false,
            aspectRatio = 2.6f,
            onConfirm = { cropped ->
                pendingCropBanner = null
                scope.launch(Dispatchers.IO) {
                    val baos = java.io.ByteArrayOutputStream()
                    cropped.compress(android.graphics.Bitmap.CompressFormat.JPEG, 86, baos)
                    val bytes = baos.toByteArray()
                    withContext(Dispatchers.Main) {
                        bannerBitmap = cropped
                        bannerBytes = bytes
                        bannerExt = "jpg"
                    }
                }
            },
            onDismiss = { pendingCropBanner = null }
        )
    }

    if (showColorPicker) {
        NicknameColorPickerDialog(
            displayName = nickname.ifBlank { user?.displayName ?: "LorMusic" },
            initialStart = nickColorStart,
            initialEnd = nickColorEnd,
            onApply = { c1, c2 ->
                nickColorStart = c1
                nickColorEnd = c2
                showColorPicker = false
                scope.launch {
                    LorAccountManager.updateProfile(
                        context = context,
                        nickname = nickname.trim().ifBlank { user?.displayName ?: "LorMusic" },
                        username = username.trim(),
                        bio = bio.trim(),
                        identiconId = selectedIdenticon,
                        nickColorStart = c1,
                        nickColorEnd = c2
                    ).onSuccess {
                        isError = false
                        statusText = "Цвет никнейма обновлён"
                    }
                }
            },
            onDismiss = { showColorPicker = false }
        )
    }

    if (showLogoutConfirm) {
        com.lormusic.app.ui.components.BlurredAlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Выйти из аккаунта?", fontWeight = FontWeight.Bold) },
            text = { Text("Вы уверены, что хотите выйти из аккаунта LorMusic на этом устройстве? Облачные чаты и история останутся в безопасности на сервере.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    scope.launch {
                        LorAccountManager.logout(context)
                        onLoggedOut()
                    }
                }) {
                    Text("Выйти", color = colors.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    com.lormusic.app.ui.components.ModernGlassProviders {
    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .hazeSource(haze)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = statusTop + 72.dp, bottom = 28.dp)
                    .animateContentSize()
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colors.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(bottom = 18.dp)) {
                        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                    .background(
                                        androidx.compose.ui.graphics.Brush.linearGradient(
                                            listOf(
                                                colors.primaryContainer.copy(alpha = 0.55f),
                                                colors.surfaceContainerHigh
                                            )
                                        )
                                    )
                                    .clickable { pickBanner.launch(arrayOf("image/*", "video/*")) },
                                contentAlignment = Alignment.Center
                            ) {
                                val hasBannerMedia = bannerBitmap != null || bannerBytes != null || !user?.bannerUrl.isNullOrBlank()
                                if (hasBannerMedia) {
                                    LorBannerMediaView(
                                        bannerUrl = user?.bannerUrl.orEmpty(),
                                        localBitmap = bannerBitmap,
                                        localMediaBytes = bannerBytes,
                                        localMediaExt = bannerExt,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Filled.AddPhotoAlternate, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(26.dp))
                                        Spacer(Modifier.height(4.dp))
                                        Text("Фото, GIF или видео до 30с", color = colors.onSurfaceVariant, fontSize = 12.sp)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Black.copy(alpha = 0.52f),
                                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.Edit, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        Text("Баннер", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .size(92.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceContainerLow)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .clickable { pickAvatar.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    avatarBitmap != null -> Image(
                                        bitmap = avatarBitmap!!.asImageBitmap(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                    clearAvatar -> IdenticonAvatar(identiconId = selectedIdenticon, size = 84.dp)
                                    else -> LorUserAvatar(user = user, size = 84.dp)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primary,
                                    modifier = Modifier.align(Alignment.BottomEnd).size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.CameraAlt, null, tint = colors.onPrimary, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ColoredNicknameText(
                                name = nickname.ifBlank { user?.displayName ?: "LorMusic" },
                                colorStart = nickColorStart,
                                colorEnd = nickColorEnd,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (user != null && user.badges.isNotEmpty()) {
                                LorUserBadgesRow(
                                    badges = user.badges,
                                    compact = true,
                                    centered = false,
                                    emblemSize = 20.dp
                                )
                            }
                        }
                        if (username.isNotBlank()) {
                            Text(
                                text = "@$username",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                        user?.favTrack?.let { fav ->
                            Spacer(Modifier.height(10.dp))
                            ProfileFavTrackPill(
                                track = fav,
                                isPlaying = isCurrentlyPlaying && currentPlayingSongId == fav.id,
                                onPlayClick = { onPlayFavTrack(fav) },
                                onRemoveClick = {
                                    scope.launch { LorAccountManager.setFavoriteTrack(context, null) }
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 16.dp)
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Стандартные аватары",
                            color = colors.onSurfaceVariant,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            (1..6).forEach { id ->
                                val isSel = selectedIdenticon == id && (clearAvatar || (avatarBitmap == null && user?.avatarUrl.isNullOrBlank()))
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) colors.primary else colors.outlineVariant.copy(alpha = 0.45f),
                                            shape = CircleShape
                                        )
                                        .padding(3.dp)
                                        .clickable {
                                            selectedIdenticon = id
                                            avatarBitmap = null
                                            avatarBytes = null
                                            clearAvatar = true
                                        }
                                ) {
                                    IdenticonAvatar(identiconId = id, size = 40.dp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it.take(40) },
                            label = { Text("Никнейм") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '.' || ch == '-' }.take(28) },
                            label = { Text("Имя пользователя") },
                            prefix = { Text("@") },
                            singleLine = true,
                            isError = username.trim().length in 1..3,
                            supportingText = if (username.trim().length in 1..3) { { Text("Минимум 4 символа") } } else null,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it.take(180) },
                            label = { Text("О себе") },
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (user != null) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (user.publicId > 0) {
                                Text("ID пользователя: #${user.publicId}", color = colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            if (user.email.isNotBlank()) {
                                Text("Email: ${user.email}", color = colors.onSurface, fontSize = 13.sp)
                            }
                            val providers = buildList {
                                if (user.hasGoogle) add("Google")
                                if (user.hasGithub) add("GitHub")
                                if (user.email.isNotBlank()) add("Email")
                            }.joinToString(" · ")
                            if (providers.isNotBlank()) {
                                Text("Способы входа: $providers", color = colors.onSurfaceVariant, fontSize = 12.sp)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = statusText != null) {
                    statusText?.let { msg ->
                        Text(
                            text = msg,
                            color = if (isError) colors.error else Color(0xFF66BB6A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 12.dp).align(Alignment.CenterHorizontally)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            statusText = null
                            val res = LorAccountManager.updateProfile(
                                context = context,
                                nickname = nickname.trim(),
                                username = username.trim(),
                                bio = bio.trim(),
                                identiconId = selectedIdenticon,
                                avatarBytes = avatarBytes,
                                bannerBytes = bannerBytes,
                                bannerExt = bannerExt,
                                clearAvatar = clearAvatar,
                                nickColorStart = nickColorStart,
                                nickColorEnd = nickColorEnd
                            )
                            busy = false
                            res.onSuccess {
                                isError = false
                                statusText = "Профиль сохранён"
                            }.onFailure { err ->
                                isError = true
                                statusText = err.message ?: "Не удалось сохранить профиль"
                            }
                        }
                    },
                    enabled = !busy && nickname.trim().isNotEmpty() && (username.trim().isEmpty() || username.trim().length >= 4),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = colors.onPrimary)
                    } else {
                        Text("Сохранить изменения", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }

                Spacer(Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = { showLogoutConfirm = true },
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.errorContainer.copy(alpha = 0.55f),
                        contentColor = colors.error
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Filled.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Выйти из аккаунта", fontWeight = FontWeight.SemiBold)
                }
            }

            if (enableBlur) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(statusTop + 88.dp)
                        .topBackdropBlur(haze, colors.background)
                )
            }

            // Floating Liquid Glass / Blurred Top Bar with iOS Back Chevron & Three-Dot Menu
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .liquidGlassBubble(CircleShape, haze, enableBlur, useLiquidGlass)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalMaterialArrows provides materialArrows) {
                        IosBackChevron(color = colors.onSurface)
                    }
                }
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .liquidGlassBubble(RoundedCornerShape(23.dp), haze, enableBlur, useLiquidGlass)
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Профиль", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                }
                Box {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .liquidGlassBubble(CircleShape, haze, enableBlur, useLiquidGlass)
                            .clip(CircleShape)
                            .clickable { showMoreMenu = !showMoreMenu },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = null, tint = colors.onSurface)
                    }
                }
            }

            // Animated blurred 3-dot dropdown menu ("Цветной никнейм")
            AnimatedVisibility(
                visible = showMoreMenu,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 62.dp, end = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .then(
                            if (enableBlur) {
                                Modifier.hazeEffect(
                                    state = haze,
                                    style = HazeStyle(
                                        backgroundColor = colors.surfaceContainerHigh,
                                        blurRadius = 26.dp,
                                        tint = HazeTint(colors.surfaceContainerHigh.copy(alpha = 0.72f))
                                    )
                                )
                            } else {
                                Modifier.background(colors.surfaceContainerHigh)
                            }
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showMoreMenu = false
                                showColorPicker = true
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Palette, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        Text("Цветной никнейм", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = colors.onSurface)
                    }
                }
            }
        }
    }
    }
}

private fun isDesktopDeviceName(name: String): Boolean {
    val lower = name.lowercase()
    return listOf("windows", "linux", "macos", "desktop", "pc", "ubuntu", "arch", "fedora", "debian", "macbook", "imac").any { lower.contains(it) }
}

@Composable
fun LorDevicesScreen(
    enableBlur: Boolean = true,
    useLiquidGlass: Boolean = false,
    materialArrows: Boolean = false,
    onBack: () -> Unit,
    onCurrentRevoked: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val haze = remember { HazeState() }
    var sessions by remember { mutableStateOf<List<com.lormusic.app.data.LorDeviceSession>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var pendingRevoke by remember { mutableStateOf<com.lormusic.app.data.LorDeviceSession?>(null) }
    var confirmRevokeAll by remember { mutableStateOf(false) }
    var showQrMenu by remember { mutableStateOf(false) }
    var showQrCodeDialog by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch {
            loading = true
            sessions = LorAccountManager.fetchSessions()
            loading = false
        }
    }
    LaunchedEffect(Unit) { reload() }

    val qrScanner = rememberLauncherForActivityResult(ScanContract()) { result ->
        val scanned = result.contents?.trim()
        if (!scanned.isNullOrBlank()) {
            scope.launch {
                val res = LorAccountManager.approveQrLogin(scanned)
                res.onSuccess {
                    android.widget.Toast.makeText(context, "Устройство успешно авторизовано", android.widget.Toast.LENGTH_SHORT).show()
                    reload()
                }.onFailure { err ->
                    android.widget.Toast.makeText(context, err.message ?: "Ошибка QR-входа", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showQrCodeDialog) {
        QrLoginShowDialog(
            onDismiss = { showQrCodeDialog = false },
            onApproved = {
                showQrCodeDialog = false
                reload()
            }
        )
    }

    pendingRevoke?.let { sess ->
        com.lormusic.app.ui.components.BlurredAlertDialog(
            onDismissRequest = { pendingRevoke = null },
            title = { Text("Завершить сеанс?", fontWeight = FontWeight.Bold) },
            text = { Text("Устройство «${sess.deviceName}» будет отключено от вашего аккаунта LorMusic.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingRevoke = null
                    scope.launch {
                        if (sess.isCurrent) {
                            LorAccountManager.logout(context)
                            onCurrentRevoked()
                        } else {
                            LorAccountManager.revokeSession(sessionId = sess.sessionId)
                            reload()
                        }
                    }
                }) { Text("Выйти", color = colors.error, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { pendingRevoke = null }) { Text("Отмена") } }
        )
    }

    if (confirmRevokeAll) {
        com.lormusic.app.ui.components.BlurredAlertDialog(
            onDismissRequest = { confirmRevokeAll = false },
            title = { Text("Завершить все другие сеансы?", fontWeight = FontWeight.Bold) },
            text = { Text("Все устройства, кроме текущего, будут отключены от аккаунта.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmRevokeAll = false
                    scope.launch {
                        LorAccountManager.revokeSession(allOthers = true)
                        reload()
                    }
                }) { Text("Завершить", color = colors.error, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { confirmRevokeAll = false }) { Text("Отмена") } }
        )
    }

    com.lormusic.app.ui.components.ModernGlassProviders {
    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .hazeSource(haze)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = statusTop + 72.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (loading) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (sessions.isEmpty()) {
                    Text(
                        "Нет активных устройств",
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 32.dp)
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            sessions.forEachIndexed { idx, sess ->
                                val fmtDate = remember(sess.lastActive) {
                                    if (sess.lastActive <= 0L) "" else java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
                                        .format(java.util.Date(sess.lastActive * 1000L))
                                }
                                val isDesktop = isDesktopDeviceName(sess.deviceName)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(if (sess.isCurrent) colors.primaryContainer else colors.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isDesktop) Icons.Filled.Laptop else Icons.Filled.Smartphone,
                                            contentDescription = null,
                                            tint = if (sess.isCurrent) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(sess.deviceName, fontWeight = FontWeight.SemiBold, color = colors.onSurface, maxLines = 1)
                                            if (sess.isCurrent) {
                                                Surface(shape = RoundedCornerShape(8.dp), color = colors.primaryContainer) {
                                                    Text(
                                                        "Это устройство",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (fmtDate.isNotBlank()) {
                                            Text("Активность: $fmtDate", fontSize = 12.sp, color = colors.onSurfaceVariant)
                                        }
                                    }
                                    TextButton(onClick = { pendingRevoke = sess }) {
                                        Text("Выйти", color = colors.error, fontSize = 13.sp)
                                    }
                                }
                                if (idx < sessions.lastIndex) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.25f), modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }

                    if (sessions.count { !it.isCurrent } > 0) {
                        FilledTonalButton(
                            onClick = { confirmRevokeAll = true },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.errorContainer.copy(alpha = 0.55f),
                                contentColor = colors.error
                            ),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Завершить все другие сеансы", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (enableBlur) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(statusTop + 88.dp)
                        .topBackdropBlur(haze, colors.background)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .liquidGlassBubble(CircleShape, haze, enableBlur, useLiquidGlass)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalMaterialArrows provides materialArrows) {
                        IosBackChevron(color = colors.onSurface)
                    }
                }
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .liquidGlassBubble(RoundedCornerShape(23.dp), haze, enableBlur, useLiquidGlass)
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Устройства", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .liquidGlassBubble(CircleShape, haze, enableBlur, useLiquidGlass)
                        .clip(CircleShape)
                        .clickable { showQrMenu = !showQrMenu },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.QrCode2, contentDescription = "QR-вход", tint = colors.onSurface)
                }
            }

            // Animated blurred QR menu (Scan QR / Show QR)
            AnimatedVisibility(
                visible = showQrMenu,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f, animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 62.dp, end = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(230.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .then(
                            if (enableBlur) {
                                Modifier.hazeEffect(
                                    state = haze,
                                    style = HazeStyle(
                                        backgroundColor = colors.surfaceContainerHigh,
                                        blurRadius = 26.dp,
                                        tint = HazeTint(colors.surfaceContainerHigh.copy(alpha = 0.72f))
                                    )
                                )
                            } else {
                                Modifier.background(colors.surfaceContainerHigh)
                            }
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showQrMenu = false
                                val opts = ScanOptions().apply {
                                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                                    setPrompt("Наведите камеру на QR-код LorMusic")
                                    setBeepEnabled(false)
                                    setOrientationLocked(false)
                                }
                                qrScanner.launch(opts)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        Text("Сканировать QR-код", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = colors.onSurface)
                    }
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.25f), modifier = Modifier.padding(horizontal = 14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showQrMenu = false
                                showQrCodeDialog = true
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.QrCode2, null, tint = colors.onSurface, modifier = Modifier.size(20.dp))
                        Text("Показать QR-код", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = colors.onSurface)
                    }
                }
            }
        }
    }
    }
}

@Composable
fun LorPublicProfileScreen(
    userId: String,
    enableBlur: Boolean = true,
    useLiquidGlass: Boolean = false,
    materialArrows: Boolean = false,
    currentPlayingSongId: String? = null,
    isCurrentlyPlaying: Boolean = false,
    onPlayFavTrack: (com.lormusic.app.data.LorFavTrack) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val haze = remember { HazeState() }
    var user by remember(userId) { mutableStateOf<com.lormusic.app.data.LorPublicUser?>(null) }
    var loading by remember(userId) { mutableStateOf(true) }
    LaunchedEffect(userId) {
        loading = true
        user = LorAccountManager.fetchPublicUser(userId)
        loading = false
    }

    com.lormusic.app.ui.components.ModernGlassProviders {
    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .hazeSource(haze)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = statusTop + 72.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (loading) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 64.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (user == null) {
                    Text(
                        "Профиль не найден",
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 48.dp)
                    )
                } else {
                    val u = user!!
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(bottom = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(132.dp)
                                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                                        .background(
                                            androidx.compose.ui.graphics.Brush.linearGradient(
                                                listOf(colors.primaryContainer.copy(alpha = 0.6f), colors.surfaceContainerHigh)
                                            )
                                        )
                                ) {
                                    if (u.bannerUrl.isNotBlank()) {
                                        LorBannerMediaView(
                                            bannerUrl = u.bannerUrl,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .size(92.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceContainerLow)
                                        .padding(4.dp)
                                ) {
                                    if (u.avatarUrl.isNotBlank()) {
                                        RemoteUrlImage(
                                            url = u.avatarUrl,
                                            contentDescription = u.displayName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    } else {
                                        IdenticonAvatar(identiconId = u.identiconId, size = 84.dp)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ColoredNicknameText(
                                    name = u.displayName,
                                    colorStart = u.nickColorStart,
                                    colorEnd = u.nickColorEnd,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (u.badges.isNotEmpty()) {
                                    LorUserBadgesRow(
                                        badges = u.badges,
                                        compact = true,
                                        centered = false,
                                        emblemSize = 20.dp
                                    )
                                }
                            }
                            if (u.username.isNotBlank()) {
                                Text("@${u.username}", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                            }
                            u.favTrack?.let { fav ->
                                Spacer(Modifier.height(14.dp))
                                ProfileFavTrackPill(
                                    track = fav,
                                    isPlaying = isCurrentlyPlaying && currentPlayingSongId == fav.id,
                                    onPlayClick = { onPlayFavTrack(fav) },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }

                    if (u.bio.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "О себе",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = u.bio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface
                                )
                            }
                        }
                    }

                    if (u.publicId > 0) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    cm.setPrimaryClip(android.content.ClipData.newPlainText("LorMusic ID", "#${u.publicId}"))
                                    android.widget.Toast.makeText(context, "ID #${u.publicId} скопирован", android.widget.Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Уникальный ID",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "#${u.publicId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface
                                    )
                                }
                                Icon(Icons.Filled.ContentCopy, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (enableBlur) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(statusTop + 88.dp)
                        .topBackdropBlur(haze, colors.background)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .liquidGlassBubble(CircleShape, haze, enableBlur, useLiquidGlass)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(LocalMaterialArrows provides materialArrows) {
                        IosBackChevron(color = colors.onSurface)
                    }
                }
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .liquidGlassBubble(RoundedCornerShape(23.dp), haze, enableBlur, useLiquidGlass)
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Профиль", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                }
                Spacer(Modifier.size(46.dp))
            }
        }
    }
    }
}
