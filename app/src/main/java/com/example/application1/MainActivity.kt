package com.example.application1

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


data class Dessert(
    val emoji: String,
    val price: Int,
    val startProductionAmount: Int,
    val colorHex: String
)

object Datasource {
    val dessertList = listOf(
        Dessert("🧁", 5, 0, "#FFB6C1"),
        Dessert("🍩", 10, 5, "#FFD700"),
        Dessert("🍰", 15, 20, "#FF69B4"),
        Dessert("🍦", 30, 50, "#87CEEB"),
        Dessert("🍪", 50, 100, "#D2691E"),
        Dessert("🍯", 100, 200, "#FFA500"),
        Dessert("🍨", 500, 500, "#DDA0DD"),
        Dessert("🫘", 1000, 1000, "#228B22"),
        Dessert("🍫", 2000, 2000, "#8B4513"),
        Dessert("🍭", 3000, 4000, "#FF1493"),
        Dessert("🎂", 4000, 8000, "#FF6347"),
        Dessert("🍬", 5000, 16000, "#9370DB"),
        Dessert("🥧", 6000, 20000, "#CD853F")
    )
}


data class DessertUiState(
    val revenue: Int = 0,
    val dessertsSold: Int = 0,
    val currentDessert: Dessert = Datasource.dessertList.first()
)


class DessertViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DessertUiState())
    val uiState: StateFlow<DessertUiState> = _uiState.asStateFlow()

    private val desserts: List<Dessert> = Datasource.dessertList

    fun onDessertClicked() {
        _uiState.update { s ->
            val newSold = s.dessertsSold + 1
            s.copy(
                revenue = s.revenue + s.currentDessert.price,
                dessertsSold = newSold,
                currentDessert = determineDessertToShow(desserts, newSold)
            )
        }
    }

    private fun determineDessertToShow(list: List<Dessert>, sold: Int): Dessert {
        var res = list.first()
        for (d in list) {
            if (sold >= d.startProductionAmount) res = d else break
        }
        return res
    }
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    DessertClickerApp()
                }
            }
        }
    }
}

@Composable
private fun DessertClickerApp(viewModel: DessertViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(topBar = {
        DessertClickerAppBar(uiState.dessertsSold, uiState.revenue)
    }) { pad ->
        DessertClickerScreen(
            uiState = uiState,
            onDessertClicked = { viewModel.onDessertClicked() },
            modifier = Modifier.padding(pad)
        )
    }
}

@Composable
private fun DessertClickerAppBar(dessertsSold: Int, revenue: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.primary),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Dessert Clicker", color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleLarge)
        Button(onClick = { shareSoldDessertsInformation(context, dessertsSold, revenue) }) {
            Text("Share")
        }
    }
}

private fun shareSoldDessertsInformation(ctx: Context, sold: Int, revenue: Int) {
    val send = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Desserts sold: $sold, Revenue: $$revenue")
        type = "text/plain"
    }
    try {
        ctx.startActivity(Intent.createChooser(send, null))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(ctx, "Sharing not available", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun DessertClickerScreen(
    uiState: DessertUiState,
    onDessertClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(
                            color = Color(android.graphics.Color.parseColor(uiState.currentDessert.colorHex)),
                            shape = MaterialTheme.shapes.large
                        )
                        .clickable { onDessertClicked() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(uiState.currentDessert.emoji, fontSize = 60.sp)
                }
            }
            TransactionInfo(uiState.revenue, uiState.dessertsSold,
                Modifier.background(MaterialTheme.colorScheme.secondaryContainer))
        }
    }
}

@Composable
private fun TransactionInfo(revenue: Int, dessertsSold: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        DessertsSoldInfo(dessertsSold, Modifier.fillMaxWidth().padding(16.dp))
        RevenueInfo(revenue, Modifier.fillMaxWidth().padding(16.dp))
    }
}

@Composable
private fun RevenueInfo(revenue: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Total Revenue", style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text("$$revenue", textAlign = TextAlign.Right,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

@Composable
private fun DessertsSoldInfo(dessertsSold: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Dessert Sold", style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text(dessertsSold.toString(), style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}