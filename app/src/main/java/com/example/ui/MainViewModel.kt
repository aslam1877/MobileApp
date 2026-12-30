package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BillSummary
import com.example.data.PricingCalculator
import com.example.data.RestaurantRepository
import com.example.data.SeedMenu
import com.example.data.model.CartItemEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.UserAccountEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Single immutable UI state object representing everything visible across the app.
 * Jetpack Compose automatically recomposes only the parts that change.
 */
data class MainUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategory: String = SeedMenu.CATEGORY_ALL,
    val categories: List<String> = SeedMenu.categories,
    val filteredMenuItems: List<MenuItemEntity> = emptyList(),
    val cartItems: List<CartItemEntity> = emptyList(),
    val cartQuantitiesByDishId: Map<Int, Int> = emptyMap(),
    val cartItemCount: Int = 0,
    val billSummary: BillSummary = BillSummary(),
    val orders: List<OrderEntity> = emptyList(),
    val customerName: String = "",
    val deliveryAddress: String = "",
    val selectedPaymentMethod: String = OrderEntity.PAYMENT_COD,
    val activeUser: UserAccountEntity? = null,
    val authError: String? = null
)

/** One-time events like snackbars or navigation jumps after placing an order. */
sealed interface AppEvent {
    data class ShowMessage(
        val message: String,
        val actionLabel: String? = null,
        val openCartOnAction: Boolean = false
    ) : AppEvent
    data class OrderPlaced(val orderCode: String) : AppEvent
}

/**
 * ViewModel survives screen rotations and keeps UI logic separate from Composables.
 */
