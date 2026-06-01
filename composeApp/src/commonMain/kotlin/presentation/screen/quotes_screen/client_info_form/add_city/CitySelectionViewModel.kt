// presentation/screen/city/CitySelectionViewModel.kt
package presentation.screen.city

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import json
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import network.Ktor
import network.fetchCityList
import network.handleApiCall
import presentation.screen.quotes_screen.client_info_form.add_city.City

class CitySelectionViewModel : ScreenModel {

    // State
    var cities by mutableStateOf<List<City>>(emptyList())
        private set
    var filteredCities by mutableStateOf<List<City>>(emptyList())
        private set
    var searchQuery by mutableStateOf("")
        private set
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var selectedCity by mutableStateOf<City?>(null)
        private set

    // Performance optimizations
    private var fetchJob: Job? = null
    private var searchJob: Job? = null

    init { loadCities() }

    override fun onDispose() {
        super.onDispose()
        fetchJob?.cancel()
        searchJob?.cancel()
    }

    fun loadCities() {
        fetchJob?.cancel()

        fetchJob = screenModelScope.launch {
            isLoading = true
            error = null

            try {
                handleApiCall(
                    request = { Ktor.client.get(fetchCityList("")) },
                    onSuccess = { response ->
                        val cityList = json.decodeFromString<List<City>>(string = response.bodyAsText())

                        // Sort cities by English name for better user experience
                        cities = cityList.sortedBy { it.cityEn }
                        filteredCities = cities
                    },
                    onError = {response->
                        error = "Failed to load cities: ${response.status}"
                    }
                )
            } catch (e: Exception) {
                error = "Network error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        searchJob?.cancel()

        searchJob = screenModelScope.launch {
            if (query.isBlank()) {
                filteredCities = cities
            } else {
                // Simple debounce for search
                kotlinx.coroutines.delay(300)
                filteredCities = cities.filter { city ->
                    city.cityEn.contains(query, ignoreCase = true) ||
                            city.cityAr.contains(query, ignoreCase = true)
                }
            }
        }
    }

    fun onCitySelected(city: City) {
        selectedCity = city
    }

    fun clearSelection() {
        selectedCity = null
    }

    fun clearError() {
        error = null
    }

    fun retry() {
        loadCities()
    }
}