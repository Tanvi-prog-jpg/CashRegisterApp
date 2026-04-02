package com.example.cashregisterapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cashregisterapp.model.Sale
import com.example.cashregisterapp.ui.components.EmptyStateCard
import com.example.cashregisterapp.ui.components.GradientHeaderCard
import com.example.cashregisterapp.viewmodel.CashRegisterViewModel

@Composable
fun HistoryScreen(
    viewModel: CashRegisterViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            GradientHeaderCard(
                title = "Sales History",
                subtitle = "Every completed purchase appears here so the sales flow is easy to review during your demo.",
                icon = Icons.Outlined.History
            )
        }

        if (viewModel.salesHistory.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No sales yet",
                    message = "Once a purchase is completed on the main screen, it will appear here with the item name, quantity, and total price.",
                    icon = Icons.Outlined.ReceiptLong
                )
            }
        } else {
            items(viewModel.salesHistory) { sale ->
                SaleHistoryCard(
                    sale = sale,
                    totalPrice = viewModel.formatCurrency(sale.totalPrice)
                )
            }
        }
    }
}

@Composable
private fun SaleHistoryCard(
    sale: Sale,
    totalPrice: String
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = sale.itemName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Quantity: ${sale.quantity}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = totalPrice,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
