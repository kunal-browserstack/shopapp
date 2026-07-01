package com.example.shopapp.data.repo

import org.junit.Ignore
import org.junit.Test

/**
 * PRD R7 — "Don't lose my cart" (persistence) — is a P0 launch blocker that is NOT yet
 * implemented: [CartRepository] holds cart state in memory only, so it is lost on process
 * death / app restart.
 *
 * This @Ignore'd test documents the gap so it shows up in test reports as pending rather
 * than being silently absent. Enable and flesh it out once persistence (DataStore/Room)
 * lands — it will need an instrumented test that survives process recreation.
 */
class CartPersistenceGapTest {

    @Test
    @Ignore("R7 persistence not implemented — cart is in-memory only and lost on restart (launch blocker).")
    fun cart_survivesProcessRestart() {
        // TODO(R7): once cart persistence exists, assert cart contents are restored
        //  after simulated process death (e.g. via Activity recreation on device).
    }
}
