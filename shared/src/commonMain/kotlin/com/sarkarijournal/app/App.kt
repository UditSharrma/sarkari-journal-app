
package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.sarkarijournal.app.categories.AllCategoriesScreen
import com.sarkarijournal.app.categories.CategoryScreen
import com.sarkarijournal.app.com.sarkarijournal.app.network.WordPressRepository

// DEVELOPMENT CONFIGURATION

private const val SKIP_AUTHENTICATION_FOR_DEVELOPMENT = true

private enum class AppScreen {
    Home,
    Academy,
    Saved,
    Community,
    Notifications,
    Profile,
    UpdateDetails,
    Category,
    AllCategories
}

// APPLICATION PREVIEW

@Composable
@Preview
fun App() {

    App(
        systemBackHandler = { _, _ -> }
    )
}

// APPLICATION ENTRY POINT

@Composable
fun App(
    systemBackHandler: @Composable (Boolean, () -> Unit) -> Unit
) {

    SarkariJournalTheme {

        var isDemoLoggedIn by remember {
            mutableStateOf(false)
        }

        var registeredMobileNumbers by remember {
            mutableStateOf<Set<String>>(emptySet())
        }

        if (
            !SKIP_AUTHENTICATION_FOR_DEVELOPMENT &&
            !isDemoLoggedIn
        ) {

            AuthenticationFlow(

                systemBackHandler = systemBackHandler,

                registeredMobileNumbers =
                    registeredMobileNumbers,

                onRegistrationCompleted = { mobileNumber ->

                    registeredMobileNumbers =
                        registeredMobileNumbers + mobileNumber

                    isDemoLoggedIn = true
                },

                onLoginCompleted = {

                    isDemoLoggedIn = true
                }
            )

        } else {

            MainAppContent(

                systemBackHandler = systemBackHandler,

                onLogout = {

                    isDemoLoggedIn = false
                }
            )
        }
    }
}

// MAIN APPLICATION CONTENT

@Composable
private fun MainAppContent(
    systemBackHandler: @Composable (Boolean, () -> Unit) -> Unit,
    onLogout: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf(AppScreen.Home)
    }

    var backStack by remember {
        mutableStateOf<List<AppScreen>>(emptyList())
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var selectedFilter by remember {
        mutableStateOf("All Updates")
    }

    var selectedCategory by remember {
        mutableStateOf("All Updates")
    }

    var categorySearch by remember {
        mutableStateOf("")
    }

    // Stage 3 repository and state management

    val scope = rememberCoroutineScope()

    val repository = remember {
        WordPressRepository()
    }

    val homeFeed = remember(scope, repository) {
        JournalViewModel(scope, repository)
    }

    val categoryFeed = remember(scope, repository) {
        JournalViewModel(scope, repository)
    }

    val homeState by homeFeed.state.collectAsState()

    val categoryState by categoryFeed.state.collectAsState()

    // Session-based bookmarks

    var savedPosts by remember {
        mutableStateOf<Map<Int, JournalUpdate>>(emptyMap())
    }

    val savedIds = savedPosts.keys

    var selectedUpdate by remember {
        mutableStateOf<JournalUpdate?>(null)
    }

    val isPreview = LocalInspectionMode.current

    // Connect active screen to WordPress data

    LaunchedEffect(
        isPreview,
        currentScreen,
        selectedFilter,
        searchQuery,
        selectedCategory,
        categorySearch
    ) {

        if (isPreview) {
            return@LaunchedEffect
        }

        when (currentScreen) {

            AppScreen.Home -> {

                homeFeed.select(
                    selectedFilter,
                    searchQuery
                )
            }

            AppScreen.Category -> {

                categoryFeed.select(
                    selectedCategory,
                    categorySearch
                )
            }

            else -> Unit
        }
    }

    // Forward Navigation

    fun navigate(screen: AppScreen) {

        if (currentScreen != screen) {

            backStack = backStack + currentScreen

            currentScreen = screen
        }
    }

    // Back Navigation

    fun goBack() {

        if (backStack.isNotEmpty()) {

            currentScreen = backStack.last()

            backStack = backStack.dropLast(1)

        } else {

            currentScreen = AppScreen.Home
        }
    }

    // Bottom Navigation

    fun navigateFromBottomBar(screen: AppScreen) {

        if (screen == AppScreen.Home) {

            backStack = emptyList()

            currentScreen = AppScreen.Home

        } else {

            navigate(screen)
        }
    }

    // System Back Button

    systemBackHandler(
        currentScreen != AppScreen.Home
    ) {

        goBack()
    }

    // Category Navigation

    fun openCategory(category: String) {

        categorySearch = ""

        selectedCategory = category

        navigate(AppScreen.Category)
    }

    // Bookmark Management

    fun toggleBookmark(id: Int) {

        if (id in savedPosts) {

            savedPosts = savedPosts - id

        } else {

            val post = selectedUpdate?.takeIf {

                it.id == id &&
                        currentScreen == AppScreen.UpdateDetails

            } ?: (

                    if (currentScreen == AppScreen.Category) {

                        categoryState.updates

                    } else {

                        homeState.updates
                    }

                    ).firstOrNull {
                    it.id == id
                }

            if (post != null) {

                savedPosts = savedPosts + (id to post)
            }
        }
    }

    // Open Update Details

    fun openUpdate(update: JournalUpdate) {

        selectedUpdate = update

        navigate(AppScreen.UpdateDetails)
    }

    // MAIN APPLICATION LAYOUT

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

                        navigateFromBottomBar(screen)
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

                // HOME SCREEN

                AppScreen.Home -> {

                    HomeScreen(

                        feedState = homeState.forQuery(
                            selectedFilter,
                            searchQuery
                        ),

                        onRefresh = homeFeed::refresh,

                        onLoadMore = homeFeed::loadMore,

                        onRetry = homeFeed::retry,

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

                        onCategoryClick = { category ->

                            if (
                                category.equals(
                                    "View All",
                                    ignoreCase = true
                                )
                            ) {

                                navigate(
                                    AppScreen.AllCategories
                                )

                            } else {

                                openCategory(category)
                            }
                        },

                        onAcademyClick = {

                            navigate(AppScreen.Academy)
                        },

                        onNotificationClick = {

                            navigate(
                                AppScreen.Notifications
                            )
                        },

                        onProfileClick = {

                            navigate(AppScreen.Profile)
                        },

                        onUpdateClick = {

                            openUpdate(it)
                        }
                    )
                }

                // ALL CATEGORIES SCREEN

                AppScreen.AllCategories -> {

                    AllCategoriesScreen(

                        onCategoryClick = { category ->

                            openCategory(category)
                        },

                        onBack = {

                            goBack()
                        }
                    )
                }

                // CATEGORY SCREEN

                AppScreen.Category -> {

                    CategoryScreen(

                        feedState = categoryState.forQuery(
                            selectedCategory,
                            categorySearch
                        ),

                        searchQuery = categorySearch,

                        onSearchChange = {

                            categorySearch = it
                        },

                        onRefresh = categoryFeed::refresh,

                        onLoadMore = categoryFeed::loadMore,

                        onRetry = categoryFeed::retry,

                        category = selectedCategory,

                        savedIds = savedIds,

                        onBookmarkClick = {

                            toggleBookmark(it)
                        },

                        onUpdateClick = {

                            openUpdate(it)
                        },

                        onNotificationClick = {

                            navigate(
                                AppScreen.Notifications
                            )
                        },

                        onBack = {

                            goBack()
                        }
                    )
                }

                // SJ ACADEMY

                AppScreen.Academy -> {

                    SectionPlaceholder(

                        title = "SJ Academy",

                        description =
                            "Academy interface coming soon.",

                        icon = SJIcon.Academy,

                        onBack = {

                            goBack()
                        }
                    )
                }

                // SAVED UPDATES

                AppScreen.Saved -> {

                    SavedScreen(

                        savedUpdates =
                            savedPosts.values.toList(),

                        onBookmarkClick = {

                            toggleBookmark(it)
                        },

                        onUpdateClick = {

                            openUpdate(it)
                        },

                        onBack = {

                            goBack()
                        }
                    )
                }

                // COMMUNITY

                AppScreen.Community -> {

                    SectionPlaceholder(

                        title = "Community",

                        description =
                            "Community interface coming soon.",

                        icon = SJIcon.Community,

                        onBack = {

                            goBack()
                        }
                    )
                }

                // NOTIFICATIONS

                AppScreen.Notifications -> {

                    SectionPlaceholder(

                        title = "Notifications",

                        description =
                            "You have no new notifications.",

                        icon = SJIcon.Notification,

                        onBack = {

                            goBack()
                        }
                    )
                }

                // PROFILE

                AppScreen.Profile -> {

                    ProfileScreen(

                        onBack = {

                            goBack()
                        },

                        onLogout = onLogout
                    )
                }

                // LIVE WORDPRESS POST DETAILS

                AppScreen.UpdateDetails -> {

                    PostDetailsScreen(

                        update = selectedUpdate,

                        isSaved = selectedUpdate?.let {
                            it.id in savedIds
                        } ?: false,

                        onBookmarkClick = {

                            selectedUpdate?.let {

                                toggleBookmark(it.id)
                            }
                        },

                        onBack = {

                            goBack()
                        }
                    )
                }
            }
        }
    }
}

