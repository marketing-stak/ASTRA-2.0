package ro.astra.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var speaker: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speaker = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                speaker?.language = Locale("ro", "RO")
            }
        }

        setContent {
            AstraApp(
                onSpeak = { text ->
                    speaker?.speak(
                        text,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "astra"
                    )
                },
                onListen = { callback ->
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    intent.putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    intent.putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        "ro-RO"
                    )

                    try {
                        startActivityForResult(intent, 100)
                        voiceCallback = callback
                    } catch (_: Exception) {
                        callback("Nu pot porni microfonul.")
                    }
                }
            )
        }
    }

    private var voiceCallback: ((String) -> Unit)? = null

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val result = data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (result != null) voiceCallback?.invoke(result)
        }
    }

    override fun onDestroy() {
        speaker?.stop()
        speaker?.shutdown()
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
        mutableStateOf(listOf("Bună! Sunt ASTRA 2.0. Cu ce te pot ajuta?"))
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
                        Card(
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                item,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                Row {
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Scrie-i ASTRA...") }
                    )

                    Spacer(Modifier.width(6.dp))

                    Button(onClick = {
                        onListen { spoken ->
                            message = spoken
                        }
                    }) {
                        Text("🎙")
                    }
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (message.isNotBlank()) {
                            val question = message.trim()
                            messages = messages + "Tu: $question"

                            val answer =
                                "Am primit mesajul: $question. Pentru răspunsuri inteligente, conectează o cheie API în versiunea următoare."

                            messages = messages + "ASTRA: $answer"
                            onSpeak(answer)
                            message = ""
                        }
                    }
                ) {
                    Text("Trimite mesajul")
                }
            }
        }
    }
}
