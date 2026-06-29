# Android Shopping App Prototype — Implementation Plan (Nav3 revision)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a throwaway-grade Android shopping prototype (login → browse → search → cart → checkout) with Jetpack Compose, all data in-memory.

**Architecture:** Single-Activity Compose app using **Navigation 3** (`NavDisplay` + `entryProvider` + serializable `NavKey` routes — this is what the AGP-9 `android create` template scaffolds). Login is gated by app-level `isLoggedIn` state (no bottom bar). Once logged in, a `Scaffold` shows a bottom `NavigationBar` over three top-level tabs (Home / Search / Cart), each with its own back stack via a `TopLevelBackStack` helper. Product detail and checkout/confirmation are pushed onto the current tab's stack; the bottom bar hides on those non-top-level screens. MVVM — each screen has a `ViewModel` exposing a `StateFlow<UiState>`. Two singleton repositories (`ProductRepository` static catalog, `CartRepository` mutable `StateFlow`) are the single source of truth. All updates produce new immutable objects.

**Tech Stack (already provided by the template — DO NOT re-add):** Kotlin 2.3, Jetpack Compose (BOM 2026.03), Material 3, Navigation 3 (`navigation3-runtime` + `navigation3-ui` 1.0.1, `lifecycle-viewmodel-navigation3`), AndroidX Lifecycle (ViewModel + `collectAsStateWithLifecycle`), kotlinx-serialization plugin, JUnit + kotlinx-coroutines-test. Build via `./gradlew`, run via the `android` CLI. min SDK 24, package `com.example.shopapp`.

**Conventions (from user CLAUDE.md):** Implementation first, tests after (NOT TDD). Immutable data — never mutate in place. Small focused files. Commit frequently.

**Execution notes:**
- Verify each task's build with `./gradlew :app:assembleDebug` (no device needed). The full on-device smoke walk happens once in Task 13 via `android run` (emulator `medium_phone` is already booted).
- On build failure → dispatch `build-error-resolver`.
- Code-quality review via `code-reviewer`; for Login/Checkout input handling also `security-reviewer` (light, prototype scope).

**Template files this plan REPLACES/DELETES** (generated demo code, not part of the app):
- DELETE `app/src/main/java/com/example/shopapp/data/DataRepository.kt`
- DELETE `app/src/main/java/com/example/shopapp/ui/main/MainScreen.kt`
- DELETE `app/src/main/java/com/example/shopapp/ui/main/MainScreenViewModel.kt`
- DELETE root `app/src/main/java/com/example/shopapp/Navigation.kt` and `NavigationKeys.kt` (replaced by `navigation/` package)
- KEEP and lightly edit `MainActivity.kt`, `theme/*`

---

## File Structure (final)

```
app/src/main/java/com/example/shopapp/
├── MainActivity.kt                  // setContent { ShopAppTheme { ShopApp() } }
├── ShopApp.kt                       // login gate + MainScaffold + NavDisplay
├── navigation/
│   ├── NavKeys.kt                   // @Serializable NavKey routes
│   ├── TopLevelBackStack.kt         // per-tab back stacks (from nav3 common-ui recipe)
│   └── BottomNavItem.kt             // Home / Search / Cart tab definitions
├── data/
│   ├── model/   Product.kt, CartItem.kt, User.kt
│   └── repo/    ProductRepository.kt, CartRepository.kt
├── ui/
│   ├── login/        LoginScreen.kt, LoginViewModel.kt
│   ├── home/         HomeScreen.kt, HomeViewModel.kt
│   ├── detail/       ProductDetailScreen.kt, ProductDetailViewModel.kt
│   ├── search/       SearchScreen.kt, SearchViewModel.kt
│   ├── cart/         CartScreen.kt, CartViewModel.kt
│   ├── checkout/     CheckoutScreen.kt, CheckoutViewModel.kt, ConfirmationScreen.kt
│   └── components/   ProductCard.kt
└── theme/                           // generated (ShopAppTheme)
app/src/test/java/com/example/shopapp/   // unit tests
```

---

## Task 1: Scaffold project ✅ DONE

Generated via `android create empty-activity --name="ShopApp" --minSdk=24`. Package `com.example.shopapp`, `BUILD SUCCESSFUL`, committed (`6485789`). Template is Navigation 3 based with a version catalog that already includes nav3, lifecycle-compose, and coroutines-test.

---

## Task 2: Data models

**Files:**
- Create: `data/model/Product.kt`, `data/model/CartItem.kt`, `data/model/User.kt`

- [ ] **Step 1: Create `Product.kt`**

```kotlin
package com.example.shopapp.data.model

import androidx.annotation.DrawableRes

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    @DrawableRes val imageRes: Int,
)
```

- [ ] **Step 2: Create `CartItem.kt`**

```kotlin
package com.example.shopapp.data.model

data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    val lineTotal: Double get() = product.price * quantity
}
```

- [ ] **Step 3: Create `User.kt`**

```kotlin
package com.example.shopapp.data.model

data class User(val email: String)
```

- [ ] **Step 4: Build + commit**

```bash
./gradlew :app:assembleDebug
git add app/src/main/java/com/example/shopapp/data/model/
git commit -m "feat: add Product, CartItem, User models"
```
Expected: BUILD SUCCESSFUL. On failure → `build-error-resolver`.

