package com.example.marketgo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketgo.data1.remote.repository.BasketRepository
import com.example.marketgo.data1.remote.repository.FavoritesRepository
import com.example.marketgo.data1.remote.repository.OrdersRepository
import com.example.marketgo.data1.remote.repository.ProductsRepository
import com.example.marketgo.data1.remote.repository.UserPreferencesRepository
import com.example.marketgo.model.BasketItem
import com.example.marketgo.model.Category
import com.example.marketgo.model.Order
import com.example.marketgo.model.Product
import com.example.marketgo.model.TemporaryData
import com.example.marketgo.work.BasketReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class MarketViewModel(
    private val productsRepository: ProductsRepository,
    private val basketRepository: BasketRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val favoritesRepository: FavoritesRepository,
    private val ordersRepository: OrdersRepository,
    private val reminderScheduler: BasketReminderScheduler
) : ViewModel() {

    private val _productsUiState = MutableStateFlow<ProductsUiState>(ProductsUiState.Loading)
    val productsUiState: StateFlow<ProductsUiState> = _productsUiState.asStateFlow()

    val products: StateFlow<List<Product>> = _productsUiState
        .map { state -> if (state is ProductsUiState.Success) state.products else emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    init {
        loadProducts()
        observeBasketForReminder()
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

    private fun observeBasketForReminder() {
        viewModelScope.launch {
            combine(
                basketRepository.getBasketStream(),
                userPreferencesRepository.notificationsEnabled
            ) { items, enabled -> items.isNotEmpty() && enabled }
                .collect { shouldRemind ->
                    if (shouldRemind) {
                        reminderScheduler.scheduleReminder()
                    } else {
                        reminderScheduler.cancelReminder()
                    }
                }
        }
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

    val favoriteProducts: StateFlow<List<Product>> = favoritesRepository.getFavoritesStream()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val favoriteIds: StateFlow<Set<Int>> = favoriteProducts
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptySet())

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch {
            val saved = favoritesRepository.getFavoritesStream().first()
            if (saved.any { it.id == productId }) {
                favoritesRepository.removeFavorite(productId)
            } else {
                val loaded = (_productsUiState.value as? ProductsUiState.Success)?.products
                loaded?.find { it.id == productId }?.let { favoritesRepository.addFavorite(it) }
            }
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

    val basketQuantities: StateFlow<Map<Int, Int>> = basket
        .map { items -> items.associate { it.product.id to it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyMap())

    fun addToBasket(product: Product) {
        viewModelScope.launch { basketRepository.addProduct(product) }
    }

    fun decreaseQuantity(productId: Int) {
        viewModelScope.launch { basketRepository.decreaseQuantity(productId) }
    }

    fun removeFromBasket(productId: Int) {
        viewModelScope.launch { basketRepository.removeProduct(productId) }
    }

    val orders: StateFlow<List<Order>> = ordersRepository.getOrdersStream()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun completePurchase() {
        viewModelScope.launch {
            val items = basketRepository.getBasketStream().first()
            if (items.isEmpty()) return@launch

            ordersRepository.placeOrder(items)
            basketRepository.clearBasket()
        }
    }

    val isDarkTheme: StateFlow<Boolean> = userPreferencesRepository.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.saveDarkTheme(enabled) }
    }

    val notificationsEnabled: StateFlow<Boolean> = userPreferencesRepository.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { userPreferencesRepository.saveNotificationsEnabled(enabled) }
    }

    val hasSeenWelcome: StateFlow<Boolean?> = userPreferencesRepository.hasSeenWelcome
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun markWelcomeSeen() {
        viewModelScope.launch { userPreferencesRepository.saveHasSeenWelcome() }
    }
}