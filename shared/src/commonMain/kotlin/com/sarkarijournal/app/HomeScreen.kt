package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    savedIds: Set<Int>,
    onBookmarkClick: (Int) -> Unit,
    onAcademyClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onUpdateClick: (JournalUpdate) -> Unit
) {

    val filteredUpdates = sampleUpdates.filter { update ->

        val matchesCategory =
            selectedFilter == "All Updates" ||
                    update.category == selectedFilter

        val matchesSearch =
            update.title.contains(
                searchQuery,
                ignoreCase = true
            ) ||
                    update.category.contains(
                        searchQuery,
                        ignoreCase = true
                    )

        matchesCategory && matchesSearch
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        HomeHeader(
            searchQuery = searchQuery,
            onSearchChange = onSearchChange,
            onNotificationClick = onNotificationClick,
            onProfileClick = onProfileClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                WelcomeSection()
            }

            item {
                AcademyBanner(
                    onClick = onAcademyClick
                )
            }

            item {
                CategorySection(
                    onCategoryClick = { category ->
                        onFilterChange(
                            if (category == "View All") {
                                "All Updates"
                            } else {
                                category
                            }
                        )
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "Latest Updates",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Black
                    )

                    Text(
                        text = "View all",
                        color = BrandColors.GoldText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            onFilterChange("All Updates")
                            onSearchChange("")
                        }
                    )
                }
            }

            item {
                UpdateFilterBar(
                    selectedFilter = selectedFilter,
                    onFilterChange = onFilterChange
                )
            }

            if (filteredUpdates.isEmpty()) {

                item {
                    Text(
                        text = "No updates found.",
                        color = BrandColors.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }

            } else {

                items(
                    items = filteredUpdates,
                    key = { update -> update.id }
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
            }
        }
    }
}

@Composable
private fun HomeHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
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

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        BrandColors.Black,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "SJ",
                    color = BrandColors.Yellow,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Sarkari Journal",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandColors.Black
                )

                Text(
                    text = "Stay Updated. Stay Ahead.",
                    fontSize = 11.sp,
                    color = BrandColors.Black
                )
            }

            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.size(40.dp)
            ) {
                JournalIcon(
                    icon = SJIcon.Notification
                )
            }

            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.size(40.dp)
            ) {
                JournalIcon(
                    icon = SJIcon.Profile
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            placeholder = {
                Text(
                    text = "Search jobs, results and more",
                    fontSize = 13.sp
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

@Composable
private fun WelcomeSection() {

    Column {

        Text(
            text = "Welcome to Sarkari Journal",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = BrandColors.Black
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Your destination for government job updates.",
            fontSize = 13.sp,
            color = BrandColors.Gray
        )
    }
}

@Composable
private fun AcademyBanner(
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = BrandColors.Black
        )
    ) {

        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "SJ Academy",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandColors.Yellow
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Learn smarter. Prepare better.",
                    fontSize = 13.sp,
                    color = BrandColors.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandColors.Yellow,
                        contentColor = BrandColors.Black
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text(
                        text = "Explore Academy",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            JournalIcon(
                icon = SJIcon.Academy,
                color = BrandColors.Yellow,
                size = 65.dp
            )
        }
    }
}

@Composable
private fun CategorySection(
    onCategoryClick: (String) -> Unit
) {

    Column {

        Text(
            text = "Quick Access",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BrandColors.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        homeCategories.chunked(3).forEach { categories ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                categories.forEach { category ->

                    CategoryCard(
                        category = category,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onCategoryClick(category.title)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CategoryCard(
    category: JobCategory,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Column(
        modifier = modifier
            .height(100.dp)
            .background(
                BrandColors.White,
                RoundedCornerShape(12.dp)
            )
            .border(
                1.dp,
                BrandColors.Border,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    BrandColors.LightYellow,
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            JournalIcon(
                icon = category.icon,
                size = 23.dp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = category.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = BrandColors.Black,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun UpdateFilterBar(
    selectedFilter: String,
    onFilterChange: (String) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        updateFilters.forEach { filter ->

            val selected = selectedFilter == filter

            Box(
                modifier = Modifier
                    .background(
                        color = if (selected) {
                            BrandColors.Yellow
                        } else {
                            BrandColors.White
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) {
                            BrandColors.Yellow
                        } else {
                            BrandColors.Border
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable {
                        onFilterChange(filter)
                    }
                    .padding(
                        horizontal = 14.dp,
                        vertical = 9.dp
                    )
            ) {

                Text(
                    text = filter,
                    fontSize = 12.sp,
                    fontWeight = if (selected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    },
                    color = BrandColors.Black
                )
            }
        }
    }
}

@Composable
fun UpdateCard(
    update: JournalUpdate,
    isSaved: Boolean,
    onBookmarkClick: () -> Unit,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = BrandColors.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        BrandColors.LightYellow,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                JournalIcon(
                    icon = update.icon,
                    size = 24.dp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = update.category,
                    color = BrandColors.GoldText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = update.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandColors.Black
                )
            }

            IconButton(
                onClick = onBookmarkClick
            ) {

                JournalIcon(
                    icon = SJIcon.Bookmark,
                    filled = isSaved,
                    color = if (isSaved) {
                        BrandColors.GoldText
                    } else {
                        BrandColors.Gray
                    }
                )
            }
        }
    }
}