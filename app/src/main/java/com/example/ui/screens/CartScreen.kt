package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Categories
import com.example.ui.components.LuxuryImage
import com.example.ui.components.GembagLogo
import com.example.ui.theme.*
import com.example.viewmodel.CartItem
import com.example.viewmodel.Screen
import com.example.viewmodel.ShopViewModel
import java.util.UUID

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CartScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState(initial = emptyList())
    val metrics by viewModel.cartMetrics.collectAsState(initial = com.example.viewmodel.CartMetrics(0.0, 0.0, 0.0, 0.0, 0))
    val giftWrap by viewModel.luxuryGiftWrap.collectAsState()
    val screenStack by viewModel.screenStack.collectAsState()
    
    val isSuccessScreen = screenStack.lastOrNull() is Screen.CheckoutSuccess

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBlack)
    ) {
        if (isSuccessScreen) {
            // SHOW THE STUNNING CHECKOUT SUCCESS PAGE
            CheckoutSuccessScreen(onContinue = { viewModel.navigateToTab(Screen.Home) })
        } else if (cartItems.isEmpty()) {
            // EMPTY CART CANVAS STATE
            EmptyCartState(onExplore = {
                viewModel.selectedCategory.value = Categories.ALL
                viewModel.navigateTo(Screen.ProductList)
            })
        } else {
            // REGULAR SOLID CART VIEW
            Column(modifier = Modifier.fillMaxSize()) {
                
                // CART HEADER
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LuxuryCharcoal)
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GembagLogo(showSubLabel = false, logoSize = 32.dp)
                        
                        IconButton(
                            onClick = { viewModel.clearCart() },
                            modifier = Modifier
                                .background(LuxuryDarkGrey, CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Clear cart",
                                tint = Color.Red.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(2.dp))
                    
                    Text(
                        text = "${metrics.itemCount} Fine piece(s) selected",
                        color = LuxuryGoldMuted,
                        fontSize = 10.sp,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                // SCROLLABLE LIST OF ITEMS AND CHECKS
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("cart_items_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems, key = { it.product.id }) { item ->
                        CartProductRow(
                            item = item,
                            onAdd = { viewModel.addToCart(item.product.id) },
                            onSubtract = { viewModel.subtractFromCart(item.product.id) },
                            onRemove = { viewModel.removeFromCart(item.product.id) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // GIFT WRAPPING TOGGLE CARD
                        GiftWrapCard(
                            enabled = giftWrap,
                            onCheckedChange = { viewModel.luxuryGiftWrap.value = it }
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))

                        // PRICE BREAKDOWN SUMMARY
                        PriceReceiptSection(
                            subtotal = metrics.subtotal,
                            shipping = metrics.shipping,
                            giftWrapFee = metrics.giftWrapFee,
                            total = metrics.total
                        )

                        Spacer(modifier = Modifier.height(120.dp)) // Padding for baseline action bar
                    }
                }
            }

            // STICKY BOTTOM CHECKOUT TRIGGER
            if (cartItems.isNotEmpty()) {
                Surface(
                    color = LuxuryCharcoal,
                    tonalElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding() // Gesture safe zone
                    ) {
                        HorizontalDivider(color = LuxuryBorder, thickness = 0.5.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Button(
                                onClick = { viewModel.checkout() },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LuxuryWhite,
                                    contentColor = LuxuryBlack
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("secure_checkout_button")
                            ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = LuxuryBlack,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SECURE COURIER CHECKOUT • $${String.format("%,.0f", metrics.total)}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryBlack,
                                        fontSize = 11.sp,
                                        letterSpacing = 1.2.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

}

@Composable
fun CartProductRow(
    item: CartItem,
    onAdd: () -> Unit,
    onSubtract: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, LuxuryBorderSoft, RoundedCornerShape(16.dp))
            .testTag("cart_item_${item.product.id}"),
        colors = CardDefaults.cardColors(containerColor = LuxuryCharcoal),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Small product avatar thumb
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LuxuryDarkGrey)
                    .border(0.5.dp, LuxuryBorderSoft, RoundedCornerShape(12.dp))
            ) {
                LuxuryImage(
                    imageUrl = item.product.imageUrls.firstOrNull() ?: "",
                    contentDescription = item.product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Body specifications
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.category.uppercase(),
                    color = LuxuryGoldMuted,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Text(
                    text = item.product.name,
                    color = LuxuryWhite,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = FontFamily.Serif
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$${String.format("%,.0f", item.product.price)} each",
                    color = LuxuryGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                // Quantity counter adjusters
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onSubtract,
                        modifier = Modifier
                            .background(LuxuryDarkGrey, CircleShape)
                            .size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Reduce Quantity",
                            tint = LuxuryWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    Text(
                        text = "${item.quantity}",
                        color = LuxuryWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = onAdd,
                        modifier = Modifier
                            .background(LuxuryDarkGrey, CircleShape)
                            .size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase Quantity",
                            tint = LuxuryWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            // Remove totally action x icon
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .background(LuxuryDarkGrey.copy(alpha = 0.5f), CircleShape)
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete from collection",
                    tint = LuxuryGrey,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun GiftWrapCard(
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, LuxuryBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = LuxuryCharcoal),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(LuxuryGold.copy(alpha = 0.1f), CircleShape)
                        .size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CardGiftcard,
                        contentDescription = null,
                        tint = LuxuryGold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "LUXURY BOX & SATIN RIBBON",
                        color = LuxuryWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Wax-sealed custom envelope & gold trim styling.",
                        color = LuxuryGrey,
                        fontSize = 11.sp,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Switch(
                checked = enabled,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = LuxuryBlack,
                    checkedTrackColor = LuxuryGold,
                    uncheckedThumbColor = LuxuryGrey,
                    uncheckedTrackColor = LuxuryDarkGrey
                )
            )
        }
    }
}

@Composable
fun PriceReceiptSection(
    subtotal: Double,
    shipping: Double,
    giftWrapFee: Double,
    total: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, LuxuryBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = LuxuryCharcoal),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "VALUATION RECEIPTS",
                color = LuxuryGold,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            )

            Divider(color = LuxuryBorder, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Curation Subtotal", color = LuxuryGrey, fontSize = 13.sp)
                Text(
                    text = "$${String.format("%,.0f", subtotal)}",
                    color = LuxuryWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Satin Bow Packaging", color = LuxuryGrey, fontSize = 13.sp)
                Text(
                    text = "COMPLIMENTARY",
                    color = LuxuryGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Armored Air Courier", color = LuxuryGrey, fontSize = 13.sp)
                Text(
                    text = "COMPLIMENTARY",
                    color = LuxuryGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Divider(color = LuxuryBorder, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL VALUATION",
                    color = LuxuryWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "$${String.format("%,.0f", total)}",
                    color = LuxuryGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EmptyCartState(onExplore: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .background(LuxuryCharcoal, CircleShape)
                .size(90.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Inbox,
                contentDescription = null,
                tint = LuxuryGold,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your Luxury Vault is Empty",
            color = LuxuryWhite,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Fine items you collect from the catalog will appear here for checkout and GIA certification verification.",
            color = LuxuryGrey,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onExplore,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LuxuryGold,
                contentColor = LuxuryBlack
            ),
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(48.dp)
                .testTag("empty_cart_explore_button")
        ) {
            Text(
                text = "OPEN THE ARCHIVES",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = LuxuryBlack
                )
            )
        }
    }
}

@Composable
fun CheckoutSuccessScreen(
    onContinue: () -> Unit
) {
    val orderNumber = remember { "GB-${(1000..9999).random()}-${('A'..'Z').random()}${('A'..'Z').random()}" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .background(LuxuryGold.copy(alpha = 0.15f), CircleShape)
                .border(1.dp, LuxuryGold, CircleShape)
                .size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = "Success",
                tint = LuxuryGold,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "ACQUISITION SECURED",
            color = LuxuryGold,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                fontSize = 14.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your order is dispatched",
            color = LuxuryWhite,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 24.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Order confirmation ID: $orderNumber",
            color = LuxuryGoldMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, LuxuryBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = LuxuryCharcoal),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "RECEIPT SUMMARY",
                    color = LuxuryGoldBright,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                
                Text(
                    text = "Delivery Method: Insured armored flight cargo",
                    color = LuxuryGrey,
                    fontSize = 12.sp
                )
                Text(
                    text = "Destination: Verified Gembag Royal Vault Box",
                    color = LuxuryGrey,
                    fontSize = 12.sp
                )
                Text(
                    text = "Packaging: Hand-polished wax seal wax box",
                    color = LuxuryGrey,
                    fontSize = 12.sp
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                Divider(color = LuxuryBorder, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Thank you for shopping at GEMBAG. Your insurance seal certificate documentation will arrive in your email within 15 minutes.",
                    color = LuxuryGrey,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onContinue,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LuxuryGold,
                contentColor = LuxuryBlack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("checkout_continue_button")
        ) {
            Text(
                text = "RETURN TO ATELIER",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = LuxuryBlack
                )
            )
        }
    }
}
