package com.example.shopapp

import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shopapp.data.repo.ProductRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Non-functional smoke checks on the real device (PRD §4: funnel speed, reliability).
 * ponytail: coarse in-process bounds, not true cold-start numbers — add Macrobenchmark
 * when real startup/frame metrics matter.
 */
@RunWith(AndroidJUnit4::class)
class NonFunctionalTest {

    @Test
    fun appLaunchesToResumedWithinBudget() {
        val start = SystemClock.elapsedRealtime()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.moveToState(Lifecycle.State.RESUMED)
            val elapsed = SystemClock.elapsedRealtime() - start
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
            assertTrue("Launch took ${elapsed}ms (budget 5000ms)", elapsed < 5_000)
        }
    }

    @Test
    fun catalogSearchIsFastOnDevice() {
        val queries = listOf("aurora", "audio", "power", "backpack", "zzz", "a", "Displays")
        // Warm-up
        queries.forEach { ProductRepository.search(it) }

        val start = SystemClock.elapsedRealtime()
        repeat(200) { i -> ProductRepository.search(queries[i % queries.size]) }
        val elapsed = SystemClock.elapsedRealtime() - start
        assertTrue("200 searches took ${elapsed}ms (budget 1000ms)", elapsed < 1_000)
    }

    @Test
    fun repeatedLaunchesStayStable() {
        repeat(3) {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.moveToState(Lifecycle.State.RESUMED)
                assertEquals(Lifecycle.State.RESUMED, scenario.state)
            }
        }
    }
}
