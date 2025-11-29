package com.armoniaciclica.app.data.remote.dto

import com.squareup.moshi.JsonClass
import java.time.LocalDate

@JsonClass(generateAdapter = true)
data class CycleStartDto(
    val date: LocalDate
)

@JsonClass(generateAdapter = true)
data class PeriodStartRequest(
    val date: LocalDate
)

@JsonClass(generateAdapter = true)
data class CyclePredictionResponse(
    val date: LocalDate
)

@JsonClass(generateAdapter = true)
data class FertileWindowResponse(
    val start: LocalDate,
    val peak: LocalDate,
    val end: LocalDate
)

@JsonClass(generateAdapter = true)
data class DayOfCycleResponse(
    val day: Int
)

@JsonClass(generateAdapter = true)
data class UserPrefsResponse(
    val lastPeriodStart: LocalDate?,
    val avgCycleLength: Int,
    val lutealLength: Int,
    val mensesLength: Int,
    val ovulationPositiveOpkDate: LocalDate?,
    val bbtRiseDate: LocalDate?
)

@JsonClass(generateAdapter = true)
data class UpdatePrefsRequest(
    val lastPeriodStart: LocalDate? = null,
    val avgCycleLength: Int? = null,
    val lutealLength: Int? = null,
    val mensesLength: Int? = null
)

@JsonClass(generateAdapter = true)
data class OvulationObservationRequest(
    val opkDate: LocalDate? = null,
    val bbtRiseDate: LocalDate? = null
)

// Extension para convertir LocalDate
fun LocalDate.toIsoString(): String = this.toString()
fun String.toLocalDateOrNull(): LocalDate? = try {
    LocalDate.parse(this)
} catch (e: Exception) {
    null
}
