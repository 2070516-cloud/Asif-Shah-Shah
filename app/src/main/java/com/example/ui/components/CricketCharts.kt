package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.HistoricalAnalyticsTrend
import com.example.model.OverRunPoint
import com.example.model.WagonWheelShot
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun OverProgressionWormChart(
    points: List<OverRunPoint>,
    teamACode: String,
    teamBCode: String,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Run Progression Worm",
                style = MaterialTheme.typography.titleSmall,
                color = CrispWhite
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(teamACode, PitchEmerald)
                LegendDot(teamBCode, BoundarySky)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val maxRuns = points.maxOf { maxOf(it.teamARuns, it.teamBRuns) }.coerceAtLeast(50).toFloat()
            val maxOver = points.maxOf { it.over }.coerceAtLeast(1).toFloat()

            // Horizontal guide lines
            for (i in 1..4) {
                val y = size.height * (1f - i / 4f)
                drawLine(
                    color = HairlineBorder,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val pathA = Path()
            val pathB = Path()

            points.forEachIndexed { idx, pt ->
                val x = (pt.over / maxOver) * size.width
                val yA = size.height - (pt.teamARuns / maxRuns) * (size.height - 12.dp.toPx())
                if (idx == 0) pathA.moveTo(0f, size.height)
                pathA.lineTo(x, yA)

                if (pt.teamBRuns > 0) {
                    val yB = size.height - (pt.teamBRuns / maxRuns) * (size.height - 12.dp.toPx())
                    if (idx == 0) pathB.moveTo(0f, size.height)
                    pathB.lineTo(x, yB)
                }
            }

            drawPath(
                path = pathA,
                color = PitchEmerald,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            if (points.any { it.teamBRuns > 0 }) {
                drawPath(
                    path = pathB,
                    color = BoundarySky,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            points.forEach { pt ->
                val x = (pt.over / maxOver) * size.width
                val yA = size.height - (pt.teamARuns / maxRuns) * (size.height - 12.dp.toPx())
                if (pt.wicketInOver) {
                    drawCircle(color = WicketCrimson, radius = 5.dp.toPx(), center = Offset(x, yA))
                } else {
                    drawCircle(color = PitchEmerald, radius = 3.dp.toPx(), center = Offset(x, yA))
                }
            }
        }
    }
}

@Composable
fun WagonWheelChart(
    shots: List<WagonWheelShot>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Wagon Wheel • Scoring Zones",
                style = MaterialTheme.typography.titleSmall,
                color = CrispWhite
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LegendDot("6s", BroadcastGold)
                LegendDot("4s", BoundarySky)
                LegendDot("1-3", PitchEmerald)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(modifier = Modifier.size(180.dp)) {
            val radius = min(size.width, size.height) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outfield turf rings
            drawCircle(color = Color(0xFF0E231B), radius = radius, center = center)
            drawCircle(
                color = HairlineBorder,
                radius = radius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = PitchEmerald.copy(alpha = 0.25f),
                radius = radius * 0.52f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            // 22-yard pitch strip
            drawRoundRect(
                color = Color(0xFF3E3524),
                topLeft = Offset(center.x - 5.dp.toPx(), center.y - 18.dp.toPx()),
                size = Size(10.dp.toPx(), 36.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx())
            )

            val batterPos = Offset(center.x, center.y - 8.dp.toPx())
            shots.forEach { shot ->
                val rad = Math.toRadians(shot.angleDegrees.toDouble())
                val len = radius * shot.distanceRatio.coerceIn(0.2f, 0.98f)
                val end = Offset(
                    x = batterPos.x + (cos(rad) * len).toFloat(),
                    y = batterPos.y + (sin(rad) * len).toFloat()
                )
                val lineColor = when (shot.runs) {
                    6 -> BroadcastGold
                    4 -> BoundarySky
                    else -> PitchEmerald.copy(alpha = 0.85f)
                }
                drawLine(
                    color = lineColor,
                    start = batterPos,
                    end = end,
                    strokeWidth = if (shot.runs >= 4) 2.6.dp.toPx() else 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(color = lineColor, radius = 2.5.dp.toPx(), center = end)
            }
        }
    }
}

@Composable
fun HistoricalTrendChart(
    trends: List<HistoricalAnalyticsTrend>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateSurface)
            .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Powerplay Run-Rate Evolution",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite
                )
                Text(
                    text = "World Cup Era Telemetry (1999 – 2024)",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolMuted
                )
            }
            Text(
                text = "+87%",
                style = MaterialTheme.typography.labelLarge,
                color = PitchEmerald
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            val maxRr = trends.maxOfOrNull { it.avgPowerplayRr }?.toFloat()?.coerceAtLeast(8f) ?: 8f
            trends.forEach { item ->
                val ratio = (item.avgPowerplayRr.toFloat() / maxRr).coerceIn(0.15f, 1f)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Text(
                        text = "${item.avgPowerplayRr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.year >= 2023) BroadcastGold else CoolMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight(ratio * 0.72f)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                if (item.year == 2024) PitchEmerald
                                else if (item.year == 2023) BroadcastGold
                                else ElevatedSlate
                            )
                            .border(
                                1.dp,
                                if (item.year >= 2023) Color.Transparent else HairlineBorder,
                                RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.edition,
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CoolMuted
        )
    }
}
