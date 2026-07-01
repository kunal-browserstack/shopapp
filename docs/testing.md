# ShopApp — Testing Strategy

Test suite generated from `PRD.md` per the `testing-setup` skill. Covers the P0 core
funnel (R1–R6, R8) with local unit tests and on-device (emulator) instrumented tests.

## Stack

| Layer | Choice |
|---|---|
| UI | 100% Jetpack Compose (Material3, Navigation3) |
| Dependency injection | None — repositories are Kotlin `object` singletons |
| Unit tests | JUnit4 + `kotlinx-coroutines-test` |
| UI / instrumented tests | Compose `ui-test-junit4` on `AndroidJUnitRunner`; Espresso only for system back |
| Coverage | JaCoCo (local unit tests) |

### Deliberate deviations from the skill (justified by repo KISS/YAGNI rules)
- **No Hilt.** The app has no network/DB/external deps, so there is nothing slow to fake at
  runtime. DI would be speculative complexity. Test isolation is handled by resetting the
  singleton `CartRepository` in `@Before`.
- **No Robolectric.** UI/E2E tests are requested on the emulator, so they live in `androidTest`.
- **No screenshot tests yet.** Deferred — the prototype uses a single placeholder image
  (`ic_launcher_foreground`) for every product, so screenshot fidelity has little value until
  real content (R9) lands. Add Compose Preview Screenshot Testing (or Roborazzi) then.

## Layout

```
app/src/test/…        # local JVM unit tests (business logic)
app/src/androidTest/… # instrumented UI behavior, navigation, E2E (emulator/device)
```

## Commands

| Goal | Command |
|---|---|
| Run unit tests | `./gradlew testDebugUnitTest` |
| Unit coverage report | `./gradlew jacocoTestReport` → `app/build/reports/jacoco/jacocoTestReport/` |
| Compile instrumented suite (no device) | `./gradlew assembleDebugAndroidTest` |
| Run instrumented suite (needs emulator/device) | `./gradlew connectedDebugAndroidTest` |
| Reports | unit: `app/build/reports/tests/`, instrumented: `app/build/reports/androidTests/` |

Boot a headless emulator before `connectedDebugAndroidTest`:
`$ANDROID_HOME/emulator/emulator -avd <name> -no-window -no-audio -no-snapshot` then
`adb wait-for-device`.

## PRD → test traceability

| Req | What | Unit | Instrumented |
|---|---|---|---|
| R1 Browse catalog | `ProductRepositoryTest`, `HomeViewModelTest` | `HomeScreenTest` |
| R2 Product detail + qty + add | `ProductDetailViewModelTest`, `CartRepositoryTest`, `CartItemTest` | `ProductDetailScreenTest` |
| R3 Search | `ProductRepositoryTest`, `SearchViewModelTest` | `SearchScreenTest` |
| R4 Manage cart | `CartRepositoryTest`, `CartViewModelTest` | `CartScreenTest` |
| R5 Checkout + validation | `CheckoutViewModelTest` | `CheckoutScreenTest` |
| R6 Confirmation | `CheckoutViewModelTest` (order #, cart cleared) | `ConfirmationScreenTest` |
| R8 Reliable nav / no dead ends | `TopLevelBackStackTest` | `NavigationTest` |
| R1–R6 funnel (E2E) | — | `CheckoutJourneyTest` |
| **R7 Persistence** | `CartPersistenceGapTest` (`@Ignore`) | — |

### Known gaps
- **R7 (cart persistence)** is a P0 launch blocker that is **not implemented** — the cart is
  in-memory only and lost on process death. `CartPersistenceGapTest` is an `@Ignore`'d
  placeholder documenting this; implement persistence (DataStore/Room) then enable it with an
  instrumented process-recreation test.
- **R9–R17** (real content, analytics, order history, categories, accounts, payments) are out of
  current scope.

## Notes for future test authors
- `CartRepository` / `ProductRepository` are shared-state singletons — always
  `CartRepository.clear()` in `@Before`.
- `CheckoutViewModel.placeOrder()` uses `Random`; assert the format `ORD-\d{6}`, never a value.
- `TopLevelBackStack.removeLast()` on a *nested* entry calls `SnapshotStateList.removeLast()`,
  which throws `NoSuchMethodError` on the local JVM (JDK 21 `SequencedCollection` resolution).
  It works on-device via core-library desugaring, so nested-back popping is covered in
  `NavigationTest`, not the JVM unit suite.