// BOTTOM NAVIGATION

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

                    selectedIconColor =
                        BrandColors.Black,

                    selectedTextColor =
                        BrandColors.Black,

                    indicatorColor =
                        BrandColors.LightYellow,

                    unselectedIconColor =
                        BrandColors.Gray,

                    unselectedTextColor =
                        BrandColors.Gray
                )
            )
        }
    }
}

// COMMON SECTION HEADER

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

        verticalAlignment =
            Alignment.CenterVertically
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

// PLACEHOLDER SCREEN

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

                horizontalAlignment =
                    Alignment.CenterHorizontally

            ) {

                JournalIcon(

                    icon = icon,

                    color = BrandColors.GoldText,

                    size = 64.dp
                )

                Spacer(Modifier.height(20.dp))

                Text(

                    text = title,

                    fontSize = 24.sp,

                    fontWeight = FontWeight.Bold,

                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(

                    text = description,

                    color = BrandColors.Gray,

                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// SAVED UPDATES SCREEN

@Composable
private fun SavedScreen(
    savedUpdates: List<JournalUpdate>,
    onBookmarkClick: (Int) -> Unit,
    onUpdateClick: (JournalUpdate) -> Unit,
    onBack: () -> Unit
) {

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

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    modifier = Modifier.padding(24.dp)
                ) {

                    JournalIcon(

                        icon = SJIcon.Bookmark,

                        color = BrandColors.Gray,

                        size = 56.dp
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(

                        text = "No saved updates",

                        fontSize = 20.sp,

                        fontWeight = FontWeight.Bold,

                        color = BrandColors.Black
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(

                        text =
                            "Bookmark updates to find them here.",

                        color = BrandColors.Gray,

                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {

            LazyColumn(

                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),

                contentPadding = PaddingValues(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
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

// INDEPENDENT MAIN APPLICATION PREVIEW

@Preview
@Composable
fun MainAppContentPreview() {

    SarkariJournalTheme {

        MainAppContent(

            systemBackHandler = { _, _ -> },

            onLogout = {}
        )
    }
}
