package com.marketplace.search

import com.marketplace.search.catalog.SearchRequest
import com.marketplace.search.recommendation.RecommendationService
import com.marketplace.search.search.SearchService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class SearchAndRecommendationApplicationTests {
    @Autowired
    lateinit var searchService: SearchService

    @Autowired
    lateinit var recommendationService: RecommendationService

    @Test
    fun `search returns relevant electronics results`() {
        val response = searchService.search(SearchRequest(query = "wireless headphones", limit = 3))

        assertThat(response.results).isNotEmpty
        assertThat(response.results.first().item.id).isEqualTo("itm-1004")
    }

    @Test
    fun `recommendations exclude already seen items`() {
        val response = recommendationService.recommendForUser("user-1", "itm-1004", 5)

        assertThat(response.results).isNotEmpty
        assertThat(response.results.map { it.item.id }).doesNotContain("itm-1004", "itm-1005", "itm-1010")
    }
}
