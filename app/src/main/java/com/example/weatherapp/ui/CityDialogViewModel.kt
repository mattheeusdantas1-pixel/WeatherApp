package com.example.weatherapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.api.WeatherService
import com.example.weatherapp.model.City
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class CityDialogViewModel(private val service: WeatherService) : ViewModel() {
    var query by mutableStateOf("")

    var suggestions by mutableStateOf<List<City>>(emptyList())
        private set

    private var searchJob: Job? = null

    fun onQueryChanged(value: String) {
        query = value
        searchJob?.cancel()
        if (value.length < 3) {
            suggestions = emptyList()
        } else {
            searchJob = viewModelScope.launch {
                runCatching {
                    service.search(value)
                }.onSuccess { res ->
                    val cities = res?.map {
                        City(it.name!!, location = LatLng(it.lat!!, it.lon!!))
                    }
                    cities?.let { suggestions = cities.toList() }
                }
            }
        }
    }
}

class CityDialogViewModelFactory(private val service: WeatherService) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CityDialogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CityDialogViewModel(service) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
