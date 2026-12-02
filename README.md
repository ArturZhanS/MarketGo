# Market Go

Market Go is an online supermarket Android app built with Kotlin and Jetpack Compose.
Products are loaded from a public REST API, the basket, favorites, purchase history and
settings are saved on the device, and a background task reminds the user about forgotten
items in the basket.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/welcome_screen.png" width="200"><br>Welcome</td>
    <td align="center"><img src="screenshots/main_screen.png" width="200"><br>Main (API data, photos)</td>
    <td align="center"><img src="screenshots/search_not_found.png" width="200"><br>Search: not found</td>
    <td align="center"><img src="screenshots/error_retry.png" width="200"><br>Error with Retry</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/category_screen.png" width="200"><br>Categories</td>
    <td align="center"><img src="screenshots/basket_screen.png" width="200"><br>Basket</td>
    <td align="center"><img src="screenshots/checkout_screen.png" width="200"><br>Checkout</td>
    <td align="center"><img src="screenshots/success.png" width="200"><br>Purchase success</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/favories_screen.png" width="200"><br>Favorites</td>
    <td align="center"><img src="screenshots/profile_screen.png" width="200"><br>Profile and settings</td>
    <td align="center"><img src="screenshots/history_screen.png" width="200"><br>Purchase history</td>
    <td align="center"><img src="screenshots/dark_theme.png" width="200"><br>Dark theme</td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/notification_permission.png" width="200"><br>Basket reminder (WorkManager)</td>
    <td align="center"><img src="screenshots/notification_bar.pngbar.png" width="200"><br>Basket reminder System Bar</td>
  </tr>
</table>

## Main Features
- Welcome screen with a Continue button
- Main screen: product grid with live search, "Product not found" state, and a "- 1 +" quantity stepper
- Products loaded from the DummyJSON API with Loading, Success, Error (Retry) and Empty states
- Product photos loaded with Coil
- Categories: 9 categories, each opens its products (category id is passed as a navigation argument)
- Basket: add, increase, decrease, delete, total price and item count
- Checkout sub-screen with a success state
- Favorites screen with hearts that stay after restart
- Profile: purchase history (every purchase is a separate order), dark theme switch, notifications switch
- Basket reminder notification in the background (WorkManager)
- Bottom navigation bar with 5 tabs: Main, Category, Basket, Favorites, Profile

## Technologies Used
- Kotlin, Jetpack Compose, Material 3
- MVVM: ViewModel, StateFlow, Repository pattern
- Navigation Compose
- Kotlin Coroutines and Flow
- Retrofit with kotlinx.serialization (REST API)
- Coil (image loading)
- Room (local database) with KSP
- DataStore Preferences (settings)
- WorkManager (background reminder) with notifications
- JUnit, AndroidX Test, work-testing (unit and instrumented tests)

## Architecture (MVVM)
- `model/`: data classes (Product, Category, BasketItem, Order)
- `data1/remote/`: Retrofit interface, API client, serializable DTOs, mapper
- `data1/local/`: Room entities, DAOs and the database
- `data1/remote/repository/`: repositories (products, basket, favorites, orders, preferences)
- `data1/AppContainer.kt`: creates the repositories and the reminder scheduler
- `viewmodel/`: MarketViewModel with StateFlow, ProductsUiState
- `work/`: NotificationHelper, BasketReminderWorker, BasketReminderScheduler
- `ui/`: screens, reusable components and the Material 3 theme
- `navigation/`: routes and the NavHost with the bottom bar

## Networking (Requirement 8)
- API: https://dummyjson.com/products/category/groceries
- Retrofit interface, kotlinx.serialization converter, Repository, ViewModel, StateFlow
- UI states: Loading, Success, Error with Retry button, Empty
- Categories without API products are filled with local sample products

## Local Storage (Requirement 9)
- Room: basket, favorites and purchase orders (Create, Read, Update, Delete)
- DataStore: dark theme and notifications settings
- All data stays after the app is closed and reopened

```mermaid
erDiagram
  BASKET {
    int productId PK
    string name
    int price
    int categoryId
    string emoji
    string imageUrl
    int quantity
  }
  FAVORITES {
    int productId PK
    string name
    int price
    int categoryId
    string emoji
    string imageUrl
  }
  ORDERS {
    int id PK
    long createdAt
    string itemsJson
  }
  ORDER_ITEM_RECORD {
    int productId
    string name
    int price
    int categoryId
    string emoji
    string imageUrl
    int quantity
  }
  ORDERS ||--|{ ORDER_ITEM_RECORD : "JSON list inside itemsJson"
```

## Advanced Feature: WorkManager (Requirement 10)
- When the basket has items and the Notifications switch is on, a one-time WorkManager task is scheduled.
- A CoroutineWorker reads the basket from Room and shows a reminder notification.
- The reminder is cancelled when the basket becomes empty or the switch is turned off.
- The app asks for the notification permission when it is needed (Android 13+).

## Tests
- Unit test: `ProductsRepositoryTest`
- Instrumented tests: `NotificationHelperTest`, `BasketReminderWorkerTest`, `BasketReminderSchedulerTest`

## How to Run
1. Open the project in Android Studio and wait for Gradle sync.
2. Run on an emulator or a phone with internet access (API 24 or higher).

## Team and Contributions
| Member               | Contribution |
|----------------------|---|
| Iles Artur 240103183 | Week 12: MVVM architecture, Compose UI, navigation, basket, favorites, checkout, profile. Week 13: Retrofit API integration, Coil, Room database, DataStore. Week 14: WorkManager basket reminder, notification permission, tests, final integration and documentation. |