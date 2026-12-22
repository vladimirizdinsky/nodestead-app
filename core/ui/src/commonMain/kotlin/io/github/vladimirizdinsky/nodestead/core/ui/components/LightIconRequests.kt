package io.github.vladimirizdinsky.nodestead.core.ui.components

/**
 * Counts the callers that need light status bar icons per window ([K]), so overlapping callers (e.g. two top bars
 * during an animated screen transition) do not restore the original appearance while another one still needs it.
 * Not thread-safe: used only from the main thread.
 */
internal class LightIconRequests<K : Any> {
    private class Entry(val wasLight: Boolean) {
        var count = 0
    }

    private val entries = mutableMapOf<K, Entry>()

    /** Registers a caller for [key]. [currentLight] is remembered only for the first caller. */
    fun acquire(key: K, currentLight: Boolean) {
        entries.getOrPut(key) { Entry(currentLight) }.count++
    }

    /**
     * Unregisters a caller for [key]. Returns the appearance to restore ("light status bar") when it was the last
     * caller, otherwise `null`.
     */
    fun release(key: K): Boolean? {
        val entry = entries[key]?.apply { count-- }
        if (entry == null || entry.count > 0) return null
        entries.remove(key)
        return entry.wasLight
    }
}
