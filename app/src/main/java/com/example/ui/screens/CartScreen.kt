package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PricingCalculator
import com.example.data.model.CartItemEntity
import com.example.data.model.OrderEntity
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FoodImage
import com.example.ui.components.QuantityStepper
import com.example.ui.components.TagPill
import com.example.ui.components.formatCurrency

@Composable
fun CartScreen(
    uiState: MainUiState,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String, String) -> Unit,
    onClearCart: () -> Unit,
    onCustomerNameChanged: (String) -> Unit,
    onDeliveryAddressChanged: (String) -> Unit,
    onPaymentMethodSelected: (String) -> Unit,
    onPlaceOrder: () -> Unit,
    onBrowseMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var addressError by remember { mutableStateOf(false) }

    if (uiState.cartItems.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            EmptyStateCard(
                icon = Icons.Rounded.ShoppingBag,
                title = stringResource(R.string.empty_cart_title),
                subtitle = stringResource(R.string.empty_cart_subtitle),
                buttonLabel = stringResource(R.string.browse_menu),
                onButtonClick = onBrowseMenu,
                buttonTestTag = "empty_cart_browse_button"
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.cart_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${uiState.cartItemCount} item${if (uiState.cartItemCount == 1) "" else "s"} ready to cook",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier.testTag("clear_cart_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.clear_cart),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            FreeDeliveryProgressCard(
                subtotal = uiState.billSummary.subtotal,
                remaining = uiState.billSummary.remainingForFreeDelivery
            )
        }

        items(
            items = uiState.cartItems,
            key = { it.cartKey }
        ) { item ->
            CartItemRowCard(
                item = item,
                onDecrement = { onUpdateQuantity(item.cartKey, item.quantity - 1) },
                onIncrement = { onUpdateQuantity(item.cartKey, item.quantity + 1) },
                onRemove = { onRemoveItem(item.cartKey, item.name) }
            )
        }

        item {
            DeliveryDetailsCard(
                customerName = uiState.customerName,
                deliveryAddress = uiState.deliveryAddress,
                showNameError = nameError,
                showAddressError = addressError,
                onNameChanged = {
                    nameError = false
                    onCustomerNameChanged(it)
                },
                onAddressChanged = {
                    addressError = false
                    onDeliveryAddressChanged(it)
                }
            )
        }

        item {
            PaymentMethodCard(
                selectedMethod = uiState.selectedPaymentMethod,
                onMethodSelected = onPaymentMethodSelected
            )
        }

        item {
            BillSummaryCard(
                subtotal = uiState.billSummary.subtotal,
                deliveryFee = uiState.billSummary.deliveryFee,
                tax = uiState.billSummary.tax,
                total = uiState.billSummary.total
            )
        }

        item {
            Button(
                onClick = {
                    val missingName = uiState.customerName.trim().isEmpty()
                    val missingAddress = uiState.deliveryAddress.trim().isEmpty()
                    nameError = missingName
                    addressError = missingAddress
                    if (!missingName && !missingAddress) {
                        onPlaceOrder()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("place_order_button")
            ) {
                Text(
                    text = stringResource(
                        R.string.place_order_format,
                        formatCurrency(uiState.billSummary.total)
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(stringResource(R.string.clear_cart_dialog_title)) },
            text = { Text(stringResource(R.string.clear_cart_dialog_body)) },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearCart()
                    },
                    modifier = Modifier.testTag("confirm_clear_cart_button")
                ) {
                    Text(
                        text = stringResource(R.string.confirm_clear),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        )
    }
}

@Composable
private fun FreeDeliveryProgressCard(
    subtotal: Double,
    remaining: Double
) {
    val unlocked = remaining <= 0.0
    val progress = (subtotal / PricingCalculator.FREE_DELIVERY_THRESHOLD).toFloat().coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (unlocked) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.DeliveryDining,
                    contentDescription = null,
                    tint = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (unlocked) {
                        stringResource(R.string.free_delivery_unlocked)
                    } else {
                        stringResource(R.string.free_delivery_remaining, formatCurrency(remaining))
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                color = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun CartItemRowCard(
    item: CartItemEntity,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.menuItemId}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoodImage(
                    imageResName = item.imageResName,
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (item.portion != "Plate") "${item.name} (${item.portion})" else item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${formatCurrency(item.unitPrice)} each",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (item.note.isNotBlank()) {
                        Text(
                            text = "Note: ${item.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("cart_remove_${item.menuItemId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_item),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuantityStepper(
                    quantity = item.quantity,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                    tagPrefix = "cart_${item.menuItemId}"
                )
                Text(
                    text = formatCurrency(item.lineTotal),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DeliveryDetailsCard(
    customerName: String,
    deliveryAddress: String,
    showNameError: Boolean,
    showAddressError: Boolean,
    onNameChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.delivery_details_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = customerName,
                onValueChange = onNameChanged,
                singleLine = true,
                label = { Text(stringResource(R.string.customer_name_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null
                    )
                },
                isError = showNameError,
                supportingText = if (showNameError) {
                    { Text(stringResource(R.string.customer_name_error)) }
                } else null,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_name_input")
            )

            OutlinedTextField(
                value = deliveryAddress,
                onValueChange = onAddressChanged,
                maxLines = 2,
                label = { Text(stringResource(R.string.address_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null
                    )
                },
                isError = showAddressError,
                supportingText = if (showAddressError) {
                    { Text(stringResource(R.string.address_error)) }
                } else null,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_address_input")
            )
        }
    }
}

@Composable
private fun BillSummaryCard(
    subtotal: Double,
    deliveryFee: Double,
    tax: Double,
    total: Double
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.bill_summary_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            BillLine(stringResource(R.string.subtotal_label), formatCurrency(subtotal))
            BillLine(
                label = stringResource(R.string.delivery_fee_label),
                value = if (deliveryFee == 0.0) stringResource(R.string.free_label) else formatCurrency(deliveryFee),
                highlightValue = deliveryFee == 0.0
            )
            BillLine(stringResource(R.string.tax_label), formatCurrency(tax))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.total_label),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatCurrency(total),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun BillLine(
    label: String,
    value: String,
    highlightValue: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (highlightValue) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PaymentMethodCard(
    selectedMethod: String,
    onMethodSelected: (String) -> Unit
) {
    val options = listOf(
        Triple(
            OrderEntity.PAYMENT_COD,
            stringResource(R.string.payment_cod_desc),
            Icons.Rounded.Payments
        ),
        Triple(
            OrderEntity.PAYMENT_UPI_DEMO,
            stringResource(R.string.payment_upi_desc),
            Icons.Rounded.AccountBalanceWallet
        ),
        Triple(
            OrderEntity.PAYMENT_CARD_DEMO,
            stringResource(R.string.payment_card_desc),
            Icons.Rounded.CreditCard
        )
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.payment_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TagPill(
                    text = stringResource(R.string.payment_demo_badge),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = stringResource(R.string.payment_demo_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            options.forEach { (method, description, icon) ->
                val selected = method == selectedMethod
                Surface(
                    onClick = { onMethodSelected(method) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_option_${method.lowercase().replace(" ", "_").replace("(", "").replace(")", "")}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = method,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { onMethodSelected(method) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary,
                                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}
