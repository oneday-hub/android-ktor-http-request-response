
package com.example.littlelemon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Button
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.example.littlelemon.ui.theme.LittleLemonTheme
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Stores the latest server response so Compose can display it.
    private val responseLiveData = MutableLiveData<String>()

    // Ktor client configured with the Android engine for HTTP requests.
    private val httpClient = HttpClient(Android)

    // Downloads the Little Lemon menu as raw JSON text.
    private suspend fun fetchContent(): String {
        return httpClient.get(
            "https://raw.githubusercontent.com/Meta-Mobile-Developer-PC/Working-With-Data-API/main/littleLemonMenu.json"
        ).bodyAsText()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LittleLemonTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Observing LiveData makes Compose update when the response changes.
                    val responseState by responseLiveData.observeAsState()

                    Column {
                        Button(
                            onClick = {
                                // Runs the request in a lifecycle-aware coroutine.
                                lifecycleScope.launch {
                                    try {
                                        val response = fetchContent()
                                        responseLiveData.value = response
                                    // Display a readable error if the request fails.
                                    } catch (e: Exception) {
                                        responseLiveData.value = e.message
                                    }
                                }
                            }
                        ) {
                            Text(text = "Download")
                        }

                        // Displays the downloaded JSON or an initial message.
                        Text(text = responseState ?: "Response will appear here")
                    }
                }
            }
        }
    }
}
