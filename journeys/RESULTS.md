# Journey Run Results

- **Date:** 2026-06-30
- **Build:** `app-debug.apk` (assembleDebug)
- **Device:** emulator-5554 (AVD `medium_phone`)
- **Driver:** `android` CLI (`layout` / `screen` / `adb shell input`)

## Summary

| Journey | PRD req | Result | Notes |
|---|---|---|---|
| R1 Browse the catalog | R1 | ✅ PASS | Opens straight to grid, no login; cards show image/name/price; tap opens detail |
| R2 View product detail | R2 | ✅ PASS | Image/name/price/description; qty clamps at min 1; "+"→2; "Added to cart" confirmation |
| R3 Search the catalog | R3 | ✅ PASS | "Type to search" empty state; name match ("Glide"); category match ("Audio"→3); no-results state |
| R4 Manage the cart | R4 | ✅ PASS | +/- update qty and total; qty→0 removes item; "Your cart is empty"; reachable from nav |
| R5 Check out | R5 | ✅ PASS | Name + address only, no account; "Name/Address is required" validation; order placed |
| R6 Order confirmation | R6 | ✅ PASS | Unique ref `ORD-######`; "Continue shopping"→home; cart emptied |
| R7 Cart persistence | R7 | ❌ FAIL (expected) | Cart lost after force-stop/relaunch — in-memory `CartRepository` singleton. **PRD-flagged P0 launch blocker.** |
| R8 Reliable, no dead ends | R8 | ✅ PASS | System back returns home, no crash; nav persists; empty cart shows no Checkout button |
| E2E Full funnel | §5 | ✅ PASS | open→search→detail(qty 2)→cart($259.98)→checkout→`ORD-711132`→continue→home, cart empty |

**8 / 9 pass. The single failure (R7) is the persistence gap the PRD itself names as the
M2 launch blocker** — not a regression, but the gap that must close before MVP launch.

## Observations / suggestions (out of test scope)

- **R7 (persistence):** `CartRepository` is a process-level in-memory singleton with no
  DataStore/Room backing. Cart is lost on process death. Implement persistence to close
  the P0 blocker (`app/.../data/repo/CartRepository.kt`).
- Detail-screen "Add to cart" button shifts vertically with description length; journey
  drivers should locate buttons by label via `android layout`, not fixed coordinates.
- Product detail and checkout screens have no in-app back affordance (rely on system back).
  Works, but an in-app back/up control would harden navigation against gesture-nav edge cases.
