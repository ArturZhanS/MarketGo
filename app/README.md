# Market Go

Market Go is an online supermarket Android app built with Kotlin and Jetpack Compose.
Products are loaded from a public REST API, and the basket and settings are saved
on the device, so they stay after the app is closed.

## Author
- Iles Artur (240103183)

## Main Features
- Welcome screen with a Continue button
- Main screen: product grid (2 columns) with live search and a "Product not found" state
- Products loaded from the DummyJSON API with Loading, Success, Error (Retry) and Empty states
- Product photos loaded with Coil
- Category screen: 9 categories in a 3-column grid, each opens a products sub-screen
- Basket saved in a Room database: add, increase, decrease, delete, total price
- Checkout sub-screen with a success state
- Favorites screen: only liked products
- Profile screen with Purchase history (every purchase is a separate order)
- Dark / light theme switch saved with DataStore
- Bottom navigation bar with 5 tabs: Main, Category, Basket, Favorites, Profile

## Architecture (MVVM)
- `model/`: data classes (Product, Category, BasketItem, Order)
- `data1/remote/`: Retrofit interface, API client, serializable DTOs, mapper
- `data1/local/`: Room entity, DAO and database
- `data1/remote/repository/`: ProductsRepository, BasketRepository, UserPreferencesRepository
- `data1/AppContainer.kt`: creates the repositories
- `viewmodel/`: MarketViewModel with StateFlow, ProductsUiState
- `ui/screens/`, `ui/components/`, `ui/theme/`: Jetpack Compose UI with Material 3
- `navigation/`: Navigation Compose routes and bottom bar

## Networking (Requirement 8)
- API: https://dummyjson.com/products/category/groceries
- Retrofit with kotlinx.serialization converter, coroutines, Repository, StateFlow
- UI states: Loading, Success, Error with Retry button, Empty
- Images: Coil AsyncImage

## Local storage (Requirement 9)
- Room: BasketEntity, BasketDao, MarketDatabase (Create, Read, Update, Delete)
- DataStore Preferences: dark theme setting
- Data stays after the app is closed and reopened

## Tech Stack
Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Navigation Compose,
Retrofit, kotlinx.serialization, Coil, Room, DataStore