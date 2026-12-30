package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CartItemEntity
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.UserAccountEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) defines the SQL operations for the menu table.
 * Returning Flow<List<...>> tells Room to automatically push fresh data
 * to the UI whenever the table changes.
 */
@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_items ORDER BY isPopular DESC, id ASC")
    fun observeAllMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getMenuCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)
}

/**
 * SQL operations for the live shopping cart.
 * Every write function is marked `suspend` so Room runs it safely off the main thread.
 */
@Dao
interface CartItemDao {
    @Query("SELECT * FROM cart_items ORDER BY name ASC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE cartKey = :cartKey LIMIT 1")
    suspend fun getCartItem(cartKey: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE cartKey = :cartKey")
    suspend fun deleteCartItem(cartKey: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

/**
 * SQL operations for past order history.
 */
@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Int, status: String)
}

/**
 * SQL operations for local user accounts and the active signed-in profile.
 */
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE isLoggedIn = 1 LIMIT 1")
    fun observeActiveUser(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity)

    @Query("UPDATE users SET isLoggedIn = 0")
    suspend fun clearActiveSession()

    @Query("UPDATE users SET isLoggedIn = 1 WHERE email = :email")
    suspend fun setActiveSession(email: String)

    @Query("UPDATE users SET fullName = :fullName, phone = :phone, defaultAddress = :defaultAddress WHERE email = :email")
    suspend fun updateProfile(email: String, fullName: String, phone: String, defaultAddress: String)
}
