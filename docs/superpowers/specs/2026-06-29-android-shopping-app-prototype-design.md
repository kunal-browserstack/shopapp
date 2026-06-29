# Android Shopping App — Prototype Design

**Date:** 2026-06-29
**Status:** Approved design, ready for implementation planning
**Type:** Greenfield prototype

## Goal

A throwaway-grade prototype of an e-commerce Android app to validate the
core shopping flow: log in, browse products, search, add to cart, check out.
Optimized for speed of build and clean, idiomatic modern-Android code — not
for production hardening, real backends, or Play Store readiness.

## Scope decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Purpose | Prototype to validate | Speed over polish; throwaway-ok |
| Data source | All mock / in-app | Zero backend; fastest path |
| UI toolkit | Jetpack Compose + Material 3 | Google default, least boilerplate |
| Navigation | Bottom nav bar (Home / Search / Cart) | Standard e-commerce feel |
| Auth | Fake — any valid-format credentials pass | No real auth in a prototype |

**In scope:** Login, Home (product list), Product detail, Search, Cart, Checkout, Confirmation.

**Out of scope:** Real backend, real payments, persistent storage (DB),
network calls, account/profile management, push notifications, production
error handling, instrumentation/UI tests.

## Tech stack

- **Kotlin**, Jetpack Compose, Material 3
- **Single-Activity** architecture, `MainActivity` hosts `NavHost` + `Scaffold`
- **Navigation Compose** for routing
- **MVVM** — each screen has a `ViewModel` exposing `StateFlow<UiState>`
- min SDK 24, target latest stable
- All state **in-memory** — no network, no database
- Build/scaffold/run via Android CLI tooling (Gradle wrapper)

## Module / package structure

Organized by feature, many small focused files (per coding-style rules).

```
com.example.shopapp/
├── MainActivity.kt              // hosts NavHost + Scaffold(bottomBar)
├── navigation/                  // routes, NavGraph, bottom-nav items
├── data/
│   ├── model/                   // Product, CartItem, User
│   └── repo/                    // ProductRepository, CartRepository (in-memory)
├── ui/
│   ├── login/                   // LoginScreen + LoginViewModel
│   ├── home/                    // HomeScreen + HomeViewModel
│   ├── detail/                  // ProductDetailScreen + ProductDetailViewModel
│   ├── search/                  // SearchScreen + SearchViewModel
│   ├── cart/                    // CartScreen + CartViewModel
│   ├── checkout/                // CheckoutScreen + CheckoutViewModel (+ confirmation)
│   └── components/              // shared composables (ProductCard, etc.)
└── ui/theme/                    // M3 theme, color, type
```

## Data models (immutable)

```kotlin
data class Product(
  val id: Int,
  val name: String,
  val category: String,
  val price: Double,
  val description: String,
  val imageRes: Int            // bundled drawable / placeholder
)

data class CartItem(
  val product: Product,
  val quantity: Int
)

data class User(
  val email: String            // fake session marker
)
```

## Repositories (single source of truth)

- **`ProductRepository`** — static catalog of ~12–15 seeded products across
  3–4 categories. Exposes the list, `getById(id)`, and `search(query)`
  (filters by name/category, case-insensitive).
- **`CartRepository`** — holds `MutableStateFlow<List<CartItem>>`. Cart and
  Checkout ViewModels observe it. Mutations (`add`, `updateQuantity`,
  `remove`, `clear`) return **new lists** — never mutate in place, per the
  immutability rule. Cart survives navigation; resets on app kill.

## Navigation graph

```
LoginScreen  (start destination, no bottom bar)
   │  on success → popUpTo(login){inclusive} → Home
   ▼
┌─────────── MainShell: Scaffold + bottom nav ───────────┐
│  Home tab  │  Search tab  │  Cart tab                   │
└─────────────────────────────────────────────────────────┘
   any tab → ProductDetail/{id}
   Cart    → Checkout → (replaces with) Confirmation
```

- Bottom bar visible only inside the main shell; hidden on Login, Detail,
  Checkout, Confirmation (full-screen pushes).
- Login popped off back stack on success — back from Home exits the app.
- Confirmation's "Continue shopping" clears back stack to Home.

## Screen behavior

| Screen | Shows | Actions / states |
|--------|-------|------------------|
| **Login** | email + password fields, login button | Validate non-empty + email format → Home. Any credentials pass. Inline error on bad format. |
| **Home** | product grid (`ProductCard`: image, name, price) | Tap card → Detail. Bottom nav. |
| **ProductDetail** | large image, name, price, description, qty stepper | Add to cart → updates `CartRepository`, shows snackbar. Back arrow. |
| **Search** | search field + live-filtered results | Type → filter catalog by name/category. Tap result → Detail. Empty-query + no-results states. |
| **Cart** | line items (image, name, qty ±, price), running total | Change qty, remove item, "Checkout" button. Empty-cart state. |
| **Checkout** | order summary, fake name/address fields, "Place order" | Validate required fields → clear cart → Confirmation. Inline field errors. |
| **Confirmation** | success check, fake order number | "Continue shopping" → Home, clears back stack. |

**Images:** Material icons / colored placeholders or one bundled drawable per
category. No network — fully offline.

## State management

- Each ViewModel exposes `val uiState: StateFlow<XUiState>`; composables
  collect with `collectAsStateWithLifecycle()`.
- `CartRepository`'s `StateFlow` is the single source of cart truth, observed
  by Cart and Checkout VMs.
- All state transitions produce new immutable objects.

## Error handling (prototype-level)

- Login: inline field errors (empty / bad email format).
- Checkout: inline errors on empty required fields.
- Search: explicit empty-query and no-results states.
- No network ⇒ no network/IO errors. Errors live in UI state, never thrown to
  crash the app.

## Testing

Tests written **after** implementation (per user prefs — no TDD).

- Unit tests (plain JUnit, no Android deps):
  - `ProductRepository.search` filtering
  - `CartRepository` add / updateQuantity / remove / clear / total
  - ViewModel state transitions (login validation, checkout validation)
- UI / instrumentation tests skipped for the prototype.

## Android skills to apply during implementation

- `android-cli` — scaffold project, build, run, manage emulator from CLI
- `jetpack-compose-m3` — Compose + Material 3 patterns
- `navigation-3` / Navigation Compose — nav graph + bottom nav
- `edge-to-edge` — modern insets handling
- `testing-setup` — unit test wiring

## Open questions

None. Scope is locked for a single implementation plan.
