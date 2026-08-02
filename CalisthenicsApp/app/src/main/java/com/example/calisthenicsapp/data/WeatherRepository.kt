package com.example.calisthenicsapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale

data class WeatherState(
    val temperature: Float = 0f,
    val isDay: Boolean = true,
    val isRaining: Boolean = false,
    val rainProbability: Int = 0,
    val sunsetTime: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherRepository {
    suspend fun fetchWeather(latitude: Double, longitude: Double): WeatherState = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,is_day,precipitation&daily=sunset,precipitation_probability_max&timezone=auto"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)

                val current = json.getJSONObject("current")
                val temperature = current.getDouble("temperature_2m").toFloat()
                val isDay = current.getInt("is_day") == 1
                val precipitation = current.getDouble("precipitation")
                val isRaining = precipitation > 0.1

                val daily = json.getJSONObject("daily")
                val rainProbArray = daily.getJSONArray("precipitation_probability_max")
                val rainProbability = if (rainProbArray.length() > 0) rainProbArray.getInt(0) else 0

                val sunsetArray = daily.getJSONArray("sunset")
                var sunsetTime = ""
                if (sunsetArray.length() > 0) {
                    val rawSunset = sunsetArray.getString(0) // Format: "2023-08-01T20:30"
                    try {
                        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
                        val date = parser.parse(rawSunset)
                        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
                        if (date != null) {
                            sunsetTime = formatter.format(date)
                        }
                    } catch (e: Exception) {
                        sunsetTime = rawSunset.substringAfter('T')
                    }
                }

                WeatherState(
                    temperature = temperature,
                    isDay = isDay,
                    isRaining = isRaining,
                    rainProbability = rainProbability,
                    sunsetTime = sunsetTime,
                    isLoading = false,
                    error = null
                )
            } else {
                WeatherState(error = "HTTP Error: ${connection.responseCode}")
            }
        } catch (e: Exception) {
            WeatherState(error = e.message ?: "Unknown error")
        }
    }
}
