package com.example.data

import com.example.data.local.CartItemDao
import com.example.data.local.MenuItemDao
import com.example.data.local.OrderDao
import com.example.data.local.UserDao
import com.example.data.model.CartItemEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderLineItemSerializer
import com.example.data.model.PasswordHasher
import com.example.data.model.UserAccountEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Pure pricing helper so bill calculations stay easy to read, reuse, and unit test.
 */
object PricingCalculator {
    const val DELIVERY_FEE = 30.0
    const val FREE_DELIVERY_THRESHOLD = 300.0
    const val TAX_RATE = 0.05

    fun calculate(items: List<CartItemEntity>): BillSummary {
        val subtotal = roundMoney(items.sumOf { it.lineTotal })
        val deliveryFee = if (subtotal == 0.0 || subtotal >= FREE_DELIVERY_THRESHOLD) {
            0.0
        } else {
            DELIVERY_FEE
        }
        val tax = roundMoney(subtotal * TAX_RATE)
        val total = roundMoney(subtotal + deliveryFee + tax)
        val remainingForFreeDelivery = (FREE_DELIVERY_THRESHOLD - subtotal).coerceAtLeast(0.0)
        return BillSummary(
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            tax = tax,
            total = total,
            remainingForFreeDelivery = roundMoney(remainingForFreeDelivery)
        )
    }

    private fun roundMoney(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}

data class BillSummary(
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val tax: Double = 0.0,
    val total: Double = 0.0,
    val remainingForFreeDelivery: Double = PricingCalculator.FREE_DELIVERY_THRESHOLD
)

/**
 * Repository Pattern: acts as the clean middle layer between Room DAOs and the ViewModel.
 * The UI never talks directly to SQLite — it only calls simple methods here.
 */
class RestaurantRepository(
    private val menuItemDao: MenuItemDao,
    private val cartItemDao: CartItemDao,
    private val orderDao: OrderDao,
    private val userDao: UserDao
) {
    val menuItems: Flow<List<MenuItemEntity>> = menuItemDao.observeAllMenuItems()
    val cartItems: Flow<List<CartItemEntity>> = cartItemDao.observeCartItems()
    val orders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()
    val activeUser: Flow<UserAccountEntity?> = userDao.observeActiveUser()

    /** Seeds the 14 Chinese dishes once when the app opens with an empty database. */
    suspend fun ensureMenuSeeded() {
        if (menuItemDao.getMenuCount() == 0) {
            menuItemDao.insertAll(SeedMenu.initialItems)
        }
    }

    /** Adds a dish + selected portion to the cart or increases its quantity if already there. */
    suspend fun addToCart(
        menuItem: MenuItemEntity,
        portionLabel: String? = null,
        unitPrice: Double? = null,
        quantityToAdd: Int = 1,
        note: String = ""
    ) {
        val defaultOption = menuItem.portionOptions().firstOrNull { it.label == "Full" || it.label == "Plate" }
            ?: menuItem.portionOptions().first()
        val chosenPortion = portionLabel ?: defaultOption.label
        val chosenPrice = unitPrice ?: defaultOption.price
        val key = CartItemEntity.buildKey(menuItem.id, chosenPortion)
        val existing = cartItemDao.getCartItem(key)
        val cleanNote = note.trim()
        val updated = if (existing == null) {
            CartItemEntity(
                cartKey = key,
                menuItemId = menuItem.id,
                name = menuItem.name,
                portion = chosenPortion,
                unitPrice = chosenPrice,
                imageResName = menuItem.imageResName,
                quantity = quantityToAdd.coerceAtLeast(1),
                note = cleanNote
            )
        } else {
            existing.copy(
                quantity = existing.quantity + quantityToAdd.coerceAtLeast(1),
                note = if (cleanNote.isNotEmpty()) cleanNote else existing.note
            )
        }
        cartItemDao.upsertCartItem(updated)
    }

    /** Sets the exact quantity for a cart line, or deletes it if quantity drops to 0. */
    suspend fun setCartQuantity(cartKey: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartItemDao.deleteCartItem(cartKey)
            return
        }
        val existing = cartItemDao.getCartItem(cartKey) ?: return
        cartItemDao.upsertCartItem(existing.copy(quantity = newQuantity))
    }

