package com.example.cashregisterapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cashregisterapp.ui.components.FeedbackCard
import com.example.cashregisterapp.ui.components.GradientHeaderCard
import com.example.cashregisterapp.ui.components.InventoryRow
import com.example.cashregisterapp.ui.components.InventorySummarySection
import com.example.cashregisterapp.ui.components.ItemSelectorChips
import com.example.cashregisterapp.ui.components.QuantityField
import com.example.cashregisterapp.ui.components.SectionCard
import com.example.cashregisterapp.viewmodel.CashRegisterViewModel

@Composable
fun MainScreen(
    viewModel: CashRegisterViewModel,
    onOpenManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItemName by rememberSaveable {
        mutableStateOf(viewModel.inventory.firstOrNull()?.name.orEmpty())
    }
    var quantityInput by rememberSaveable { mutableStateOf("") }

    val selectedItem by remember(selectedItemName, viewModel.inventory.size, viewModel.totalUnitsInStock()) {
        derivedStateOf {
            viewModel.inventory.firstOrNull { it.name == selectedItemName }
        }
    }
    val purchaseMessage = viewModel.purchaseMessage
    val isErrorMessage = purchaseMessage?.contains("complete", ignoreCase = true) == false

    LaunchedEffect(viewModel.inventory.size) {
        if (selectedItemName.isBlank() && viewModel.inventory.isNotEmpty()) {
            selectedItemName = viewModel.inventory.first().name
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            GradientHeaderCard(
                title = "Cash Register",
                subtitle = "Handle quick purchases, track stock levels, and keep the checkout flow easy to follow.",
                icon = Icons.Outlined.PointOfSale
            )
        }

        item {
            InventorySummarySection(
                totalUnits = viewModel.totalUnitsInStock(),
                lowStockCount = viewModel.lowStockItemsCount(),
                inventoryValue = viewModel.formatCurrency(viewModel.totalInventoryValue())
            )
        }

        item {
            SectionCard(
                title = "Purchase Panel",
                subtitle = "Choose one item, enter the quantity, and confirm the sale."
            ) {
                ItemSelectorChips(
                    items = viewModel.inventory,
                    selectedItemName = selectedItemName,
                    onItemSelected = { selectedItemName = it }
                )

                selectedItem?.let { item ->
                    InventoryRow(
                        item = item,
                        priceText = viewModel.formatCurrency(item.price)
                    )
                }

                QuantityField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it },
                    label = "Quantity"
                )

                purchaseMessage?.let {
                    FeedbackCard(
                        message = it,
                        isError = isErrorMessage
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            viewModel.buyItem(selectedItemName, quantityInput)
                            if (viewModel.purchaseMessage?.contains("complete", true) == true) {
                                quantityInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buy Now")
                    }
                    OutlinedButton(
                        onClick = onOpenManager,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null
                        )
                        Text(
                            text = "Open Manager Dashboard",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionCard(
                title = "Inventory Snapshot",
                subtitle = "Current prices and stock availability."
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    viewModel.inventory.forEach { item ->
                        InventoryRow(
                            item = item,
                            priceText = viewModel.formatCurrency(item.price)
                        )
                    }
                }
            }
        }
    }
}
