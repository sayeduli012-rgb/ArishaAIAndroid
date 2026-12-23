
package com.example.stonicai

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private const val CHAT_ENDPOINT =
    "https://arishaai.onrender.com/chat"

data class ChatMessage(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("bn", "BD")
            }
        }

        setContent {
            ArishaScreen { text ->
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "arisha_reply")
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun ArishaScreen(onSpeak: (String) -> Unit) {
    val messages = remember {
        mutableStateListOf(
            ChatMessage("হ্যালো! আমি Arisha AI। আজ তোমাকে কীভাবে সাহায্য করতে পারি?", false)
        )
    }

    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("অনলাইন AI প্রস্তুত") }
    val scope = rememberCoroutineScope()

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = spoken
    }

    fun startSpeech() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Arisha-কে তোমার কথা বলো")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            status = "ভয়েস ইনপুট পাওয়া যাচ্ছে না"
        }
    }

    fun sendMessage() {
        val message = input.trim()
        if (message.isEmpty() || busy) return

        messages.add(ChatMessage(message, true))
        input = ""
        busy = true
        status = "Arisha উত্তর তৈরি করছে..."

        scope.launch {
            val reply = withContext(Dispatchers.IO) {
                requestReply(message)
            }
            messages.add(ChatMessage(reply, false))
            if (!reply.startsWith("সংযোগে সমস্যা")) onSpeak(reply)
            busy = false
            status = if (reply.startsWith("সংযোগে সমস্যা")) {
                "সংযোগ পরীক্ষা প্রয়োজন"
            } else {
                "Arisha অনলাইন"
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF8B7CFF),
        background = Color(0xFF090B18),
        surface = Color(0xFF171A2D),
        onSurface = Color(0xFFF4F3FF)
    )) {
        Column(
            Modifier.fillMaxSize()
                .background(Brush.verticalGradient(
                    listOf(Color(0xFF11152B), Color(0xFF080A14))
                ))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ARISHA AI", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("তোমার AI সঙ্গী", color = Color(0xFFAAA7C8), fontSize = 13.sp)
                }
                Surface(color = Color(0xFF252344), shape = RoundedCornerShape(20.dp)) {
                    Text("ONLINE", Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color(0xFFBDB4FF), fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(12.dp))

            Box(
                Modifier.fillMaxWidth().weight(0.38f)
                    .background(
                        Brush.radialGradient(listOf(
                            Color(0xFF5146A8),
                            Color(0xFF171A36),
                            Color.Transparent
                        )),
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(116.dp).background(
                            Brush.linearGradient(listOf(
                                Color(0xFFB8A8FF),
                                Color(0xFF5551B8),
                                Color(0xFF242C67)
                            )),
                            CircleShape
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✦", color = Color.White, fontSize = 58.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Arisha AI", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(status, color = Color(0xFFB9B5D8), fontSize = 11.sp)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("কথোপকথন", color = Color.White, fontWeight = FontWeight.SemiBold)

            LazyColumn(
                Modifier.weight(0.62f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.fromUser) Color(0xFF5146A8) else Color(0xFF20243A),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Text(msg.text, Modifier.padding(12.dp), color = Color.White)
                        }
                    }
                }
                if (busy) item {
                    Text("Arisha ভাবছে…", color = Color(0xFFB9B5D8))
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("বাংলায় লিখো বা মাইকে বলো…") },
                    shape = RoundedCornerShape(18.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8B7CFF),
                        unfocusedBorderColor = Color(0xFF45445F)
                    )
                )
                Spacer(Modifier.width(6.dp))
                IconButton(onClick = { startSpeech() }) {
                    Icon(Icons.Default.Mic, contentDescription = "ভয়েস", tint = Color(0xFFC4B9FF))
                }
                IconButton(onClick = { sendMessage() }, enabled = !busy) {
                    Icon(Icons.Default.Send, contentDescription = "পাঠান", tint = Color(0xFFC4B9FF))
                }
            }

            Text(
                "Arisha AI - বাংলা ভয়েস ও অনলাইন কথোপকথন",
                color = Color(0xFF77758F),
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

private fun requestReply(message: String): String {
    return try {
        val connection = (URL(CHAT_ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 60000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }

        val body = JSONObject().put("message", message).toString()
        connection.outputStream.use {
            it.write(body.toByteArray(Charsets.UTF_8))
        }

        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
        connection.disconnect()

        if (responseCode in 200..299) {
            JSONObject(response).optString("reply", "উত্তর পাওয়া যায়নি।")
        } else {
            "সংযোগে সমস্যা ($responseCode)। পরে আবার চেষ্টা করো।"
        }
    } catch (_: Exception) {
        "সংযোগে সমস্যা হয়েছে। ইন্টারনেট ও AI সার্ভার পরীক্ষা করো।"
    }
}