---

## Task 3: ProductRepository with seeded catalog

**Files:**
- Create: `data/repo/ProductRepository.kt`
- Test: `app/src/test/java/com/example/shopapp/ProductRepositoryTest.kt`

- [ ] **Step 1: Create `ProductRepository.kt`**

Uses the template launcher icon as placeholder image (no new drawables needed).
```kotlin
package com.example.shopapp.data.repo

import com.example.shopapp.R
import com.example.shopapp.data.model.Product

object ProductRepository {

    val products: List<Product> = listOf(
        Product(1, "Aurora Headphones", "Audio", 129.99, "Over-ear wireless headphones with active noise cancelling.", R.mipmap.ic_launcher),
        Product(2, "Pulse Earbuds", "Audio", 79.99, "Compact true-wireless earbuds with 24h battery case.", R.mipmap.ic_launcher),
        Product(3, "Nimbus Speaker", "Audio", 99.50, "Portable Bluetooth speaker, water resistant.", R.mipmap.ic_launcher),
        Product(4, "Vertex Laptop Stand", "Accessories", 39.00, "Aluminium adjustable laptop stand.", R.mipmap.ic_launcher),
        Product(5, "Glide Mouse", "Accessories", 24.99, "Silent ergonomic wireless mouse.", R.mipmap.ic_launcher),
        Product(6, "Clack Keyboard", "Accessories", 89.00, "Mechanical keyboard with hot-swap switches.", R.mipmap.ic_launcher),
        Product(7, "Lumen Monitor", "Displays", 219.00, "27-inch QHD IPS monitor.", R.mipmap.ic_launcher),
        Product(8, "Pocket Projector", "Displays", 159.99, "Mini 1080p projector for travel.", R.mipmap.ic_launcher),
        Product(9, "Volt Power Bank", "Power", 45.00, "20000mAh fast-charge power bank.", R.mipmap.ic_launcher),
        Product(10, "Spark Charger", "Power", 29.99, "65W GaN USB-C wall charger.", R.mipmap.ic_launcher),
        Product(11, "Trail Backpack", "Bags", 69.00, "Water-resistant 25L tech backpack.", R.mipmap.ic_launcher),
        Product(12, "Sling Case", "Bags", 34.50, "Padded sling for tablets and accessories.", R.mipmap.ic_launcher),
    )

    fun getById(id: Int): Product? = products.firstOrNull { it.id == id }

    fun search(query: String): List<Product> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return products.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true)
        }
    }
}
```

- [ ] **Step 2: Build to confirm `R.mipmap.ic_launcher` resolves**

```bash
./gradlew :app:assembleDebug
```
Expected: BUILD SUCCESSFUL. If `ic_launcher` is missing, use `android.R.drawable.ic_menu_gallery` instead. On failure → `build-error-resolver`.

- [ ] **Step 3: Write `ProductRepositoryTest.kt`**

```kotlin
package com.example.shopapp

import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductRepositoryTest {

    @Test
    fun search_emptyQuery_returnsEmpty() {
        assertTrue(ProductRepository.search("").isEmpty())
        assertTrue(ProductRepository.search("   ").isEmpty())
    }

    @Test
    fun search_matchesNameCaseInsensitive() {
        val results = ProductRepository.search("aurora")
        assertEquals(1, results.size)
        assertEquals("Aurora Headphones", results.first().name)
    }

    @Test
    fun search_matchesCategory() {
        val results = ProductRepository.search("Audio")
        assertEquals(3, results.size)
    }

    @Test
    fun getById_returnsCorrectProduct() {
        assertEquals("Glide Mouse", ProductRepository.getById(5)?.name)
        assertEquals(null, ProductRepository.getById(999))
    }
}
```

- [ ] **Step 4: Run tests + commit**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.shopapp.ProductRepositoryTest"
git add app/src/main/java/com/example/shopapp/data/repo/ProductRepository.kt app/src/test/java/com/example/shopapp/ProductRepositoryTest.kt
git commit -m "feat: add ProductRepository with seeded catalog + tests"
```
Expected: 4 tests PASS.

---

## Task 4: CartRepository

**Files:**
- Create: `data/repo/CartRepository.kt`
- Test: `app/src/test/java/com/example/shopapp/CartRepositoryTest.kt`

- [ ] **Step 1: Create `CartRepository.kt`**

All mutations produce a new list (immutability rule).
```kotlin
package com.example.shopapp.data.repo

import com.example.shopapp.data.model.CartItem
import com.example.shopapp.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CartRepository {

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    fun add(product: Product, quantity: Int = 1) {
        if (quantity <= 0) return
        val current = _items.value
        val existing = current.firstOrNull { it.product.id == product.id }
        _items.value = if (existing == null) {
            current + CartItem(product, quantity)
        } else {
            current.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
            }
        }
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        _items.value = if (quantity <= 0) {
            _items.value.filterNot { it.product.id == productId }
        } else {
            _items.value.map {
                if (it.product.id == productId) it.copy(quantity = quantity) else it
            }
        }
    }

    fun remove(productId: Int) {
        _items.value = _items.value.filterNot { it.product.id == productId }
    }

    fun clear() {
        _items.value = emptyList()
    }
}

