package com.ora.health.ui.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ora.health.domain.model.PredictionResult
import com.ora.health.ui.theme.CalmPrimary

@Composable
fun InsightsScreen(viewModel: InsightsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Your patterns", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
        }

        // ── Cycle stats ───────────────────────────────────────────────────────
        item {
            when (val p = state.prediction) {
                is PredictionResult.Available -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Avg cycle", "${p.averageCycleLength} days", Modifier.weight(1f))
                    StatCard("Variability", "±${p.cycleVariability} days", Modifier.weight(1f))
                    StatCard("Tracked", "${p.basedOnCycles} cycles", Modifier.weight(1f))
                }
                is PredictionResult.InsufficientData ->
                    InfoCard("Log ${p.minimumCyclesNeeded - p.cyclesLogged} more cycle${if (p.minimumCyclesNeeded - p.cyclesLogged > 1) "s" else ""} to see cycle statistics here.")
                null -> {}
            }
        }

        // ── Mode-specific stats ────────────────────────────────────────────────
        if (state.modeStats.isNotEmpty()) {
            item {
                SectionCard("Your tracking") {
                    state.modeStats.forEach { stat ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stat.label, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(stat.value, style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // ── Cycle length trend ─────────────────────────────────────────────────
        if (state.recentCycleLengths.isNotEmpty()) {
            item {
                SectionCard("Cycle length trend (last ${state.recentCycleLengths.size})") {
                    CycleLengthChart(state.recentCycleLengths, CalmPrimary,
                        Modifier.fillMaxWidth().height(100.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        state.recentCycleLengths.forEach { len ->
                            Text("${len}d", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // ── Symptom frequency ─────────────────────────────────────────────────
        if (state.symptomFrequencies.isNotEmpty()) {
            item {
                SectionCard("Most common symptoms") {
                    val maxCount = state.symptomFrequencies.first().count.toFloat()
                    state.symptomFrequencies.forEach { freq ->
                        SymptomBar(freq, maxCount)
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
        } else if (state.totalLogged == 0) {
            item {
                InfoCard("Start logging symptoms each day and Ora will show which ones appear most often in your cycle.")
            }
        }

        // ── Learn (condition-aware) ────────────────────────────────────────────
        item {
            Spacer(Modifier.height(4.dp))
            Text("Learn", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }
        items(state.learnArticles) { (title, snippet) -> LearnCard(title, snippet) }
    }
}

// ── Components ────────────────────────────────────────────────────────────────

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            Text(title, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun CycleLengthChart(lengths: List<Int>, barColor: Color, modifier: Modifier = Modifier) {
    if (lengths.isEmpty()) return
    val minLen = lengths.min()
    val maxLen = lengths.max()
    val fill = barColor.copy(alpha = 0.85f)
    Canvas(modifier = modifier) {
        val spacing = 6.dp.toPx()
        val barWidth = (size.width - spacing * (lengths.size - 1)) / lengths.size
        val maxBarH = size.height * 0.8f
        lengths.forEachIndexed { i, len ->
            val norm = if (maxLen == minLen) 0.6f
            else 0.3f + ((len - minLen).toFloat() / (maxLen - minLen)) * 0.7f
            val barH = maxBarH * norm
            drawRoundRect(fill, Offset(i * (barWidth + spacing), size.height - barH),
                Size(barWidth, barH), CornerRadius(4.dp.toPx()))
        }
    }
}

@Composable
private fun SymptomBar(freq: SymptomFreq, maxCount: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(freq.name, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(110.dp))
        LinearProgressIndicator(
            progress = { freq.count / maxCount },
            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text("${freq.count}×", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(24.dp))
    }
}

@Composable
private fun InfoCard(message: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(0.dp)) {
        Text(message, modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LearnCard(title: String, snippet: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(snippet, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
