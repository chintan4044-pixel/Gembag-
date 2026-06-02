package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.model.LuxuryProducts
import com.example.model.Product
import com.example.ui.components.LuxuryImage
import com.example.ui.components.GembagLogo
import com.example.ui.theme.*
import com.example.viewmodel.Screen
import com.example.viewmodel.ShopViewModel

@Composable
fun HomeScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val likedIds by viewModel.likedProductIds.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // BRAND HEADER BAR
            BrandHeaderBar(
                onCartClick = { viewModel.navigateTo(Screen.Cart) },
                onFavoritesClick = { viewModel.navigateTo(Screen.Favorites) }
            )

            // HERO STATEMENT BANNER
            LuxuryHeroBanner(
                onShopClick = {
                    viewModel.selectedCategory.value = Categories.ALL
                    viewModel.navigateTo(Screen.ProductList)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // CATEGORIES SECTION
            CategorySection(
                onCategorySelect = { category ->
                    viewModel.selectedCategory.value = category
                    viewModel.navigateTo(Screen.ProductList)
                }
            )

            Spacer(modifier = Modifier.height(36.dp))

            // TRENDING NOW HORIZONTAL SHELF
            TrendingShelf(
                title = "BEST SELLERS",
                subtitle = "Most coveted heirloom pieces",
                products = LuxuryProducts.filter { it.isBestSeller },
                likedIds = likedIds,
                onProductClick = { p -> viewModel.navigateTo(Screen.ProductDetail(p.id)) },
                onLikeToggle = { p -> viewModel.toggleFavorite(p.id) }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // BRAND EDITORIAL STATEMENT
            EditorialSection()

            Spacer(modifier = Modifier.height(36.dp))

            // NEW ARRIVALS / SECOND SHELF
            TrendingShelf(
                title = "TRENDING CURATIONS",
                subtitle = "Seasonal releases selected by our editors",
                products = LuxuryProducts.filter { it.isTrending },
                likedIds = likedIds,
                onProductClick = { p -> viewModel.navigateTo(Screen.ProductDetail(p.id)) },
                onLikeToggle = { p -> viewModel.toggleFavorite(p.id) }
            )

            Spacer(modifier = Modifier.height(100.dp)) // Padding for BottomBar space
        }
    }
}

@Composable
fun BrandHeaderBar(
    onCartClick: () -> Unit,
    onFavoritesClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GembagLogo()

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(
                onClick = onFavoritesClick,
                modifier = Modifier
                    .background(LuxuryCharcoal, CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorites",
                    tint = LuxuryGold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun LuxuryHeroBanner(
    onShopClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(340.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(0.5.dp, LuxuryBorder, RoundedCornerShape(24.dp))
    ) {
        // Hero Unsplash luxury background image
        LuxuryImage(
            imageUrl = "https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&q=80&w=600",
            contentDescription = "Luxury Jewelry Hero",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Overlay with gradient for elegance and high-contrast text rendering
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LuxuryBlack.copy(alpha = 0.3f),
                            LuxuryBlack.copy(alpha = 0.85f)
                        ),
                        startY = 0f,
                        endY = Float.MAX_VALUE
                    )
                )
        )

        // Text & CTA content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "THE SUMMER EDIT",
                color = LuxuryGold,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.5.sp
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Celestial\nRadiance",
                color = LuxuryWhite,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 36.sp,
                    fontFamily = FontFamily.Serif
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onShopClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LuxuryWhite,
                    contentColor = LuxuryBlack
                ),
                shape = CircleShape,
                modifier = Modifier
                    .height(40.dp)
                    .testTag("shop_collection_cta")
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SHOP THE COLLECTION",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = LuxuryBlack,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = null,
                        tint = LuxuryBlack,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategorySection(
    onCategorySelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CURATED CATEGORIES",
                color = LuxuryWhite.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    fontSize = 12.sp
                )
            )
            Text(
                text = "VIEW ALL",
                color = LuxuryGold,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                modifier = Modifier.clickable { onCategorySelect(Categories.ALL) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display category selection circles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val validCategories = Categories.list.filter { it != Categories.ALL }
            
            validCategories.forEach { category ->
                val (imageUrl, label) = when (category) {
                    Categories.HANDBAGS -> Pair("https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&q=80&w=200", "CLUTCHES")
                    Categories.NECKLACES -> Pair("https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?auto=format&fit=crop&q=80&w=200", "NECKLACES")
                    Categories.RINGS -> Pair("https://images.unsplash.com/photo-1605100804763-247f67b3557e?auto=format&fit=crop&q=80&w=200", "RINGS")
                    Categories.BRACELETS -> Pair("https://images.unsplash.com/photo-1611591437281-460bfbe1220a?auto=format&fit=crop&q=80&w=200", "BRACELETS")
                    else -> Pair("", "ALL")
                }

                Column(
                    modifier = Modifier
                        .clickable { onCategorySelect(category) }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(LuxuryDarkGrey)
                            .border(1.dp, if (category == Categories.HANDBAGS) LuxuryGold.copy(alpha = 0.3f) else LuxuryWhite.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        LuxuryImage(
                            imageUrl = imageUrl,
                            contentDescription = label,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.2f))
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = label,
                        color = if (category == Categories.HANDBAGS) LuxuryGold else LuxuryWhite.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun TrendingShelf(
    title: String,
    subtitle: String,
    products: List<Product>,
    likedIds: Set<String>,
    onProductClick: (Product) -> Unit,
    onLikeToggle: (Product) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = title,
                    color = LuxuryGold,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.5.sp
                    )
                )
                Text(
                    text = subtitle,
                    color = LuxuryGrey,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Light)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(products, key = { it.id }) { product ->
                ShelfProductCard(
                    product = product,
                    isLiked = likedIds.contains(product.id),
                    onClick = { onProductClick(product) },
                    onLikeClick = { onLikeToggle(product) }
                )
            }
        }
    }
}

@Composable
fun ShelfProductCard(
    product: Product,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(175.dp)
            .border(0.5.dp, LuxuryBorderSoft, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = LuxuryCharcoal),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LuxuryDarkGrey)
            ) {
                LuxuryImage(
                    imageUrl = product.imageUrls.firstOrNull() ?: "",
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Hot Seller Badge tag
                if (product.isBestSeller) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(LuxuryGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "LIMITED",
                            color = LuxuryBlack,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Transparent Love Badge
                IconButton(
                    onClick = onLikeClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(LuxuryBlack.copy(alpha = 0.5f), CircleShape)
                        .size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Save Item",
                        tint = if (isLiked) LuxuryGold else LuxuryWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
            ) {
                Text(
                    text = product.category.uppercase(),
                    color = LuxuryGoldMuted,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = product.name,
                    color = LuxuryWhite,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = FontFamily.Serif
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${String.format("%,.0f", product.price)}",
                        color = LuxuryGold,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = product.rating.toString(),
                            color = LuxuryGrey,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .background(LuxuryCharcoal, RoundedCornerShape(12.dp))
            .border(0.5.dp, LuxuryBorder, RoundedCornerShape(12.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "“Simplicity is the keynote of all true elegance.”",
                color = LuxuryGoldBright,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 18.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "At GEMBAG, we build curated pieces honoring minimalist geometries. Working strictly with Florence leather ateliers and certified ethical mines, each purse and band is hand-finished with high-society care.",
                color = LuxuryGrey,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .background(LuxuryGold, CircleShape)
                    .width(40.dp)
                    .height(1.dp)
            )
        }
    }
}
