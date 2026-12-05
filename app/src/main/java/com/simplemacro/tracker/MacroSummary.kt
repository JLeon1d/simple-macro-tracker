package com.simplemacro.tracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun MacroSummary(totals: Macros, goals: Goals) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MacroRing("Calories", totals.calories, goals.calories, "kcal",
                    MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MacroRing("Protein", totals.protein, goals.protein, "g",
                    MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallTotal("Carbs", totals.carbs, Modifier.weight(1f))
                SmallTotal("Fat", totals.fat, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MacroRing(
    label: String, total: Double?, goal: Double, unit: String, color: Color, modifier: Modifier,
) {
    val progress = ((total ?: 0.0) / goal).coerceIn(0.0, 1.0).toFloat()
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .semantics(mergeDescendants = true) {},
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val line = 10.dp.toPx()
                val inset = line / 2
                val arcSize = Size(size.width - line, size.height - line)
                drawArc(track, -90f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(line))
                if (progress > 0f) {
                    drawArc(color, -90f, progress * 360f, false, Offset(inset, inset), arcSize,
                        style = Stroke(line, cap = StrokeCap.Round))
                }
            }
            Column(Modifier.padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatAmount(total ?: 0.0), style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("/ ${formatAmount(goal)} $unit", style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SmallTotal(label: String, amount: Double?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(amount?.let { "${formatAmount(it)} g" } ?: "—", style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
