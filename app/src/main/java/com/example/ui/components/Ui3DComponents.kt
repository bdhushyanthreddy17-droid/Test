package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Tactile 3D perspective card with an extruded colored bottom rim, specular top sheen,
 * elevated drop shadow, and spring tilt animation on press.
 */
@Composable
fun Card3D(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    rimColor: Color = Color(0xFFB3DBC4),
    cornerRadius: Dp = 22.dp,
    depth: Dp = 5.dp,
    tiltDegrees: Float = 5.5f,
    testTag: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed && onClick != null) (depth - 1.5.dp).coerceAtLeast(0.dp) else 0.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "card3d_press_y"
    )
    val rotX by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) tiltDegrees else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "card3d_rot_x"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "card3d_scale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = baseModifier
            .graphicsLayer {
                rotationX = rotX
                scaleX = scale
                scaleY = scale
                cameraDistance = 12f * density
            }
            .padding(bottom = depth)
    ) {
        // Bottom 3D extruded lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = depth)
                .shadow(
                    elevation = if (isPressed && onClick != null) 2.dp else 8.dp,
                    shape = shape,
                    ambientColor = rimColor.copy(alpha = 0.55f),
                    spotColor = rimColor.copy(alpha = 0.7f)
                )
                .clip(shape)
                .background(rimColor)
        )

        // Elevated top face
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffsetY)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                ),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.75f))
        ) {
            Box {
                Column(modifier = Modifier.fillMaxWidth(), content = content)
                // Subtle glossy specular top edge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.1f),
                                    Color.White.copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.1f)
                                )
                            )
                        )
                )
            }
        }
    }
}

/**
 * Pushable 3D button with a darker extruded lip and physical downward press travel.
 * Always meets or exceeds the 48.dp minimum touch target.
 */
@Composable
fun Button3D(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color,
    gradientEndColor: Color = topColor,
    lipColor: Color,
    cornerRadius: Dp = 14.dp,
    depth: Dp = 4.dp,
    height: Dp = 50.dp,
    enabled: Boolean = true,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) depth else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 550f),
        label = "btn3d_press"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val activeTop = if (enabled) topColor else Color(0xFFB6C2BB)
    val activeEnd = if (enabled) gradientEndColor else Color(0xFF9EACA4)
    val activeLip = if (enabled) lipColor else Color(0xFF7D8C83)

    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = taggedModifier
            .height(height.coerceAtLeast(48.dp) + depth)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // Extruded base
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.coerceAtLeast(48.dp))
                .offset(y = depth)
                .shadow(
                    elevation = if (isPressed || !enabled) 1.dp else 5.dp,
                    shape = shape,
                    ambientColor = activeLip.copy(alpha = 0.5f),
                    spotColor = activeLip.copy(alpha = 0.6f)
                )
                .clip(shape)
                .background(activeLip)
        )
        // Top glossy face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height.coerceAtLeast(48.dp))
                .offset(y = pressOffset)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(activeTop, activeEnd))),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .align(Alignment.TopCenter)
                    .background(Color.White.copy(alpha = 0.35f))
            )
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

/**
 * Glossy 3D icon badge with diagonal gradient, subtle bottom lip, and top specular highlight.
 */
@Composable
fun IconBadge3D(
    icon: ImageVector,
    contentDescription: String?,
    colorStart: Color,
    colorEnd: Color,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    shape: Shape = RoundedCornerShape(14.dp),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = colorEnd.copy(alpha = 0.55f),
                spotColor = colorEnd.copy(alpha = 0.65f)
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(colorStart, colorEnd))),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top arc reflection
        Box(
            modifier = Modifier
                .size(width = size * 0.78f, height = size * 0.35f)
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f))
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Subtle decorative translucent orb for 3D depth inside colorful headers.
 */
@Composable
fun BoxScope.FloatingGlowOrb(
    color: Color,
    size: Dp,
    alignment: Alignment,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 0.dp
) {
    Box(
        modifier = Modifier
            .align(alignment)
            .offset(x = offsetX, y = offsetY)
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(color.copy(alpha = 0.42f), color.copy(alpha = 0.0f))
                )
            )
    )
}
