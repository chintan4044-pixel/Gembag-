package com.example.ui.screens

import android.widget.Space
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LuxuryProducts
import com.example.model.Product
import com.example.ui.components.LuxuryImage
import com.example.ui.theme.*
import com.example.viewmodel.Screen
import com.example.viewmodel.ShopViewModel

@Composable
fun ProductDetailScreen(
    productId: String,
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val product = LuxuryProducts.firstOrNull { it.id == productId }
    val likedIds by viewModel.likedProductIds.collectAsState()
    val isLiked = likedIds.contains(productId)
    
    var selectedImageIndex by remember { mutableStateOf(0) }
    var showAddedNotification by remember { mutableStateOf(false) }

    if (product == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LuxuryBlack),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Product not found", color = LuxuryWhite)
            Button(onClick = { viewModel.navigateBack() }) {
                Text("Go Back")
            }
        }
        return
    }

    // Trigger notification animation timer
    LaunchedEffect(showAddedNotification) {
        if (showAddedNotification) {
            kotlinx.coroutines.delay(2000)
            showAddedNotification = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            
            // FULL SCREEN FLUID CAROUSEL VIEW
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
            ) {
                // Main Slide Image
                LuxuryImage(
                    imageUrl = product.imageUrls.getOrNull(selectedImageIndex) ?: "",
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Bottom gradient scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    LuxuryBlack.copy(alpha = 0.6f),
                                    LuxuryBlack
                                ),
                                startY = 320f,
                                endY = Float.MAX_VALUE
                            )
                        )
                )

                // Sticky Detail Navbar Overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        modifier = Modifier
                            .background(LuxuryBlack.copy(alpha = 0.5f), CircleShape)
                            .size(40.dp)
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Return",
                            tint = LuxuryGold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(LuxuryBlack.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .border(0.5.dp, LuxuryBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = product.category.uppercase(),
                            color = LuxuryGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    IconButton(
                        onClick = { viewModel.toggleFavorite(product.id) },
                        modifier = Modifier
                            .background(LuxuryBlack.copy(alpha = 0.5f), CircleShape)
                            .size(40.dp)
                            .testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Save Item",
                            tint = if (isLiked) LuxuryGold else LuxuryWhite
                        )
                    }
                }

                // Slider Dot Indicators
                if (product.imageUrls.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        product.imageUrls.forEachIndexed { index, _ ->
                            val active = index == selectedImageIndex
                            Box(
                                modifier = Modifier
                                    .size(if (active) 10.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) LuxuryGold else LuxuryGrey.copy(alpha = 0.5f))
                                    .clickable { selectedImageIndex = index }
                            )
                        }
                    }
                }
            }

            // DETAILED CONTENT ZONE
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                // Name & Rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            color = LuxuryWhite,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Normal,
                                fontFamily = FontFamily.Serif,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Price & Review Count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${String.format("%,.0f", product.price)}",
                        color = LuxuryGold,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 26.sp,
                            color = LuxuryGold,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(
                        modifier = Modifier
                            .background(LuxuryCharcoal, RoundedCornerShape(8.dp))
                            .border(0.5.dp, LuxuryBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star rating",
                            tint = LuxuryGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${product.rating}",
                            color = LuxuryWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${product.reviewCount} reviews)",
                            color = LuxuryGrey,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Editorial Split divider
                Divider(color = LuxuryBorder, thickness = 0.5.dp)

                Spacer(modifier = Modifier.height(20.dp))

                // Editorial description
                Text(
                    text = "THE ARTISTRY",
                    color = LuxuryGoldMuted,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = product.description,
                    color = LuxuryGrey,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 22.sp,
                        color = LuxuryWhite.copy(alpha = 0.85f)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // SPECS CHECKLIST BULLETS
                Text(
                    text = "SPECIFICATIONS",
                    color = LuxuryGoldMuted,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.details.forEach { detail ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "• ",
                                color = LuxuryGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = detail,
                                color = LuxuryGrey,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 18.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // LUXURY WARRANTY VALUE PROPOSITIONS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LuxuryCharcoal, RoundedCornerShape(8.dp))
                        .border(0.5.dp, LuxuryBorder, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("FREE COURIER", color = LuxuryGold, fontSize = 9.sp, style = MaterialTheme.typography.labelMedium)
                        Text("Worldwide Insured", color = LuxuryGrey, fontSize = 10.sp, style = MaterialTheme.typography.bodySmall)
                    }
                    Box(modifier = Modifier.background(LuxuryBorder).width(1.dp).height(24.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("24K ACCENTS", color = LuxuryGold, fontSize = 9.sp, style = MaterialTheme.typography.labelMedium)
                        Text("Certified Quality", color = LuxuryGrey, fontSize = 10.sp, style = MaterialTheme.typography.bodySmall)
                    }
                    Box(modifier = Modifier.background(LuxuryBorder).width(1.dp).height(24.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("GIA REGISTER", color = LuxuryGold, fontSize = 9.sp, style = MaterialTheme.typography.labelMedium)
                        Text("Sealed Booklet", color = LuxuryGrey, fontSize = 10.sp, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Spacer(modifier = Modifier.height(140.dp)) // Extra layout cushion for navigation bars
            }
        }

        // FLOATING STICKY ACTION PANEL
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
                    .navigationBarsPadding() // Keep clear of system nav gestures
            ) {
                HorizontalDivider(color = LuxuryBorder, thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                // Add to Cart (Black/Gray Satin Core)
                OutlinedButton(
                    onClick = {
                        viewModel.addToCart(product.id)
                        showAddedNotification = true
                    },
                    border = BorderStroke(1.dp, LuxuryGold),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = LuxuryGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("add_to_cart_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ADD TO CART",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = LuxuryGold,
                            letterSpacing = 1.sp
                        )
                    )
                }

                // Buy Now (Pure Luxury Metallic Gold)
                Button(
                    onClick = {
                        viewModel.addToCart(product.id)
                        viewModel.navigateTo(Screen.Cart)
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryWhite,
                        contentColor = LuxuryBlack
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(46.dp)
                        .testTag("buy_now_button")
                ) {
                    Text(
                        text = "BUY NOW",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = LuxuryBlack,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }
        }

        // REAL-TIME NOTIFICATION POPUP
        AnimatedVisibility(
            visible = showAddedNotification,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -100 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -100 }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(LuxuryGold, RoundedCornerShape(24.dp))
                    .border(0.5.dp, LuxuryWhite, RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocalMall,
                        contentDescription = null,
                        tint = LuxuryBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Added to your Vault Cart",
                        color = LuxuryBlack,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
