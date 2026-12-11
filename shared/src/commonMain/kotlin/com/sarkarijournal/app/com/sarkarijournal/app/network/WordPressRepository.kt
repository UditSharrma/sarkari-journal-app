package com.sarkarijournal.app.com.sarkarijournal.app.network

import kotlin.coroutines.cancellation.CancellationException

class WordPressRepository(
    private val apiService: WordPressApiService =
        WordPressApiService()
) {

    suspend fun getPosts(
        page: Int = 1,
        perPage: Int = ApiConfig.DEFAULT_PAGE_SIZE,
        categoryId: Int? = null,
        search: String? = null
    ): ApiResult<PaginatedResponse<WordPressPost>> {

        return safeApiCall {

            apiService.getPosts(
                page = page,
                perPage = perPage,
                categoryId = categoryId,
                search = search
            )
        }
    }

    suspend fun getCategories(
        page: Int = 1,
        perPage: Int = 100
    ): ApiResult<PaginatedResponse<WordPressCategory>> {

        return safeApiCall {

            apiService.getCategories(
                page = page,
                perPage = perPage
            )
        }
    }

    private suspend fun <T> safeApiCall(
        action: suspend () -> T
    ): ApiResult<T> {

        return try {

            ApiResult.Success(
                data = action()
            )

        } catch (exception: CancellationException) {

            throw exception

        } catch (exception: WordPressApiException) {

            ApiResult.Error(
                message = exception.message
                    ?: "WordPress API request failed",
                statusCode = exception.statusCode
            )

        } catch (exception: Exception) {

            ApiResult.Error(
                message = exception.message
                    ?: "An unexpected error occurred"
            )
        }
    }
}
