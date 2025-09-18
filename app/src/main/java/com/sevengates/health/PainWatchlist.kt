package com.sevengates.health

/**
 * Pain/injury watchlist. When a region is present, certain high-impact items should regress.
 */
class PainWatchlist(
    private val regions: Set<String> = emptySet(),
) {
    fun hasPain(): Boolean = regions.isNotEmpty()
}
