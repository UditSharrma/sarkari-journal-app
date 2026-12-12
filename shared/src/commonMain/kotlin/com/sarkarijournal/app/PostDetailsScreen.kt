
package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PostDetailsScreen(
    update: JournalUpdate?,
    isSaved: Boolean,
    onBookmarkClick: () -> Unit,
    onBack: () -> Unit
) {

    val uriHandler = LocalUriHandler.current

    var linkError by remember(update?.id) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandColors.Yellow)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {

                JournalIcon(SJIcon.Back)
            }

            Text(
                text = "Update Details",
                modifier = Modifier.weight(1f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )

            if (update != null) {

                IconButton(onClick = onBookmarkClick) {

                    JournalIcon(
                        SJIcon.Bookmark,
                        filled = isSaved
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            if (update == null) {

                Text("Update unavailable.")

            } else {

                Text(
                    text = update.category,
                    color = BrandColors.GoldText
                )

                Text(
                    text = update.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandColors.Black
                )

                if (update.date.isNotBlank()) {

                    Text(
                        text = update.date.substringBefore('T'),
                        color = BrandColors.Gray
                    )
                }

                if (update.excerpt.isNotBlank()) {

                    Text(
                        text = update.excerpt,
                        color = BrandColors.Black
                    )
                }

                Text(
                    "Visit the website for complete information and official links."
                )

                Button(
                    onClick = {

                        try {

                            uriHandler.openUri(update.link)

                            linkError = false

                        } catch (exception: Exception) {

                            linkError = true
                        }
                    },

                    enabled = update.link.startsWith(
                        "https://",
                        ignoreCase = true
                    ),

                    modifier = Modifier.fillMaxWidth(),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandColors.Yellow,
                        contentColor = BrandColors.Black
                    )
                ) {

                    Text("Read full update")
                }

                if (linkError) {

                    Text("Unable to open the link.")
                }
            }
        }
    }
}
