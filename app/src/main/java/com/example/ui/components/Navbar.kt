package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LuxuryBlack
import com.example.ui.theme.LuxuryBorder
import com.example.ui.theme.LuxuryCharcoal
import com.example.ui.theme.LuxuryGold
import com.example.viewmodel.Screen

@Composable
fun LuxuryBottomBar(
    currentScreen: Screen,
    cartCount: Int,
    onTabSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(LuxuryBlack)) {
        HorizontalDivider(color = LuxuryBorder, thickness = 0.5.dp)
        Surface(
            color = LuxuryCharcoal,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding() // Mandatory for safe notch/gesture pill distance
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
            val isHome = currentScreen is Screen.Home
            val isList = currentScreen is Screen.ProductList
            val isFavorites = currentScreen is Screen.Favorites
            val isCart = currentScreen is Screen.Cart || currentScreen is Screen.CheckoutSuccess

            NavbarItem(
                label = "HOME",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                selected = isHome,
                testTag = "tab_home",
                onClick = { onTabSelected(Screen.Home) }
            )

            NavbarItem(
                label = "SHOP",
                selectedIcon = Icons.Filled.LocalMall,
                unselectedIcon = Icons.Outlined.LocalMall,
                selected = isList,
                testTag = "tab_shop",
                onClick = { onTabSelected(Screen.ProductList) }
            )

            NavbarItem(
                label = "FAVES",
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder,
                selected = isFavorites,
                testTag = "tab_faves",
                onClick = { onTabSelected(Screen.Favorites) }
            )

            NavbarItem(
                label = "CART",
                selectedIcon = Icons.Filled.ShoppingBag,
                unselectedIcon = Icons.Outlined.ShoppingBag,
                selected = isCart,
                badgeCount = cartCount,
                testTag = "tab_cart",
                onClick = { onTabSelected(Screen.Cart) }
            )
        }
    }
}
}

@Composable
fun RowScope.NavbarItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    badgeCount: Int = 0
) {
    val duration = 250
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.15f else 1.0f,
        animationSpec = tween(duration),
        label = "tab_scale"
    )

    val iconColor by animateColorAsState(
        targetValue = if (selected) LuxuryGold else Color.White.copy(alpha = 0.5f),
        animationSpec = tween(duration),
        label = "tab_color"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .scale(scale)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = LuxuryGold.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )

                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 6.dp, y = (-4).dp)
                            .background(LuxuryGold, CircleShape)
                            .size(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            color = LuxuryBlack,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(3.dp))
            
            Text(
                text = label,
                color = iconColor,
                fontSize = 9.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