fun List<CartItem>.totalPrice(): Double = sumOf { it.lineTotal }
fun List<CartItem>.totalCount(): Int = sumOf { it.quantity }
```

- [ ] **Step 2: Write `CartRepositoryTest.kt`**

```kotlin
package com.example.shopapp

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.data.repo.totalCount
import com.example.shopapp.data.repo.totalPrice
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CartRepositoryTest {

    private val p1 = ProductRepository.getById(1)!!
    private val p2 = ProductRepository.getById(2)!!

    @Before fun setup() = CartRepository.clear()
    @After fun teardown() = CartRepository.clear()

    @Test
    fun add_newProduct_appendsItem() {
        CartRepository.add(p1)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(1, CartRepository.items.value.first().quantity)
    }

    @Test
    fun add_sameProduct_increasesQuantity() {
        CartRepository.add(p1, 2)
        CartRepository.add(p1, 3)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(5, CartRepository.items.value.first().quantity)
    }

    @Test
    fun updateQuantity_toZero_removesItem() {
        CartRepository.add(p1)
        CartRepository.updateQuantity(p1.id, 0)
        assertEquals(0, CartRepository.items.value.size)
    }

    @Test
    fun remove_dropsItem() {
        CartRepository.add(p1)
        CartRepository.add(p2)
        CartRepository.remove(p1.id)
        assertEquals(1, CartRepository.items.value.size)
        assertEquals(p2.id, CartRepository.items.value.first().product.id)
    }

    @Test
    fun totals_computeCorrectly() {
        CartRepository.add(p1, 2) // 129.99 * 2
        CartRepository.add(p2, 1) // 79.99
        assertEquals(3, CartRepository.items.value.totalCount())
        assertEquals(339.97, CartRepository.items.value.totalPrice(), 0.001)
    }
}
```

- [ ] **Step 3: Run tests + commit**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.shopapp.CartRepositoryTest"
git add app/src/main/java/com/example/shopapp/data/repo/CartRepository.kt app/src/test/java/com/example/shopapp/CartRepositoryTest.kt
git commit -m "feat: add CartRepository with immutable mutations + tests"
```
Expected: 5 tests PASS.

---

## Task 5: Navigation primitives (NavKeys, TopLevelBackStack, BottomNavItem)

**Files:**
- Create: `navigation/NavKeys.kt`, `navigation/TopLevelBackStack.kt`, `navigation/BottomNavItem.kt`

- [ ] **Step 1: Create `navigation/NavKeys.kt`**

Serializable Navigation 3 routes. Top-level keys are data objects; argument-carrying keys are data classes.
```kotlin
package com.example.shopapp.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object HomeKey : NavKey
@Serializable data object SearchKey : NavKey
@Serializable data object CartKey : NavKey
@Serializable data class ProductDetailKey(val productId: Int) : NavKey
@Serializable data object CheckoutKey : NavKey
@Serializable data class ConfirmationKey(val orderNumber: String) : NavKey
```

- [ ] **Step 2: Create `navigation/TopLevelBackStack.kt`**

Adapted from the Navigation 3 "common UI" recipe — one back stack per tab, plus a flattened stack for `NavDisplay`. Adds `resetTo` for the post-checkout "continue shopping" reset.
```kotlin
package com.example.shopapp.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

class TopLevelBackStack<T : Any>(startKey: T) {

    private var topLevelStacks: LinkedHashMap<T, SnapshotStateList<T>> = linkedMapOf(
        startKey to mutableStateListOf(startKey),
    )

    var topLevelKey by mutableStateOf(startKey)
        private set

    val backStack = mutableStateListOf(startKey)

    private fun updateBackStack() = backStack.apply {
        clear()
        addAll(topLevelStacks.flatMap { it.value })
    }

    fun addTopLevel(key: T) {
        if (topLevelStacks[key] == null) {
            topLevelStacks.put(key, mutableStateListOf(key))
        } else {
            topLevelStacks.apply { remove(key)?.let { put(key, it) } }
        }
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        topLevelStacks[topLevelKey]?.add(key)
        updateBackStack()
    }

    fun removeLast() {
        val removedKey = topLevelStacks[topLevelKey]?.removeLastOrNull()
        topLevelStacks.remove(removedKey)
        topLevelKey = topLevelStacks.keys.last()
        updateBackStack()
    }

    /** Clears all tab stacks and resets to a single top-level destination. */
    fun resetTo(key: T) {
        topLevelStacks.clear()
        topLevelStacks[key] = mutableStateListOf(key)
        topLevelKey = key
        updateBackStack()
    }
}
```

- [ ] **Step 3: Create `navigation/BottomNavItem.kt`**

```kotlin
package com.example.shopapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class BottomNavItem(val key: NavKey, val label: String, val icon: ImageVector) {
    HOME(HomeKey, "Home", Icons.Filled.Home),
    SEARCH(SearchKey, "Search", Icons.Filled.Search),
    CART(CartKey, "Cart", Icons.Filled.ShoppingCart),
}
```

- [ ] **Step 4: Build + commit**

```bash
./gradlew :app:assembleDebug
git add app/src/main/java/com/example/shopapp/navigation/
git commit -m "feat: add nav3 keys, TopLevelBackStack, bottom nav items"
```
Expected: BUILD SUCCESSFUL. If `Icons.Filled.Home/Search/ShoppingCart` fail to resolve, add `implementation("androidx.compose.material:material-icons-extended")` to `app/build.gradle.kts` dependencies and rebuild. On failure → `build-error-resolver`.

