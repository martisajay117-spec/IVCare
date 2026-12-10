package com.ivcare.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivcare.app.data.model.IVStatus
import com.ivcare.app.data.model.TelemetryPoint
import com.ivcare.app.ui.theme.HospitalBlue
import com.ivcare.app.ui.theme.HospitalBlueLight
import com.ivcare.app.ui.theme.SoftBlueContainer
import com.ivcare.app.ui.theme.StatusCriticalBg
import com.ivcare.app.ui.theme.StatusCriticalRed
import com.ivcare.app.ui.theme.StatusLowBg
import com.ivcare.app.ui.theme.StatusLowOrange
import com.ivcare.app.ui.theme.StatusNormalBg
import com.ivcare.app.ui.theme.StatusNormalGreen
import com.ivcare.app.ui.theme.StatusOfflineBg
import com.ivcare.app.ui.theme.StatusOfflineGray
import com.ivcare.app.ui.theme.TextPrimary
import com.ivcare.app.ui.theme.TextSecondary

@Composable
fun CircularLiquidGauge(
    percentage: Int,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    strokeWidth: Dp = 16.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "gaugeProgress"
    )

    val gaugeColor = when {
        percentage <= 10 -> StatusCriticalRed
        percentage <= 20 -> StatusLowOrange
        else -> HospitalBlue
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            // Track background ring
            drawArc(
                color = SoftBlueContainer,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Progress arc
            drawArc(
                color = gaugeColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$percentage%",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            ),
            color = TextPrimary
        )
    }
}

@Composable
fun StatusBadgeChip(
    status: IVStatus,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val (bgColor, contentColor, text, icon) = when (status) {
        IVStatus.NORMAL -> Quadruple(
            StatusNormalBg,
            StatusNormalGreen,
            "Normal",
            Icons.Default.Check
        )
        IVStatus.LOW -> Quadruple(
            StatusLowBg,
            StatusLowOrange,
            "Low",
            Icons.Default.Warning
        )
        IVStatus.CRITICAL -> Quadruple(
            StatusCriticalBg,
            StatusCriticalRed,
            "Critical",
            Icons.Default.Warning
        )
        IVStatus.SENSOR_ERROR -> Quadruple(
            StatusCriticalBg,
            StatusCriticalRed,
            "Error",
            Icons.Default.Info
        )
        IVStatus.OFFLINE -> Quadruple(
            StatusOfflineBg,
            StatusOfflineGray,
            "Offline",
            Icons.Default.WifiOff
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = contentColor
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

@Composable
fun StatMetricCard(
    count: String,
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    cardBg: Color = Color.White
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = count,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LiquidTrendChart(
    points: List<TelemetryPoint>,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Liquid Level Trend",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                // Background reference line Y-axis labels
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.height(110.dp)
                ) {
                    Text("100%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("50%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("0%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }

                // Line graph canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 36.dp, end = 8.dp, bottom = 24.dp)
                        .height(110.dp)
                ) {
                    if (points.isEmpty()) return@Canvas

                    val width = size.width
                    val height = size.height

                    val stepX = if (points.size > 1) width / (points.size - 1) else width

                    val path = Path()
                    val fillPath = Path()

                    points.forEachIndexed { index, point ->
                        val x = index * stepX
                        val y = height - (point.percent / 100f * height)

                        if (index == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }

                        if (index == points.lastIndex) {
                            fillPath.lineTo(x, height)
                            fillPath.close()
                        }
                    }

                    // Fill under line
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                HospitalBlue.copy(alpha = 0.3f),
                                HospitalBlue.copy(alpha = 0.05f)
                            )
                        )
                    )

                    // Draw line
                    drawPath(
                        path = path,
                        color = HospitalBlue,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw data dots
                    points.forEachIndexed { index, point ->
                        val x = index * stepX
                        val y = height - (point.percent / 100f * height)
                        drawCircle(
                            color = Color.White,
                            radius = 5.dp.toPx(),
                            center = Offset(x, y)
                        )
                        drawCircle(
                            color = HospitalBlue,
                            radius = 3.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }

                // Bottom X-axis labels
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 36.dp, end = 8.dp)
                        .align(Alignment.BottomStart)
                ) {
                    points.forEach { point ->
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DemoDataBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFFEF3C7),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Demo Mode",
                tint = Color(0xFFD97706),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "DEMO DATA — College Presentation Simulator Active",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E)
                )
            )
        }
    }
}
