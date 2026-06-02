package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FeaturedPlayList
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.HeartBroken
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Categories
import com.example.model.LuxuryProducts
import com.example.model.Product
import com.example.ui.theme.*
import com.example.ui.components.GembagLogo
import com.example.viewmodel.Screen
import com.example.viewmodel.ShopViewModel

@Composable
fun FavoritesScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val likedIds by viewModel.likedProductIds.collectAsState()
    val favoritedProducts = LuxuryProducts.filter { likedIds.contains(it.id) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // FAVORITES HEADER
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
                    
                    Text(
                        text = "WISHLIST",
                        color = LuxuryWhite.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = "${favoritedProducts.size} Fine pieces bookmarked",
                    color = LuxuryGoldMuted,
                    fontSize = 10.sp,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            // FAVS GRID
            if (favoritedProducts.isEmpty()) {
                EmptyFavoritesState(onExplore = {
                    viewModel.selectedCategory.value = Categories.ALL
                    viewModel.navigateTo(Screen.ProductList)
                })
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("favorites_grid"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favoritedProducts, key = { it.id }) { product ->
                        GridProductCard(
                            product = product,
                            isLiked = true,
                            onClick = { viewModel.navigateTo(Screen.ProductDetail(product.id)) },
                            onLikeClick = { viewModel.toggleFavorite(product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyFavoritesState(onExplore: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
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
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = LuxuryGoldMuted,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your Wardrobe Wishlist is Empty",
            color = LuxuryWhite,
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Browse the collections and tap the heart icon on rings, necklaces, or fine purses to save them in your vault.",
            color = LuxuryGrey,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onExplore,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = LuxuryWhite,
                contentColor = LuxuryBlack
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(44.dp)
                .testTag("empty_favorites_explore_button")
        ) {
            Text(
                text = "DISCOVER THE RELEASES",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = LuxuryBlack,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}
