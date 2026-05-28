package com.example.catagentprofile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.catagentprofile.ui.theme.MyApplicationTheme
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class MainActivity : ComponentActivity() {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var serverResponse by remember { mutableStateOf("Loading...") }

            LaunchedEffect(true) {
                serverResponse = withContext(Dispatchers.IO) {
                    try {
                        buildString {
                            val raw = searchImagesRaw(1)
                            appendLine(raw)

                            val parsedSummary = parseSummary(raw)
                            if (parsedSummary != null) {
                                appendLine()
                                appendLine("---")
                                appendLine(parsedSummary)
                            }
                        }.trimEnd()
                    } catch (exception: Exception) {
                        "Error: $exception"
                    }
                }
            }

            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ServerResponse(
                        contents = serverResponse,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        client.close()
        super.onDestroy()
    }

    private suspend fun searchImagesRaw(limit: Int): String = client.get(
        "https://api.thecatapi.com/v1/images/search"
    ) {
        url {
            parameter("limit", limit)
        }
    }.body()

    private fun parseSummary(rawJson: String): String? {
        return try {
            val results: List<ImageResultData> = json.decodeFromString(rawJson)
            val first = results.firstOrNull() ?: return null
            val firstBreed = first.breeds.firstOrNull()
            buildString {
                appendLine("Parsed summary")
                appendLine("Image URL: ${first.imageUrl}")
                if (firstBreed != null) {
                    appendLine("Breed: ${firstBreed.name}")
                    appendLine("Temperament: ${firstBreed.temperament}")
                } else {
                    appendLine("Breed: (none)")
                }
            }.trimEnd()
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun ServerResponse(contents: String, modifier: Modifier = Modifier) {
    Text(
        text = contents,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun ServerResponsePreview() {
    MyApplicationTheme {
        ServerResponse("Loading...")
    }
}