---

## Task 6: App shell — replace template demo, wire ShopApp + NavDisplay (placeholders)

Wires Navigation 3 end-to-end with placeholder screens, deletes the template's demo files, so the skeleton runs before real screens exist.

**Files:**
- Create: `ShopApp.kt`
- Modify: `MainActivity.kt`
- Delete: `Navigation.kt`, `NavigationKeys.kt`, `data/DataRepository.kt`, `ui/main/MainScreen.kt`, `ui/main/MainScreenViewModel.kt`

- [ ] **Step 1: Delete the template demo files**

```bash
git rm app/src/main/java/com/example/shopapp/Navigation.kt \
       app/src/main/java/com/example/shopapp/NavigationKeys.kt \
       app/src/main/java/com/example/shopapp/data/DataRepository.kt \
       app/src/main/java/com/example/shopapp/ui/main/MainScreen.kt \
       app/src/main/java/com/example/shopapp/ui/main/MainScreenViewModel.kt
```

- [ ] **Step 2: Create `ShopApp.kt`**

Login gate + main scaffold + `NavDisplay`. Placeholders for every destination (real screens wired in later tasks).
```kotlin
package com.example.shopapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.shopapp.navigation.BottomNavItem
import com.example.shopapp.navigation.CartKey
import com.example.shopapp.navigation.CheckoutKey
import com.example.shopapp.navigation.ConfirmationKey
import com.example.shopapp.navigation.HomeKey
import com.example.shopapp.navigation.ProductDetailKey
import com.example.shopapp.navigation.SearchKey
import com.example.shopapp.navigation.TopLevelBackStack
import androidx.navigation3.runtime.NavKey

@Composable
fun ShopApp() {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }
    if (!isLoggedIn) {
        Text("Login placeholder") // replaced in Task 7
    } else {
        MainScaffold()
    }
}

@Composable
private fun MainScaffold() {
    val topLevelBackStack = remember { TopLevelBackStack<NavKey>(HomeKey) }
    val topLevelKeys = BottomNavItem.entries.map { it.key }
    val currentKey = topLevelBackStack.backStack.lastOrNull()
    val showBottomBar = currentKey in topLevelKeys

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomNavItem.entries.forEach { item ->
                        NavigationBarItem(
                            selected = topLevelBackStack.topLevelKey == item.key,
                            onClick = { topLevelBackStack.addTopLevel(item.key) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            onBack = { topLevelBackStack.removeLast() },
            modifier = Modifier.padding(innerPadding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<HomeKey> { Text("Home placeholder") }
                entry<SearchKey> { Text("Search placeholder") }
                entry<CartKey> { Text("Cart placeholder") }
                entry<ProductDetailKey> { key -> Text("Detail placeholder ${key.productId}") }
                entry<CheckoutKey> { Text("Checkout placeholder") }
                entry<ConfirmationKey> { key -> Text("Confirmation placeholder ${key.orderNumber}") }
            },
        )
    }
}
```
NOTE: `dropUnlessResumed` is imported for use in later tasks' navigation callbacks; if the build warns about an unused import at this step, leave it — Task 7+ uses it. (If the build treats unused imports as errors, remove it now and re-add later.)

- [ ] **Step 3: Edit `MainActivity.kt` to call `ShopApp()`**

Replace the `MainNavigation()` call (now deleted) with `ShopApp()`:
```kotlin
package com.example.shopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.shopapp.theme.ShopAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopAppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ShopApp()
                }
            }
        }
    }
}
```

- [ ] **Step 4: Build + commit**

```bash
./gradlew :app:assembleDebug
git add -A
git commit -m "feat: nav3 app shell with bottom nav and NavDisplay skeleton"
```
Expected: BUILD SUCCESSFUL (app would show "Login placeholder"). On failure → `build-error-resolver`.

---

## Task 7: Login screen

**Files:**
- Create: `ui/login/LoginViewModel.kt`, `ui/login/LoginScreen.kt`
- Modify: `ShopApp.kt`
- Test: `app/src/test/java/com/example/shopapp/LoginViewModelTest.kt`

- [ ] **Step 1: Create `LoginViewModel.kt`**

```kotlin
package com.example.shopapp.ui.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(email = value, emailError = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, passwordError = null)
    }

    /** Returns true if validation passes (any well-formed credentials are accepted). */
    fun submit(): Boolean {
        val state = _uiState.value
        val emailError = when {
            state.email.isBlank() -> "Email is required"
            !state.email.contains("@") || !state.email.contains(".") -> "Enter a valid email"
            else -> null
        }
        val passwordError = if (state.password.isBlank()) "Password is required" else null
        _uiState.value = state.copy(emailError = emailError, passwordError = passwordError)
        return emailError == null && passwordError == null
    }
}
```

- [ ] **Step 2: Create `LoginScreen.kt`** (text fields/button use `fillMaxWidth`, NOT `fillMaxSize`)

```kotlin
package com.example.shopapp.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Welcome to ShopApp", modifier = Modifier.padding(bottom = 24.dp))
        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = { Text("Email") },
            isError = state.emailError != null,
            supportingText = { state.emailError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = { Text("Password") },
            isError = state.passwordError != null,
            supportingText = { state.passwordError?.let { Text(it) } },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        )
        Button(
            onClick = { if (viewModel.submit()) onLoginSuccess() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Log in")
        }
    }
}
```

