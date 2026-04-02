package com.example.cashregisterapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.cashregisterapp.ui.components.GradientHeaderCard
import com.example.cashregisterapp.ui.components.InventorySummarySection
import com.example.cashregisterapp.viewmodel.CashRegisterViewModel

@Composable
fun ManagerScreen(
    viewModel: CashRegisterViewModel,
    onOpenRestock: () -> Unit,
    onOpenHistory: () -> Unit,
    onBackToMain: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            GradientHeaderCard(
                title = "Manager Dashboard",
                subtitle = "Review stock health, restock key items, and inspect the sales record from one place.",
                icon = Icons.Outlined.SpaceDashboard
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
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ManagerActionCard(
                    title = "Restock Inventory",
                    description = "Add more units to any product and refresh the inventory count instantly.",
                    icon = Icons.Outlined.Inventory2,
                    buttonLabel = "Open Restock",
                    onClick = onOpenRestock
                )
                ManagerActionCard(
                    title = "Sales History",
                    description = "Review completed transactions with item name, quantity, and total price.",
                    icon = Icons.Outlined.History,
                    buttonLabel = "Open History",
                    onClick = onOpenHistory
                )
                ManagerActionCard(
                    title = "Back to Register",
                    description = "Return to the purchase screen for new customer transactions.",
                    icon = Icons.Outlined.ArrowBack,
                    buttonLabel = "Back to Main",
                    onClick = onBackToMain
                )
            }
        }
    }
}

@Composable
private fun ManagerActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    buttonLabel: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onClick) {
                Text(buttonLabel)
            }
        }
    }
}
