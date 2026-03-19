package com.marketplace.search.search

import com.marketplace.search.catalog.MarketplaceItem
import com.marketplace.search.catalog.MarketplaceRepository
import com.marketplace.search.catalog.SearchRequest
import com.marketplace.search.catalog.SearchResponse
import com.marketplace.search.catalog.SearchResult
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import org.springframework.stereotype.Service

@Service
class SearchService(
    private val repository: MarketplaceRepository
) {
    fun search(request: SearchRequest): SearchResponse {
        val candidates = repository.findAllItems()
            .asSequence()
            .filter { matchesFilters(it, request) }
            .mapNotNull { scoreItem(it, request.query.trim()) }
            .sortedByDescending { it.score }
            .toList()

        val limited = candidates.take(request.limit.coerceIn(1, 50))
        return SearchResponse(
            query = request.query,
            totalMatches = candidates.size,
            results = limited
        )
    }

    private fun matchesFilters(item: MarketplaceItem, request: SearchRequest): Boolean {
        if (request.category != null && item.category != request.category) {
            return false
        }
        if (request.minPrice != null && item.price < request.minPrice) {
            return false
        }
        if (request.maxPrice != null && item.price > request.maxPrice) {
            return false
        }
        if (request.inStockOnly && item.inventory <= 0) {
            return false
        }
        if (request.tags.isNotEmpty() && request.tags.none { tag -> item.tags.contains(tag) }) {
            return false
        }
        return true
    }

    private fun scoreItem(item: MarketplaceItem, query: String): SearchResult? {
        if (query.isBlank()) {
            val fallbackScore = item.popularityScore + item.rating
            return SearchResult(item, fallbackScore, listOf("Trending item fallback"))
        }

        val documentTokens = tokenize(
            listOf(
                item.title,
                item.description,
                item.category,
                item.tags.joinToString(" "),
                item.attributes.values.joinToString(" ")
            ).joinToString(" ")
        )
        val queryTokens = tokenize(query)
        if (queryTokens.isEmpty()) {
            return null
        }

        val exactMatches = queryTokens.count { documentTokens.contains(it) }
        val fuzzyMatches = queryTokens.count { queryToken ->
            documentTokens.any { token -> levenshtein(queryToken, token) <= 1 }
        }

        if (exactMatches == 0 && fuzzyMatches == 0) {
            return null
        }

        val reasons = mutableListOf<String>()
        var score = 0.0

        queryTokens.forEach { token ->
            val occurrences = documentTokens.count { it == token }.toDouble()
            if (occurrences > 0) {
                score += (1 + ln(occurrences + 1))
                reasons += "Matched \"$token\""
            } else {
                val closestDistance = documentTokens.minOf { levenshtein(token, it) }
                if (closestDistance <= 1) {
                    score += 0.6
                    reasons += "Close match for \"$token\""
                }
            }
        }

        if (item.title.lowercase().contains(query.lowercase())) {
            score += 3.0
            reasons += "Title match"
        }

        score += item.rating * 0.8
        score += ln(item.reviewCount + 1.0)
        score += item.popularityScore * 0.5
        score += max(0.0, item.inventory.toDouble() / 25.0)

        return SearchResult(
            item = item,
            score = score,
            reasons = reasons.distinct().take(4)
        )
    }

    private fun tokenize(value: String): List<String> =
        value.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotBlank() }

    private fun levenshtein(left: String, right: String): Int {
        if (left == right) return 0
        if (left.isEmpty()) return right.length
        if (right.isEmpty()) return left.length
        if (abs(left.length - right.length) > 1) return 2

        val previous = IntArray(right.length + 1) { it }
        val current = IntArray(right.length + 1)

        for (i in left.indices) {
            current[0] = i + 1
            for (j in right.indices) {
                val cost = if (left[i] == right[j]) 0 else 1
                current[j + 1] = minOf(
                    current[j] + 1,
                    previous[j + 1] + 1,
                    previous[j] + cost
                )
            }
            for (index in previous.indices) {
                previous[index] = current[index]
            }
        }

        return previous[right.length]
    }
}
