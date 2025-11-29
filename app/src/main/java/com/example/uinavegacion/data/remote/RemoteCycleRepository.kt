package com.example.uinavegacion.data.remote

import com.armoniaciclica.app.data.remote.CycleApi
import com.armoniaciclica.app.data.remote.dto.*
import com.example.uinavegacion.domain.cycle.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * Repositorio que consume backend REST en vez de Room local.
 */
class RemoteCycleRepository(private val api: CycleApi) {
    
    suspend fun getAllCycleStarts(): List<LocalDate> = withContext(Dispatchers.IO) {
        api.getCycleStarts().mapNotNull { it.date.toLocalDateOrNull() }
    }
    
    suspend fun insertCycleStart(date: LocalDate) = withContext(Dispatchers.IO) {
        api.addCycle(PeriodStartRequest(date.toIsoString()))
    }
    
    suspend fun getPrefs(): UserCyclePrefsEntity? = withContext(Dispatchers.IO) {
        val response = api.getPrefs()
        if (response.isSuccessful && response.body() != null) {
            val body = response.body()!!
            UserCyclePrefsEntity(
                id = 1,
                lastPeriodStart = body.lastPeriodStart?.toLocalDateOrNull(),
                avgCycleLength = body.avgCycleLength,
                lutealLength = body.lutealLength,
                mensesLength = body.mensesLength,
                ovulationPositiveOpkDate = body.ovulationPositiveOpkDate?.toLocalDateOrNull(),
                bbtRiseDate = body.bbtRiseDate?.toLocalDateOrNull()
            )
        } else null
    }
    
    suspend fun updatePrefs(prefs: UserCyclePrefsEntity) = withContext(Dispatchers.IO) {
        api.updatePrefs(
            UpdatePrefsRequest(
                lastPeriodStart = prefs.lastPeriodStart?.toIsoString(),
                avgCycleLength = prefs.avgCycleLength,
                lutealLength = prefs.lutealLength,
                mensesLength = prefs.mensesLength
            )
        )
    }
    
    suspend fun setOvulationObserved(opkDate: LocalDate?, bbtRise: LocalDate?) = withContext(Dispatchers.IO) {
        api.setOvulation(
            OvulationObservationRequest(
                opkDate = opkDate?.toIsoString(),
                bbtRiseDate = bbtRise?.toIsoString()
            )
        )
    }
    
    suspend fun getNextPeriod(): LocalDate? = withContext(Dispatchers.IO) {
        val response = api.nextPeriod()
        response.body()?.date?.toLocalDateOrNull()
    }
    
    suspend fun getOvulationDay(): LocalDate? = withContext(Dispatchers.IO) {
        val response = api.ovulationDay()
        response.body()?.date?.toLocalDateOrNull()
    }
    
    suspend fun getFertileWindow(): FertileWindow? = withContext(Dispatchers.IO) {
        val response = api.fertileWindow()
        response.body()?.let {
            FertileWindow(
                start = it.start.toLocalDateOrNull() ?: return@withContext null,
                peak = it.peak.toLocalDateOrNull() ?: return@withContext null,
                end = it.end.toLocalDateOrNull() ?: return@withContext null
            )
        }
    }
    
    suspend fun getDayOfCycle(date: LocalDate): Int? = withContext(Dispatchers.IO) {
        val response = api.dayOfCycle(date.toIsoString())
        response.body()?.day
    }
}

// Extensions
fun LocalDate.toIsoString(): String = this.toString()
fun String.toLocalDateOrNull(): LocalDate? = try { LocalDate.parse(this) } catch (e: Exception) { null }
