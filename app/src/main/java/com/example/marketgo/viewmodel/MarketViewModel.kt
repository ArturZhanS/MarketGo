package com.example.marketgo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketgo.data1.remote.repository.BasketRepository
import com.example.marketgo.data1.remote.repository.ProductsRepository
import com.example.marketgo.model.BasketItem
import com.example.marketgo.model.Category
import com.example.marketgo.model.Order
import com.example.marketgo.model.Product
import com.example.marketgo.model.TemporaryData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import com.example.marketgo.data1.remote.repository.UserPreferencesRepository

class MarketViewModel(
    private val productsRepository: ProductsRepository,
    private val basketRepository: BasketRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _productsUiState = MutableStateFlow<ProductsUiState>(ProductsUiState.Loading)
    val productsUiState: StateFlow<ProductsUiState> = _productsUiState.asStateFlow()

    val products: StateFlow<List<Product>> = _productsUiState
        .map { state -> if (state is ProductsUiState.Success) state.products else emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _productsUiState.value = ProductsUiState.Loading
            _productsUiState.value = try {
                val list = productsRepository.getProducts()
                if (list.isEmpty()) ProductsUiState.Empty else ProductsUiState.Success(list)
            } catch (e: IOException) {
                ProductsUiState.Error("No internet connection")
            } catch (e: HttpException) {
                ProductsUiState.Error("Server error ${e.code()}")
            } catch (e: SerializationException) {
                ProductsUiState.Error("Could not read the server data")
            }
        }
    }

    fun retry() {
        loadProducts()
    }

    val categories: List<Category> = TemporaryData.categories

    fun getCategory(id: Int): Category? = categories.find { it.id == id }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> =
        combine(products, _searchQuery) { list, query ->
            val text = query.trim()
            if (text.isEmpty()) list
            else list.filter { it.name.contains(text, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    val favoriteProducts: StateFlow<List<Product>> =
        combine(products, _favoriteIds) { list, ids ->
            list.filter { it.id in ids }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun toggleFavorite(productId: Int) {
        _favoriteIds.update { ids ->
            if (productId in ids) ids - productId else ids + productId
        }
    }

    val basket: StateFlow<List<BasketItem>> = basketRepository.getBasketStream()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val totalPrice: StateFlow<Int> = basket
        .map { items -> items.sumOf { it.totalPrice } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 0)

    val totalCount: StateFlow<Int> = basket
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 0)

    fun addToBasket(product: Product) {
        viewModelScope.launch { basketRepository.addProduct(product) }
    }

    fun decreaseQuantity(productId: Int) {
        viewModelScope.launch { basketRepository.decreaseQuantity(productId) }
    }

    fun removeFromBasket(productId: Int) {
        viewModelScope.launch { basketRepository.removeProduct(productId) }
    }

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun completePurchase() {
        viewModelScope.launch {
            val currentItems = basketRepository.getBasketStream().first()
            if (currentItems.isEmpty()) return@launch

            val order = Order(
                id = _orders.value.size + 1,
                items = currentItems,
                createdAt = System.currentTimeMillis()
            )
            _orders.update { it + order }
            basketRepository.clearBasket()
        }
    }

    val isDarkTheme: StateFlow<Boolean> = userPreferencesRepository.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.saveDarkTheme(enabled) }
    }
}