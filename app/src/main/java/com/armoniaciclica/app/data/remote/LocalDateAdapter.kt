package com.armoniaciclica.app.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.ToJson
import java.time.LocalDate

class LocalDateAdapter {
    @FromJson
    fun fromJson(dateString: String): LocalDate {
        return LocalDate.parse(dateString)
    }

    @ToJson
    fun toJson(date: LocalDate): String {
        return date.toString()
    }
}
