package com.marketplace.search.catalog

import org.springframework.stereotype.Repository

@Repository
class MarketplaceRepository {
    private val items = listOf(
        MarketplaceItem(
            id = "itm-1001",
            title = "Handmade Walnut Coffee Table",
            description = "Solid walnut coffee table built for modern living rooms with a natural oil finish.",
            category = "furniture",
            tags = listOf("wood", "living-room", "handmade", "premium"),
            sellerId = "seller-woodcraft",
            price = 289.0,
            currency = "USD",
            rating = 4.8,
            reviewCount = 84,
            inventory = 5,
            attributes = mapOf("material" to "walnut", "style" to "modern"),
            popularityScore = 8.7
        ),
        MarketplaceItem(
            id = "itm-1002",
            title = "Ergonomic Office Chair Pro",
            description = "Mesh ergonomic office chair with lumbar support, adjustable arms, and tilt control.",
            category = "furniture",
            tags = listOf("office", "chair", "ergonomic", "work-from-home"),
            sellerId = "seller-comfort",
            price = 199.0,
            currency = "USD",
            rating = 4.6,
            reviewCount = 320,
            inventory = 14,
            attributes = mapOf("material" to "mesh", "color" to "black"),
            popularityScore = 9.2
        ),
        MarketplaceItem(
            id = "itm-1003",
            title = "Minimalist Ceramic Vase Set",
            description = "Set of three matte ceramic vases for dining tables, shelves, and entry consoles.",
            category = "home-decor",
            tags = listOf("decor", "ceramic", "minimalist", "gift"),
            sellerId = "seller-studio",
            price = 49.0,
            currency = "USD",
            rating = 4.4,
            reviewCount = 68,
            inventory = 27,
            attributes = mapOf("finish" to "matte", "pieces" to "3"),
            popularityScore = 7.1
        ),
        MarketplaceItem(
            id = "itm-1004",
            title = "Noise Cancelling Wireless Headphones",
            description = "Over-ear wireless headphones with active noise cancellation and 35 hour battery life.",
            category = "electronics",
            tags = listOf("audio", "wireless", "travel", "premium"),
            sellerId = "seller-sonic",
            price = 249.0,
            currency = "USD",
            rating = 4.7,
            reviewCount = 540,
            inventory = 19,
            attributes = mapOf("battery" to "35h", "color" to "silver"),
            popularityScore = 9.5
        ),
        MarketplaceItem(
            id = "itm-1005",
            title = "Portable Blender Bottle",
            description = "USB rechargeable blender bottle for shakes, smoothies, and post-workout drinks.",
            category = "kitchen",
            tags = listOf("portable", "fitness", "kitchen", "travel"),
            sellerId = "seller-freshmix",
            price = 39.0,
            currency = "USD",
            rating = 4.3,
            reviewCount = 214,
            inventory = 41,
            attributes = mapOf("capacity" to "450ml", "power" to "USB-C"),
            popularityScore = 8.4
        ),
        MarketplaceItem(
            id = "itm-1006",
            title = "Organic Cotton Bedding Set",
            description = "Breathable organic cotton sheet and duvet set in soft neutral tones.",
            category = "bedroom",
            tags = listOf("cotton", "bedding", "organic", "comfort"),
            sellerId = "seller-dreamhome",
            price = 129.0,
            currency = "USD",
            rating = 4.9,
            reviewCount = 146,
            inventory = 11,
            attributes = mapOf("size" to "queen", "material" to "cotton"),
            popularityScore = 8.9
        ),
        MarketplaceItem(
            id = "itm-1007",
            title = "Mechanical Keyboard 75%",
            description = "Compact mechanical keyboard with hot-swappable switches and RGB backlight.",
            category = "electronics",
            tags = listOf("keyboard", "gaming", "office", "mechanical"),
            sellerId = "seller-keyforge",
            price = 149.0,
            currency = "USD",
            rating = 4.5,
            reviewCount = 271,
            inventory = 23,
            attributes = mapOf("layout" to "75%", "switch" to "tactile"),
            popularityScore = 8.8
        ),
        MarketplaceItem(
            id = "itm-1008",
            title = "Artisan Leather Tote Bag",
            description = "Full-grain leather tote bag with laptop sleeve and reinforced handles.",
            category = "fashion",
            tags = listOf("leather", "bag", "premium", "work"),
            sellerId = "seller-hideco",
            price = 179.0,
            currency = "USD",
            rating = 4.6,
            reviewCount = 97,
            inventory = 8,
            attributes = mapOf("material" to "leather", "fits" to "15-inch laptop"),
            popularityScore = 7.9
        ),
        MarketplaceItem(
            id = "itm-1009",
            title = "Stainless Steel Cookware Set",
            description = "Ten-piece stainless steel cookware set designed for induction and gas stoves.",
            category = "kitchen",
            tags = listOf("cookware", "steel", "kitchen", "family"),
            sellerId = "seller-culina",
            price = 219.0,
            currency = "USD",
            rating = 4.7,
            reviewCount = 189,
            inventory = 16,
            attributes = mapOf("pieces" to "10", "compatible" to "induction"),
            popularityScore = 8.6
        ),
        MarketplaceItem(
            id = "itm-1010",
            title = "Smart Fitness Watch",
            description = "Fitness smartwatch with GPS, heart-rate tracking, sleep insights, and workout modes.",
            category = "electronics",
            tags = listOf("fitness", "watch", "wearable", "health"),
            sellerId = "seller-pulse",
            price = 159.0,
            currency = "USD",
            rating = 4.4,
            reviewCount = 412,
            inventory = 30,
            attributes = mapOf("battery" to "10d", "waterproof" to "yes"),
            popularityScore = 9.0
        )
    )

    private val users = listOf(
        UserProfile(
            id = "user-1",
            preferredCategories = listOf("electronics", "kitchen"),
            preferredTags = listOf("fitness", "wireless", "travel"),
            recentViews = listOf("itm-1004", "itm-1005", "itm-1010"),
            recentPurchases = listOf("itm-1005"),
            priceSensitivity = 0.65
        ),
        UserProfile(
            id = "user-2",
            preferredCategories = listOf("furniture", "home-decor"),
            preferredTags = listOf("minimalist", "premium", "handmade"),
            recentViews = listOf("itm-1001", "itm-1003"),
            recentPurchases = listOf("itm-1001"),
            priceSensitivity = 0.35
        )
    )

    fun findAllItems(): List<MarketplaceItem> = items

    fun findItemById(id: String): MarketplaceItem? = items.firstOrNull { it.id == id }

    fun findUserById(id: String): UserProfile? = users.firstOrNull { it.id == id }
}
