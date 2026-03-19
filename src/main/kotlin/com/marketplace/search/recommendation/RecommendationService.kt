package com.marketplace.search.recommendation

import com.marketplace.search.catalog.MarketplaceItem
import com.marketplace.search.catalog.MarketplaceRepository
import com.marketplace.search.catalog.RecommendationResponse
import com.marketplace.search.catalog.RecommendedItem
import com.marketplace.search.catalog.UserProfile
import org.springframework.stereotype.Service

@Service
class RecommendationService(
    private val repository: MarketplaceRepository
) {
    fun recommendForUser(userId: String, contextItemId: String?, limit: Int): RecommendationResponse {
        val user = repository.findUserById(userId)
            ?: throw NoSuchElementException("User $userId not found")
        val contextItem = contextItemId?.let(repository::findItemById)
        val seenItemIds = (user.recentViews + user.recentPurchases).toSet()

        val recommendations = repository.findAllItems()
            .asSequence()
            .filterNot { seenItemIds.contains(it.id) }
            .map { item -> scoreItem(item, user, contextItem) }
            .sortedByDescending { it.score }
            .take(limit.coerceIn(1, 50))
            .toList()

        return RecommendationResponse(
            userId = userId,
            contextItemId = contextItemId,
            results = recommendations
        )
    }

    private fun scoreItem(
        item: MarketplaceItem,
        user: UserProfile,
        contextItem: MarketplaceItem?
    ): RecommendedItem {
        val reasons = mutableListOf<String>()
        var score = item.popularityScore * 0.35 + item.rating * 1.1

        if (user.preferredCategories.contains(item.category)) {
            score += 3.0
            reasons += "Matches favorite category"
        }

        val preferredTagOverlap = item.tags.intersect(user.preferredTags.toSet())
        if (preferredTagOverlap.isNotEmpty()) {
            score += preferredTagOverlap.size * 1.4
            reasons += "Matches preferred tags: ${preferredTagOverlap.joinToString(", ")}"
        }

        if (contextItem != null) {
            if (contextItem.category == item.category) {
                score += 2.6
                reasons += "Similar category to context item"
            }

            val sharedTags = contextItem.tags.intersect(item.tags.toSet())
            if (sharedTags.isNotEmpty()) {
                score += sharedTags.size * 1.2
                reasons += "Shared traits with context item"
            }

            val priceDistanceRatio = kotlin.math.abs(contextItem.price - item.price) / contextItem.price
            score += when {
                priceDistanceRatio <= 0.15 -> {
                    reasons += "Comparable price point"
                    1.2
                }
                priceDistanceRatio <= 0.35 -> 0.5
                else -> 0.0
            }
        }

        score += priceFitBoost(user, item)

        return RecommendedItem(
            item = item,
            score = score,
            reasons = reasons.ifEmpty { listOf("Popular with broad buyer interest") }.take(4)
        )
    }

    private fun priceFitBoost(user: UserProfile, item: MarketplaceItem): Double {
        val normalizedTarget = 40 + ((1 - user.priceSensitivity) * 220)
        val differenceRatio = kotlin.math.abs(item.price - normalizedTarget) / normalizedTarget
        return when {
            differenceRatio <= 0.2 -> 1.4
            differenceRatio <= 0.4 -> 0.8
            else -> 0.1
        }
    }
}
