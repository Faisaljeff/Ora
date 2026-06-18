package com.ora.health.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val SHORT_DATE = DateTimeFormatter.ofPattern("MMM d")

private val CORRECTION_REASONS = listOf(
    "Stress",
    "Illness",
    "Travel",
    "New birth control",
    "Medication change",
    "Weight change",
    "Nothing unusual",
    "Other"
)

/**
 * Shown when the user taps "Period started" on the Today screen.
 * Lets them pick the actual start date and optionally annotate why
 * the prediction was off — this annotation feeds back into the prediction engine.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CorrectionBottomSheet(
    predictedDate: LocalDate?,
    onConfirm: (actualDate: LocalDate, reason: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = LocalDate.now()

    // Date options: today back to 5 days ago
    val dateOptions = (0L..5L).map { today.minusDays(it) }
    var selectedDate by remember { mutableStateOf(today) }
    var selectedReason by remember { mutableStateOf<String?>(null) }
    var otherText by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                "When did your period start?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            predictedDate?.let {
                Text(
                    "Predicted: ${it.format(SHORT_DATE)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(16.dp))

            // Date picker chips
            Text("Start date", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                dateOptions.forEach { date ->
                    val label = when (date) {
                        today -> "Today"
                        today.minusDays(1) -> "Yesterday"
                        else -> date.format(SHORT_DATE)
                    }
                    FilterChip(
                        selected = selectedDate == date,
                        onClick = { selectedDate = date },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Reason — only shown if prediction existed and date differs
            val showReason = predictedDate != null && selectedDate != predictedDate
            if (showReason) {
                Text(
                    "Anything different this cycle? (optional)",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    "Helps Ora learn your pattern faster",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CORRECTION_REASONS.forEach { reason ->
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = {
                                selectedReason = if (selectedReason == reason) null else reason
                            },
                            label = { Text(reason) }
                        )
                    }
                }
                if (selectedReason == "Other") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = otherText,
                        onValueChange = { otherText = it },
                        label = { Text("Describe what happened") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                Spacer(Modifier.height(20.dp))
            }

            Button(
                onClick = {
                    val reason = when {
                        !showReason -> null
                        selectedReason == "Other" -> otherText.ifBlank { null }
                        else -> selectedReason
                    }
                    onConfirm(selectedDate, reason)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log period start")
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    }
}
