package com.example.application1.lunchtray.ui

import androidx.lifecycle.ViewModel
import com.example.application1.lunchtray.data.OrderUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale

class OrderViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    private val taxRate = 0.08

    fun setQuantity(numberItems: Int) {
        _uiState.update { it.copy(quantity = numberItems) }
        updateSubtotal()
    }

    fun setEntree(name: String, price: Double) {
        _uiState.update { it.copy(selectedEntree = name, itemPrice = price) }
        updateSubtotal()
    }

    fun setSideDish(name: String, price: Double) {
        _uiState.update { it.copy(selectedSideDish = name) }
        updateSubtotal()
    }

    fun setAccompaniment(name: String, price: Double) {
        _uiState.update { it.copy(selectedAccompaniment = name) }
        updateSubtotal()
    }

    fun setDate(pickupDate: String) {
        _uiState.update { it.copy(pickupDate = pickupDate) }
    }

    private fun updateSubtotal() {
        val state = _uiState.value
        val subtotal = state.quantity * state.itemPrice
        val tax = subtotal * taxRate
        val total = subtotal + tax
        _uiState.update {
            it.copy(
                orderSubtotal = subtotal,
                orderTax = tax,
                orderTotal = total
            )
        }
    }

    fun resetOrder() {
        _uiState.value = OrderUiState()
    }

    fun submitOrder(): Pair<String, String> {
        val state = _uiState.value
        val subject = "New Lunch Tray Order"
        val summary = buildString {
            appendLine("Quantity: ${state.quantity}")
            appendLine("Entree: ${state.selectedEntree}")
            appendLine("Side Dish: ${state.selectedSideDish}")
            appendLine("Accompaniment: ${state.selectedAccompaniment}")
            appendLine("Pickup: ${state.pickupDate}")
            appendLine("Subtotal: ${formatPrice(state.orderSubtotal)}")
            appendLine("Tax: ${formatPrice(state.orderTax)}")
            appendLine("Total: ${formatPrice(state.orderTotal)}")
        }
        return subject to summary
    }

    private fun formatPrice(price: Double): String =
        NumberFormat.getCurrencyInstance(Locale.US).format(price)
}