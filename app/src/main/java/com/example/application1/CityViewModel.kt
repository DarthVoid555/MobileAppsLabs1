package com.example.application1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CityUiState(
    val selectedCategory: CityCategory = CityCategory.RESTAURANTS,
    val places: List<Place> = CityDataSource.placesByCategory(CityCategory.RESTAURANTS)
)

class CityViewModel : ViewModel() {


    private val _uiState = MutableStateFlow(CityUiState())
    val uiState: StateFlow<CityUiState> = _uiState.asStateFlow()

    fun selectCategory(category: CityCategory) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                places = CityDataSource.placesByCategory(category)
            )
        }
    }

    fun getPlace(id: Int): Place? = CityDataSource.placeById(id)
}