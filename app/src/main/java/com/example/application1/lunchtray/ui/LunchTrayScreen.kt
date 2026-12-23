package com.example.application1.lunchtray.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

enum class LunchTrayScreen(val title: String) {
    Start("Start Order"),
    Entree("Entree Menu"),
    SideDish("Side Dish Menu"),
    Accompaniment("Accompaniment Menu"),
    Checkout("Checkout")
}

// === ГЛАВНЫЙ КОМПОНЕНТ ===
@Composable
fun LunchTrayApp(viewModel: OrderViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val context = LocalContext.current

    val currentScreen = LunchTrayScreen.valueOf(
        backStackEntry?.destination?.route ?: LunchTrayScreen.Start.name
    )

    Scaffold(
        topBar = {
            LunchTrayAppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LunchTrayScreen.Start.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(LunchTrayScreen.Start.name) {
                StartOrderScreen(
                    onNextButtonClicked = { quantity ->
                        viewModel.setQuantity(quantity)
                        navController.navigate(LunchTrayScreen.Entree.name)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }

            composable(LunchTrayScreen.Entree.name) {
                EntreeMenuScreen(
                    subtotal = formatPrice(uiState.orderSubtotal),
                    options = com.example.application1.lunchtray.data.DataSource.entreeOptions,
                    selectedValue = uiState.selectedEntree,
                    onSelectionChanged = { name, price -> viewModel.setEntree(name, price) },
                    onNextButtonClicked = { navController.navigate(LunchTrayScreen.SideDish.name) },
                    onCancelButtonClicked = { cancelOrderAndNavigateToStart(viewModel, navController) },
                    modifier = Modifier.fillMaxHeight()
                )
            }

            composable(LunchTrayScreen.SideDish.name) {
                SideDishMenuScreen(
                    subtotal = formatPrice(uiState.orderSubtotal),
                    options = com.example.application1.lunchtray.data.DataSource.sideDishOptions,
                    selectedValue = uiState.selectedSideDish,
                    onSelectionChanged = { name, price -> viewModel.setSideDish(name, price) },
                    onNextButtonClicked = { navController.navigate(LunchTrayScreen.Accompaniment.name) },
                    onCancelButtonClicked = { cancelOrderAndNavigateToStart(viewModel, navController) },
                    modifier = Modifier.fillMaxHeight()
                )
            }

            composable(LunchTrayScreen.Accompaniment.name) {
                AccompanimentMenuScreen(
                    subtotal = formatPrice(uiState.orderSubtotal),
                    options = com.example.application1.lunchtray.data.DataSource.accompanimentOptions,
                    selectedValue = uiState.selectedAccompaniment,
                    onSelectionChanged = { name, price -> viewModel.setAccompaniment(name, price) },
                    onNextButtonClicked = { navController.navigate(LunchTrayScreen.Checkout.name) },
                    onCancelButtonClicked = { cancelOrderAndNavigateToStart(viewModel, navController) },
                    modifier = Modifier.fillMaxHeight()
                )
            }

            composable(LunchTrayScreen.Checkout.name) {
                CheckoutScreen(
                    orderUiState = uiState,
                    onSendButtonClicked = { subject, summary ->
                        shareOrder(context, subject, summary)
                        viewModel.resetOrder()
                        navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
                    },
                    onCancelButtonClicked = { cancelOrderAndNavigateToStart(viewModel, navController) },
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    }
}

private fun cancelOrderAndNavigateToStart(
    viewModel: OrderViewModel,
    navController: NavHostController
) {
    viewModel.resetOrder()
    navController.popBackStack(LunchTrayScreen.Start.name, inclusive = false)
}

private fun shareOrder(context: Context, subject: String, summary: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(Intent.createChooser(intent, "Share order"))
}

private fun formatPrice(price: Double): String =
    java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US).format(price)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LunchTrayAppBar(
    currentScreen: LunchTrayScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(currentScreen.title) },
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Text("←", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    )
}

@Composable
fun StartOrderScreen(
    onNextButtonClicked: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Choose quantity", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        listOf(1, 6, 12).forEach { qty ->
            Button(
                onClick = { onNextButtonClicked(qty) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("$qty item${if (qty > 1) "s" else ""}")
            }
        }
    }
}

@Composable
fun SelectOptionScreen(
    subtotal: String,
    options: List<Pair<String, Double>>,
    selectedValue: String,
    onSelectionChanged: (String, Double) -> Unit,
    onNextButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableStateOf(selectedValue) }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Subtotal: $subtotal", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        Column(Modifier.selectableGroup()) {
            options.forEach { (name, price) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selected == name,
                            onClick = {
                                selected = name
                                onSelectionChanged(name, price)
                            }
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected == name,
                        onClick = {
                            selected = name
                            onSelectionChanged(name, price)
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("$name — ${formatPrice(price)}")
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancelButtonClicked,
                modifier = Modifier.weight(1f)
            ) { Text("Cancel") }
            Button(
                onClick = onNextButtonClicked,
                enabled = selected.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) { Text("Next") }
        }
    }
}

