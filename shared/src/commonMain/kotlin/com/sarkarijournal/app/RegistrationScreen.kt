package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegistrationScreen(
    mobileNumber: String,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {

    var fullName by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var emailUpdates by remember {
        mutableStateOf(false)
    }

    // Basic Email Validation

    val isEmailValid =
        email.isBlank() ||
                Regex(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                ).matches(email.trim())

    // Registration Form Validation

    val isFormValid =
        fullName.trim().length >= 2 &&
                isEmailValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
            .imePadding()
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
                text = "Registration",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Profile Icon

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
                    size = 42.dp,
                    color = BrandColors.GoldText
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "Create your profile",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Tell us a little about yourself.",
                fontSize = 14.sp,
                color = BrandColors.Gray
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            // Registration Form

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = BrandColors.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Personal Information",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Black
                    )

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    // Full Name

                    OutlinedTextField(
                        value = fullName,

                        onValueChange = {
                            fullName = it.take(80)
                        },

                        label = {
                            Text("Full Name")
                        },

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // Mobile Number

                    OutlinedTextField(
                        value = "+91 $mobileNumber",

                        onValueChange = {},

                        label = {
                            Text("Mobile Number")
                        },

                        readOnly = true,

                        singleLine = true,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Demo verification completed",
                        fontSize = 12.sp,
                        color = BrandColors.GoldText
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // Optional Email Address

                    OutlinedTextField(
                        value = email,

                        onValueChange = { value ->

                            email = value.take(254)
                            emailUpdates = false
                        },

                        label = {
                            Text("Email Address (Optional)")
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),

                        singleLine = true,

                        isError = !isEmailValid,

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    if (!isEmailValid) {

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text = "Enter a valid email address.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Your email will only be used for updates if you opt in.",
                        fontSize = 12.sp,
                        color = BrandColors.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    // Email Updates Consent

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = emailUpdates,

                            onCheckedChange = {
                                emailUpdates = it
                            },

                            enabled =
                                email.isNotBlank() &&
                                        isEmailValid,

                            colors = CheckboxDefaults.colors(
                                checkedColor = BrandColors.Yellow,
                                checkmarkColor = BrandColors.Black
                            )
                        )

                        Text(
                            text =
                                "Send me regular updates by email.",
                            fontSize = 13.sp,
                            color = BrandColors.Black,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Continue Button

            Button(
                onClick = onContinue,

                enabled = isFormValid,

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
                    text = "Continue",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text =
                    "Development preview. No account data is saved permanently.",
                fontSize = 12.sp,
                color = BrandColors.Gray
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}

// Independent Registration Preview

@Preview
@Composable
fun RegistrationScreenPreview() {

    SarkariJournalTheme {

        RegistrationScreen(
            mobileNumber = "9876543210",
            onContinue = {},
            onBack = {}
        )
    }
}