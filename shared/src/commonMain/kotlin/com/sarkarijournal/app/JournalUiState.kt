
package com.sarkarijournal.app

data class JournalUiState(
    val category: String = "All Updates",
    val search: String = "",
    val updates: List<JournalUpdate> = emptyList(),
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val error: String? = null,
    val unsupported: Boolean = false,
    val nextPage: Int = 1,
    val hasMore: Boolean = false
) {

    fun forQuery(
        category: String,
        search: String
    ): JournalUiState {

        val label = CategoryMapping.normalize(category)
        val query = search.trim()

        if (this.category == label &&
            this.search == query
        ) {
            return this
        }

        val supported = CategoryMapping.isSupported(label)

        return JournalUiState(
            category = label,
            search = query,
            loading = supported,
            unsupported = !supported
        )
    }
}
