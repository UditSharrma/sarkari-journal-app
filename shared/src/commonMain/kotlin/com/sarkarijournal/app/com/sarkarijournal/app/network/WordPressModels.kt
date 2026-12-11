package com.sarkarijournal.app.com.sarkarijournal.app.network

data class WordPressPost(
    val id: Int,
    val date: String,
    val modified: String,
    val slug: String,
    val title: String,
    val excerpt: String,
    val link: String,
    val categories: List<Int>,
    val featuredMedia: Int
)

data class WordPressCategory(
    val id: Int,
    val name: String,
    val slug: String,
    val description: String,
    val count: Int,
    val parent: Int
)

data class PaginatedResponse<T>(
    val items: List<T>,
    val currentPage: Int,
    val totalItems: Int?,
    val totalPages: Int?
) {
    val hasNextPage: Boolean?
        get() = totalPages?.let {
            currentPage < it
        }
}
