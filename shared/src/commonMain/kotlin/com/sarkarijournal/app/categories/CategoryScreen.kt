package com.sarkarijournal.app.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

import com.sarkarijournal.app.BrandColors
import com.sarkarijournal.app.JournalIcon
import com.sarkarijournal.app.SJIcon
import com.sarkarijournal.app.JournalUpdate
import com.sarkarijournal.app.JournalUiState
import com.sarkarijournal.app.journalFeed
import com.sarkarijournal.app.SarkariJournalTheme

@Composable
fun CategoryScreen(
    category: String,
    savedIds: Set<Int>,
    onBookmarkClick: (Int) -> Unit,
    onUpdateClick: (JournalUpdate) -> Unit,
    onNotificationClick: () -> Unit,
    onBack: () -> Unit,
    searchQuery: String = "",
    onSearchChange: (String) -> Unit = {},
    feedState: JournalUiState = JournalUiState(
        loading = false
    ),
    onRefresh: () -> Unit = {},
    onLoadMore: () -> Unit = {},
    onRetry: () -> Unit = {}
) {

    val isAllUpdates =
        category == "View All" ||
                category == "All Updates"

    val screenTitle = if (isAllUpdates) {
        "All Updates"
    } else {
        category
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        CategoryHeader(
            title = screenTitle,
            searchQuery = searchQuery,
            onSearchChange = onSearchChange,
            onNotificationClick = onNotificationClick,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {

                Text(
                    text = getCategoryHeading(screenTitle),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandColors.Black
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = getCategoryDescription(screenTitle),
                    fontSize = 13.sp,
                    color = BrandColors.Gray
                )

                Spacer(Modifier.height(18.dp))

                HorizontalDivider(
                    color = BrandColors.Border
                )
            }

            journalFeed(
                state = feedState,
                savedIds = savedIds,
                onBookmarkClick = onBookmarkClick,
                onUpdateClick = onUpdateClick,
                onRefresh = onRefresh,
                onLoadMore = onLoadMore,
                onRetry = onRetry
            )
        }
    }
}

@Composable
private fun CategoryHeader(
    title: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onNotificationClick: () -> Unit,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandColors.Yellow)
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBack) {

                JournalIcon(SJIcon.Back)
            }

            Text(
                text = title,
                modifier = Modifier.weight(1f),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )

            IconButton(
                onClick = onNotificationClick
            ) {

                JournalIcon(SJIcon.Notification)
            }
        }

        Spacer(Modifier.height(12.dp))

        TextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            placeholder = {

                Text(
                    text = "Search $title...",
                    fontSize = 14.sp
                )
            },
            leadingIcon = {

                JournalIcon(
                    icon = SJIcon.Search,
                    color = BrandColors.Gray
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = BrandColors.White,
                unfocusedContainerColor = BrandColors.White,
                focusedIndicatorColor = BrandColors.White,
                unfocusedIndicatorColor = BrandColors.White
            )
        )
    }
}

private fun getCategoryHeading(
    category: String
): String {

    return when (category) {

        "Latest Jobs" ->
            "Latest Government Jobs"

        "Admit Card" ->
            "Latest Admit Cards"

        "Results" ->
            "Latest Examination Results"

        "Answer Key" ->
            "Latest Answer Keys"

        "Syllabus" ->
            "Latest Examination Syllabus"

        else ->
            "All Sarkari Updates"
    }
}

private fun getCategoryDescription(
    category: String
): String {

    return when (category) {

        "Latest Jobs" ->
            "Explore the latest recruitment opportunities."

        "Admit Card" ->
            "Find admit cards for upcoming examinations."

        "Results" ->
            "Check the latest government examination results."

        "Answer Key" ->
            "Find recently released examination answer keys."

        "Syllabus" ->
            "Explore examination syllabuses and exam patterns."

        else ->
            "Stay updated with the latest government exam information."
    }
}

@Preview
@Composable
fun CategoryScreenPreview() {

    SarkariJournalTheme {

        CategoryScreen(
            category = "Latest Jobs",
            savedIds = emptySet(),
            onBookmarkClick = {},
            onUpdateClick = {},
            onNotificationClick = {},
            onBack = {}
        )
    }
}
