package com.example.marketgo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.marketgo.model.Product
import com.example.marketgo.model.TemporaryData
import com.example.marketgo.ui.components.MarketSearchBar
import com.example.marketgo.ui.components.ProductCard
import com.example.marketgo.ui.theme.MarketGoTheme
import com.example.marketgo.viewmodel.MarketViewModel
import com.example.marketgo.viewmodel.ProductsUiState

@Composable
fun MainScreen(viewModel: MarketViewModel) {
    val uiState by viewModel.productsUiState.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val products by viewModel.filteredProducts.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val quantities by viewModel.basketQuantities.collectAsState()

    MainScreenContent(
        uiState = uiState,
        query = query,
        products = products,
        favoriteIds = favoriteIds,
        quantities = quantities,
        onQueryChange = viewModel::onSearchQueryChange,
        onFavoriteClick = viewModel::toggleFavorite,
        onAddToBasketClick = viewModel::addToBasket,
        onDecreaseClick = viewModel::decreaseQuantity,
        onRetryClick = viewModel::retry
    )
}

@Composable
fun MainScreenContent(
    uiState: ProductsUiState,
    query: String,
    products: List<Product>,
    favoriteIds: Set<Int>,
    onQueryChange: (String) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onAddToBasketClick: (Product) -> Unit,
    onRetryClick: () -> Unit,
    quantities: Map<Int, Int> = emptyMap(),
    onDecreaseClick: (Int) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Market Go",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        MarketSearchBar(query = query, onQueryChange = onQueryChange)
        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            is ProductsUiState.Loading -> LoadingMessage()

            is ProductsUiState.Error -> StateMessage(
                icon = Icons.Filled.CloudOff,
                title = "Something went wrong",
                subtitle = uiState.message,
                buttonText = "Retry",
                onButtonClick = onRetryClick
            )

            is ProductsUiState.Empty -> StateMessage(
                icon = Icons.Outlined.ShoppingBasket,
                title = "No products available",
                subtitle = "The store is empty right now",
                buttonText = "Refresh",
                onButtonClick = onRetryClick
            )

            is ProductsUiState.Success -> {
                if (products.isEmpty()) {
                    StateMessage(
                        icon = Icons.Filled.SearchOff,
                        title = "Product not found",
                        subtitle = "Nothing matches \"$query\""
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(products, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                isFavorite = product.id in favoriteIds,
                                onFavoriteClick = { onFavoriteClick(product.id) },
                                onAddToBasketClick = { onAddToBasketClick(product) },
                                quantity = quantities[product.id] ?: 0,
                                onDecreaseClick = { onDecreaseClick(product.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Loading products...",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun StateMessage(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (buttonText != null && onButtonClick != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onButtonClick) {
                    Text(buttonText)
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun MainSuccessPreview() {
    MarketGoTheme {
        MainScreenContent(
            uiState = ProductsUiState.Success(TemporaryData.products.take(8)),
            query = "",
            products = TemporaryData.products.take(8),
            favoriteIds = setOf(1, 4),
            quantities = mapOf(1 to 2, 3 to 1),
            onQueryChange = {},
            onFavoriteClick = {},
            onAddToBasketClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun MainNotFoundPreview() {
    MarketGoTheme {
        MainScreenContent(
            uiState = ProductsUiState.Success(TemporaryData.products),
            query = "sushi",
            products = emptyList(),
            favoriteIds = emptySet(),
            onQueryChange = {},
            onFavoriteClick = {},
            onAddToBasketClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun MainLoadingPreview() {
    MarketGoTheme {
        MainScreenContent(
            uiState = ProductsUiState.Loading,
            query = "",
            products = emptyList(),
            favoriteIds = emptySet(),
            onQueryChange = {},
            onFavoriteClick = {},
            onAddToBasketClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun MainErrorPreview() {
    MarketGoTheme {
        MainScreenContent(
            uiState = ProductsUiState.Error("No internet connection"),
            query = "",
            products = emptyList(),
            favoriteIds = emptySet(),
            onQueryChange = {},
            onFavoriteClick = {},
            onAddToBasketClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun MainEmptyPreview() {
    MarketGoTheme {
        MainScreenContent(
            uiState = ProductsUiState.Empty,
            query = "",
            products = emptyList(),
            favoriteIds = emptySet(),
            onQueryChange = {},
            onFavoriteClick = {},
            onAddToBasketClick = {},
            onRetryClick = {}
        )
    }
}