@Composable
fun EntreeMenuScreen(
    subtotal: String,
    options: List<Pair<String, Double>>,
    selectedValue: String,
    onSelectionChanged: (String, Double) -> Unit,
    onNextButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    SelectOptionScreen(
        subtotal = subtotal,
        options = options,
        selectedValue = selectedValue,
        onSelectionChanged = onSelectionChanged,
        onNextButtonClicked = onNextButtonClicked,
        onCancelButtonClicked = onCancelButtonClicked,
        modifier = modifier
    )
}

@Composable
fun SideDishMenuScreen(
    subtotal: String,
    options: List<Pair<String, Double>>,
    selectedValue: String,
    onSelectionChanged: (String, Double) -> Unit,
    onNextButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    SelectOptionScreen(
        subtotal = subtotal,
        options = options,
        selectedValue = selectedValue,
        onSelectionChanged = onSelectionChanged,
        onNextButtonClicked = onNextButtonClicked,
        onCancelButtonClicked = onCancelButtonClicked,
        modifier = modifier
    )
}

@Composable
fun AccompanimentMenuScreen(
    subtotal: String,
    options: List<Pair<String, Double>>,
    selectedValue: String,
    onSelectionChanged: (String, Double) -> Unit,
    onNextButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    SelectOptionScreen(
        subtotal = subtotal,
        options = options,
        selectedValue = selectedValue,
        onSelectionChanged = onSelectionChanged,
        onNextButtonClicked = onNextButtonClicked,
        onCancelButtonClicked = onCancelButtonClicked,
        modifier = modifier
    )
}

@Composable
fun CheckoutScreen(
    orderUiState: com.example.application1.lunchtray.data.OrderUiState,
    onSendButtonClicked: (String, String) -> Unit,
    onCancelButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subject = "New Lunch Tray Order"
    val summary = buildString {
        appendLine("Quantity: ${orderUiState.quantity}")
        appendLine("Entree: ${orderUiState.selectedEntree}")
        appendLine("Side Dish: ${orderUiState.selectedSideDish}")
        appendLine("Accompaniment: ${orderUiState.selectedAccompaniment}")
        appendLine("Pickup: ${orderUiState.pickupDate}")
        appendLine("Subtotal: ${formatPrice(orderUiState.orderSubtotal)}")
        appendLine("Tax: ${formatPrice(orderUiState.orderTax)}")
        appendLine("Total: ${formatPrice(orderUiState.orderTotal)}")
    }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Order Summary", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Quantity: ${orderUiState.quantity}")
        Text("Entree: ${orderUiState.selectedEntree}")
        Text("Side Dish: ${orderUiState.selectedSideDish}")
        Text("Accompaniment: ${orderUiState.selectedAccompaniment}")
        Text("Pickup: ${orderUiState.pickupDate.ifEmpty { "Not selected" }}")
        Spacer(Modifier.height(8.dp))
        Text("Subtotal: ${formatPrice(orderUiState.orderSubtotal)}")
        Text("Tax: ${formatPrice(orderUiState.orderTax)}")
        Text("Total: ${formatPrice(orderUiState.orderTotal)}",
            style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onSendButtonClicked(subject, summary) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Send") }

        OutlinedButton(
            onClick = onCancelButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cancel") }
    }
}