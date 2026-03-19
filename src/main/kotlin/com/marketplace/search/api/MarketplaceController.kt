package com.marketplace.search.api

import com.marketplace.search.catalog.MarketplaceItem
import com.marketplace.search.catalog.MarketplaceRepository
import com.marketplace.search.catalog.SearchRequest
import com.marketplace.search.catalog.SearchResponse
import com.marketplace.search.catalog.RecommendationResponse
import com.marketplace.search.recommendation.RecommendationService
import com.marketplace.search.search.SearchService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api")
class MarketplaceController(
    private val repository: MarketplaceRepository,
    private val searchService: SearchService,
    private val recommendationService: RecommendationService
) {
    @GetMapping("/items")
    fun items(): List<MarketplaceItem> = repository.findAllItems()

    @GetMapping("/search")
    fun search(
        @RequestParam(defaultValue = "") query: String,
        @RequestParam(required = false) category: String?,
        @RequestParam(required = false) minPrice: Double?,
        @RequestParam(required = false) maxPrice: Double?,
        @RequestParam(required = false) tags: List<String>?,
        @RequestParam(defaultValue = "false") inStockOnly: Boolean,
        @RequestParam(defaultValue = "10") limit: Int
    ): SearchResponse {
        val request = SearchRequest(
            query = query,
            category = category,
            minPrice = minPrice,
            maxPrice = maxPrice,
            tags = tags ?: emptyList(),
            inStockOnly = inStockOnly,
            limit = limit
        )
        return searchService.search(request)
    }

    @GetMapping("/users/{userId}/recommendations")
    fun recommend(
        @PathVariable userId: String,
        @RequestParam(required = false) contextItemId: String?,
        @RequestParam(defaultValue = "6") limit: Int
    ): RecommendationResponse =
        try {
            recommendationService.recommendForUser(userId, contextItemId, limit)
        } catch (exception: NoSuchElementException) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, exception.message, exception)
        }
}
