
package com.sarkarijournal.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

fun LazyListScope.journalFeed(
    state: JournalUiState,
    savedIds: Set<Int>,
    onBookmarkClick: (Int) -> Unit,
    onUpdateClick: (JournalUpdate) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {

    item(key = "feed_refresh") {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "${state.updates.size} updates",
                color = BrandColors.Gray
            )

            TextButton(
                onClick = onRefresh,
                enabled =
                    !state.loading &&
                            !state.loadingMore &&
                            !state.unsupported
            ) {

                Text(
                    text = "Refresh",
                    color = BrandColors.GoldText
                )
            }
        }
    }

    when {

        state.unsupported -> item(key = "unsupported") {

            FeedMessage(
                "This category is not connected to WordPress yet."
            )
        }

        state.loading -> item(key = "loading") {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = BrandColors.GoldText
                )
            }
        }

        else -> {

            if (
                state.updates.isEmpty() &&
                state.error == null
            ) {

                item(key = "empty") {

                    FeedMessage("No updates found.")
                }
            }

            items(
                items = state.updates,
                key = { it.id }
            ) { update ->

                UpdateCard(
                    update = update,
                    isSaved = update.id in savedIds,
                    onBookmarkClick = {
                        onBookmarkClick(update.id)
                    },
                    onClick = {
                        onUpdateClick(update)
                    }
                )
            }

            if (state.error != null) {

                item(key = "error") {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        FeedMessage(state.error)

                        TextButton(onClick = onRetry) {

                            Text("Retry")
                        }
                    }
                }

            } else if (state.loadingMore) {

                item(key = "loading_more") {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = BrandColors.GoldText
                        )
                    }
                }

            } else if (state.hasMore) {

                item(key = "more") {

                    OutlinedButton(
                        onClick = onLoadMore,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Load more")
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedMessage(message: String) {

    Text(
        text = message,
        color = BrandColors.Gray,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}
