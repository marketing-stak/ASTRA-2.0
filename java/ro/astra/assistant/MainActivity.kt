package ro.astra.assistant

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null
    private var voiceCallback: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("ro", "RO")
            }
        }

        setContent {
            AstraApp(
                onSpeak = { text ->
                    tts?.speak(
                        text,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "astra"
                    )
                },
                onListen = { callback ->
                    voiceCallback = callback
                    val intent = Intent(
                        RecognizerIntent.ACTION_RECOGNIZE_SPEECH
                    ).apply {
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                        )
                        putExtra(
                            RecognizerIntent.EXTRA_LANGUAGE,
                            "ro-RO"
                        )
                    }

                    try {
                        startActivityForResult(intent, 100)
                    } catch (_: Exception) {
                        callback("Recunoașterea vocală nu este disponibilă.")
                    }
                }
            )
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull()?.let {
                voiceCallback?.invoke(it)
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AstraApp(
    onSpeak: (String) -> Unit,
    onListen: (((String) -> Unit) -> Unit)
) {
    var message by remember { mutableStateOf("") }

    var messages by remember {
        mutableStateOf(
            listOf("ASTRA: Bună! Sunt ASTRA 2.0. Cu ce te pot ajuta?")
        )
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("✦ ASTRA 2.0") }
                )
            }
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {

                Text(
                    "Asistentul tău inteligent",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { item ->
                        Card {
                            Text(
                                item,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Scrie-i ASTRA...")
                    }
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onListen { spoken ->
                                message = spoken
                            }
                        }
                    ) {
                        Text("🎙 Vorbește")
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (message.isNotBlank()) {
                                val question = message.trim()

                                val answer =
                                    "Am primit mesajul: $question. " +
                                    "Conectarea la inteligența artificială " +
                                    "va fi configurată ulterior."

                                messages = messages +
                                    "Tu: $question" +
                                    "ASTRA: $answer"

                                onSpeak(answer)
                                message = ""
                            }
                        }
                    ) {
                        Text("Trimite")
                    }
                }
            }
        }
    }
}
