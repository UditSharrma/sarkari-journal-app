package com.sarkarijournal.app.Categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

import com.sarkarijournal.app.BrandColors
import com.sarkarijournal.app.JournalIcon
import com.sarkarijournal.app.SJIcon
import com.sarkarijournal.app.SarkariJournalTheme
import com.sarkarijournal.app.homeCategories

@Composable
fun AllCategoriesScreen(
    onCategoryClick: (String) -> Unit,
    onBack: () -> Unit
) {

    val categories = (
            homeCategories
                .filterNot {
                    it.title.equals(
                        "View All",
                        ignoreCase = true
                    )
                }
                .map {
                    it.title to it.icon
                } +
                    listOf(
                        "Admission" to SJIcon.Book,
                        "Apply Online / Documents" to SJIcon.Book,
                        "Certificate / Diploma Courses" to SJIcon.Academy,
                        "Learn & Read" to SJIcon.Book
                    )
            ).distinctBy {
            it.first.lowercase()
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        // Header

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
                text = "All Categories",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )
        }

        // Section Heading

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "Explore Categories",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Find updates by category",
                fontSize = 13.sp,
                color = BrandColors.Gray
            )
        }

        // Categories Grid

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement =
                Arrangement.spacedBy(10.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            items(
                items = categories,
                key = { it.first }
            ) { category ->

                AllCategoryCard(
                    title = category.first,
                    icon = category.second,
                    onClick = {
                        onCategoryClick(category.first)
                    }
                )
            }
        }
    }
}

// Individual Category Card

@Composable
private fun AllCategoryCard(
    title: String,
    icon: SJIcon,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(
                BrandColors.White,
                RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = BrandColors.Border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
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
                icon = icon,
                size = 23.dp
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = BrandColors.Black,
            textAlign = TextAlign.Center
        )
    }
}

// Independent Screen Preview

@Preview
@Composable
private fun AllCategoriesScreenPreview() {

    SarkariJournalTheme {

        AllCategoriesScreen(
            onCategoryClick = {},
            onBack = {}
        )
    }
}