- [ ] **Step 3: Wire into `ShopApp.kt`**

Replace `Text("Login placeholder")` with:
```kotlin
LoginScreen(onLoginSuccess = { isLoggedIn = true })
```
Add import `import com.example.shopapp.ui.login.LoginScreen`.

- [ ] **Step 4: Build, then write `LoginViewModelTest.kt`**

```bash
./gradlew :app:assembleDebug
```
```kotlin
package com.example.shopapp

import com.example.shopapp.ui.login.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {

    @Test
    fun submit_blankEmail_fails() {
        val vm = LoginViewModel()
        vm.onPasswordChange("secret")
        assertFalse(vm.submit())
        assertEquals("Email is required", vm.uiState.value.emailError)
    }

    @Test
    fun submit_malformedEmail_fails() {
        val vm = LoginViewModel()
        vm.onEmailChange("notanemail")
        vm.onPasswordChange("secret")
        assertFalse(vm.submit())
        assertEquals("Enter a valid email", vm.uiState.value.emailError)
    }

    @Test
    fun submit_blankPassword_fails() {
        val vm = LoginViewModel()
        vm.onEmailChange("a@b.com")
        assertFalse(vm.submit())
        assertEquals("Password is required", vm.uiState.value.passwordError)
    }

    @Test
    fun submit_validCredentials_passes() {
        val vm = LoginViewModel()
        vm.onEmailChange("a@b.com")
        vm.onPasswordChange("secret")
        assertTrue(vm.submit())
        assertNull(vm.uiState.value.emailError)
        assertNull(vm.uiState.value.passwordError)
    }
}
```

- [ ] **Step 5: Run tests + commit**

```bash
./gradlew :app:testDebugUnitTest --tests "com.example.shopapp.LoginViewModelTest"
git add app/src/main/java/com/example/shopapp/ui/login/ app/src/main/java/com/example/shopapp/ShopApp.kt app/src/test/java/com/example/shopapp/LoginViewModelTest.kt
git commit -m "feat: add login screen with validation + tests"
```
Expected: 4 tests PASS.

---

## Task 8: ProductCard component + Home screen

**Files:**
- Create: `ui/components/ProductCard.kt`, `ui/home/HomeViewModel.kt`, `ui/home/HomeScreen.kt`
- Modify: `ShopApp.kt`

- [ ] **Step 1: Create `ProductCard.kt`**

```kotlin
package com.example.shopapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.shopapp.data.model.Product

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(8.dp)) {
            Image(
                painter = painterResource(product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(96.dp),
            )
            Text(product.name, modifier = Modifier.padding(top = 8.dp))
            Text("$${"%.2f".format(product.price)}")
        }
    }
}
```

- [ ] **Step 2: Create `HomeViewModel.kt`**

```kotlin
package com.example.shopapp.ui.home

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeViewModel : ViewModel() {
    private val _products = MutableStateFlow(ProductRepository.products)
    val products: StateFlow<List<Product>> = _products.asStateFlow()
}
```

- [ ] **Step 3: Create `HomeScreen.kt`**

```kotlin
package com.example.shopapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopapp.ui.components.ProductCard

@Composable
fun HomeScreen(
    onProductClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(product = product, onClick = { onProductClick(product.id) })
        }
    }
}
```

- [ ] **Step 4: Wire into `ShopApp.kt`**

Replace the Home placeholder entry:
```kotlin
entry<HomeKey> {
    HomeScreen(onProductClick = dropUnlessResumed { id -> topLevelBackStack.add(ProductDetailKey(id)) })
}
```
Wait — `dropUnlessResumed` wraps a no-arg lambda; for a lambda taking `id` call it inside: use
```kotlin
entry<HomeKey> {
    HomeScreen(onProductClick = { id -> topLevelBackStack.add(ProductDetailKey(id)) })
}
```
Add import `import com.example.shopapp.ui.home.HomeScreen`.

- [ ] **Step 5: Build + commit**

```bash
./gradlew :app:assembleDebug
git add app/src/main/java/com/example/shopapp/ui/components/ app/src/main/java/com/example/shopapp/ui/home/ app/src/main/java/com/example/shopapp/ShopApp.kt
git commit -m "feat: add ProductCard and Home product grid"
```
Expected: BUILD SUCCESSFUL. On failure → `build-error-resolver`.

---

## Task 9: Product detail screen

**Files:**
- Create: `ui/detail/ProductDetailViewModel.kt`, `ui/detail/ProductDetailScreen.kt`
- Modify: `ShopApp.kt`

- [ ] **Step 1: Create `ProductDetailViewModel.kt`**

Takes the product id directly (passed from the nav key). No SavedStateHandle needed.
```kotlin
package com.example.shopapp.ui.detail

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductDetailViewModel(productId: Int) : ViewModel() {

    val product: Product? = ProductRepository.getById(productId)

    private val _quantity = MutableStateFlow(1)
    val quantity: StateFlow<Int> = _quantity.asStateFlow()

    fun increment() { _quantity.value += 1 }
    fun decrement() { if (_quantity.value > 1) _quantity.value -= 1 }

    fun addToCart() {
        product?.let { CartRepository.add(it, _quantity.value) }
    }
}
```

