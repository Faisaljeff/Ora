package com.ora.health.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ora.health.ui.theme.PhaseFollicular
import com.ora.health.ui.theme.PhaseMenstrual
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy")
private val DOW_LABELS = listOf("M", "T", "W", "T", "F", "S", "S")

@Composable
fun CalendarScreen(
    onLogClick: () -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // ── Month navigation ──────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::prevMonth) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous month")
            }
            Text(
                state.displayedMonth.format(MONTH_FMT),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = viewModel::nextMonth,
                // Don't allow navigating more than 3 months into the future
                enabled = state.displayedMonth < YearMonth.now().plusMonths(3)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next month")
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Day-of-week headers ───────────────────────────────────────────
        Row(modifier = Modifier.fillMaxWidth()) {
            DOW_LABELS.forEach { d ->
                Text(
                    d, modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Calendar grid ─────────────────────────────────────────────────
        val firstDay = state.displayedMonth.atDay(1)
        val startOffset = firstDay.dayOfWeek.value - 1   // Mon=0 … Sun=6
        val daysInMonth = state.displayedMonth.lengthOfMonth()

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            contentPadding = PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            items(startOffset) { Box(modifier = Modifier.aspectRatio(1f)) }

            items(daysInMonth) { index ->
                val date = firstDay.plusDays(index.toLong())
                DayCell(
                    date = date,
                    isToday = date == today,
                    isFuture = date.isAfter(today),
                    isPeriodDay = date in state.periodDays,
                    isCycleStart = date in state.cycleStartDays,
                    isInPredictedWindow = state.predictedWindow?.let { (start, end) ->
                        !date.isBefore(start) && !date.isAfter(end)
                    } ?: false,
                    isInFertileWindow = state.fertileWindow?.let { (start, end) ->
                        !date.isBefore(start) && !date.isAfter(end)
                    } ?: false,
                    hasLog = date in state.loggedDays,
                    onClick = { if (!date.isAfter(today)) onLogClick() }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Legend ────────────────────────────────────────────────────────
        LegendRow(state)
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    isFuture: Boolean,
    isPeriodDay: Boolean,
    isCycleStart: Boolean,
    isInPredictedWindow: Boolean,
    isInFertileWindow: Boolean,
    hasLog: Boolean,
    onClick: () -> Unit
) {
    val bgColour = when {
        isPeriodDay -> PhaseMenstrual.copy(alpha = 0.75f)
        isInPredictedWindow -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
        isInFertileWindow -> PhaseFollicular.copy(alpha = 0.18f)
        else -> Color.Transparent
    }

    val textColour = when {
        isPeriodDay -> Color.White
        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onBackground
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(1.dp)
            .clip(CircleShape)
            .background(bgColour)
            .then(
                if (isToday) Modifier.border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) else Modifier
            )
            .clickable(enabled = !isFuture, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = if (isToday) MaterialTheme.colorScheme.primary else textColour,
                fontWeight = if (isToday || isCycleStart) FontWeight.Bold else FontWeight.Normal
            )
            // Small dot if there's any log data for this day
            if (hasLog && !isPeriodDay) {
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                )
            }
        }
    }
}

@Composable
private fun LegendRow(state: CalendarUiState) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendDot(PhaseMenstrual, "Period")
            if (state.predictedWindow != null) {
                LegendDot(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), "Predicted")
            }
            if (state.fertileWindow != null) {
                LegendDot(PhaseFollicular.copy(alpha = 0.4f), "Fertile window")
            }
            LegendDot(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), "Logged", dot = true)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String, dot: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(if (dot) 5.dp else 10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            "  $label",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
