package com.sarkarijournal.app.com.sarkarijournal.app.network

object ApiConfig {

    // Website configuration
    const val BASE_URL =
        "https://sarkarijournal.com"

    const val API_BASE_URL =
        "$BASE_URL/wp-json/wp/v2"

    // WordPress API endpoints
    const val POSTS_ENDPOINT =
        "$API_BASE_URL/posts"

    const val CATEGORIES_ENDPOINT =
        "$API_BASE_URL/categories"

    // Pagination configuration
    const val DEFAULT_PAGE_SIZE = 10

    const val PREFETCH_THRESHOLD = 3

    // Network timeout configuration
    const val CONNECT_TIMEOUT_MS = 15_000L

    const val REQUEST_TIMEOUT_MS = 30_000L

    const val SOCKET_TIMEOUT_MS = 30_000L
}
