package com.example.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.CartScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileScreen

const val ROUTE_MENU = "menu"
const val ROUTE_CART = "cart"
const val ROUTE_ORDERS = "orders"
const val ROUTE_PROFILE = "profile"

private data class BottomNavTab(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = ROUTE_MENU,
        labelRes = R.string.nav_menu,
        selectedIcon = Icons.Rounded.RestaurantMenu,
        unselectedIcon = Icons.Outlined.RestaurantMenu,
        testTag = "nav_tab_menu"
    ),
    BottomNavTab(
        route = ROUTE_CART,
        labelRes = R.string.nav_cart,
        selectedIcon = Icons.Rounded.ShoppingBag,
        unselectedIcon = Icons.Outlined.ShoppingBag,
        testTag = "nav_tab_cart"
    ),
    BottomNavTab(
        route = ROUTE_ORDERS,
        labelRes = R.string.nav_orders,
        selectedIcon = Icons.Rounded.ReceiptLong,
        unselectedIcon = Icons.Outlined.ReceiptLong,
        testTag = "nav_tab_orders"
    ),
    BottomNavTab(
        route = ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_profile"
    )
)

@Composable
fun MainApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_MENU

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Collect one-time UI events (snackbars and navigation after checkout).
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AppEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = event.actionLabel,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.openCartOnAction) {
                        navigateToTab(ROUTE_CART)
                    }
                }
                is AppEvent.OrderPlaced -> {
                    navigateToTab(ROUTE_ORDERS)
                    snackbarHostState.showSnackbar(
                        message = "Order #${event.orderCode} placed!",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 0.dp
            ) {
                bottomNavTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val showBadge = tab.route == ROUTE_CART && uiState.cartItemCount > 0

                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(tab.route) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (showBadge) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(text = uiState.cartItemCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        // Keep content comfortably centered and capped on tablets/foldables.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_MENU,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                composable(ROUTE_MENU) {
                    MenuScreen(
                        uiState = uiState,
                        onSearchQueryChanged = viewModel::onSearchQueryChanged,
                        onCategorySelected = viewModel::onCategorySelected,
                        onResetFilters = viewModel::resetFilters,
                        onQuickAdd = { dish -> viewModel.addToCart(dish, quantity = 1, showFeedback = false) },
                        onAddWithDetails = { dish, portion, price, qty, note ->
                            viewModel.addToCart(
                                item = dish,
                                portionLabel = portion,
                                unitPrice = price,
                                quantity = qty,
                                note = note,
                                showFeedback = true
                            )
                        },
                        onUpdateQuantity = viewModel::updateCartQuantity,
                        onOpenCart = { navigateToTab(ROUTE_CART) }
                    )
                }

                composable(ROUTE_CART) {
                    CartScreen(
                        uiState = uiState,
                        onUpdateQuantity = viewModel::updateCartQuantity,
                        onRemoveItem = viewModel::removeCartItem,
                        onClearCart = viewModel::clearCart,
                        onCustomerNameChanged = viewModel::onCustomerNameChanged,
                        onDeliveryAddressChanged = viewModel::onDeliveryAddressChanged,
                        onPaymentMethodSelected = viewModel::onPaymentMethodSelected,
                        onPlaceOrder = viewModel::placeOrder,
                        onBrowseMenu = { navigateToTab(ROUTE_MENU) }
                    )
                }

                composable(ROUTE_ORDERS) {
                    OrdersScreen(
                        orders = uiState.orders,
                        onReorder = viewModel::reorder,
                        onMarkDelivered = viewModel::markOrderDelivered,
                        onBrowseMenu = { navigateToTab(ROUTE_MENU) }
                    )
                }

                composable(ROUTE_PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onSignIn = viewModel::signIn,
                        onSignUp = viewModel::signUp,
                        onUpdateProfile = viewModel::updateProfile,
                        onSignOut = viewModel::signOut,
                        onClearAuthError = viewModel::clearAuthError
                    )
                }
            }
        }
    }
}
