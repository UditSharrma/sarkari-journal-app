package com.sarkarijournal.app.com.sarkarijournal.app.network

import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

class WordPressApiException(
    val statusCode: Int
) : Exception(
    "WordPress API returned HTTP $statusCode"
)

class WordPressApiService {

    private val client = HttpClientFactory.client

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    suspend fun getPosts(
        page: Int = 1,
        perPage: Int = ApiConfig.DEFAULT_PAGE_SIZE,
        categoryId: Int? = null,
        search: String? = null
    ): PaginatedResponse<WordPressPost> {

        require(page >= 1)
        require(perPage in 1..100)

        val response = client.get(
            ApiConfig.POSTS_ENDPOINT
        ) {
            parameter("page", page)
            parameter("per_page", perPage)
            parameter("orderby", "date")
            parameter("order", "desc")

            parameter(
                "_fields",
                "id,date,modified,slug,title," +
                        "excerpt,link,categories,featured_media"
            )

            categoryId?.let {
                parameter("categories", it)
            }

            if (!search.isNullOrBlank()) {
                parameter("search", search)
            }
        }

        if (!response.status.isSuccess()) {
            throw WordPressApiException(
                response.status.value
            )
        }

        val posts = parseArray(
            response.bodyAsText()
        ).map { element ->

            val item = element as? JsonObject
                ?: error("Invalid post format")

            parsePost(item)
        }

        return PaginatedResponse(
            items = posts,
            currentPage = page,
            totalItems = response.headers[
                "X-WP-Total"
            ]?.toIntOrNull(),
            totalPages = response.headers[
                "X-WP-TotalPages"
            ]?.toIntOrNull()
        )
    }

    suspend fun getCategories(
        page: Int = 1,
        perPage: Int = 100
    ): PaginatedResponse<WordPressCategory> {

        require(page >= 1)
        require(perPage in 1..100)

        val response = client.get(
            ApiConfig.CATEGORIES_ENDPOINT
        ) {
            parameter("page", page)
            parameter("per_page", perPage)
            parameter("hide_empty", false)

            parameter(
                "_fields",
                "id,name,slug,description,count,parent"
            )
        }

        if (!response.status.isSuccess()) {
            throw WordPressApiException(
                response.status.value
            )
        }

        val categories = parseArray(
            response.bodyAsText()
        ).map { element ->

            val item = element as? JsonObject
                ?: error("Invalid category format")

            parseCategory(item)
        }

        return PaginatedResponse(
            items = categories,
            currentPage = page,
            totalItems = response.headers[
                "X-WP-Total"
            ]?.toIntOrNull(),
            totalPages = response.headers[
                "X-WP-TotalPages"
            ]?.toIntOrNull()
        )
    }

    private fun parseArray(
        responseBody: String
    ): JsonArray {

        return json.parseToJsonElement(
            responseBody
        ) as? JsonArray
            ?: error("Expected a JSON array")
    }

    private fun parsePost(
        item: JsonObject
    ): WordPressPost {

        return WordPressPost(
            id = item.requiredInt("id"),
            date = item.stringValue("date"),
            modified = item.stringValue("modified"),
            slug = item.stringValue("slug"),
            title = item.renderedValue("title"),
            excerpt = item.renderedValue("excerpt"),
            link = item.stringValue("link"),
            categories = (
                    item["categories"] as? JsonArray
                    )?.mapNotNull {
                    (it as? JsonPrimitive)?.intOrNull
                }.orEmpty(),
            featuredMedia = item.intValue(
                "featured_media"
            )
        )
    }

    private fun parseCategory(
        item: JsonObject
    ): WordPressCategory {

        return WordPressCategory(
            id = item.requiredInt("id"),
            name = item.stringValue("name"),
            slug = item.stringValue("slug"),
            description = item.stringValue("description"),
            count = item.intValue("count"),
            parent = item.intValue("parent")
        )
    }

    private fun JsonObject.stringValue(
        key: String
    ): String {

        return (this[key] as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.content.orEmpty()
    }

    private fun JsonObject.intValue(
        key: String
    ): Int {

        return (this[key] as? JsonPrimitive)
            ?.intOrNull ?: 0
    }

    private fun JsonObject.requiredInt(
        key: String
    ): Int {

        return (this[key] as? JsonPrimitive)
            ?.intOrNull
            ?: error("Missing or invalid field: $key")
    }

    private fun JsonObject.renderedValue(
        key: String
    ): String {

        return (this[key] as? JsonObject)
            ?.stringValue("rendered")
            .orEmpty()
    }
}
