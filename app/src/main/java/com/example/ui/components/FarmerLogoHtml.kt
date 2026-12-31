package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.view.View
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralDark
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldDark
import com.example.ui.theme.HarvestGoldSoft
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.MonsoonBlueSoft
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.TeluguFontFamily

private const val FARMER_LOGO_ASSET = "farmer_logo.html"

@Composable
fun FarmerLogoHtmlBadge(
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val htmlContent = remember(context, isPreview) {
        if (isPreview) {
            null
        } else {
            runCatching {
                context.assets.open(FARMER_LOGO_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }.getOrNull()
        }
    }
    val previewPainter = if (isPreview || htmlContent == null) {
        painterResource(R.drawable.img_farmer_logo_1798643044426)
    } else {
        null
    }

    val containerModifier = modifier
        .size(size)
        .shadow(
            elevation = 6.dp,
            shape = CircleShape,
            ambientColor = HarvestGoldDark,
            spotColor = CoralDark
        )
        .clip(CircleShape)
        .background(
            Brush.linearGradient(
                colors = listOf(HarvestGoldBright, CoralAccent)
            )
        )
        .padding(3.dp)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .semantics {
            contentDescription = "Raithu Seva logo with farmer wearing towel on head ploughing green farmland with bullocks"
            if (onClick != null) role = Role.Button
        }
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        if (isPreview || htmlContent == null) {
            AsyncImage(
                model = R.drawable.img_farmer_logo_1798643044426,
                contentDescription = "Raithu Seva logo with farmer wearing head towel ploughing farmland with bullocks",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.White)
                    .graphicsLayer {
                        scaleX = 1.14f
                        scaleY = 1.14f
                    }
            )
        } else {
            FarmerLogoHtmlWebView(
                html = htmlContent,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun FarmerLogoHtmlWebView(
    html: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = View.OVER_SCROLL_NEVER
                isClickable = false
                isFocusable = false
                isLongClickable = false
                setOnTouchListener { _, _ -> false }
                settings.apply {
                    javaScriptEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    domStorageEnabled = false
                    builtInZoomControls = false
                    displayZoomControls = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                }
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        }
    )
}

@Composable
fun FarmerLogoPreviewDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(LeafMintSoft, MonsoonBlueSoft, HarvestGoldSoft)
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Raithu Seva • రైతు సేవ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PaddyGreenDark,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("close_logo_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close logo preview",
                            tint = OnLeafMint
                        )
                    }
                }

                FarmerLogoHtmlBadge(
                    size = 216.dp,
                    testTag = "expanded_farmer_html_logo"
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Farmer with head towel ploughing green agricultural land with bullocks",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = OnLeafMint,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "తలపాగాతో రైతు ఎద్దులతో పొలం దున్నడం",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PaddyGreenDark,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
