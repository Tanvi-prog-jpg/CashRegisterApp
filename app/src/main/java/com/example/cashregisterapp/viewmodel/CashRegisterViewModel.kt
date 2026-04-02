package com.example.cashregisterapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.cashregisterapp.model.Item
import com.example.cashregisterapp.model.Sale
import java.text.NumberFormat

class CashRegisterViewModel : ViewModel() {

    val inventory = mutableStateListOf(
        Item(name = "Espresso Beans", stock = 14, price = 8.99),
        Item(name = "Milk Carton", stock = 10, price = 3.49),
        Item(name = "Butter Croissant", stock = 18, price = 4.25),
        Item(name = "Chocolate Bar", stock = 22, price = 2.75),
        Item(name = "Sparkling Water", stock = 16, price = 1.99)
    )

    val salesHistory = mutableStateListOf<Sale>()

    var purchaseMessage by mutableStateOf<String?>(null)
        private set

    var restockMessage by mutableStateOf<String?>(null)
        private set

    fun buyItem(itemName: String, quantityText: String) {
        val quantity = quantityText.toIntOrNull()
        when {
            quantityText.isBlank() -> purchaseMessage = "Enter a quantity before placing the order."
            quantity == null -> purchaseMessage = "Quantity must be a whole number."
            quantity <= 0 -> purchaseMessage = "Quantity must be greater than 0."
            else -> {
                val itemIndex = inventory.indexOfFirst { it.name == itemName }
                if (itemIndex == -1) {
                    purchaseMessage = "Please choose an item to buy."
                    return
                }

                val currentItem = inventory[itemIndex]
                if (quantity > currentItem.stock) {
                    purchaseMessage = "Only ${currentItem.stock} ${currentItem.name} left in stock."
                    return
                }

                val updatedItem = currentItem.copy(stock = currentItem.stock - quantity)
                inventory[itemIndex] = updatedItem

                val totalPrice = currentItem.price * quantity
                salesHistory.add(
                    0,
                    Sale(
                        itemName = currentItem.name,
                        quantity = quantity,
                        totalPrice = totalPrice
                    )
                )

                purchaseMessage =
                    "Purchase complete: $quantity x ${currentItem.name} for ${formatCurrency(totalPrice)}."
            }
        }
    }

    fun restockItem(itemName: String, quantityText: String) {
        val quantity = quantityText.toIntOrNull()
        when {
            quantityText.isBlank() -> restockMessage = "Enter a quantity before restocking."
            quantity == null -> restockMessage = "Restock quantity must be a whole number."
            quantity <= 0 -> restockMessage = "Restock quantity must be greater than 0."
            else -> {
                val itemIndex = inventory.indexOfFirst { it.name == itemName }
                if (itemIndex == -1) {
                    restockMessage = "Please choose an item to restock."
                    return
                }

                val currentItem = inventory[itemIndex]
                val updatedItem = currentItem.copy(stock = currentItem.stock + quantity)
                inventory[itemIndex] = updatedItem
                restockMessage =
                    "Inventory updated: ${updatedItem.name} now has ${updatedItem.stock} units available."
            }
        }
    }

    fun clearPurchaseMessage() {
        purchaseMessage = null
    }

    fun clearRestockMessage() {
        restockMessage = null
    }

    fun lowStockItemsCount(): Int = inventory.count { it.stock in 1..5 }

    fun totalUnitsInStock(): Int = inventory.sumOf { it.stock }

    fun totalInventoryValue(): Double = inventory.sumOf { it.stock * it.price }

    fun formatCurrency(value: Double): String = NumberFormat.getCurrencyInstance().format(value)
}
