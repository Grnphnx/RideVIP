package com.grnphnx.ridevip

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.grnphnx.ridevip.repository.UberRepository
import com.grnphnx.ridevip.ui.theme.RideVIPTheme  // Import your app's theme
import kotlinx.coroutines.launch

class OAuthCallbackActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uri = intent?.data
        val authCode = uri?.getQueryParameter("code")
        val error = uri?.getQueryParameter("error")

        setContent {
            // Use your app's theme instead of MaterialTheme directly
            RideVIPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    OAuthCallbackScreen(
                        authCode = authCode,
                        error = error,
                        onComplete = { success ->
                            val intent = Intent(this, MainActivity::class.java).apply {
                                putExtra("AUTH_SUCCESS", success)
                            }
                            startActivity(intent)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OAuthCallbackScreen(
    authCode: String?,
    error: String?,
    onComplete: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { UberRepository(context) }
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Process auth code
    LaunchedEffect(key1 = authCode) {
        if (authCode != null) {
            coroutineScope.launch {
                val result = repository.authenticateDriver(authCode)
                if (result.isSuccess) {
                    onComplete(true)
                } else {
                    errorMessage = "Authentication failed: ${result.exceptionOrNull()?.message}"
                    isLoading = false
                }
            }
        } else if (error != null) {
            errorMessage = "Error: $error"
            isLoading = false
        } else {
            errorMessage = "No authentication code received"
            isLoading = false
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Processing authentication...",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else if (errorMessage != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Authentication Error",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onComplete(false) }
                ) {
                    Text("Return to App")
                }
            }
        }
    }
}
