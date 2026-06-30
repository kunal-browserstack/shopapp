# ShopApp Journey Tests

Black-box UI journey tests that map directly to the PRD requirements (`../PRD.md`).
Each journey is an XML file of sequential `<action>` steps, evaluated against a
running build of the app on an Android device/emulator via the `android` CLI.

## Journeys

| File | PRD req | Covers |
|---|---|---|
| `R1_browse_catalog.xml` | R1 | App opens to catalog; cards show image/name/price; tap opens detail |
| `R2_product_detail.xml` | R2 | Detail image/name/price/description; quantity (min 1); add-to-cart confirmation |
| `R3_search.xml` | R3 | Filter-as-you-type; name + category match; empty + no-results states |
| `R4_manage_cart.xml` | R4 | Increase/decrease/remove; qty→0 removes; running total; empty state |
| `R5_checkout.xml` | R5 | Name + address only; inline validation; place order → confirmation |
| `R6_order_confirmation.xml` | R6 | Unique order ref; continue shopping; cart emptied |
| `R7_cart_persistence.xml` | R7 | Cart survives restart — **EXPECTED FAIL** (in-memory only; PRD launch blocker) |
| `R8_reliability_no_dead_ends.xml` | R8 | Back navigation never traps/crashes; checkout blocked when cart empty |
| `E2E_full_funnel.xml` | §5 | Full open → search → detail → cart → checkout → confirmation funnel |

## Running

1. Start an emulator and install the app:
   ```sh
   android emulator start medium_phone
   ./gradlew :app:assembleDebug
   android run --apks app/build/outputs/apk/debug/app-debug.apk
   ```
2. Hand a journey XML to the `android-cli` skill / agent and ask it to evaluate the
   journey. It drives the UI with `android layout`, `android screen`, and
   `adb shell input`, then reports PASSED / FAILED / SKIPPED per action.

## Notes

- Journeys are the source of truth: if the app disagrees with a journey, the app fails.
- `R7` asserts the PRD requirement (cart persists). The current prototype stores the
  cart in an in-memory singleton, so it fails by design until persistence ships.
- Product catalog, exact labels, and validation strings are pinned to the current
  build. Update the journeys if catalog data or copy changes.