class MainViewModel(
    private val repository: RestaurantRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow(SeedMenu.CATEGORY_ALL)
    private val customerNameFlow = MutableStateFlow("")
    private val deliveryAddressFlow = MutableStateFlow("")
    private val selectedPaymentFlow = MutableStateFlow(OrderEntity.PAYMENT_COD)
    private val authErrorFlow = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<AppEvent>()
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    private val filterAndCheckoutFlow = combine(
        searchQueryFlow,
        selectedCategoryFlow,
        customerNameFlow,
        deliveryAddressFlow,
        selectedPaymentFlow,
        authErrorFlow
    ) { values ->
        LocalControlsState(
            query = values[0] as String,
            category = values[1] as String,
            customerName = values[2] as String,
            deliveryAddress = values[3] as String,
            paymentMethod = values[4] as String,
            authError = values[5] as String?
        )
    }

    // Combine our local UI flows with Room's live database flows.
    val uiState: StateFlow<MainUiState> = combine(
        repository.menuItems,
        repository.cartItems,
        repository.orders,
        repository.activeUser,
        filterAndCheckoutFlow
    ) { menuItems, cartItems, orders, activeUser, controls ->
        val trimmedQuery = controls.query.trim().lowercase()
        val filtered = menuItems.filter { item ->
            val matchesCategory = controls.category == SeedMenu.CATEGORY_ALL || item.category == controls.category
            val matchesQuery = trimmedQuery.isEmpty() ||
                item.name.lowercase().contains(trimmedQuery) ||
                item.description.lowercase().contains(trimmedQuery) ||
                item.category.lowercase().contains(trimmedQuery)
            matchesCategory && matchesQuery
        }

        val effectiveName = controls.customerName.ifEmpty { activeUser?.fullName.orEmpty() }
        val effectiveAddress = controls.deliveryAddress.ifEmpty { activeUser?.defaultAddress.orEmpty() }

        MainUiState(
            isLoading = false,
            searchQuery = controls.query,
            selectedCategory = controls.category,
            categories = SeedMenu.categories,
            filteredMenuItems = filtered,
            cartItems = cartItems,
            cartQuantitiesByDishId = cartItems
                .groupBy { it.menuItemId }
                .mapValues { (_, rows) -> rows.sumOf { it.quantity } },
            cartItemCount = cartItems.sumOf { it.quantity },
            billSummary = PricingCalculator.calculate(cartItems),
            orders = orders,
            customerName = effectiveName,
            deliveryAddress = effectiveAddress,
            selectedPaymentMethod = controls.paymentMethod,
            activeUser = activeUser,
            authError = controls.authError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            runCatching { repository.ensureMenuSeeded() }
                .onFailure { _events.emit(AppEvent.ShowMessage("Couldn't load the menu. Please restart the app.")) }
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
    }

    fun onCategorySelected(category: String) {
        selectedCategoryFlow.value = category
    }

    fun resetFilters() {
        searchQueryFlow.value = ""
        selectedCategoryFlow.value = SeedMenu.CATEGORY_ALL
    }

    fun onCustomerNameChanged(name: String) {
        customerNameFlow.value = name
    }

    fun onDeliveryAddressChanged(address: String) {
        deliveryAddressFlow.value = address
    }

    fun onPaymentMethodSelected(method: String) {
        selectedPaymentFlow.value = method
    }

    fun clearAuthError() {
        authErrorFlow.value = null
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            authErrorFlow.value = null
            repository.signIn(email, password)
                .onSuccess { user ->
                    customerNameFlow.value = user.fullName
                    deliveryAddressFlow.value = user.defaultAddress
                    _events.emit(AppEvent.ShowMessage("Welcome back, ${user.fullName}!"))
                }
                .onFailure { error ->
                    authErrorFlow.value = error.message ?: "Unable to sign in."
                }
        }
    }

    fun signUp(fullName: String, email: String, password: String, phone: String, address: String) {
        viewModelScope.launch {
            authErrorFlow.value = null
            repository.signUp(fullName, email, password, phone, address)
                .onSuccess { user ->
                    customerNameFlow.value = user.fullName
                    deliveryAddressFlow.value = user.defaultAddress
                    _events.emit(AppEvent.ShowMessage("Account created! Welcome, ${user.fullName}."))
                }
                .onFailure { error ->
                    authErrorFlow.value = error.message ?: "Unable to create account."
                }
        }
    }

    fun updateProfile(fullName: String, phone: String, defaultAddress: String) {
        val current = uiState.value.activeUser ?: return
        if (fullName.trim().isEmpty()) {
            viewModelScope.launch { _events.emit(AppEvent.ShowMessage("Name cannot be empty.")) }
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.updateProfile(current.email, fullName, phone, defaultAddress)
            }.onSuccess {
                customerNameFlow.value = fullName.trim()
                deliveryAddressFlow.value = defaultAddress.trim()
                _events.emit(AppEvent.ShowMessage("Profile updated"))
            }.onFailure {
                _events.emit(AppEvent.ShowMessage("Could not save profile changes."))
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            customerNameFlow.value = ""
            deliveryAddressFlow.value = ""
            authErrorFlow.value = null
            _events.emit(AppEvent.ShowMessage("Signed out"))
        }
    }

    fun addToCart(
        item: MenuItemEntity,
        portionLabel: String? = null,
        unitPrice: Double? = null,
        quantity: Int = 1,
        note: String = "",
        showFeedback: Boolean = true
    ) {
        viewModelScope.launch {
            runCatching {
                repository.addToCart(
                    menuItem = item,
                    portionLabel = portionLabel,
                    unitPrice = unitPrice,
                    quantityToAdd = quantity,
                    note = note
                )
            }.onSuccess {
                if (showFeedback) {
                    val sizeText = if (portionLabel != null && portionLabel != "Plate") " ($portionLabel)" else ""
                    _events.emit(
                        AppEvent.ShowMessage(
                            message = "Added ${item.name}$sizeText to cart",
                            actionLabel = "View",
                            openCartOnAction = true
                        )
                    )
                }
            }.onFailure {
                _events.emit(AppEvent.ShowMessage("Could not update cart. Try again."))
            }
        }
    }

    fun updateCartQuantity(cartKey: String, newQuantity: Int) {
        viewModelScope.launch {
            runCatching {
                repository.setCartQuantity(cartKey, newQuantity)
            }.onFailure {
                _events.emit(AppEvent.ShowMessage("Could not update quantity. Try again."))
            }
        }
    }

    fun removeCartItem(cartKey: String, itemName: String) {
        viewModelScope.launch {
            runCatching {
                repository.removeCartItem(cartKey)
            }.onSuccess {
                _events.emit(AppEvent.ShowMessage("Removed $itemName"))
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            runCatching { repository.clearCart() }
                .onSuccess { _events.emit(AppEvent.ShowMessage("Cart cleared")) }
        }
    }

    fun placeOrder() {
        val currentState = uiState.value
        val name = currentState.customerName.trim()
        val address = currentState.deliveryAddress.trim()
        if (name.isEmpty() || address.isEmpty()) return

        viewModelScope.launch {
            runCatching {
                repository.placeOrder(
                    customerName = name,
                    deliveryAddress = address,
                    paymentMethod = currentState.selectedPaymentMethod
                )
            }.onSuccess { orderCode ->
                if (orderCode != null) {
                    _events.emit(AppEvent.OrderPlaced(orderCode))
                }
            }.onFailure {
                _events.emit(AppEvent.ShowMessage("Failed to place order. Please try again."))
            }
        }
    }

    fun reorder(order: OrderEntity) {
        viewModelScope.launch {
            runCatching { repository.reorder(order) }
                .onSuccess {
                    _events.emit(
                        AppEvent.ShowMessage(
                            message = "Added order ${order.orderCode} back to cart",
                            actionLabel = "Cart",
                            openCartOnAction = true
                        )
                    )
                }
                .onFailure {
                    _events.emit(AppEvent.ShowMessage("Couldn't reorder right now."))
                }
        }
    }

    fun markOrderDelivered(orderId: Int) {
        viewModelScope.launch {
            runCatching { repository.markOrderDelivered(orderId) }
                .onSuccess { _events.emit(AppEvent.ShowMessage("Order marked as delivered")) }
        }
    }

    /** Factory teaches Android how to construct MainViewModel with our Repository. */
    class Factory(private val repository: RestaurantRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

private data class LocalControlsState(
    val query: String,
    val category: String,
    val customerName: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val authError: String?
)
