package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Room Entity = one table inside the local SQLite database.
 * This table stores all dishes available on the Chowpati menu.
 */
@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val price: Double,          // Standard Full / single-plate price
    val description: String,
    val imageResName: String,
    val spiceLevel: Int,        // 0 = mild, 1 = light, 2 = medium, 3 = fiery
    val isVegetarian: Boolean,
    val prepMinutes: Int,
    val isPopular: Boolean = false,
    val halfPrice: Double? = null,
    val fullByTwoPrice: Double? = null
) {
    /** Returns all available serving sizes for this dish in order. */
    fun portionOptions(): List<PortionOption> = buildList {
        halfPrice?.let { add(PortionOption(label = "Half", price = it)) }
        add(PortionOption(label = if (halfPrice != null) "Full" else "Plate", price = price))
        fullByTwoPrice?.let { add(PortionOption(label = "Full/2", price = it)) }
    }

    val hasMultiplePortions: Boolean
        get() = halfPrice != null || fullByTwoPrice != null
}

data class PortionOption(
    val label: String,
    val price: Double
)

/**
 * Stores every dish + portion currently added to the user's cart.
 * Using `cartKey` ("${menuItemId}_${portion}") lets users add both Half and Full
 * of the same dish at the same time!
 */
@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val cartKey: String,
    val menuItemId: Int,
    val name: String,
    val portion: String = "Full",
    val unitPrice: Double,
    val imageResName: String,
    val quantity: Int,
    val note: String = ""
) {
    val lineTotal: Double
        get() = unitPrice * quantity

    companion object {
        fun buildKey(menuItemId: Int, portion: String): String = "${menuItemId}_$portion"
    }
}

/**
 * Stores completed orders for the Past Order History screen.
 * Line items are stored as a clean JSON string so beginners don't need
 * complicated multi-table JOINs or Room TypeConverters to learn the basics.
 */
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderCode: String,
    val timestamp: Long,
    val customerName: String,
    val deliveryAddress: String,
    val itemsSummaryJson: String,
    val itemCount: Int,
    val subtotal: Double,
    val deliveryFee: Double,
    val tax: Double,
    val total: Double,
    val status: String = STATUS_PREPARING,
    val paymentMethod: String = PAYMENT_COD,
    val paymentStatus: String = PAYMENT_STATUS_PENDING
) {
    companion object {
        const val STATUS_PREPARING = "Preparing"
        const val STATUS_DELIVERED = "Delivered"
        const val PAYMENT_COD = "Cash on Delivery"
        const val PAYMENT_UPI_DEMO = "UPI (Demo)"
        const val PAYMENT_CARD_DEMO = "Card (Demo)"
        const val PAYMENT_STATUS_PENDING = "Pay on Delivery"
        const val PAYMENT_STATUS_DEMO_PAID = "Demo Paid"
    }

    /** Parses the saved JSON string back into strongly-typed line items. */
    fun parseItems(): List<OrderLineItem> = OrderLineItemSerializer.fromJson(itemsSummaryJson)
}

/**
 * Local user account stored in Room so beginners can learn signup, login,
 * salted password hashing, and editable profiles offline before adding Firebase.
 */
@Entity(tableName = "users")
data class UserAccountEntity(
    @PrimaryKey val email: String,
    val fullName: String,
    val phone: String = "",
    val defaultAddress: String = "",
    val passwordSalt: String,
    val passwordHash: String,
    val isLoggedIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Simple salted SHA-256 helper so passwords are never stored in plain text.
 * Uses only built-in Java APIs compatible with Android API 24+.
 */
object PasswordHasher {
    private const val SALT_BYTES = 16
    private const val ITERATIONS = 10_000

    fun generateSaltHex(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(password: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var result = digest.digest("$saltHex:$password".toByteArray(Charsets.UTF_8))
        repeat(ITERATIONS - 1) {
            digest.reset()
            result = digest.digest(result)
        }
        return result.joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, saltHex: String, expectedHashHex: String): Boolean {
        val computed = hashPassword(password, saltHex).toByteArray(Charsets.UTF_8)
        val expected = expectedHashHex.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(computed, expected)
    }
}

/** Simple read-only model representing one dish inside a past order. */
data class OrderLineItem(
    val menuItemId: Int,
    val name: String,
    val portion: String = "Full",
    val unitPrice: Double,
    val imageResName: String,
    val quantity: Int,
    val note: String = ""
)

/**
 * Helper object that converts a list of [OrderLineItem] to/from JSON.
 * Uses Android's built-in org.json package so no extra library is needed.
 */
object OrderLineItemSerializer {
    fun toJson(items: List<OrderLineItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("menuItemId", item.menuItemId)
                .put("name", item.name)
                .put("portion", item.portion)
                .put("unitPrice", item.unitPrice)
                .put("imageResName", item.imageResName)
                .put("quantity", item.quantity)
                .put("note", item.note)
            array.put(obj)
        }
        return array.toString()
    }

    fun fromJson(json: String): List<OrderLineItem> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                OrderLineItem(
                    menuItemId = obj.getInt("menuItemId"),
                    name = obj.getString("name"),
                    portion = obj.optString("portion", "Full"),
                    unitPrice = obj.getDouble("unitPrice"),
                    imageResName = obj.optString("imageResName", "img_wok_kungpao"),
                    quantity = obj.getInt("quantity"),
                    note = obj.optString("note", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
