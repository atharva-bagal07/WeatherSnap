package com.example.weathersnap


import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.weathersnap.domain.model.WeatherInfo
import com.example.weathersnap.ui.screens.reports.EmptyReportsState_Test
import com.example.weathersnap.ui.screens.weather.WeatherCard_Test
import com.example.weathersnap.ui.theme.WeatherSnapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherSnapUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testWeather = WeatherInfo(
        cityName = "Mumbai, India", latitude = 19.07, longitude = 72.87,
        temperature = 32.0, condition = "Partly Cloudy", conditionEmoji = "⛅",
        humidity = 70, windSpeed = 15.0, pressure = 1008.0,
        temperatureUnit = "°C", windSpeedUnit = "km/h", pressureUnit = "hPa"
    )

    @Test
    fun weatherCard_showsCityName() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherCard_Test(weather = testWeather, onCreateReport = {})
            }
        }
        composeTestRule.onNodeWithText("Mumbai, India").assertIsDisplayed()
    }

    @Test
    fun weatherCard_showsTemperature() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherCard_Test(weather = testWeather, onCreateReport = {})
            }
        }
        composeTestRule.onNodeWithText("32°C").assertIsDisplayed()
    }

    @Test
    fun weatherCard_showsCondition() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherCard_Test(weather = testWeather, onCreateReport = {})
            }
        }
        composeTestRule.onNodeWithText("Partly Cloudy").assertIsDisplayed()
    }

    @Test
    fun weatherCard_showsHumidity() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherCard_Test(weather = testWeather, onCreateReport = {})
            }
        }
        composeTestRule.onNodeWithText("70%").assertIsDisplayed()
    }

    @Test
    fun weatherCard_showsCreateReportButton() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherCard_Test(weather = testWeather, onCreateReport = {})
            }
        }
        composeTestRule.onNodeWithText("Create Report").assertIsDisplayed()
    }

    @Test
    fun weatherCard_createReportButton_isClickable() {
        var clicked = false
        composeTestRule.setContent {
            WeatherSnapTheme {
                WeatherCard_Test(weather = testWeather, onCreateReport = { clicked = true })
            }
        }
        composeTestRule.onNodeWithText("Create Report").performClick()
        assert(clicked)
    }

    @Test
    fun savedReports_emptyState_showsMessage() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                EmptyReportsState_Test()
            }
        }
        composeTestRule.onNodeWithText("No reports yet").assertIsDisplayed()
    }

    @Test
    fun savedReports_emptyState_showsSubtitle() {
        composeTestRule.setContent {
            WeatherSnapTheme {
                EmptyReportsState_Test()
            }
        }
        composeTestRule.onNodeWithText("Create a report from the weather screen")
            .assertIsDisplayed()
    }
}