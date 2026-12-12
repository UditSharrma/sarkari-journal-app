
package com.sarkarijournal.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp

import com.fleeksoft.ksoup.nodes.Element

import com.sarkarijournal.app.article.*

import com.sarkarijournal.app.com.sarkarijournal.app.network.ApiResult

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ARTICLE UI STATE

private sealed interface ArticleState {

    data object Loading : ArticleState

    data class Ready(
        val body: Element
    ) : ArticleState

    data class Failed(
        val message: String
    ) : ArticleState
}

// POST DETAILS SCREEN

@Composable
fun PostDetailsScreen(

    update: JournalUpdate?,

    isSaved: Boolean,

    onBookmarkClick: () -> Unit,

    onBack: () -> Unit

) {

    // Handle unavailable post

    if (update == null) {

        Column(

            Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            TextButton(
                onClick = onBack
            ) {

                Text("Back")
            }

            Text("Post unavailable.")
        }

        return
    }

    val uri = LocalUriHandler.current

    // Retry state

    var retry by remember(update.id) {

        mutableIntStateOf(0)
    }

    // Article state

    var state by remember(
        update.id,
        retry
    ) {

        mutableStateOf<ArticleState>(
            ArticleState.Loading
        )
    }

    var linkError by remember(update.id) {

        mutableStateOf(false)
    }

    // Fetch article when the screen opens

    LaunchedEffect(
        update.id,
        retry
    ) {

        state = ArticleState.Loading

        state = try {

            when (

                val result =
                    ArticleRepository.fetch(update.id)
            ) {

                is ApiResult.Success -> {

                    ArticleState.Ready(

                        withContext(
                            Dispatchers.Default
                        ) {

                            parseArticle(

                                result.data,

                                update.link
                            )
                        }
                    )
                }

                is ApiResult.Error -> {

                    ArticleState.Failed(
                        result.message
                    )
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            ArticleState.Failed(
                "Unable to display this article."
            )
        }
    }

    // MAIN SCREEN LAYOUT

    Column(
        Modifier.fillMaxSize()
    ) {

        // Header

        Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(horizontal = 8.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            TextButton(
                onClick = onBack
            ) {

                Text("Back")
            }

            TextButton(
                onClick = onBookmarkClick
            ) {

                Text(

                    if (isSaved) {

                        "Saved"

                    } else {

                        "Save"
                    }
                )
            }
        }

        HorizontalDivider()

        // Scrollable article content

        key(update.id) {

            Column(

                modifier = Modifier

                    .weight(1f)

                    .fillMaxWidth()

                    .verticalScroll(
                        rememberScrollState()
                    )

                    .padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Article title

                Text(

                    text = update.title,

                    style = MaterialTheme
                        .typography
                        .headlineSmall
                )

                // Published date

                if (update.date.isNotBlank()) {

                    Text(

                        text = update.date,

                        style = MaterialTheme
                            .typography
                            .bodySmall
                    )
                }

                // Article content state

                when (val current = state) {

                    ArticleState.Loading -> {

                        CircularProgressIndicator()

                        Text("Loading article…")
                    }

                    is ArticleState.Ready -> {

                        ArticleRenderer(
                            current.body
                        )
                    }

                    is ArticleState.Failed -> {

                        Text(

                            text = current.message,

                            color = MaterialTheme
                                .colorScheme
                                .error
                        )

                        if (
                            update.excerpt.isNotBlank()
                        ) {

                            Text(update.excerpt)
                        }

                        Button(

                            onClick = {

                                retry++
                            }
                        ) {

                            Text("Retry")
                        }
                    }
                }

                // Original website fallback

                if (

                    update.link.startsWith(

                        "https://",

                        ignoreCase = true
                    )
                ) {

                    OutlinedButton(

                        onClick = {

                            linkError = runCatching {

                                uri.openUri(
                                    update.link
                                )

                            }.isFailure
                        }
                    ) {

                        Text("Open original post")
                    }

                    if (linkError) {

                        Text(
                            "Could not open the link."
                        )
                    }
                }
            }
        }
    }
}
