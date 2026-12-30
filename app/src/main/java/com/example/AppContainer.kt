package com.example

import android.content.Context
import com.example.data.RestaurantRepository
import com.example.data.local.AppDatabase

/**
 * Simple manual dependency container.
 * Instead of complex annotation frameworks (like Hilt), you can read every
 * dependency right here: Context -> Room Database -> Repository -> ViewModel.
 */
class AppContainer(context: Context) {
    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    val repository: RestaurantRepository by lazy {
        RestaurantRepository(
            menuItemDao = database.menuItemDao(),
            cartItemDao = database.cartItemDao(),
            orderDao = database.orderDao(),
            userDao = database.userDao()
        )
    }
}
