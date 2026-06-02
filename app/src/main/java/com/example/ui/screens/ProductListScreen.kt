package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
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
import com.example.model.Product
import com.example.ui.components.LuxuryImage
import com.example.ui.components.GembagLogo
import com.example.ui.theme.*
import com.example.viewmodel.Screen
import com.example.viewmodel.ShopViewModel
import com.example.viewmodel.SortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.filteredProducts.collectAsState(initial = emptyList())
    val activeCategory by viewModel.selectedCategory.collectAsState()
    val activeSortOption by viewModel.activeSort.collectAsState()
    val searchQueryText by viewModel.searchQuery.collectAsState()
    val likedIds by viewModel.likedProductIds.collectAsState()
    
    var showSortMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // STATIC HEADER WITH SEARCH BAR
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LuxuryCharcoal)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GembagLogo(showSubLabel = false, logoSize = 32.dp)
                    
                    Text(
                        text = "CATALOGUE",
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
                    text =Categories.getCategoryDescription(activeCategory),
                    color = LuxuryGoldMuted,
                    fontSize = 10.sp,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Luxury Minimal Search bar
                TextField(
                    value = searchQueryText,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = {
                        Text(
                            text = "Search collections...",
                            color = LuxuryGrey.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = LuxuryGold,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQueryText.isNotBlank()) {
                            IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = LuxuryWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = LuxuryDarkGrey,
                        unfocusedContainerColor = LuxuryDarkGrey,
                        disabledContainerColor = LuxuryDarkGrey,
                        focusedTextColor = LuxuryWhite,
                        unfocusedTextColor = LuxuryWhite,
                        cursorColor = LuxuryGold,
                        focusedIndicatorColor = LuxuryGold,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("catalog_search_bar")
                )
            }

            // STICKY FILTER ELEMENT ROW
            StickyFilterRow(
                activeCategory = activeCategory,
                activeSort = activeSortOption,
                onCategoryClick = { viewModel.selectedCategory.value = it },
                onSortClick = { showSortMenu = true }
            )

            // Dynamic Sort Selector drop down
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    modifier = Modifier
                        .background(LuxuryCharcoal)
                        .border(0.5.dp, LuxuryBorder, RoundedCornerShape(8.dp))
                ) {
                    SortOption.values().forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option.title,
                                    color = if (option == activeSortOption) LuxuryGold else LuxuryWhite,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (option == activeSortOption) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                viewModel.activeSort.value = option
                                showSortMenu = false
                            },
                            modifier = Modifier.background(LuxuryCharcoal)
                        )
                    }
                }
            }

            // 2-COLUMN CATALOG GRID VIEW
            if (products.isEmpty()) {
                EmptySearchState(searchQueryText)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("products_grid"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(products, key = { it.id }) { product ->
                        GridProductCard(
                            product = product,
                            isLiked = likedIds.contains(product.id),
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
fun StickyFilterRow(
    activeCategory: String,
    activeSort: SortOption,
    onCategoryClick: (String) -> Unit,
    onSortClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LuxuryBlack)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sliding horizontal Category Selector Capsules
        LazyRow(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Categories.list) { category ->
                val selected = category == activeCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) LuxuryGold else LuxuryCharcoal)
                        .border(
                            0.5.dp,
                            if (selected) LuxuryGold else LuxuryBorder,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onCategoryClick(category) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category.uppercase(),
                        color = if (selected) LuxuryBlack else LuxuryWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Action Sort-by Button
        IconButton(
            onClick = onSortClick,
            modifier = Modifier
                .padding(end = 16.dp)
                .background(LuxuryCharcoal, RoundedCornerShape(8.dp))
                .border(0.5.dp, LuxuryBorder, RoundedCornerShape(8.dp))
                .size(36.dp)
                .testTag("sort_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Sort,
                contentDescription = "Sort Options",
                tint = LuxuryGold
            )
        }
    }
}

@Composable
fun GridProductCard(
    product: Product,
    isLiked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, LuxuryBorderSoft, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = LuxuryCharcoal),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LuxuryDarkGrey)
            ) {
                LuxuryImage(
                    imageUrl = product.imageUrls.firstOrNull() ?: "",
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Trending indicator badge
                if (product.isTrending) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                            .border(0.5.dp, LuxuryGold, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "TRENDING",
                            color = LuxuryGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Heart favorite tag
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
                        contentDescription = "Save jewelry or purse",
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
                    letterSpacing = 1.sp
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
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = LuxuryGold,
                            modifier = Modifier.size(11.dp)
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
fun EmptySearchState(query: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .background(LuxuryCharcoal, CircleShape)
                .size(72.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = null,
                tint = LuxuryGold,
                modifier = Modifier.size(32.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Fine Piece Unmatched",
            color = LuxuryWhite,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(6.dp))
        
        Text(
            text = "No items matching \"$query\" exist in our current vault. Try searching of luxury metals, styles or bags.",
            color = LuxuryGrey,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            fontSize = 12.sp
        )
    }
}
