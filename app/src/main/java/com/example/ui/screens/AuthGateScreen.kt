package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AadhaarAuthHelper
import com.example.data.local.RetrievePasswordOutcome
import com.example.data.local.SavedPasswordHelper
import com.example.data.model.OtpChallenge
import com.example.data.model.PendingAadhaarVerification
import com.example.ui.components.AadhaarVisualTransformation
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.FloatingGlowOrb
import com.example.ui.components.IconBadge3D
import com.example.ui.theme.BerryRose
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LotusIndigo
import com.example.ui.theme.LotusIndigoDark
import com.example.ui.theme.LotusIndigoLight
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.OnMonsoonBlueContainer
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WarningSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pure Aadhaar-linked mobile number + 6-digit OTP one-time login screen.
 * Saves a random session passkey (never raw Aadhaar or OTP) to Android Password Manager
 * so users stay logged in permanently and can sign back in with 1 tap after logging out.
 */
@Composable
fun AuthGateScreen(
    hasSavedPassword: Boolean = false,
    onSavePasswordHash: (mobile10: String, passwordHash: String) -> Unit = { _, _ -> },
    onLoginWithSavedPassword: (mobile10: String, password: String) -> String? = { _, _ -> null },
    onOtpLoginSuccess: (PendingAadhaarVerification) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var aadhaarInput by remember { mutableStateOf("") }
    var mobileInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var otpChallenge by remember { mutableStateOf<OtpChallenge?>(null) }
    var secondsLeft by remember(otpChallenge?.sessionId) { mutableIntStateOf(120) }
    var resendCount by remember { mutableIntStateOf(0) }
    var resendCooldownLeft by remember { mutableIntStateOf(0) }
    var isSavingPassword by remember { mutableStateOf(false) }
    var isRetrievingPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(otpChallenge?.sessionId) {
        otpInput = ""
        val active = otpChallenge
        if (active != null) {
            resendCooldownLeft = (AadhaarAuthHelper.OTP_RESEND_COOLDOWN_MS / 1000L).toInt()
            while (true) {
                val remaining = ((active.expiresAtEpochMs - System.currentTimeMillis()) / 1000L)
                    .toInt()
                    .coerceAtLeast(0)
                secondsLeft = remaining
                if (resendCooldownLeft > 0) resendCooldownLeft -= 1
                if (remaining <= 0 && resendCooldownLeft <= 0) break
                delay(1000)
            }
        } else {
            resendCooldownLeft = 0
        }
    }

    val verifyAndEnterApp: (String, OtpChallenge) -> Unit = { rawOtp, active ->
        if (!isSavingPassword) {
            val clean = AadhaarAuthHelper.sanitizeDigits(rawOtp, 6)
            when {
                clean.length != 6 ->
                    errorMessage = "Enter 6-digit OTP • 6 అంకెల OTP రాయండి"
                System.currentTimeMillis() > active.expiresAtEpochMs ->
                    errorMessage = "OTP expired. Tap Resend OTP."
                active.remainingAttempts <= 0 ->
                    errorMessage = "Too many wrong attempts. Tap Resend OTP."
                !AadhaarAuthHelper.verifyOtpConstantTime(clean, active.previewOtpCode) -> {
                    val left = (active.remainingAttempts - 1).coerceAtLeast(0)
                    otpChallenge = active.copy(remainingAttempts = left)
                    errorMessage = "Wrong OTP ($left tries left) • తప్పు OTP"
                }
                else -> {
                    val verified = PendingAadhaarVerification(
                        mobileNumber = mobileInput,
                        aadhaarLast4 = aadhaarInput.takeLast(4),
                        aadhaarHash = AadhaarAuthHelper.hashAadhaar(aadhaarInput),
                        maskedAadhaar = AadhaarAuthHelper.maskAadhaar(aadhaarInput),
                        maskedMobile = AadhaarAuthHelper.maskMobile(mobileInput)
                    )
                    // Immediately wipe raw sensitive digits from UI state
                    aadhaarInput = ""
                    mobileInput = ""
                    otpInput = ""
                    otpChallenge = null
                    errorMessage = null
                    isSavingPassword = true

                    scope.launch {
                        val sessionPassword = SavedPasswordHelper.generateSessionPassword()
                        val passwordHash = SavedPasswordHelper.hashPassword(sessionPassword)
                        onSavePasswordHash(verified.mobileNumber, passwordHash)
                        // Auto-save random session passkey to Android Password Manager
                        SavedPasswordHelper.saveToPasswordManager(
                            context = context,
                            mobile10 = verified.mobileNumber,
                            sessionPassword = sessionPassword
                        )
                        isSavingPassword = false
                        onOtpLoginSuccess(verified)
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE2FCEE),
                        Color(0xFFEEF7FF),
                        Color(0xFFFFF8E8)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Colorful 3D Brand Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = PaddyGreenDark.copy(alpha = 0.4f),
                        spotColor = LotusIndigo.copy(alpha = 0.4f)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                PaddyGreenDark,
                                PaddyGreen,
                                MonsoonBlue,
                                LotusIndigoDark
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                FloatingGlowOrb(HarvestGoldBright, 120.dp, Alignment.TopEnd, 28.dp, (-22).dp)
                FloatingGlowOrb(Color(0xFF6EE7B7), 100.dp, Alignment.BottomStart, (-22).dp, 26.dp)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconBadge3D(
                        icon = Icons.Rounded.Eco,
                        contentDescription = "Raithu Seva logo",
                        colorStart = HarvestGoldBright,
                        colorEnd = CoralAccent,
                        size = 58.dp,
                        iconSize = 32.dp,
                        shape = RoundedCornerShape(18.dp)
                    )
                    Text(
                        text = "Raithu Seva",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "ఆధార్ లింక్ మొబైల్ OTP లాగిన్ • Tirupati, AP",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TeluguFontFamily,
                            color = Color(0xFFE0F7EC),
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Aadhaar-Linked Mobile + OTP Only Sign-In Card
            Card3D(
                containerColor = Color.White,
                rimColor = PaddyGreen.copy(alpha = 0.45f),
                cornerRadius = 24.dp,
                depth = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge3D(
                            icon = if (otpChallenge != null) Icons.Rounded.VerifiedUser else Icons.Rounded.Badge,
                            contentDescription = "Aadhaar OTP Sign-In",
                            colorStart = if (otpChallenge != null) PaddyGreenLight else LotusIndigoLight,
                            colorEnd = if (otpChallenge != null) PaddyGreenDark else LotusIndigoDark,
                            size = 42.dp,
                            iconSize = 22.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aadhaar + Mobile OTP Login",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "ఆధార్ లింక్ మొబైల్ నంబర్‌తో మాత్రమే లాగిన్",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = TeluguFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Saving one-time login to Android Password Manager state
                    if (isSavingPassword) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = LeafMintContainer,
                            border = BorderStroke(1.dp, PaddyGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = PaddyGreenDark,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Saving one-time login to Passwords...",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = OnLeafMint
                                )
                            }
                        }
                    }

                    // Step 2: Active OTP Challenge — auto-verifies & logs straight into the app
                    AnimatedVisibility(visible = !isSavingPassword && otpChallenge != null) {
                        val active = otpChallenge
                        if (active != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MonsoonBlueContainer,
                                    border = BorderStroke(1.dp, MonsoonBlue.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Preview OTP (${active.maskedMobile})",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = OnMonsoonBlueContainer
                                            )
                                            Text(
                                                text = "Live UIDAI/SMS requires licensed gateway",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnMonsoonBlueContainer.copy(alpha = 0.8f)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MonsoonBlueDark
                                        ) {
                                            Text(
                                                text = active.previewOtpCode,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 3.sp
                                                ),
                                                color = Color.White,
                                                modifier = Modifier
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                                    .testTag("auth_preview_otp_badge")
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = {
                                        val clean = AadhaarAuthHelper.sanitizeDigits(it, 6)
                                        otpInput = clean
                                        errorMessage = null
                                        if (clean.length == 6) {
                                            verifyAndEnterApp(clean, active)
                                        }
                                    },
                                    label = { Text("Enter 6-Digit OTP • OTP నమోదు చేయండి") },
                                    placeholder = { Text("123456") },
                                    supportingText = {
                                        Text(
                                            text = "Opens the app directly once all 6 digits are entered",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Password, contentDescription = null, tint = LotusIndigo)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_otp_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (secondsLeft > 0) "Expires in ${secondsLeft}s" else "OTP Expired",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (secondsLeft > 15) PaddyGreenDark else BerryRose
                                    )
                                    TextButton(
                                        onClick = {
                                            if (resendCount >= AadhaarAuthHelper.MAX_RESENDS_PER_SESSION) {
                                                errorMessage = "Maximum OTP resend limit reached. Edit details to restart."
                                            } else if (resendCooldownLeft > 0) {
                                                errorMessage = "Wait ${resendCooldownLeft}s before requesting another OTP."
                                            } else {
                                                resendCount += 1
                                                otpChallenge = active.copy(
                                                    sessionId = AadhaarAuthHelper.newSessionId(),
                                                    previewOtpCode = AadhaarAuthHelper.generateOtpCode(),
                                                    expiresAtEpochMs = AadhaarAuthHelper.newExpiryEpochMs(),
                                                    remainingAttempts = 5
                                                )
                                                errorMessage = null
                                            }
                                        },
                                        enabled = resendCooldownLeft <= 0 && resendCount < AadhaarAuthHelper.MAX_RESENDS_PER_SESSION,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = if (resendCooldownLeft > 0) Color.Gray else MonsoonBlueDark, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (resendCooldownLeft > 0) "Resend (${resendCooldownLeft}s)" else "Resend OTP",
                                            color = if (resendCooldownLeft > 0) Color.Gray else MonsoonBlueDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Button3D(
                                    onClick = { verifyAndEnterApp(otpInput, active) },
                                    topColor = PaddyGreenLight,
                                    gradientEndColor = PaddyGreen,
                                    lipColor = PaddyGreenDark,
                                    height = 52.dp,
                                    testTag = "auth_verify_otp_button",
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Verify OTP & Open App • లాగిన్ చేయండి",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = TeluguFontFamily,
                                        maxLines = 1
                                    )
                                }

                                TextButton(
                                    onClick = { otpChallenge = null; errorMessage = null },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Edit Aadhaar / Mobile • వివరాలు మార్చండి", color = LotusIndigoDark, fontFamily = TeluguFontFamily)
                                }
                            }
                        }
                    }

                    // Step 1: Enter Aadhaar + Linked Mobile
                    if (!isSavingPassword && otpChallenge == null) {
                        OutlinedTextField(
                            value = aadhaarInput,
                            onValueChange = {
                                aadhaarInput = AadhaarAuthHelper.sanitizeDigits(it, 12)
                                errorMessage = null
                            },
                            visualTransformation = remember { AadhaarVisualTransformation() },
                            label = { Text("Aadhaar Number • ఆధార్ నంబర్") },
                            placeholder = { Text("XXXX XXXX XXXX") },
                            supportingText = {
                                Text(
                                    "One-time login: masked XXXX-XXXX-${aadhaarInput.takeLast(4).padStart(4, 'X')} & passkey auto-saved",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Badge, contentDescription = null, tint = LotusIndigo)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_aadhaar_input")
                        )

                        OutlinedTextField(
                            value = mobileInput,
                            onValueChange = {
                                mobileInput = AadhaarAuthHelper.sanitizeDigits(it, 10)
                                errorMessage = null
                            },
                            label = { Text("Aadhaar-Linked Mobile • లింక్ మొబైల్") },
                            placeholder = { Text("10-digit mobile number") },
                            prefix = { Text("+91 ") },
                            leadingIcon = {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = PaddyGreen)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_mobile_input")
                        )

                        Button3D(
                            onClick = {
                                val aadhaarErr = AadhaarAuthHelper.validateAadhaar(aadhaarInput)
                                val mobileErr = AadhaarAuthHelper.validateMobile(mobileInput)
                                when {
                                    aadhaarErr != null -> errorMessage = aadhaarErr
                                    mobileErr != null -> errorMessage = mobileErr
                                    else -> {
                                        errorMessage = null
                                        resendCount = 0
                                        otpChallenge = OtpChallenge(
                                            sessionId = AadhaarAuthHelper.newSessionId(),
                                            isRegisterFlow = false,
                                            maskedAadhaar = AadhaarAuthHelper.maskAadhaar(aadhaarInput),
                                            maskedMobile = AadhaarAuthHelper.maskMobile(mobileInput),
                                            previewOtpCode = AadhaarAuthHelper.generateOtpCode(),
                                            expiresAtEpochMs = AadhaarAuthHelper.newExpiryEpochMs()
                                        )
                                    }
                                }
                            },
                            topColor = LotusIndigoLight,
                            gradientEndColor = LotusIndigo,
                            lipColor = LotusIndigoDark,
                            height = 52.dp,
                            testTag = "auth_send_otp_button",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Send OTP to Linked Mobile • OTP పంపండి",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = TeluguFontFamily,
                                maxLines = 1
                            )
                        }

                        if (hasSavedPassword) {
                            HorizontalDivider(color = Color(0xFFE3EFE8))
                            OutlinedButton(
                                onClick = {
                                    if (!isRetrievingPassword) {
                                        isRetrievingPassword = true
                                        errorMessage = null
                                        scope.launch {
                                            when (val outcome = SavedPasswordHelper.retrieveFromPasswordManager(context)) {
                                                is RetrievePasswordOutcome.Found -> {
                                                    val err = onLoginWithSavedPassword(outcome.mobile10, outcome.password)
                                                    if (err != null) errorMessage = err
                                                }
                                                is RetrievePasswordOutcome.NoneFound ->
                                                    errorMessage = "No saved password found in device Passwords. Please use OTP login."
                                                is RetrievePasswordOutcome.Error ->
                                                    errorMessage = outcome.message
                                                RetrievePasswordOutcome.Cancelled -> Unit
                                            }
                                            isRetrievingPassword = false
                                        }
                                    }
                                },
                                enabled = !isRetrievingPassword,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("auth_saved_password_login_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, PaddyGreen)
                            ) {
                                if (isRetrievingPassword) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = PaddyGreenDark)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Opening Passwords...", color = PaddyGreenDark, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Rounded.Key, contentDescription = null, tint = PaddyGreenDark, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Use Saved Password • సేవ్ పాస్‌వర్డ్",
                                        color = PaddyGreenDark,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = TeluguFontFamily,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = WarningSurface,
                            border = BorderStroke(1.dp, WarningBorder)
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = WarningCrimson,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Privacy & Honest Preview OTP Badge
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MonsoonBlueContainer,
                border = BorderStroke(1.dp, MonsoonBlue.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = MonsoonBlueDark, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "One-time login: once verified, you stay signed in automatically across app restarts. A random session passkey (never your raw Aadhaar or OTP) is saved to device Passwords for 1-tap return login.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnMonsoonBlueContainer
                    )
                }
            }

            // Crop pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuthCropPill("Paddy • వరి", LeafMintContainer, OnLeafMint)
                AuthCropPill("Mirchi • మిర్చి", WarningSurface, WarningCrimson)
                AuthCropPill("Mango • మామిడి", HarvestGoldContainer, OnHarvestGoldContainer)
            }
        }
    }
}

@Composable
private fun AuthCropPill(label: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = TeluguFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
