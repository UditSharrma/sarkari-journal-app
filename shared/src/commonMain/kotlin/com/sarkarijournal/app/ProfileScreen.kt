package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
    ) {

        // Profile Header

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
                text = "Profile",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )
        }

        // Profile Content

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // Profile Information Card

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = BrandColors.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(
                                BrandColors.LightYellow,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        JournalIcon(
                            icon = SJIcon.Profile,
                            color = BrandColors.GoldText,
                            size = 42.dp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    Text(
                        text = "Your Profile",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Black
                    )

                    Text(
                        text = "Account details coming soon",
                        fontSize = 13.sp,
                        color = BrandColors.Gray
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Account Settings

            ProfileGroup(
                title = "ACCOUNT",
                options = listOf(
                    "Edit Profile",
                    "Exam Interests"
                )
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // Preferences

            ProfileGroup(
                title = "PREFERENCES",
                options = listOf(
                    "Notification Preferences",
                    "Language Settings"
                )
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // Support and Information

            ProfileGroup(
                title = "SUPPORT & INFORMATION",
                options = listOf(
                    "Help & Support",
                    "Privacy Policy",
                    "Terms & Conditions"
                )
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Logout Button

            OutlinedButton(
                onClick = onLogout,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "Logout"
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "Sarkari Journal",
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                ),
                fontSize = 13.sp,
                color = BrandColors.Gray
            )
        }
    }
}

// Profile Settings Group

@Composable
private fun ProfileGroup(
    title: String,
    options: List<String>
) {

    Text(
        text = title,

        modifier = Modifier.padding(
            start = 4.dp,
            bottom = 10.dp
        ),

        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = BrandColors.Gray
    )

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(
            containerColor = BrandColors.White
        )
    ) {

        Column {

            options.forEachIndexed { index, option ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .padding(16.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = option,
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        color = BrandColors.Black
                    )

                    Text(
                        text = "›",
                        fontSize = 24.sp,
                        color = BrandColors.Gray
                    )
                }

                if (index < options.lastIndex) {

                    HorizontalDivider(
                        modifier = Modifier.padding(
                            horizontal = 16.dp
                        ),
                        color = BrandColors.Background
                    )
                }
            }
        }
    }
}

// Independent Profile Screen Preview

@Preview
@Composable
fun ProfileScreenPreview() {

    SarkariJournalTheme {

        ProfileScreen(
            onBack = {},
            onLogout = {}
        )
    }
}