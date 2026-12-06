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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    mobileNumber: String,
    onMobileNumberChange: (String) -> Unit,
    onGetOtp: () -> Unit
) {
    val isValid = mobileNumber.matches(
        Regex("[6-9][0-9]{9}")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(48.dp))

        // App Logo

        Box(
            modifier = Modifier
                .size(88.dp)
                .background(
                    BrandColors.Black,
                    RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SJ",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = BrandColors.Yellow
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Sarkari Journal",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = BrandColors.Black
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Stay Updated. Stay Ahead.",
            fontSize = 14.sp,
            color = BrandColors.Gray
        )

        Spacer(Modifier.height(36.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = BrandColors.White
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "Welcome!",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandColors.Black
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Enter your mobile number to login or register.",
                    fontSize = 14.sp,
                    color = BrandColors.Gray
                )

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { value ->
                        onMobileNumberChange(
                            value.filter {
                                it in '0'..'9'
                            }.take(10)
                        )
                    },
                    label = {
                        Text("Mobile Number")
                    },
                    leadingIcon = {
                        Text(
                            text = "+91",
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onGetOtp,
                    enabled = isValid,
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
                        text = "Get OTP",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Login and registration are available using your mobile number.",
                    fontSize = 12.sp,
                    color = BrandColors.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = "One account. All services.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = BrandColors.Gray
        )
    }
}

// Independent Login Screen Preview

@Preview
@Composable
fun LoginScreenPreview() {

    SarkariJournalTheme {

        var mobileNumber by remember {
            mutableStateOf("9876543210")
        }

        LoginScreen(
            mobileNumber = mobileNumber,
            onMobileNumberChange = {
                mobileNumber = it
            },
            onGetOtp = {}
        )
    }
}
