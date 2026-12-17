package io.github.vladimirizdinsky.nodestead.core.session

/**
 * Writes an item by updating it in place and adding it only when [update] reports [notFound]. A failing write
 * never removes the item that is already stored (unlike "delete + add"). Returns the status of the last call.
 */
internal inline fun updateOrAdd(notFound: Int, update: () -> Int, add: () -> Int): Int {
    val status = update()
    return if (status == notFound) add() else status
}
