package com.aetherscreen.mobile.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aetherscreen.core.model.MascotState

@Composable
fun AetherMascot(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    state: MascotState = MascotState.IDLE
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aether_pulse")
    
    // Breathing/Pulsing body animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "body_pulse"
    )

    // Ethereal glow intensity
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    // Blinking animation
    val blinkTransition = rememberInfiniteTransition(label = "aether_blink")
    val eyeScale by blinkTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                1.0f at 0
                1.0f at 3800
                0.1f at 3900
                1.0f at 4000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "eye_blink"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(size.toPx() / 2, size.toPx() / 2)
        val radius = (size.toPx() / 2) * pulseScale

        val primaryColor = if (state == MascotState.ALERT) Color(0xFFFF8B8B) else Color(0xFF8B5CF6)
        val secondaryColor = if (state == MascotState.ALERT) Color(0xFFF25C5C) else Color(0xFFD946EF)

        // 1. Draw Ethereal Outer Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = glowAlpha),
                    secondaryColor.copy(alpha = 0.0f)
                ),
                center = center,
                radius = radius * 1.5f
            ),
            radius = radius * 1.5f,
            center = center
        )

        // 2. Draw Main Nebula Body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor,
                    secondaryColor.copy(alpha = 0.5f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // 3. Draw Eyes based on state
        drawEyes(center, radius, eyeScale, state)
    }
}

private fun DrawScope.drawEyes(center: Offset, bodyRadius: Float, blinkScale: Float, state: MascotState) {
    val eyeWidth = bodyRadius * 0.15f
    val eyeHeight = when(state) {
        MascotState.SLEEPY -> bodyRadius * 0.05f
        MascotState.HAPPY -> bodyRadius * 0.15f
        MascotState.ALERT -> bodyRadius * 0.25f
        else -> bodyRadius * 0.2f
    } * (if (state == MascotState.ALERT) 1.0f else blinkScale) // Don't blink if alert
    
    val eyeOffset = bodyRadius * 0.25f
    
    // Left Eye
    drawOval(
        color = Color.White,
        topLeft = Offset(center.x - eyeOffset - eyeWidth/2, center.y - eyeHeight/2),
        size = androidx.compose.ui.geometry.Size(eyeWidth, eyeHeight)
    )
    
    // Right Eye
    drawOval(
        color = Color.White,
        topLeft = Offset(center.x + eyeOffset - eyeWidth/2, center.y - eyeHeight/2),
        size = androidx.compose.ui.geometry.Size(eyeWidth, eyeHeight)
    )
}
