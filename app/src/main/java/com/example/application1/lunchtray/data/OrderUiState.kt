package com.example.application1.lunchtray.data

data class OrderUiState(
    val quantity: Int = 0,
    val itemPrice: Double = 0.0,
    val orderSubtotal: Double = 0.0,
    val orderTax: Double = 0.0,
    val orderTotal: Double = 0.0,
    val selectedEntree: String = "",
    val selectedSideDish: String = "",
    val selectedAccompaniment: String = "",
    val pickupDate: String = ""
)