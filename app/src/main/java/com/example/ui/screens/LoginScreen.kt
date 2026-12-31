package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AadhaarAuthHelper
import com.example.data.model.FarmerProfile
import com.example.data.model.OtpChallenge
import com.example.ui.components.AadhaarVisualTransformation
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.FloatingGlowOrb
import com.example.ui.components.IconBadge3D
import com.example.ui.components.rememberAutoDetectLocationAction
import com.example.ui.theme.BerryRose
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDark
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.LotusIndigo
import com.example.ui.theme.LotusIndigoContainer
import com.example.ui.theme.LotusIndigoDark
import com.example.ui.theme.LotusIndigoLight
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.OnLotusIndigoContainer
import com.example.ui.theme.OnMonsoonBlueContainer
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    currentProfile: FarmerProfile,
    otpChallenge: OtpChallenge?,
    isFetchingLocation: Boolean = false,
    onAutoDetectVillage: ((String) -> Unit) -> Unit = {},
    onSendLoginOtp: (aadhaar: String, mobile: String) -> String?,
    onSendRegisterOtp: (name: String, aadhaar: String, mobile: String, village: String) -> String?,
    onVerifyOtp: (otp: String) -> String?,
    onResendOtp: () -> String?,
    onCancelOtp: () -> Unit,
    onSignOut: () -> Unit,
    onOpenSupport: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRegisterTab by remember { mutableStateOf(!currentProfile.isSignedIn) }
    var loginAadhaar by remember { mutableStateOf("") }
    var loginMobile by remember(currentProfile) { mutableStateOf(currentProfile.mobileNumber) }

    var regName by remember(currentProfile) { mutableStateOf(currentProfile.fullName) }
    var regAadhaar by remember { mutableStateOf("") }
    var regMobile by remember(currentProfile) { mutableStateOf(currentProfile.mobileNumber) }
    var regVillage by remember(currentProfile) {
        mutableStateOf(currentProfile.village.ifBlank { "Tirupati, Andhra Pradesh" })
    }
    var otpInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var secondsLeft by remember(otpChallenge?.sessionId) { mutableIntStateOf(120) }
    var resendCooldownLeft by remember { mutableIntStateOf(0) }

    LaunchedEffect(otpChallenge?.sessionId) {
        otpInput = ""
        if (otpChallenge != null) {
            resendCooldownLeft = (AadhaarAuthHelper.OTP_RESEND_COOLDOWN_MS / 1000L).toInt()
            while (true) {
                val remaining = ((otpChallenge.expiresAtEpochMs - System.currentTimeMillis()) / 1000L)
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

    val autoDetectVillage = rememberAutoDetectLocationAction {
        onAutoDetectVillage { detected ->
            regVillage = detected
            errorMsg = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFEEF2FF), Color(0xFFF2FBF6), Color(0xFFFFFBF0))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Colorful 3D Multi-Hue Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .shadow(10.dp, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LotusIndigoDark, LotusIndigo, PaddyGreen)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                FloatingGlowOrb(
                    color = HarvestGoldBright,
                    size = 130.dp,
                    alignment = Alignment.TopEnd,
                    offsetX = 32.dp,
                    offsetY = (-24).dp
                )
                FloatingGlowOrb(
                    color = PaddyGreenLight,
                    size = 110.dp,
                    alignment = Alignment.BottomStart,
                    offsetX = (-26).dp,
                    offsetY = 30.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge3D(
                                icon = Icons.Rounded.Eco,
                                contentDescription = "Raithu Seva",
                                colorStart = HarvestGoldBright,
                                colorEnd = CoralAccent,
                                size = 46.dp,
                                iconSize = 26.dp,
                                shape = RoundedCornerShape(15.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Raithu Seva",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "ఆధార్ + మొబైల్ OTP • Secure Sign-In",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        color = Color(0xFFE0E7FF)
                                    )
                                )
                            }
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("login_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close login",
                                tint = Color.White
                            )
                        }
                    }

                    Text(
                        text = if (currentProfile.isSignedIn) {
                            "Signed in as ${currentProfile.fullName.ifBlank { currentProfile.maskedMobile }}"
                        } else {
                            "Link Aadhaar & Verify Mobile OTP"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "ఆధార్ నంబర్‌కు లింక్ అయిన మొబైల్ నంబర్‌కు OTP ద్వారా సురక్షితంగా లాగిన్ లేదా నమోదు అవ్వండి.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TeluguFontFamily,
                            color = Color(0xFFEEF2FF)
                        )
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (currentProfile.isSignedIn) {
                    Card3D(
                        containerColor = LeafMintContainer,
                        rimColor = PaddyGreen.copy(alpha = 0.45f),
                        cornerRadius = 18.dp,
                        depth = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconBadge3D(
                                icon = Icons.Rounded.VerifiedUser,
                                contentDescription = "Aadhaar verified",
                                colorStart = PaddyGreenLight,
                                colorEnd = PaddyGreenDark,
                                size = 40.dp,
                                iconSize = 22.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${currentProfile.fullName} • ${currentProfile.village.ifBlank { "Tirupati, Andhra Pradesh" }}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = OnLeafMint
                                )
                                Text(
                                    text = "Aadhaar: ${currentProfile.maskedAadhaar} • +91 ${currentProfile.mobileNumber}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = OnLeafMint.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "One-Time Login Active • Auto-saved to Passwords",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = PaddyGreenDark
                                )
                            }
                        }
                    }
                }

                // Segmented 3D Login / Register Tabs
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE0E7FF),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ModeTabButton3D(
                            label = "Login • లాగిన్",
                            selected = !isRegisterTab,
                            activeColor = LotusIndigo,
                            activeLip = LotusIndigoDark,
                            testTag = "auth_tab_login",
                            onClick = {
                                isRegisterTab = false
                                errorMsg = null
                                onCancelOtp()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ModeTabButton3D(
                            label = "Register • నమోదు",
                            selected = isRegisterTab,
                            activeColor = PaddyGreen,
                            activeLip = PaddyGreenDark,
                            testTag = "auth_tab_register",
                            onClick = {
                                isRegisterTab = true
                                errorMsg = null
                                onCancelOtp()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Main 3D Form Card
                Card3D(
                    containerColor = Color.White,
                    rimColor = if (isRegisterTab) Color(0xFFA7DFBE) else Color(0xFFC0C7F7),
                    cornerRadius = 24.dp,
                    depth = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Step 2: Active OTP Verification Panel
                        AnimatedVisibility(visible = otpChallenge != null) {
                            if (otpChallenge != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconBadge3D(
                                            icon = Icons.Rounded.Password,
                                            contentDescription = null,
                                            colorStart = MonsoonBlue,
                                            colorEnd = LotusIndigo,
                                            size = 38.dp,
                                            iconSize = 20.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Enter 6-Digit OTP • OTP నమోదు చేయండి",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = TeluguFontFamily,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Aadhaar ${otpChallenge.maskedAadhaar} → ${otpChallenge.maskedMobile}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // Preview OTP Card (honest demo/test helper until live UIDAI SMS gateway is attached)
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
                                                    text = "Preview OTP (for testing)",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = OnMonsoonBlueContainer
                                                )
                                                Text(
                                                    text = "Live UIDAI SMS requires licensed gateway",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnMonsoonBlueContainer.copy(alpha = 0.8f)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MonsoonBlueDark
                                            ) {
                                                Text(
                                                    text = otpChallenge.previewOtpCode,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        letterSpacing = 3.sp
                                                    ),
                                                    color = Color.White,
                                                    modifier = Modifier
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                        .testTag("preview_otp_code_badge")
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = otpInput,
                                        onValueChange = {
                                            val clean = AadhaarAuthHelper.sanitizeDigits(it, 6)
                                            otpInput = clean
                                            errorMsg = null
                                            if (clean.length == 6) {
                                                val err = onVerifyOtp(clean)
                                                errorMsg = err
                                                if (err == null) {
                                                    loginAadhaar = ""
                                                    regAadhaar = ""
                                                    otpInput = ""
                                                }
                                            }
                                        },
                                        label = { Text("6-Digit OTP • 6 అంకెల OTP") },
                                        placeholder = { Text("123456") },
                                        supportingText = {
                                            Text(
                                                text = "Logs in automatically once 6 digits are entered",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Security, contentDescription = null, tint = LotusIndigo)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("otp_code_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (secondsLeft > 0) {
                                                "Expires in ${secondsLeft}s • ${secondsLeft} సెకన్లు"
                                            } else {
                                                "OTP Expired • గడువు ముగిసింది"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = TeluguFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (secondsLeft > 15) PaddyGreenDark else BerryRose
                                        )
                                        TextButton(
                                            onClick = {
                                                errorMsg = onResendOtp()
                                                if (errorMsg == null) otpInput = ""
                                            },
                                            enabled = resendCooldownLeft <= 0,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("otp_resend_button")
                                        ) {
                                            Icon(
                                                Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                tint = if (resendCooldownLeft > 0) Color.Gray else MonsoonBlueDark,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (resendCooldownLeft > 0) "Resend (${resendCooldownLeft}s)" else "Resend OTP",
                                                color = if (resendCooldownLeft > 0) Color.Gray else MonsoonBlueDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (errorMsg != null) {
                                        Text(
                                            text = errorMsg!!,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = TeluguFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = WarningCrimson
                                        )
                                    }

                                    Button3D(
                                        onClick = {
                                            val err = onVerifyOtp(otpInput)
                                            errorMsg = err
                                            if (err == null) {
                                                loginAadhaar = ""
                                                regAadhaar = ""
                                                otpInput = ""
                                            }
                                        },
                                        topColor = PaddyGreenLight,
                                        gradientEndColor = PaddyGreen,
                                        lipColor = PaddyGreenDark,
                                        height = 52.dp,
                                        testTag = "otp_verify_submit_button",
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (otpChallenge.isRegisterFlow) {
                                                "Verify OTP & Register • నమోదు పూర్తి చేయండి"
                                            } else {
                                                "Verify OTP & Login • లాగిన్ చేయండి"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = TeluguFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            ),
                                            maxLines = 1
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            onCancelOtp()
                                            errorMsg = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("otp_change_details_button")
                                    ) {
                                        Text(
                                            "Edit Aadhaar / Mobile • వివరాలు మార్చండి",
                                            fontFamily = TeluguFontFamily,
                                            color = LotusIndigoDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Step 1: Login / Register Form (when no OTP challenge is active)
                        if (otpChallenge == null && !isRegisterTab) {
                            Text(
                                text = "Aadhaar OTP Login • ఆధార్ లాగిన్",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = LotusIndigoDark
                            )
                            Text(
                                text = "Enter your registered Aadhaar number and linked mobile number to receive an OTP.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = loginAadhaar,
                                onValueChange = {
                                    loginAadhaar = AadhaarAuthHelper.sanitizeDigits(it, 12)
                                    errorMsg = null
                                },
                                visualTransformation = remember { AadhaarVisualTransformation() },
                                label = { Text("Aadhaar Number • ఆధార్ నంబర్") },
                                placeholder = { Text("XXXX XXXX XXXX") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = LotusIndigo)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_aadhaar_input")
                            )

                            OutlinedTextField(
                                value = loginMobile,
                                onValueChange = {
                                    loginMobile = AadhaarAuthHelper.sanitizeDigits(it, 10)
                                    errorMsg = null
                                },
                                label = { Text("Aadhaar-Linked Mobile • లింక్ మొబైల్") },
                                placeholder = { Text("10-digit number") },
                                prefix = { Text("+91 ") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = LotusIndigo)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_mobile_input")
                            )

                            if (errorMsg != null) {
                                Text(
                                    text = errorMsg!!,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = WarningCrimson
                                )
                            }

                            Button3D(
                                onClick = {
                                    errorMsg = onSendLoginOtp(loginAadhaar, loginMobile)
                                },
                                topColor = LotusIndigoLight,
                                gradientEndColor = LotusIndigo,
                                lipColor = LotusIndigoDark,
                                height = 52.dp,
                                testTag = "login_send_otp_button",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Send OTP • OTP పంపండి",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                )
                            }

                            TextButton(
                                onClick = { isRegisterTab = true; errorMsg = null },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "New farmer? Link Aadhaar & Register • కొత్తగా నమోదు చేసుకోండి",
                                    fontFamily = TeluguFontFamily,
                                    color = PaddyGreenDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else if (otpChallenge == null && isRegisterTab) {
                            Text(
                                text = "Register with Aadhaar & Mobile • కొత్త నమోదు",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = PaddyGreenDark
                            )

                            OutlinedTextField(
                                value = regName,
                                onValueChange = { regName = it; errorMsg = null },
                                label = { Text("Full Name • రైతు పేరు") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = PaddyGreen)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_name_input")
                            )

                            OutlinedTextField(
                                value = regAadhaar,
                                onValueChange = {
                                    regAadhaar = AadhaarAuthHelper.sanitizeDigits(it, 12)
                                    errorMsg = null
                                },
                                visualTransformation = remember { AadhaarVisualTransformation() },
                                label = { Text("Aadhaar Card Number • ఆధార్ కార్డు నంబర్") },
                                placeholder = { Text("XXXX XXXX XXXX") },
                                supportingText = {
                                    Text(
                                        text = "Protected: only masked XXXX-XXXX-${regAadhaar.takeLast(4).padStart(4, 'X')} & hash are saved",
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
                                    .testTag("register_aadhaar_input")
                            )

                            OutlinedTextField(
                                value = regMobile,
                                onValueChange = {
                                    regMobile = AadhaarAuthHelper.sanitizeDigits(it, 10)
                                    errorMsg = null
                                },
                                label = { Text("Aadhaar-Linked Mobile • ఆధార్ లింక్ మొబైల్") },
                                placeholder = { Text("10-digit mobile for OTP") },
                                prefix = { Text("+91 ") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = PaddyGreen)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_mobile_input")
                            )

                            OutlinedTextField(
                                value = regVillage,
                                onValueChange = { regVillage = it; errorMsg = null },
                                label = { Text("Village • గ్రామం") },
                                placeholder = { Text("Tirupati, Andhra Pradesh") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CoralAccent)
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = autoDetectVillage,
                                        modifier = Modifier.testTag("register_auto_detect_location_button")
                                    ) {
                                        if (isFetchingLocation) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = PaddyGreen,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.MyLocation,
                                                contentDescription = "Auto-detect village",
                                                tint = MonsoonBlue
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_village_input")
                            )

                            if (errorMsg != null) {
                                Text(
                                    text = errorMsg!!,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = WarningCrimson
                                )
                            }

                            Button3D(
                                onClick = {
                                    errorMsg = onSendRegisterOtp(
                                        regName.trim(),
                                        regAadhaar,
                                        regMobile,
                                        regVillage.trim()
                                    )
                                },
                                topColor = PaddyGreenLight,
                                gradientEndColor = PaddyGreen,
                                lipColor = PaddyGreenDark,
                                height = 52.dp,
                                testTag = "register_send_otp_button",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Send OTP to Linked Mobile • OTP పంపండి",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        if (currentProfile.isSignedIn) {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("login_signout_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BerryRose.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Logout,
                                    contentDescription = null,
                                    tint = BerryRose,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log Out • లాగ్ అవుట్", color = BerryRose, fontFamily = TeluguFontFamily)
                            }
                        }
                    }
                }

                // Customer Support 3D Card
                Card3D(
                    containerColor = LotusIndigoContainer,
                    rimColor = LotusIndigoLight.copy(alpha = 0.5f),
                    cornerRadius = 18.dp,
                    depth = 4.dp,
                    testTag = "login_customer_support_button",
                    onClick = onOpenSupport
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge3D(
                            icon = Icons.Rounded.SupportAgent,
                            contentDescription = "Customer Support",
                            colorStart = LotusIndigoLight,
                            colorEnd = LotusIndigoDark,
                            size = 40.dp,
                            iconSize = 22.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Need Help? Customer Support",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = OnLotusIndigoContainer
                            )
                            Text(
                                text = "సహాయం కావాలా? కస్టమర్ సపోర్ట్ సంప్రదించండి",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                                color = OnLotusIndigoContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Honest Notice for Live UIDAI Aadhaar OTP & Cloud Backend
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = HarvestGoldContainer,
                    border = BorderStroke(1.dp, CoralAccent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Aadhaar OTP & backend notice",
                            tint = CoralDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Aadhaar OTP Privacy & Backend Notice",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = OnHarvestGoldContainer
                            )
                            Text(
                                text = "Raw 12-digit Aadhaar numbers and OTP codes are never stored—only a SHA-256 hash and last 4 digits are saved to your device and private Cloud Firestore login history protected by firewall rules. Preview OTP codes verify the flow until a licensed UIDAI e-KYC SMS gateway is connected.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnHarvestGoldContainer.copy(alpha = 0.92f)
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_skip_guest_button")
                ) {
                    Text(
                        text = if (currentProfile.isSignedIn) {
                            "Back to Home • హోమ్‌కు వెళ్లండి"
                        } else {
                            "Skip for now (Continue as Guest) • లాగిన్ లేకుండా వాడండి"
                        },
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PaddyGreenDark,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeTabButton3D(
    label: String,
    selected: Boolean,
    activeColor: Color,
    activeLip: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button3D(
            onClick = onClick,
            topColor = activeColor,
            gradientEndColor = activeColor,
            lipColor = activeLip,
            cornerRadius = 14.dp,
            depth = 3.dp,
            height = 48.dp,
            testTag = testTag,
            modifier = modifier
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    } else {
        Surface(
            modifier = modifier
                .height(51.dp)
                .testTag(testTag)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = OnLotusIndigoContainer.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
        }
    }
}