    suspend fun removeCartItem(cartKey: String) {
        cartItemDao.deleteCartItem(cartKey)
    }

    suspend fun clearCart() {
        cartItemDao.clearCart()
    }

    /**
     * Converts the current cart into a saved OrderEntity, clears the cart,
     * and returns the friendly order code (for example, "WD-1042").
     */
    suspend fun placeOrder(
        customerName: String,
        deliveryAddress: String,
        paymentMethod: String
    ): String? {
        val currentCart = cartItemDao.observeCartItems().first()
        if (currentCart.isEmpty()) return null

        val bill = PricingCalculator.calculate(currentCart)
        val existingOrdersCount = orderDao.observeAllOrders().first().size
        val orderCode = "WD-${1001 + existingOrdersCount}"

        val lineItems = currentCart.map {
            OrderLineItem(
                menuItemId = it.menuItemId,
                name = it.name,
                portion = it.portion,
                unitPrice = it.unitPrice,
                imageResName = it.imageResName,
                quantity = it.quantity,
                note = it.note
            )
        }

        val paymentStatus = if (paymentMethod == OrderEntity.PAYMENT_COD) {
            OrderEntity.PAYMENT_STATUS_PENDING
        } else {
            OrderEntity.PAYMENT_STATUS_DEMO_PAID
        }

        val order = OrderEntity(
            orderCode = orderCode,
            timestamp = System.currentTimeMillis(),
            customerName = customerName.trim(),
            deliveryAddress = deliveryAddress.trim(),
            itemsSummaryJson = OrderLineItemSerializer.toJson(lineItems),
            itemCount = currentCart.sumOf { it.quantity },
            subtotal = bill.subtotal,
            deliveryFee = bill.deliveryFee,
            tax = bill.tax,
            total = bill.total,
            status = OrderEntity.STATUS_PREPARING,
            paymentMethod = paymentMethod,
            paymentStatus = paymentStatus
        )

        orderDao.insertOrder(order)
        cartItemDao.clearCart()
        return orderCode
    }

    /** Copies all items (including exact portion sizes) from a past order back into the active cart. */
    suspend fun reorder(order: OrderEntity) {
        val items = order.parseItems()
        items.forEach { item ->
            val key = CartItemEntity.buildKey(item.menuItemId, item.portion)
            val existing = cartItemDao.getCartItem(key)
            val updatedQty = (existing?.quantity ?: 0) + item.quantity
            cartItemDao.upsertCartItem(
                CartItemEntity(
                    cartKey = key,
                    menuItemId = item.menuItemId,
                    name = item.name,
                    portion = item.portion,
                    unitPrice = item.unitPrice,
                    imageResName = item.imageResName,
                    quantity = updatedQty,
                    note = item.note
                )
            )
        }
    }

    suspend fun markOrderDelivered(orderId: Int) {
        orderDao.updateOrderStatus(orderId, OrderEntity.STATUS_DELIVERED)
    }

    /** Creates a new local account in Room with a salted password hash and signs in. */
    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        defaultAddress: String
    ): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        val cleanName = fullName.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Please enter your full name."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (userDao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }

        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword(password, salt)
        val user = UserAccountEntity(
            email = cleanEmail,
            fullName = cleanName,
            phone = phone.trim(),
            defaultAddress = defaultAddress.trim(),
            passwordSalt = salt,
            passwordHash = hash,
            isLoggedIn = true
        )

        userDao.clearActiveSession()
        userDao.insertUser(user)
        return Result.success(user)
    }

    /** Verifies email and salted password hash against Room and marks session active. */
    suspend fun signIn(email: String, password: String): Result<UserAccountEntity> {
        val cleanEmail = email.trim().lowercase()
        val existing = userDao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found with that email."))
        if (!PasswordHasher.verify(password, existing.passwordSalt, existing.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        userDao.clearActiveSession()
        userDao.setActiveSession(cleanEmail)
        return Result.success(existing.copy(isLoggedIn = true))
    }

    suspend fun updateProfile(email: String, fullName: String, phone: String, defaultAddress: String) {
        userDao.updateProfile(email, fullName.trim(), phone.trim(), defaultAddress.trim())
    }

    suspend fun signOut() {
        userDao.clearActiveSession()
    }
}
