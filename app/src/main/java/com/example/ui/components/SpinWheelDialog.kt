package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PlayGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SpinWheelDialog(
    onDismiss: () -> Unit,
    onSpinComplete: (coinsWon: Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonCoinsResult by remember { mutableStateOf<Int?>(null) }

    val segments = listOf(20, 50, 100, 30, 200, 50, 150, 300)
    val colors = listOf(
        Color(0xFFFFB300), Color(0xFF1E88E5), Color(0xFFE53935), Color(0xFF43A047),
        Color(0xFF8E24AA), Color(0xFFFB8C00), Color(0xFF00ACC1), Color(0xFFD81B60)
    )

    Dialog(onDismissRequest = { if (!isSpinning) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("spin_wheel_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Spin & Win Wheel",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Spin to win free bonus coins!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = { if (!isSpinning) onDismiss() },
                        enabled = !isSpinning
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(260.dp)
                ) {
                    // Wheel Canvas
                    Canvas(
                        modifier = Modifier
                            .size(250.dp)
                            .rotate(rotation.value)
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val radius = canvasWidth / 2f
                        val center = Offset(radius, radius)
                        val anglePerSegment = 360f / segments.size

                        for (i in segments.indices) {
                            val startAngle = i * anglePerSegment
                            drawArc(
                                color = colors[i % colors.size],
                                startAngle = startAngle,
                                sweepAngle = anglePerSegment,
                                useCenter = true,
                                size = Size(canvasWidth, canvasHeight)
                            )

                            drawArc(
                                color = Color.White.copy(alpha = 0.3f),
                                startAngle = startAngle,
                                sweepAngle = anglePerSegment,
                                useCenter = true,
                                style = Stroke(width = 2.dp.toPx()),
                                size = Size(canvasWidth, canvasHeight)
                            )
                        }

                        // Outer rim
                        drawCircle(
                            color = GoldPrimary,
                            radius = radius,
                            style = Stroke(width = 8.dp.toPx())
                        )
                    }

                    // Center Pin
                    Surface(
                        shape = CircleShape,
                        color = GoldDark,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Top Pointer needle
                    Canvas(
                        modifier = Modifier
                            .size(32.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        val path = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path, color = Color.White)
                        drawPath(path, color = GoldPrimary, style = Stroke(width = 3.dp.toPx()))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                wonCoinsResult?.let { coins ->
                    Surface(
                        color = PlayGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎉 Congratulations! You won $coins Coins!",
                                fontWeight = FontWeight.Bold,
                                color = PlayGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Button(
                    onClick = {
                        if (isSpinning) return@Button
                        isSpinning = true
                        wonCoinsResult = null

                        scope.launch {
                            val selectedIndex = Random.nextInt(segments.size)
                            val targetCoins = segments[selectedIndex]

                            val anglePerSegment = 360f / segments.size
                            // Target angle so top needle hits the segment
                            // Segment 0 center is at startAngle + anglePerSegment/2
                            val segmentCenterAngle = selectedIndex * anglePerSegment + (anglePerSegment / 2f)
                            // Top is at 270 degrees in canvas coords
                            val neededAngle = (270f - segmentCenterAngle + 360f) % 360f

                            val extraRounds = 5 * 360f
                            val currentRot = rotation.value % 360f
                            val totalRotationDelta = extraRounds + (neededAngle - currentRot + 360f) % 360f

                            rotation.animateTo(
                                targetValue = rotation.value + totalRotationDelta,
                                animationSpec = tween(durationMillis = 3500, easing = FastOutSlowInEasing)
                            )

                            isSpinning = false
                            wonCoinsResult = targetCoins
                            onSpinComplete(targetCoins)
                        }
                    },
                    enabled = !isSpinning,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("spin_now_button")
                ) {
                    Text(
                        text = if (isSpinning) "Spinning..." else "SPIN WHEEL NOW",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
