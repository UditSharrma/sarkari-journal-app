package com.sarkarijournal.app

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview

import com.sarkarijournal.app.com.sarkarijournal.app.network.ApiResult
import com.sarkarijournal.app.com.sarkarijournal.app.network.WordPressRepository

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        val isDebugBuild =
            (applicationInfo.flags and
                    ApplicationInfo.FLAG_DEBUGGABLE) != 0

        setContent {

            if (isDebugBuild) {

                LaunchedEffect(Unit) {

                    testDataLayer()
                }
            }

            App { enabled, onBack ->

                BackHandler(
                    enabled = enabled,
                    onBack = onBack
                )
            }
        }
    }

    private suspend fun testDataLayer() {

        val repository = WordPressRepository()

        Log.d(
            "SJ_DATA",
            "Starting Stage 2 data layer test..."
        )

        // Test latest posts

        when (
            val result = repository.getPosts(
                page = 1,
                perPage = 5
            )
        ) {

            is ApiResult.Success -> {

                val response = result.data

                Log.d(
                    "SJ_DATA",
                    "Posts fetched successfully"
                )

                Log.d(
                    "SJ_DATA",
                    "Posts received: ${response.items.size}"
                )

                Log.d(
                    "SJ_DATA",
                    "Total posts: ${response.totalItems}"
                )

                Log.d(
                    "SJ_DATA",
                    "Total pages: ${response.totalPages}"
                )

                Log.d(
                    "SJ_DATA",
                    "Has next page: ${response.hasNextPage}"
                )

                response.items.forEach { post ->

                    Log.d(
                        "SJ_DATA",
                        "Post ID: ${post.id} | " +
                                "Title: ${post.title}"
                    )
                }

                if (response.hasNextPage == true) {

                    when (
                        val nextPage = repository.getPosts(
                            page = 2,
                            perPage = 5
                        )
                    ) {

                        is ApiResult.Success -> {

                            val firstPageIds =
                                response.items.map {
                                    it.id
                                }.toSet()

                            val overlappingPosts =
                                nextPage.data.items.count {
                                    it.id in firstPageIds
                                }

                            Log.d(
                                "SJ_DATA",
                                "Page 2 received: " +
                                        "${nextPage.data.items.size}"
                            )

                            Log.d(
                                "SJ_DATA",
                                "Overlapping posts: $overlappingPosts"
                            )
                        }

                        is ApiResult.Error -> {

                            Log.e(
                                "SJ_DATA",
                                "Pagination failed: " +
                                        nextPage.message
                            )
                        }
                    }
                }
            }

            is ApiResult.Error -> {

                Log.e(
                    "SJ_DATA",
                    "Posts failed: ${result.message}"
                )
            }
        }

        // Test WordPress categories

        when (
            val result = repository.getCategories()
        ) {

            is ApiResult.Success -> {

                Log.d(
                    "SJ_DATA",
                    "Categories fetched successfully"
                )

                Log.d(
                    "SJ_DATA",
                    "Categories received: " +
                            "${result.data.items.size}"
                )

                result.data.items.forEach { category ->

                    Log.d(
                        "SJ_DATA",
                        "Category ID: ${category.id} | " +
                                "Name: ${category.name} | " +
                                "Slug: ${category.slug}"
                    )
                }
            }

            is ApiResult.Error -> {

                Log.e(
                    "SJ_DATA",
                    "Categories failed: ${result.message}"
                )
            }
        }

        Log.d(
            "SJ_DATA",
            "Stage 2 test execution finished"
        )
    }
}

@Preview
@Composable
fun AppAndroidPreview() {

    App()
}