- [ ] **Step 2: Create `ProductDetailScreen.kt`**

```kotlin
package com.example.shopapp.ui.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    productId: Int,
    viewModel: ProductDetailViewModel = viewModel { ProductDetailViewModel(productId) },
) {
    val product = viewModel.product
    val quantity by viewModel.quantity.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (product == null) {
        Text("Product not found", modifier = Modifier.padding(24.dp))
        return
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Image(
                painter = painterResource(product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(200.dp),
            )
            Text(product.name, modifier = Modifier.padding(top = 16.dp))
            Text("$${"%.2f".format(product.price)}", modifier = Modifier.padding(vertical = 8.dp))
            Text(product.description)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = viewModel::decrement) { Text("-") }
                Text("$quantity")
                OutlinedButton(onClick = viewModel::increment) { Text("+") }
            }
            Button(
                onClick = {
                    viewModel.addToCart()
                    scope.launch { snackbarHostState.showSnackbar("Added to cart") }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Add to cart")
            }
        }
    }
}
```

- [ ] **Step 3: Wire into `ShopApp.kt`**

Replace the detail placeholder entry:
```kotlin
entry<ProductDetailKey> { key -> ProductDetailScreen(productId = key.productId) }
```
Add import `import com.example.shopapp.ui.detail.ProductDetailScreen`.

- [ ] **Step 4: Build + commit**

```bash
./gradlew :app:assembleDebug
git add app/src/main/java/com/example/shopapp/ui/detail/ app/src/main/java/com/example/shopapp/ShopApp.kt
git commit -m "feat: add product detail screen with add-to-cart"
```
Expected: BUILD SUCCESSFUL. On failure → `build-error-resolver`.

---

## Task 10: Search screen

**Files:**
- Create: `ui/search/SearchViewModel.kt`, `ui/search/SearchScreen.kt`
- Modify: `ShopApp.kt`
- Test: `app/src/test/java/com/example/shopapp/SearchViewModelTest.kt`

- [ ] **Step 1: Create `SearchViewModel.kt`**

```kotlin
package com.example.shopapp.ui.search

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.Product
import com.example.shopapp.data.repo.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SearchUiState(
    val query: String = "",
    val results: List<Product> = emptyList(),
)

class SearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.value = SearchUiState(query = query, results = ProductRepository.search(query))
    }
}
```

- [ ] **Step 2: Create `SearchScreen.kt`**

```kotlin
package com.example.shopapp.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopapp.ui.components.ProductCard

@Composable
fun SearchScreen(
    onProductClick: (Int) -> Unit,
    viewModel: SearchViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = { Text("Search products") },
            modifier = Modifier.fillMaxWidth(),
        )
        when {
            state.query.isBlank() ->
                Text("Type to search", modifier = Modifier.padding(top = 24.dp))
            state.results.isEmpty() ->
                Text("No results for \"${state.query}\"", modifier = Modifier.padding(top = 24.dp))
            else -> LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                items(state.results, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onClick = { onProductClick(product.id) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 3: Wire into `ShopApp.kt`**

Replace the search placeholder entry:
```kotlin
entry<SearchKey> {
    SearchScreen(onProductClick = { id -> topLevelBackStack.add(ProductDetailKey(id)) })
}
```
Add import `import com.example.shopapp.ui.search.SearchScreen`.

- [ ] **Step 4: Build, write `SearchViewModelTest.kt`, run tests, commit**

```bash
./gradlew :app:assembleDebug
```
```kotlin
package com.example.shopapp

import com.example.shopapp.ui.search.SearchViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchViewModelTest {

    @Test
    fun emptyQuery_hasNoResults() {
        val vm = SearchViewModel()
        vm.onQueryChange("")
        assertTrue(vm.uiState.value.results.isEmpty())
    }

    @Test
    fun categoryQuery_returnsMatches() {
        val vm = SearchViewModel()
        vm.onQueryChange("audio")
        assertEquals(3, vm.uiState.value.results.size)
        assertEquals("audio", vm.uiState.value.query)
    }

    @Test
    fun noMatch_returnsEmpty() {
        val vm = SearchViewModel()
        vm.onQueryChange("zzz")
        assertTrue(vm.uiState.value.results.isEmpty())
    }
}
```
```bash
./gradlew :app:testDebugUnitTest --tests "com.example.shopapp.SearchViewModelTest"
git add app/src/main/java/com/example/shopapp/ui/search/ app/src/main/java/com/example/shopapp/ShopApp.kt app/src/test/java/com/example/shopapp/SearchViewModelTest.kt
git commit -m "feat: add search screen with live filtering + tests"
```
Expected: 3 tests PASS.

---

## Task 11: Cart screen

**Files:**
- Create: `ui/cart/CartViewModel.kt`, `ui/cart/CartScreen.kt`
- Modify: `ShopApp.kt`

- [ ] **Step 1: Create `CartViewModel.kt`**

```kotlin
package com.example.shopapp.ui.cart

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.model.CartItem
import com.example.shopapp.data.repo.CartRepository
import kotlinx.coroutines.flow.StateFlow

class CartViewModel : ViewModel() {
    val items: StateFlow<List<CartItem>> = CartRepository.items

