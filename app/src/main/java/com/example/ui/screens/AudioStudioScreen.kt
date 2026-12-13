package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreationType
import com.example.viewmodel.CineSparkViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioStudioScreen(viewModel: CineSparkViewModel) {
    val context = LocalContext.current
    var voiceScript by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var selectedVoiceStyle by remember { mutableStateOf("Cinematic Narrator") }
    var selectedMusicMood by remember { mutableStateOf("Epic Orchestral") }
    var speechPitch by remember { mutableStateOf(1.0f) }
    var speechRate by remember { mutableStateOf(1.0f) }
    var ttsReady by remember { mutableStateOf(false) }
    var ttsStatus by remember { mutableStateOf("Initializing on-device Text-to-Speech engine...") }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                ttsStatus = "On-device TTS engine ready (English & Hindi supported)."
            } else {
                ttsReady = false
                ttsStatus = "On-device TTS unavailable on this emulator/device."
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = "AI Audio & Voice Studio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Live On-Device TTS (English & Hindi) + Stem Mixer",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Voice Generator Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Text-to-Speech & Voiceover", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = ttsStatus, fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "Hindi").forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang, fontSize = 11.sp) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Cinematic Narrator", "Studio Host", "Trailer Deep").forEach { style ->
                        FilterChip(
                            selected = selectedVoiceStyle == style,
                            onClick = { selectedVoiceStyle = style },
                            label = { Text(style, fontSize = 10.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = voiceScript,
                    onValueChange = { voiceScript = it },
                    label = { Text("Voiceover Script ($selectedLanguage)") },
                    placeholder = {
                        Text(
                            if (selectedLanguage == "Hindi") "नमस्ते, CineSpark AI स्टूडियो में आपका स्वागत है।"
                            else "Welcome to CineSpark AI. Every frame is crafted in ultra clarity."
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(110.dp).testTag("audio_script_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                Column {
                    Text("Voice Pitch: ${"%.2f".format(speechPitch)}x", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(value = speechPitch, onValueChange = { speechPitch = it }, valueRange = 0.6f..1.6f)
                }

                Column {
                    Text("Speaking Rate: ${"%.2f".format(speechRate)}x", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(value = speechRate, onValueChange = { speechRate = it }, valueRange = 0.6f..1.8f)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (ttsReady) {
                                val locale = if (selectedLanguage == "Hindi") Locale("hi", "IN") else Locale.US
                                tts.language = locale
                                tts.setPitch(speechPitch)
                                tts.setSpeechRate(speechRate)
                                val textToSpeak = voiceScript.ifBlank {
                                    if (selectedLanguage == "Hindi") "नमस्ते, CineSpark AI में आपका स्वागत है।"
                                    else "Welcome to CineSpark AI Studio."
                                }
                                tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "cinespark_tts")
                                ttsStatus = "Playing $selectedLanguage voiceover ($selectedVoiceStyle)..."
                            }
                        },
                        enabled = ttsReady,
                        modifier = Modifier.weight(1f).height(46.dp).testTag("speak_tts_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Speak Aloud", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            tts.stop()
                            ttsStatus = "Playback stopped."
                        },
                        modifier = Modifier.height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop")
                    }
                }
            }
        }

        // Background Music & Consent Notice
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Soundtrack Mood & Cloud Audio", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Epic Orchestral", "Cyberpunk Synth", "Lo-Fi Ambient").forEach { mood ->
                        FilterChip(
                            selected = selectedMusicMood == mood,
                            onClick = { selectedMusicMood = mood },
                            label = { Text(mood, fontSize = 10.sp) }
                        )
                    }
                }
                Text(
                    text = "Voice cloning & generative music stems require explicit speaker consent verification and cloud audio provider integration.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = "Voice & Score ($selectedLanguage)",
                            prompt = voiceScript.ifBlank { "$selectedVoiceStyle + $selectedMusicMood soundtrack" },
                            type = CreationType.VOICEOVER,
                            resolution = "24-bit WAV Plan"
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.LibraryMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Audio Cue to Projects", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
