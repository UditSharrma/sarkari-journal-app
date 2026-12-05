package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class AppScreen {
    Home,
    Academy,
    Saved,
    Community,
    Notifications,
    Profile,
    UpdateDetails
}

@Composable
@Preview
fun App() {

    SarkariJournalTheme {

        var currentScreen by remember {
            mutableStateOf(AppScreen.Home)
        }

        var previousScreen by remember {
            mutableStateOf(AppScreen.Home)
        }

        var searchQuery by remember {
            mutableStateOf("")
        }

        var selectedFilter by remember {
            mutableStateOf("All Updates")
        }

        var savedIds by remember {
            mutableStateOf<Set<Int>>(emptySet())
        }

        var selectedUpdate by remember {
            mutableStateOf<JournalUpdate?>(null)
        }

        fun navigate(screen: AppScreen) {
            if (currentScreen != screen) {
                previousScreen = currentScreen
                currentScreen = screen
            }
        }

        fun goBack() {
            currentScreen = previousScreen
            previousScreen = AppScreen.Home
        }

        fun toggleBookmark(id: Int) {

            savedIds = if (id in savedIds) {
                savedIds - id
            } else {
                savedIds + id
            }
        }

        fun openUpdate(update: JournalUpdate) {
            selectedUpdate = update
            navigate(AppScreen.UpdateDetails)
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BrandColors.Background,
            bottomBar = {

                if (
                    currentScreen == AppScreen.Home ||
                    currentScreen == AppScreen.Saved
                ) {

                    MainBottomNavigation(
                        currentScreen = currentScreen,
                        onNavigate = { screen ->
                            navigate(screen)
                        }
                    )
                }
            }
        ) { innerPadding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {

                when (currentScreen) {

                    AppScreen.Home -> {

                        HomeScreen(
                            searchQuery = searchQuery,
                            onSearchChange = {
                                searchQuery = it
                            },
                            selectedFilter = selectedFilter,
                            onFilterChange = {
                                selectedFilter = it
                            },
                            savedIds = savedIds,
                            onBookmarkClick = {
                                toggleBookmark(it)
                            },
                            onAcademyClick = {
                                navigate(AppScreen.Academy)
                            },
                            onNotificationClick = {
                                navigate(AppScreen.Notifications)
                            },
                            onProfileClick = {
                                navigate(AppScreen.Profile)
                            },
                            onUpdateClick = {
                                openUpdate(it)
                            }
                        )
                    }

                    AppScreen.Academy -> {

                        SectionPlaceholder(
                            title = "SJ Academy",
                            description = "Academy interface coming soon.",
                            icon = SJIcon.Academy,
                            onBack = {
                                goBack()
                            }
                        )
                    }

                    AppScreen.Saved -> {

                        SavedScreen(
                            savedIds = savedIds,
                            onBookmarkClick = {
                                toggleBookmark(it)
                            },
                            onUpdateClick = {
                                openUpdate(it)
                            },
                            onBack = {
                                navigate(AppScreen.Home)
                            }
                        )
                    }

                    AppScreen.Community -> {

                        SectionPlaceholder(
                            title = "Community",
                            description = "Community interface coming soon.",
                            icon = SJIcon.Community,
                            onBack = {
                                goBack()
                            }
                        )
                    }

                    AppScreen.Notifications -> {

                        SectionPlaceholder(
                            title = "Notifications",
                            description = "You have no new notifications.",
                            icon = SJIcon.Notification,
                            onBack = {
                                goBack()
                            }
                        )
                    }

                    AppScreen.Profile -> {

                        SectionPlaceholder(
                            title = "Profile",
                            description = "Account features coming soon.",
                            icon = SJIcon.Profile,
                            onBack = {
                                goBack()
                            }
                        )
                    }

                    AppScreen.UpdateDetails -> {

                        SectionPlaceholder(
                            title = selectedUpdate?.category
                                ?: "Update Details",
                            description = selectedUpdate?.title
                                ?: "Update unavailable.",
                            icon = selectedUpdate?.icon
                                ?: SJIcon.Book,
                            onBack = {
                                goBack()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainBottomNavigation(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit
) {

    val tabs = listOf(
        Triple(
            AppScreen.Home,
            "Home",
            SJIcon.Home
        ),
        Triple(
            AppScreen.Academy,
            "Academy",
            SJIcon.Academy
        ),
        Triple(
            AppScreen.Saved,
            "Saved",
            SJIcon.Bookmark
        ),
        Triple(
            AppScreen.Community,
            "Community",
            SJIcon.Community
        )
    )

    NavigationBar(
        containerColor = BrandColors.White,
        tonalElevation = 0.dp
    ) {

        tabs.forEach { tab ->

            val screen = tab.first
            val label = tab.second
            val icon = tab.third

            NavigationBarItem(
                selected = currentScreen == screen,
                onClick = {
                    onNavigate(screen)
                },
                icon = {
                    JournalIcon(
                        icon = icon,
                        size = 23.dp
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandColors.Black,
                    selectedTextColor = BrandColors.Black,
                    indicatorColor = BrandColors.LightYellow,
                    unselectedIconColor = BrandColors.Gray,
                    unselectedTextColor = BrandColors.Gray
                )
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onBack: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrandColors.Yellow)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(
            onClick = onBack
        ) {

            JournalIcon(
                icon = SJIcon.Back
            )
        }

        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BrandColors.Black
        )
    }
}

@Composable
private fun SectionPlaceholder(
    title: String,
    description: String,
    icon: SJIcon,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        SectionHeader(
            title = title,
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                JournalIcon(
                    icon = icon,
                    color = BrandColors.GoldText,
                    size = 64.dp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = description,
                    color = BrandColors.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SavedScreen(
    savedIds: Set<Int>,
    onBookmarkClick: (Int) -> Unit,
    onUpdateClick: (JournalUpdate) -> Unit,
    onBack: () -> Unit
) {

    val savedUpdates = sampleUpdates.filter {
        it.id in savedIds
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        SectionHeader(
            title = "Saved Updates",
            onBack = onBack
        )

        if (savedUpdates.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {

                    JournalIcon(
                        icon = SJIcon.Bookmark,
                        color = BrandColors.Gray,
                        size = 56.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "No saved updates",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Bookmark updates to find them here.",
                        color = BrandColors.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = savedUpdates,
                    key = { update -> update.id }
                ) { update ->

                    UpdateCard(
                        update = update,
                        isSaved = true,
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