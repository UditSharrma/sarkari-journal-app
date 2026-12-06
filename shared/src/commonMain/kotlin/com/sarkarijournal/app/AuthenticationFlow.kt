package com.sarkarijournal.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

private enum class AuthScreen {
    Login,
    OtpVerification,
    Registration,
    ExamInterests
}

@Composable
fun AuthenticationFlow(
    systemBackHandler: @Composable (Boolean, () -> Unit) -> Unit,
    registeredMobileNumbers: Set<String>,
    onRegistrationCompleted: (String) -> Unit,
    onLoginCompleted: () -> Unit
) {

    var currentScreen by remember {
        mutableStateOf(AuthScreen.Login)
    }

    var mobileNumber by remember {
        mutableStateOf("")
    }

    // Authentication Back Navigation

    fun goBack() {

        currentScreen = when (currentScreen) {

            AuthScreen.Login ->
                AuthScreen.Login

            AuthScreen.OtpVerification ->
                AuthScreen.Login

            AuthScreen.Registration ->
                AuthScreen.OtpVerification

            AuthScreen.ExamInterests ->
                AuthScreen.Registration
        }
    }

    // System Back Button and Gesture

    systemBackHandler(
        currentScreen != AuthScreen.Login
    ) {
        goBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BrandColors.Background
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            when (currentScreen) {

                AuthScreen.Login -> {

                    LoginScreen(
                        mobileNumber = mobileNumber,

                        onMobileNumberChange = {
                            mobileNumber = it
                        },

                        onGetOtp = {
                            currentScreen =
                                AuthScreen.OtpVerification
                        }
                    )
                }

                AuthScreen.OtpVerification -> {

                    OtpVerificationScreen(
                        mobileNumber = mobileNumber,

                        onVerified = {

                            if (
                                mobileNumber in registeredMobileNumbers
                            ) {

                                onLoginCompleted()

                            } else {

                                currentScreen =
                                    AuthScreen.Registration
                            }
                        },

                        onBack = {
                            goBack()
                        }
                    )
                }

                AuthScreen.Registration -> {

                    RegistrationScreen(
                        mobileNumber = mobileNumber,

                        onContinue = {
                            currentScreen =
                                AuthScreen.ExamInterests
                        },

                        onBack = {
                            goBack()
                        }
                    )
                }

                AuthScreen.ExamInterests -> {

                    ExamInterestsScreen(

                        onContinue = {
                            onRegistrationCompleted(
                                mobileNumber
                            )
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