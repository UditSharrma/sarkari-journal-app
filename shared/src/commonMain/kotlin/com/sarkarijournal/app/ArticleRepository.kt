
package com.sarkarijournal.app.article

import com.sarkarijournal.app.com.sarkarijournal.app.network.ApiConfig
import com.sarkarijournal.app.com.sarkarijournal.app.network.ApiResult
import com.sarkarijournal.app.com.sarkarijournal.app.network.HttpClientFactory

import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.*

internal object ArticleRepository {

    suspend fun fetch(id: Int): ApiResult<String> {

        require(id > 0)

        return try {

            val response = HttpClientFactory.client.get(
                "${ApiConfig.POSTS_ENDPOINT}/$id"
            ) {

                parameter("_fields", "id,content")
            }

            if (!response.status.isSuccess()) {

                ApiResult.Error(
                    "Unable to load article (HTTP ${response.status.value}).",
                    response.status.value
                )

            } else {

                val root = Json.parseToJsonElement(
                    response.bodyAsText()
                ).jsonObject

                val html = root["content"]
                    ?.jsonObject
                    ?.get("rendered")
                    ?.jsonPrimitive
                    ?.contentOrNull

                if (html.isNullOrBlank()) {

                    ApiResult.Error(
                        "Article content is unavailable."
                    )

                } else {

                    ApiResult.Success(html)
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            ApiResult.Error(
                "Could not load the article. Check your connection and retry."
            )
        }
    }
}
