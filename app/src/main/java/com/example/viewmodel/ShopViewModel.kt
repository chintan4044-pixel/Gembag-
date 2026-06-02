package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.Categories
import com.example.model.LuxuryProducts
import com.example.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

sealed class Screen {
    object Home : Screen()
    object ProductList : Screen()
    data class ProductDetail(val productId: String) : Screen()
    object Cart : Screen()
    object Favorites : Screen()
    object CheckoutSuccess : Screen()
}

enum class SortOption(val title: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    HIGHEST_RATED("Highest Rated")
}

data class CartItem(
    val product: Product,
    val quantity: Int
)

class ShopViewModel : ViewModel() {

    // --- NAVIGATION MANAGEMENT ---
    private val _screenStack = MutableStateFlow<List<Screen>>(listOf(Screen.Home))
    val screenStack: StateFlow<List<Screen>> = _screenStack.asStateFlow()

    val currentScreen: Screen
        get() = _screenStack.value.lastOrNull() ?: Screen.Home

    fun navigateTo(screen: Screen) {
        if (_screenStack.value.lastOrNull() == screen) return
        _screenStack.value = _screenStack.value + screen
    }

    fun navigateBack(): Boolean {
        if (_screenStack.value.size > 1) {
            _screenStack.value = _screenStack.value.dropLast(1)
            return true
        }
        return false
    }

    fun navigateToTab(screen: Screen) {
        _screenStack.value = listOf(screen)
    }

    // --- FAVORITES STATE MANAGEMENT ---
    private val _likedProductIds = MutableStateFlow<Set<String>>(emptySet())
    val likedProductIds: StateFlow<Set<String>> = _likedProductIds.asStateFlow()

    fun toggleFavorite(productId: String) {
        val current = _likedProductIds.value
        if (current.contains(productId)) {
            _likedProductIds.value = current - productId
        } else {
            _likedProductIds.value = current + productId
        }
    }

    // --- CART STATE MANAGEMENT ---
    private val _cartContents = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cartContents: StateFlow<Map<String, Int>> = _cartContents.asStateFlow()

    // Add luxury box ribbon wrapping toggle state (Free for high-end retail)
    val luxuryGiftWrap = MutableStateFlow(true)

    val cartItems: Flow<List<CartItem>> = _cartContents.map { cartMap ->
        LuxuryProducts.filter { cartMap.containsKey(it.id) }.map {
            CartItem(product = it, quantity = cartMap[it.id] ?: 1)
        }
    }

    fun addToCart(productId: String, quantityToAdd: Int = 1) {
        val current = _cartContents.value.toMutableMap()
        val currentQty = current[productId] ?: 0
        current[productId] = currentQty + quantityToAdd
        _cartContents.value = current
    }

    fun subtractFromCart(productId: String) {
        val current = _cartContents.value.toMutableMap()
        val currentQty = current[productId] ?: 1
        if (currentQty <= 1) {
            current.remove(productId)
        } else {
            current[productId] = currentQty - 1
        }
        _cartContents.value = current
    }

    fun removeFromCart(productId: String) {
        val current = _cartContents.value.toMutableMap()
        current.remove(productId)
        _cartContents.value = current
    }

    fun clearCart() {
        _cartContents.value = emptyMap()
    }

    // Calculations
    val cartMetrics: Flow<CartMetrics> = combine(cartItems, luxuryGiftWrap) { items, wrapping ->
        val subtotal = items.sumOf { it.product.price * it.quantity }
        val giftWrapFee = 0.0 // Free luxury packaging
        val shipping = 0.0 // Free luxury courier
        val total = subtotal + giftWrapFee + shipping
        val count = items.sumOf { it.quantity }
        
        CartMetrics(
            subtotal = subtotal,
            shipping = shipping,
            giftWrapFee = giftWrapFee,
            total = total,
            itemCount = count
        )
    }

    // --- SEARCH, CATEGORY, AND SORT PRODUCTS ---
    val selectedCategory = MutableStateFlow<String>(Categories.ALL)
    val searchQuery = MutableStateFlow<String>("")
    val activeSort = MutableStateFlow<SortOption>(SortOption.RECOMMENDED)

    val filteredProducts: Flow<List<Product>> = combine(
        selectedCategory,
        searchQuery,
        activeSort
    ) { category, query, sort ->
        var list = LuxuryProducts

        // Category Filter
        if (category != Categories.ALL) {
            list = list.filter { it.category == category }
        }

        // Search Filter
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter { 
                it.name.lowercase().contains(q) || 
                it.description.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
            }
        }

        // Sort Map
        when (sort) {
            SortOption.RECOMMENDED -> list // Default order
            SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
            SortOption.HIGHEST_RATED -> list.sortedByDescending { it.rating }
        }
    }

    // --- ACTIONS ---
    fun checkout() {
        if (_cartContents.value.isNotEmpty()) {
            clearCart()
            navigateTo(Screen.CheckoutSuccess)
        }
    }
}

data class CartMetrics(
    val subtotal: Double,
    val shipping: Double,
    val giftWrapFee: Double,
    val total: Double,
    val itemCount: Int
)
