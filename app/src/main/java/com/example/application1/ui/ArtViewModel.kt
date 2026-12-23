package com.example.application1.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.example.application1.R

data class ArtUiState(
    val currentImageResource: Int = R.drawable.image1,
    val currentIndex: Int = 1,
    val totalImages: Int = 3
)

class ArtViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ArtUiState())

    val uiState: StateFlow<ArtUiState> = _uiState.asStateFlow()

    private val imageResources = listOf(
        R.drawable.image1,
        R.drawable.image2,
        R.drawable.image3
    )

    fun nextImage() {
        _uiState.update { currentState ->
            val newIndex = (currentState.currentIndex % imageResources.size) + 1
            currentState.copy(
                currentIndex = newIndex,
                currentImageResource = imageResources[newIndex - 1]
            )
        }
    }


    fun previousImage() {
        _uiState.update { currentState ->
            val newIndex = if (currentState.currentIndex == 1) {
                imageResources.size
            } else {
                currentState.currentIndex - 1
            }
            currentState.copy(
                currentIndex = newIndex,
                currentImageResource = imageResources[newIndex - 1]
            )
        }
    }
}