package com.marketplace.search.catalog

data class MarketplaceItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val tags: List<String>,
    val sellerId: String,
    val price: Double,
    val currency: String,
    val rating: Double,
    val reviewCount: Int,
    val inventory: Int,
    val attributes: Map<String, String>,
    val popularityScore: Double
)

data class UserProfile(
    val id: String,
    val preferredCategories: List<String>,
    val preferredTags: List<String>,
    val recentViews: List<String>,
    val recentPurchases: List<String>,
    val priceSensitivity: Double
)

data class SearchRequest(
    val query: String = "",
    val category: String? = null,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val tags: List<String> = emptyList(),
    val inStockOnly: Boolean = false,
    val limit: Int = 10
)

data class SearchResult(
    val item: MarketplaceItem,
    val score: Double,
    val reasons: List<String>
)

data class SearchResponse(
    val query: String,
    val totalMatches: Int,
    val results: List<SearchResult>
)

data class RecommendationResponse(
    val userId: String,
    val contextItemId: String?,
    val results: List<RecommendedItem>
)

data class RecommendedItem(
    val item: MarketplaceItem,
    val score: Double,
    val reasons: List<String>
)
