package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ExamInterestsScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit
) {

    // Temporary interests for UI design only.

    val interests = listOf(
        "SSC",
        "Banking",
        "Railways",
        "UPSC",
        "State PSC",
        "Defence",
        "Police",
        "Teaching",
        "Other Government Exams"
    )

    var selectedInterests by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        // Screen Header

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
                text = "Exam Interests",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )
        }

        // Scrollable Screen Content

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),

            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

            contentPadding = PaddingValues(20.dp),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // Introduction

            item(
                span = {
                    GridItemSpan(maxLineSpan)
                }
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(
                                BrandColors.LightYellow,
                                RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        JournalIcon(
                            icon = SJIcon.Academy,
                            size = 38.dp,
                            color = BrandColors.GoldText
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(
                        text = "What are you preparing for?",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Choose the exams that interest you.",
                        fontSize = 14.sp,
                        color = BrandColors.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = BrandColors.LightYellow
                    ) {

                        Text(
                            text =
                                "You can select multiple interests.",
                            modifier = Modifier.padding(14.dp),
                            fontSize = 13.sp,
                            color = BrandColors.Black,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }
            }

            // Exam Interest Cards

            items(
                items = interests,
                key = { interest -> interest }
            ) { interest ->

                val isSelected =
                    interest in selectedInterests

                ExamInterestCard(
                    title = interest,

                    isSelected = isSelected,

                    onSelectionChange = { checked ->

                        selectedInterests =
                            if (checked) {

                                selectedInterests + interest

                            } else {

                                selectedInterests - interest
                            }
                    }
                )
            }

            // Selected Interests Count

            item(
                span = {
                    GridItemSpan(maxLineSpan)
                }
            ) {

                Column {

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "${selectedInterests.size} interests selected",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = BrandColors.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "You will be able to change your interests from your profile later.",
                        fontSize = 12.sp,
                        color = BrandColors.Gray
                    )
                }
            }
        }

        // Bottom Action Section

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandColors.White)
                .padding(16.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Button(
                onClick = onContinue,

                enabled = selectedInterests.isNotEmpty(),

                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandColors.Yellow,
                    contentColor = BrandColors.Black
                )
            ) {

                Text(
                    text = "Continue to Home",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            TextButton(
                onClick = {

                    selectedInterests = emptySet()

                    onContinue()
                }
            ) {

                Text(
                    text = "Skip for now",
                    fontSize = 14.sp,
                    color = BrandColors.Gray
                )
            }
        }
    }
}

// Individual Exam Interest Card

@Composable
private fun ExamInterestCard(
    title: String,
    isSelected: Boolean,
    onSelectionChange: (Boolean) -> Unit
) {

    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .clip(shape)
            .background(
                if (isSelected) {
                    BrandColors.LightYellow
                } else {
                    BrandColors.White
                }
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) {
                    BrandColors.Yellow
                } else {
                    BrandColors.Border
                },
                shape = shape
            )
            .toggleable(
                value = isSelected,
                role = Role.Checkbox,
                onValueChange = onSelectionChange
            )
            .padding(12.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {

            Checkbox(
                checked = isSelected,

                onCheckedChange = null,

                colors = CheckboxDefaults.colors(
                    checkedColor = BrandColors.Yellow,
                    checkmarkColor = BrandColors.Black
                )
            )
        }

        JournalIcon(
            icon = SJIcon.Book,
            size = 28.dp,
            color = if (isSelected) {
                BrandColors.GoldText
            } else {
                BrandColors.Gray
            }
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrandColors.Black,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )
    }
}

// Independent Exam Interests Preview

@Preview
@Composable
fun ExamInterestsScreenPreview() {

    SarkariJournalTheme {

        ExamInterestsScreen(
            onContinue = {},
            onBack = {}
        )
    }
}