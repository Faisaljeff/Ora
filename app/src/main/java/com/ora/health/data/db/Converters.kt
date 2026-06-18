package com.ora.health.data.db

import androidx.room.TypeConverter
import com.ora.health.data.model.CervicalMucus
import com.ora.health.data.model.FlowIntensity
import com.ora.health.data.model.LhTestResult
import com.ora.health.data.model.MedicationType
import java.time.LocalDate

class Converters {

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromFlow(flow: FlowIntensity): String = flow.name

    @TypeConverter
    fun toFlow(value: String): FlowIntensity =
        runCatching { FlowIntensity.valueOf(value) }.getOrDefault(FlowIntensity.NONE)

    @TypeConverter
    fun fromCervicalMucus(value: CervicalMucus?): String? = value?.name

    @TypeConverter
    fun toCervicalMucus(value: String?): CervicalMucus? =
        value?.let { runCatching { CervicalMucus.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromLhTest(value: LhTestResult): String = value.name

    @TypeConverter
    fun toLhTest(value: String): LhTestResult =
        runCatching { LhTestResult.valueOf(value) }.getOrDefault(LhTestResult.NOT_TESTED)

    @TypeConverter
    fun fromMedicationType(value: MedicationType): String = value.name

    @TypeConverter
    fun toMedicationType(value: String): MedicationType =
        runCatching { MedicationType.valueOf(value) }.getOrDefault(MedicationType.OTHER)
}