    fun increment(productId: Int, current: Int) = CartRepository.updateQuantity(productId, current + 1)
    fun decrement(productId: Int, current: Int) = CartRepository.updateQuantity(productId, current - 1)
    fun remove(productId: Int) = CartRepository.remove(productId)
}
```

- [ ] **Step 2: Create `CartScreen.kt`**

```kotlin
package com.example.shopapp.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shopapp.data.repo.totalPrice

@Composable
fun CartScreen(
    onCheckout: () -> Unit,
    viewModel: CartViewModel = viewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()

    if (items.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Your cart is empty")
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items, key = { it.product.id }) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(item.product.name, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { viewModel.decrement(item.product.id, item.quantity) }) { Text("-") }
                    Text("${item.quantity}")
                    OutlinedButton(onClick = { viewModel.increment(item.product.id, item.quantity) }) { Text("+") }
                    TextButton(onClick = { viewModel.remove(item.product.id) }) { Text("Remove") }
                }
            }
        }
        Text("Total: $${"%.2f".format(items.totalPrice())}", modifier = Modifier.padding(vertical = 12.dp))
        Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth()) { Text("Checkout") }
    }
}
```

- [ ] **Step 3: Wire into `ShopApp.kt`**

Replace the cart placeholder entry:
```kotlin
entry<CartKey> {
    CartScreen(onCheckout = { topLevelBackStack.add(CheckoutKey) })
}
```
Add import `import com.example.shopapp.ui.cart.CartScreen`.

- [ ] **Step 4: Build + commit**

```bash
./gradlew :app:assembleDebug
git add app/src/main/java/com/example/shopapp/ui/cart/ app/src/main/java/com/example/shopapp/ShopApp.kt
git commit -m "feat: add cart screen with quantity controls and total"
```
Expected: BUILD SUCCESSFUL. On failure → `build-error-resolver`.

---

## Task 12: Checkout + Confirmation screens

**Files:**
- Create: `ui/checkout/CheckoutViewModel.kt`, `ui/checkout/CheckoutScreen.kt`, `ui/checkout/ConfirmationScreen.kt`
- Modify: `ShopApp.kt`
- Test: `app/src/test/java/com/example/shopapp/CheckoutViewModelTest.kt`

- [ ] **Step 1: Create `CheckoutViewModel.kt`**

```kotlin
package com.example.shopapp.ui.checkout

import androidx.lifecycle.ViewModel
import com.example.shopapp.data.repo.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class CheckoutUiState(
    val name: String = "",
    val address: String = "",
    val nameError: String? = null,
    val addressError: String? = null,
    val orderNumber: String? = null,
)

class CheckoutViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(name = value, nameError = null)
    }

    fun onAddressChange(value: String) {
        _uiState.value = _uiState.value.copy(address = value, addressError = null)
    }

    /** Validates fields. On success clears the cart, sets an order number, returns it (or null on failure). */
    fun placeOrder(): String? {
        val state = _uiState.value
        val nameError = if (state.name.isBlank()) "Name is required" else null
        val addressError = if (state.address.isBlank()) "Address is required" else null
        if (nameError != null || addressError != null) {
            _uiState.value = state.copy(nameError = nameError, addressError = addressError)
            return null
        }
        val orderNumber = "ORD-" + (100000 + Random.nextInt(900000))
        CartRepository.clear()
        _uiState.value = state.copy(orderNumber = orderNumber)
        return orderNumber
    }
}
```

- [ ] **Step 2: Create `CheckoutScreen.kt`**

```kotlin
package com.example.shopapp.ui.checkout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CheckoutScreen(
    onOrderPlaced: (String) -> Unit,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Checkout", modifier = Modifier.padding(bottom = 16.dp))
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Full name") },
            isError = state.nameError != null,
            supportingText = { state.nameError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        OutlinedTextField(
            value = state.address,
            onValueChange = viewModel::onAddressChange,
            label = { Text("Shipping address") },
            isError = state.addressError != null,
            supportingText = { state.addressError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        )
        Button(
            onClick = { viewModel.placeOrder()?.let(onOrderPlaced) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Place order")
        }
    }
}
```

- [ ] **Step 3: Create `ConfirmationScreen.kt`**

```kotlin
package com.example.shopapp.ui.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ConfirmationScreen(
    orderNumber: String,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("✅ Order placed!")
        Text("Order $orderNumber", modifier = Modifier.padding(vertical = 12.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("Continue shopping") }
    }
}
```

- [ ] **Step 4: Wire into `ShopApp.kt`**

Replace the checkout and confirmation placeholder entries:
```kotlin
entry<CheckoutKey> {
    CheckoutScreen(onOrderPlaced = { order -> topLevelBackStack.add(ConfirmationKey(order)) })
}
entry<ConfirmationKey> { key ->
    ConfirmationScreen(
        orderNumber = key.orderNumber,
        onContinue = { topLevelBackStack.resetTo(HomeKey) },
    )
}
```
Add imports:
```kotlin
import com.example.shopapp.ui.checkout.CheckoutScreen
import com.example.shopapp.ui.checkout.ConfirmationScreen
```

- [ ] **Step 5: Build, write `CheckoutViewModelTest.kt`, run tests, commit**

```bash
./gradlew :app:assembleDebug
```
```kotlin
package com.example.shopapp

import com.example.shopapp.data.repo.CartRepository
import com.example.shopapp.data.repo.ProductRepository
import com.example.shopapp.ui.checkout.CheckoutViewModel
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CheckoutViewModelTest {

    @Before fun setup() = CartRepository.clear()
    @After fun teardown() = CartRepository.clear()

    @Test
    fun placeOrder_blankFields_returnsNull() {
        val vm = CheckoutViewModel()
        assertNull(vm.placeOrder())
        assertNotNull(vm.uiState.value.nameError)
        assertNotNull(vm.uiState.value.addressError)
    }

    @Test
    fun placeOrder_validFields_returnsOrderAndClearsCart() {
        CartRepository.add(ProductRepository.getById(1)!!, 2)
        val vm = CheckoutViewModel()
        vm.onNameChange("Kunal")
        vm.onAddressChange("1 Test Street")
        val order = vm.placeOrder()
        assertNotNull(order)
        assertNotNull(vm.uiState.value.orderNumber)
        assertNull(vm.uiState.value.nameError)
        assertTrue(CartRepository.items.value.isEmpty())
    }
}
```
```bash
./gradlew :app:testDebugUnitTest --tests "com.example.shopapp.CheckoutViewModelTest"
git add app/src/main/java/com/example/shopapp/ui/checkout/ app/src/main/java/com/example/shopapp/ShopApp.kt app/src/test/java/com/example/shopapp/CheckoutViewModelTest.kt
git commit -m "feat: add checkout and confirmation screens + tests"
```
Expected: 2 tests PASS.

---

## Task 13: Full verification, on-device run, review, final commit

**Files:** No new files; verification + any review fixes.

- [ ] **Step 1: Full unit test suite**

```bash
./gradlew :app:testDebugUnitTest
```
Expected: all PASS (ProductRepository 4, CartRepository 5, LoginViewModel 4, SearchViewModel 3, CheckoutViewModel 2 = 18 tests).

- [ ] **Step 2: On-device run + manual flow walk** (emulator `medium_phone` is booted)

```bash
android run
```
Walk: Login (bad email error → valid login) → Home grid → tap product → +/- qty → add to cart (snackbar) → Search tab "audio" (3 results) → open result → add → Cart tab (adjust qty, total updates, remove) → Checkout (empty error → fill → place order) → Confirmation (shows ORD-xxxxxx) → Continue shopping → Home, Cart now empty. Verify bottom bar hides on detail/checkout/confirmation, shows on Home/Search/Cart.
On build/run failure → `build-error-resolver`.

- [ ] **Step 3: Code review**

Dispatch `code-reviewer` on the full diff since Task 1 (correctness/maintainability). Dispatch `security-reviewer` on Login + Checkout input handling. Prototype scope — apply only warranted fixes.

- [ ] **Step 4: Optional screenshot**

```bash
android screen capture -o docs/superpowers/home-screen.png
```

- [ ] **Step 5: Final commit**

```bash
git add -A
git commit -m "chore: final verification pass for shopping prototype"
```

---

## Self-Review (plan author)

**Spec coverage:** Login → T7; Home list → T8; Detail → T9; Search → T10; Cart → T11; Checkout+Confirmation → T12; bottom nav (Home/Search/Cart) → T5–T6; mock data → T3; in-memory immutable cart → T4; MVVM+StateFlow+collectAsStateWithLifecycle → T7–T12; unit tests after impl → T3,T4,T7,T10,T12; Compose+M3+Navigation 3 → T5,T6; on-device verify → T13. ✓

**Type consistency:** NavKeys (`HomeKey`,`SearchKey`,`CartKey`,`ProductDetailKey(productId)`,`CheckoutKey`,`ConfirmationKey(orderNumber)`) used consistently in `BottomNavItem`, `ShopApp` entries, and screen callbacks. `TopLevelBackStack` API (`addTopLevel`,`add`,`removeLast`,`resetTo`,`topLevelKey`,`backStack`) consistent. `ProductDetailViewModel(productId: Int)` matches `viewModel { ProductDetailViewModel(key.productId) }`. `CheckoutViewModel.placeOrder(): String?` matches `placeOrder()?.let(onOrderPlaced)` and `onOrderPlaced: (String) -> Unit` → `ConfirmationKey(order)`. `totalPrice()`/`totalCount()` used in CartScreen + tests.

**Nav3 correctness:** `NavDisplay` uses `rememberSaveableStateHolderNavEntryDecorator()` + `rememberViewModelStoreNavEntryDecorator()` so each `ProductDetailKey` gets its own VM. Login gated by app-level `isLoggedIn` (no bottom bar); bottom bar shown only when the current key is a top-level tab. Post-checkout `resetTo(HomeKey)` clears the cart tab's pushed checkout/confirmation entries.

**Deviation from original plan (logged):** Original plan assumed Navigation Compose (`NavHost`/string routes) + a Task 2 to add deps. The AGP-9 `android create` template instead scaffolds **Navigation 3** and already bundles all needed deps, so: dropped the deps task, switched all routing to Nav3 (`NavKey`/`NavDisplay`/`entryProvider`/`TopLevelBackStack`), and added a step to delete the template's demo files. The approved UX (login → bottom-nav tabs, detail/checkout pushed) is unchanged.
```
