package com.example.weathersnap.domain.model

fun weatherCodeToCondition(code: Int): Pair<String, String> = when (code) {
    0 -> Pair("Clear Sky", "☀️")
    1 -> Pair("Mainly Clear", "🌤️")
    2 -> Pair("Partly Cloudy", "⛅")
    3 -> Pair("Overcast", "☁️")
    45, 48 -> Pair("Foggy", "🌫️")
    51, 53, 55 -> Pair("Drizzle", "🌦️")
    61, 63, 65 -> Pair("Rain", "🌧️")
    71, 73, 75 -> Pair("Snow", "❄️")
    77 -> Pair("Snow Grains", "🌨️")
    80, 81, 82 -> Pair("Rain Showers", "🌧️")
    85, 86 -> Pair("Snow Showers", "🌨️")
    95 -> Pair("Thunderstorm", "⛈️")
    96, 99 -> Pair("Thunderstorm", "⛈️")
    else -> Pair("Unknown", "🌡️")
}