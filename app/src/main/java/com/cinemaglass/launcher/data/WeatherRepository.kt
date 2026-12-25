package com.cinemaglass.launcher.data

import com.cinemaglass.launcher.model.WeatherCondition
import com.cinemaglass.launcher.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

class WeatherRepository {

    @Volatile
    private var cachedCoords: Pair<Double, Double>? = null

    suspend fun fetchCurrentWeather(): WeatherInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val coords = cachedCoords ?: fetchCoords()?.also { cachedCoords = it } ?: return@runCatching null
            val (lat, lon) = coords
            val url =
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,weather_code,is_day&temperature_unit=fahrenheit"
            val body = httpGet(url) ?: return@runCatching null
            parseOpenMeteoJson(body)
        }.getOrNull()
    }

    private fun fetchCoords(): Pair<Double, Double>? {
        val body = httpGet(IP_GEO_URL) ?: return null
        return parseIpLocationJson(body)
    }

    private fun httpGet(urlString: String): String? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = true
            useCaches = false
        }
        return try {
            if (conn.responseCode !in 200..299) null
            else conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val IP_GEO_URL = "https://ipwho.is/"
        private const val TIMEOUT_MS = 6_000

        fun parseIpLocationJson(json: String): Pair<Double, Double>? = runCatching {
            val obj = JSONObject(json)
            if (!obj.optBoolean("success", true)) return null
            val lat = obj.optDouble("latitude", Double.NaN)
            val lon = obj.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN() || !lat.isFinite() || !lon.isFinite()) return null
            lat to lon
        }.getOrNull()

        fun parseOpenMeteoJson(json: String): WeatherInfo? = runCatching {
            val obj = JSONObject(json)
            val current = obj.optJSONObject("current") ?: return null
            val temp = current.optDouble("temperature_2m", Double.NaN)
            if (temp.isNaN() || !temp.isFinite()) return null
            val code = current.optInt("weather_code", -1)
            val isDay = current.optInt("is_day", 1) == 1
            WeatherInfo(
                tempF = temp.roundToInt(),
                condition = mapWmoCode(code, isDay)
            )
        }.getOrNull()

        fun mapWmoCode(code: Int, isDay: Boolean): WeatherCondition = when (code) {
            0 -> if (isDay) WeatherCondition.CLEAR_DAY else WeatherCondition.CLEAR_NIGHT
            1, 2 -> WeatherCondition.PARTLY_CLOUDY
            3, 45, 48 -> WeatherCondition.CLOUDY
            in 51..67, in 80..82 -> WeatherCondition.RAIN
            in 71..77, 85, 86 -> WeatherCondition.SNOW
            95, 96, 99 -> WeatherCondition.STORM
            else -> WeatherCondition.CLOUDY
        }
    }
}
