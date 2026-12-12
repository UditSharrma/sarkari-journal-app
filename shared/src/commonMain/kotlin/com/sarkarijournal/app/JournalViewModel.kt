
package com.sarkarijournal.app

import com.sarkarijournal.app.com.sarkarijournal.app.network.ApiResult
import com.sarkarijournal.app.com.sarkarijournal.app.network.PaginatedResponse
import com.sarkarijournal.app.com.sarkarijournal.app.network.WordPressPost
import com.sarkarijournal.app.com.sarkarijournal.app.network.WordPressRepository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class JournalViewModel(
    private val scope: CoroutineScope,
    private val fetch: suspend (
        Int, Int, Int?, String?
    ) -> ApiResult<PaginatedResponse<WordPressPost>>
) {

    constructor(
        scope: CoroutineScope,
        repository: WordPressRepository
    ) : this(
        scope,
        { page, size, category, search ->

            repository.getPosts(
                page,
                size,
                category,
                search
            )
        }
    )

    private val pageSize = 10

    private val mutableState =
        MutableStateFlow(JournalUiState())

    val state: StateFlow<JournalUiState> =
        mutableState.asStateFlow()

    private var request: Job? = null

    private var generation = 0L

    private var initialized = false

    // Category and search selection

    fun select(category: String, search: String) {

        val label = CategoryMapping.normalize(category)
        val query = search.trim()
        val old = state.value

        if (
            initialized &&
            old.category == label &&
            old.search == query
        ) {
            return
        }

        initialized = true

        start(
            label,
            query,
            debounce = query.isNotEmpty()
        )
    }

    // Refresh current feed

    fun refresh() {

        val old = state.value

        initialized = true

        start(
            old.category,
            old.search,
            debounce = false
        )
    }

    private fun start(
        category: String,
        search: String,
        debounce: Boolean
    ) {

        generation++

        request?.cancel()

        val supported =
            CategoryMapping.isSupported(category)

        mutableState.value = JournalUiState(
            category = category,
            search = search,
            loading = supported,
            unsupported = !supported
        )

        if (supported) {
            load(
                page = 1,
                debounce = debounce
            )
        }
    }

    // Pagination

    fun loadMore() {

        val old = state.value

        if (
            old.loading ||
            old.loadingMore ||
            old.unsupported ||
            !old.hasMore
        ) {
            return
        }

        mutableState.value = old.copy(
            loadingMore = true,
            error = null
        )

        load(
            old.nextPage,
            debounce = false
        )
    }

    // Error recovery

    fun retry() {

        if (state.value.updates.isEmpty()) {
            refresh()
        } else {
            loadMore()
        }
    }

    // Fetch posts

    private fun load(
        page: Int,
        debounce: Boolean
    ) {

        val snapshot = state.value

        val token = generation

        request = scope.launch {

            try {

                if (debounce) {
                    delay(350)
                }

                val result = fetch(
                    page,
                    pageSize,
                    CategoryMapping.categoryId(
                        snapshot.category
                    ),
                    snapshot.search.ifBlank { null }
                )

                if (token != generation) {
                    return@launch
                }

                when (result) {

                    is ApiResult.Success -> {

                        val response = result.data

                        val mapped = response.items.map {
                            PostMapper.map(
                                it,
                                snapshot.category
                            )
                        }

                        val combined = (
                                if (page == 1) {
                                    mapped
                                } else {
                                    snapshot.updates + mapped
                                }
                                ).distinctBy { it.id }

                        mutableState.value = snapshot.copy(
                            updates = combined,
                            loading = false,
                            loadingMore = false,
                            error = null,
                            nextPage = page + 1,
                            hasMore =
                                response.items.isNotEmpty() &&
                                        (
                                                response.hasNextPage
                                                    ?: (
                                                            response.items.size
                                                                    == pageSize
                                                            )
                                                )
                        )
                    }

                    is ApiResult.Error -> {

                        fail(
                            token,
                            result.statusCode
                        )
                    }
                }

            } catch (cancel: CancellationException) {

                throw cancel

            } catch (exception: Exception) {

                fail(token, null)
            }
        }
    }

    private fun fail(
        token: Long,
        status: Int?
    ) {

        if (token != generation) {
            return
        }

        mutableState.value = state.value.copy(
            loading = false,
            loadingMore = false,

            error = if (status == null) {

                "Unable to load updates. Check your connection."

            } else {

                "Unable to load updates (HTTP $status)."
            }
        )
    }
}
