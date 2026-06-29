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
        // Selecting a top-level destination returns to its root, so the catalog,
        // search, and cart are always reachable at their root from primary
        // navigation (PRD R1, R4, §5 "persistent tabs"). Any nested stack under
        // the selected tab is discarded.
        topLevelStacks.remove(key)
        topLevelStacks.put(key, mutableStateListOf(key))
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        topLevelStacks[topLevelKey]?.add(key)
        updateBackStack()
    }

    fun removeLast() {
        val stack = topLevelStacks[topLevelKey] ?: return
        if (stack.size <= 1) {
            // At the root of the current tab — pop the whole tab.
            topLevelStacks.remove(topLevelKey)
            if (topLevelStacks.isEmpty()) return // already at the absolute root; nothing to pop
        } else {
            stack.removeLast()
        }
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
