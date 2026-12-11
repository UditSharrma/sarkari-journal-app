package com.sarkarijournal.app.com.sarkarijournal.app.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray

object HttpClientFactory {

    private val jsonConfiguration = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    internal val client: HttpClient by lazy {

        HttpClient {

            expectSuccess = false

            install(ContentNegotiation) {
                json(jsonConfiguration)
            }

            install(HttpTimeout) {

                connectTimeoutMillis =
                    ApiConfig.CONNECT_TIMEOUT_MS

                requestTimeoutMillis =
                    ApiConfig.REQUEST_TIMEOUT_MS

                socketTimeoutMillis =
                    ApiConfig.SOCKET_TIMEOUT_MS
            }
        }
    }

    // Temporary development connectivity test
    suspend fun testConnection(): String {

        val response = client.get(
            ApiConfig.POSTS_ENDPOINT
        ) {
            parameter("per_page", 1)
            parameter("_fields", "id,title,date")
        }

        val statusCode = response.status.value

        if (!response.status.isSuccess()) {
            error("WordPress API returned HTTP $statusCode")
        }

        val responseBody = response.bodyAsText()

        val parsedResponse =
            jsonConfiguration.parseToJsonElement(responseBody)

        if (parsedResponse !is JsonArray) {
            error("Unexpected WordPress API response format")
        }

        return "Connection successful | HTTP $statusCode | " +
                "Posts received: ${parsedResponse.size}"
    }
}
