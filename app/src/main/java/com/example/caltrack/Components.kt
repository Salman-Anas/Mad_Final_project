package com.example.caltrack

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MacroPill(label: String, value: String, color: Color, emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
fun MiniMacro(abbrev: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(abbrev, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MacroChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun BigStatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    label: String,
    value: String,
    target: String,
    progress: Float,
    color: Color
) {
    val animP by animateFloatAsState(targetValue = progress, animationSpec = tween(1000), label = "animProgress")
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text("/ $target", fontSize = 11.sp, color = TextSecondary)
            Text(label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animP },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
fun MacroBar(label: String, value: Float, total: Float, color: Color, emoji: String) {
    val fraction = (value / total).coerceIn(0f, 1f)
    val animFraction by animateFloatAsState(targetValue = fraction, animationSpec = tween(900), label = "animFraction")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$emoji $label", fontSize = 12.sp, color = TextSecondary,
            modifier = Modifier.width(80.dp))
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.fillMaxWidth().height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(color.copy(alpha = 0.12f))
            )
            Box(
                modifier = Modifier.fillMaxWidth(animFraction).height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(color)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text("${(fraction * 100).toInt()}%", fontSize = 12.sp, color = color,
            fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
    }
}

@Composable
fun TargetSliderRow(
    label: String, value: Float, range: ClosedFloatingPointRange<Float>,
    displayText: String, color: Color, onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(displayText, fontSize = 13.sp, color = color, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = color.copy(alpha = 0.2f)
            )
        )
    }
}

@Composable
fun PandaNutrientRow(label: String, current: Float, target: Float, unit: String, color: Color) {
    val fraction = (current / target.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val anim by animateFloatAsState(targetValue = fraction, animationSpec = tween(1000), label = "animFraction")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(100.dp))
        Box(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.fillMaxWidth().height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color.copy(alpha = 0.12f))
            )
            Box(
                modifier = Modifier.fillMaxWidth(anim).height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "${current.toInt()}/${target.toInt()}$unit",
            fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(80.dp), textAlign = TextAlign.End
        )
    }
}
