package com.example.weatherapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.remote.RetrofitInstance
import kotlinx.coroutines.launch


class WeatherViewModel : ViewModel() {
    

    var uiState by mutableStateOf(WeatherUiState())
        private set
    

    fun updateCityName(city: String) {
        uiState = uiState.copy(cityName = city)
    }
    

    fun fetchWeather() {
        if (uiState.cityName.isBlank()) {
            uiState = uiState.copy(
                error = "Kaupungin nimi ei voi olla tyhjä"
            )
            return
        }

        uiState = uiState.copy(
            isLoading = true,
            error = null,
            weatherData = null
        )

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.weatherApi.getCurrentWeather(
                    cityName = uiState.cityName,
                    apiKey = "fefd7a6e2d7c715c611a8e4b9489cf2f"
                )

                uiState = uiState.copy(
                    isLoading = false,
                    weatherData = response,
                    error = null
                )
                
            } catch (e: retrofit2.HttpException) {
                val errorMessage = when (e.code()) {
                    404 -> "Kaupunkia ei löytynyt"
                    401 -> "API-avain on virheellinen"
                    else -> "Virhe: ${e.message()}"
                }
                
                uiState = uiState.copy(
                    isLoading = false,
                    error = errorMessage
                )
                
            } catch (e: java.io.IOException) {
                uiState = uiState.copy(
                    isLoading = false,
                    error = "Verkkovirhe: Tarkista internet-yhteys"
                )
                
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    error = "Tuntematon virhe: ${e.message}"
                )
            }
        }
    }
    

    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}


data class WeatherUiState(
    val cityName: String = "",
    val isLoading: Boolean = false,
    val weatherData: WeatherResponse? = null,
    val error: String? = null
)
