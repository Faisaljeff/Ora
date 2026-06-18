package com.ora.health.data.export

import android.content.Context
import android.net.Uri
import com.ora.health.data.model.CycleEntry
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

sealed class ImportResult {
    data class Success(val periodsImported: Int) : ImportResult()
    data class Error(val message: String) : ImportResult()
}

/**
 * Tolerant CSV importer for users switching from Flo, Clue, Apple Health, or a generic export.
 * We only need period **start** dates (and optionally end dates) to rebuild cycle history —
 * symptoms vary too much between apps to map reliably, so we focus on the dates that power
 * predictions. This removes the biggest switching barrier women cite: "my years of data are stuck."
 */
@Singleton
class ImportManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** Parses [uri] and returns cycle entries to insert. Does not touch the DB itself. */
    fun parse(uri: Uri): Result<List<CycleEntry>> = runCatching {
        val text = context.contentResolver.openInputStream(uri)?.use {
            it.readBytes().toString(Charsets.UTF_8)
        } ?: error("Could not open file")

        val rows = text.split(Regex("\r\n|\r|\n")).filter { it.isNotBlank() }
        if (rows.isEmpty()) error("File is empty")

        val header = splitCsvLine(rows.first()).map { it.lowercase().trim() }
        val looksLikeHeader = header.any { it.contains("date") || it.contains("start") || it.contains("period") }

        val startIdx = header.indexOfFirst {
            (it.contains("start") && it.contains("date")) || it == "period start" ||
                it == "start" || it == "start date" || it == "begin"
        }
        val endIdx = header.indexOfFirst {
            (it.contains("end") && it.contains("date")) || it == "period end" || it == "end" || it == "end date"
        }
        // Fallback: a single generic "date" column → treat each row as a period start.
        val genericDateIdx = if (startIdx < 0) header.indexOfFirst { it.contains("date") } else -1

        val dataRows = if (looksLikeHeader) rows.drop(1) else rows
        val entries = mutableListOf<CycleEntry>()
        val seenStarts = mutableSetOf<LocalDate>()

        for (line in dataRows) {
            val cols = splitCsvLine(line)
            val startStr = when {
                startIdx in cols.indices -> cols[startIdx]
                genericDateIdx in cols.indices -> cols[genericDateIdx]
                else -> cols.firstOrNull { parseDate(it) != null }
            } ?: continue
            val start = parseDate(startStr) ?: continue
            if (!seenStarts.add(start)) continue   // de-dupe repeated starts

            val end = if (endIdx in cols.indices) parseDate(cols[endIdx]) else null
            entries.add(CycleEntry(startDate = start, endDate = end, notes = "Imported"))
        }

        if (entries.isEmpty()) error("No period dates found. Make sure the file has a start-date column.")
        entries.sortedBy { it.startDate }
    }

    private fun splitCsvLine(line: String): List<String> {
        // Minimal CSV split that respects simple double-quoted fields.
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (c in line) {
            when {
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> { out.add(sb.toString().trim()); sb.clear() }
                else -> sb.append(c)
            }
        }
        out.add(sb.toString().trim())
        return out
    }

    private fun parseDate(raw: String): LocalDate? {
        val s = raw.trim().trim('"')
        if (s.isBlank()) return null
        for (fmt in DATE_FORMATS) {
            runCatching { return LocalDate.parse(s, fmt) }
        }
        // Try ISO with time component (e.g. "2025-03-01T00:00:00")
        runCatching { return LocalDate.parse(s.substringBefore('T')) }
        return null
    }

    companion object {
        private val DATE_FORMATS = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE,            // 2025-03-01
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("MMM d, yyyy"),
            DateTimeFormatter.ofPattern("d MMM yyyy")
        )
    }
}
