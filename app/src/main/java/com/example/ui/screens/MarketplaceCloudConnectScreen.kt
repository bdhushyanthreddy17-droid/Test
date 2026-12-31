package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmerProfile
import com.example.data.remote.signInWithGoogleInteractive
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.IconBadge3D
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WarningSurface
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

/**
 * Shown ONLY when a user who logged in with Aadhaar + Mobile OTP opens the optional
 * multi-user Cloud Firestore Marketplace. Never shown during app startup login.
 */
@Composable
fun MarketplaceCloudConnectScreen(
    farmerProfile: FarmerProfile,
    auth: FirebaseAuth,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE7FCEF), Color(0xFFF0F8FF), Color(0xFFFFFAF0))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("marketplace_cloud_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PaddyGreenDark
                    )
                }
                Text(
                    text = "Farmer Marketplace • మార్కెట్",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PaddyGreenDark
                )
            }

            Card3D(
                containerColor = Color.White,
                rimColor = PaddyGreen.copy(alpha = 0.45f),
                cornerRadius = 24.dp,
                depth = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBadge3D(
                        icon = Icons.Rounded.CloudSync,
                        contentDescription = "Optional cloud sync",
                        colorStart = MonsoonBlue,
                        colorEnd = PaddyGreenDark,
                        size = 56.dp,
                        iconSize = 30.dp
                    )
                    Text(
                        text = "Optional Cloud Marketplace Sync",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Your Aadhaar + Mobile OTP login is active for Home, Crop Doctor, Bookings, Weather, Maps & Support. Connect Cloud Sync only if you want to buy or sell Paddy, Mirchi & Mango across multiple users.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (farmerProfile.isAadhaarVerified && farmerProfile.aadhaarLast4.length == 4) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LeafMintContainer,
                            border = BorderStroke(1.dp, PaddyGreen)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PaddyGreenDark, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Aadhaar Verified: ${farmerProfile.maskedAadhaar}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = OnLeafMint
                                )
                            }
                        }
                    }

                    if (errorMsg != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = WarningSurface,
                            border = BorderStroke(1.dp, WarningBorder)
                        ) {
                            Text(
                                text = errorMsg!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningCrimson,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button3D(
                        onClick = {
                            if (!isLoading) {
                                isLoading = true
                                errorMsg = null
                                scope.launch {
                                    val res = signInWithGoogleInteractive(context, auth)
                                    isLoading = false
                                    res.onFailure {
                                        errorMsg = it.message ?: "Could not connect cloud sync."
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        topColor = PaddyGreenLight,
                        gradientEndColor = PaddyGreen,
                        lipColor = PaddyGreenDark,
                        height = 52.dp,
                        testTag = "marketplace_connect_cloud_button",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Connecting...", color = Color.White, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Login, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Connect Cloud Marketplace", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MonsoonBlueDark)
                    ) {
                        Text("Back to Home • హోమ్‌కు వెళ్లండి", color = MonsoonBlueDark, fontFamily = TeluguFontFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
