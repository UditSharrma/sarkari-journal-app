package com.sarkarijournal.app

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import com.sarkarijournal.app.com.sarkarijournal.app.network.HttpClientFactory
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        enableEdgeToEdge()

        super.onCreate(savedInstanceState)

        val isDebugBuild =
            (applicationInfo.flags and
                    ApplicationInfo.FLAG_DEBUGGABLE) != 0

        setContent {

            // Development-only API connectivity test
            if (isDebugBuild) {

                LaunchedEffect(Unit) {

                    try {

                        Log.d(
                            "SJ_NETWORK",
                            "Testing WordPress API connection..."
                        )

                        val result =
                            HttpClientFactory.testConnection()

                        Log.d(
                            "SJ_NETWORK",
                            result
                        )

                    } catch (exception: CancellationException) {

                        throw exception

                    } catch (exception: Exception) {

                        Log.e(
                            "SJ_NETWORK",
                            "API connection failed",
                            exception
                        )
                    }
                }
            }

            App { enabled, onBack ->

                BackHandler(
                    enabled = enabled,
                    onBack = onBack
                )
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {

    App()
}
