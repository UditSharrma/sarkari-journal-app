package com.sarkarijournal.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationScreen(
    mobileNumber: String,
    onVerified: () -> Unit,
    onBack: () -> Unit
) {

    var otp by remember(mobileNumber) {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var remainingSeconds by remember {
        mutableStateOf(30)
    }

    // Resend OTP countdown

    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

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
                text = "OTP Verification",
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
                modifier = Modifier.height(24.dp)
            )

            // Verification Icon

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(
                        BrandColors.LightYellow,
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                JournalIcon(
                    icon = SJIcon.Key,
                    size = 42.dp,
                    color = BrandColors.GoldText
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Text(
                text = "Verify your number",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Black
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(
                text = "Enter your 6-digit verification code.",
                fontSize = 14.sp,
                color = BrandColors.Gray
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "+91 $mobileNumber",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrandColors.Black
            )

            TextButton(
                onClick = onBack
            ) {

                Text(
                    text = "Change mobile number",
                    color = BrandColors.GoldText
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            // OTP Card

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
                        text = "Verification Code",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Black
                    )

                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )

                    OutlinedTextField(
                        value = otp,

                        onValueChange = { value ->

                            otp = value.filter {
                                it in '0'..'9'
                            }.take(6)

                            errorMessage = ""
                        },

                        label = {
                            Text("Enter OTP")
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),

                        singleLine = true,

                        isError = errorMessage.isNotEmpty(),

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(12.dp)
                    )

                    if (errorMessage.isNotEmpty()) {

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = errorMessage,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Button(
                        onClick = {

                            // Temporary demo verification.
                            // Replace during backend integration.

                            if (otp == "123456") {

                                onVerified()

                            } else {

                                errorMessage =
                                    "Incorrect OTP. Please try again."
                            }
                        },

                        enabled = otp.length == 6,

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
                            text = "Verify & Continue",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.Center,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        if (remainingSeconds > 0) {

                            Text(
                                text =
                                    "Resend OTP in ${remainingSeconds}s",
                                fontSize = 13.sp,
                                color = BrandColors.Gray
                            )

                        } else {

                            TextButton(
                                onClick = {

                                    otp = ""
                                    errorMessage = ""
                                    remainingSeconds = 30
                                }
                            ) {

                                Text(
                                    text = "Resend OTP",
                                    color = BrandColors.GoldText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Temporary Development Information

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = BrandColors.LightYellow
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Development Preview",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Black
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Demo OTP: 123456",
                        fontSize = 13.sp,
                        color = BrandColors.Black
                    )

                    Text(
                        text = "No actual SMS will be sent.",
                        fontSize = 12.sp,
                        color = BrandColors.Gray
                    )
                }
            }
        }
    }
}

// Independent OTP Verification Preview

@Preview
@Composable
fun OtpVerificationScreenPreview() {

    SarkariJournalTheme {

        OtpVerificationScreen(
            mobileNumber = "9876543210",
            onVerified = {},
            onBack = {}
        )
    }
}