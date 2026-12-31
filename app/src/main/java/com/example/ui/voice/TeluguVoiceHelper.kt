package com.example.ui.voice

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.ApVillages
import com.example.data.model.CropType
import com.example.data.model.ServiceCategory
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import java.util.Locale

/**
 * Maps spoken Telugu or English words into structured crop, service, or AP village matches.
 */
object TeluguVoiceMatcher {

    fun matchCrop(spoken: String): CropType? {
        val text = spoken.trim().lowercase()
        return when {
            listOf("టమాట", "టమోట", "tomato", "tamata").any { text.contains(it) } -> CropType.TOMATO
            listOf("వరి", "ధాన్య", "paddy", "rice", "vari").any { text.contains(it) } -> CropType.PADDY
            listOf("వేరుశనగ", "శనగ", "పల్లి", "groundnut", "peanut", "verusanaga").any { text.contains(it) } -> CropType.GROUNDNUT
            listOf("మిర్చి", "మిరప", "chilli", "chili", "mirchi", "pepper").any { text.contains(it) } -> CropType.CHILLI
            listOf("అరటి", "banana", "arati").any { text.contains(it) } -> CropType.BANANA
            listOf("మామిడి", "mango", "mamidi").any { text.contains(it) } -> CropType.MANGO
            else -> null
        }
    }

    fun matchServiceCategory(spoken: String): ServiceCategory? {
        val text = spoken.trim().lowercase()
        return when {
            listOf("5 మడక", "ఐదు మడక", "5 madakalu", "5 madaka", "five madakalu", "5madakalu", "5 mold", "5 molds").any { text.contains(it) } -> ServiceCategory.FIVE_MADAKALU
            listOf("9 మడక", "తొమ్మిది మడక", "9 madakalu", "9 madaka", "nine madakalu", "9madakalu", "9 mold", "9 molds").any { text.contains(it) } -> ServiceCategory.NINE_MADAKALU
            listOf("రోటవేటర్", "రోటావేటర్", "rotavator", "rotavater", "rotary").any { text.contains(it) } -> ServiceCategory.ROTAVATOR
            listOf("లేజర్", "లెవలర్", "చదును", "laser leveler", "laser leveller", "leveler", "leveller").any { text.contains(it) } -> ServiceCategory.LASER_LEVELER
            listOf("సబ్‌సాయిలర్", "సబ్ సాయిలర్", "లోతు దుక్కి", "subsoiler", "sub soiler", "chisel plough", "deep plough").any { text.contains(it) } -> ServiceCategory.SUBSOILER
            listOf("డిస్క్ నాగలి", "mb plough", "disc plough", "disk plough", "disc harrow", "harrow", "mb నాగలి").any { text.contains(it) } -> ServiceCategory.MB_PLOUGH
            listOf("పవర్ టిల్లర్", "టిల్లర్", "power tiller", "tiller").any { text.contains(it) } -> ServiceCategory.POWER_TILLER
            listOf("వరి నాటు యంత్రం", "నాటు యంత్రం", "transplanter", "paddy transplanter").any { text.contains(it) } -> ServiceCategory.PADDY_TRANSPLANTER
            listOf("విత్తన యంత్రం", "విత్తనం", "సీడ్ డ్రిల్", "seed drill", "planter", "seeder").any { text.contains(it) } -> ServiceCategory.SEED_DRILL
            listOf("కలుపు తీసే యంత్రం", "వీడర్", "power weeder", "weeder").any { text.contains(it) } -> ServiceCategory.WEEDER
            listOf("గడ్డి కోసే యంత్రం", "చాఫ్ కట్టర్", "బ్రష్ కట్టర్", "chaff cutter", "brush cutter", "grass cutter").any { text.contains(it) } -> ServiceCategory.CHAFF_CUTTER
            listOf("నూర్పిడి యంత్రం", "నూర్పిడి", "థ్రెషర్", "thresher", "paddy thresher", "sheller").any { text.contains(it) } -> ServiceCategory.THRESHER
            listOf("వరి గడ్డి రోల్", "గడ్డి రోల్", "రోల్ యంత్ర", "paddy grass roll", "grass roll", "straw roll", "round grass", "grass roller").any { text.contains(it) } -> ServiceCategory.PADDY_GRASS_ROLLER
            listOf("గడ్డి బేలర్", "బేలర్", "baler", "straw baler").any { text.contains(it) } -> ServiceCategory.BALER
            listOf("రీపర్", "బైండర్", "reaper", "reaper binder", "paddy reaper").any { text.contains(it) } -> ServiceCategory.REAPER_BINDER
            listOf("వరి కోత యంత్ర", "వరి కటింగ్", "వరి కట్టర్", "paddy cutting", "paddy cutter", "rice cutter", "paddy cutting machine").any { text.contains(it) } -> ServiceCategory.PADDY_CUTTER
            listOf("చెరకు కోత", "చెరకు హార్వెస్టర్", "sugarcane harvester", "cane harvester", "sugarcane").any { text.contains(it) } -> ServiceCategory.SUGARCANE_HARVESTER
            listOf("మొక్కజొన్న కోత", "మొక్కజొన్న హార్వెస్టర్", "maize harvester", "corn harvester").any { text.contains(it) } -> ServiceCategory.MAIZE_HARVESTER
            listOf("వేరుశనగ తవ్వే", "వేరుశనగ డిగ్గర్", "groundnut digger", "peanut digger").any { text.contains(it) } -> ServiceCategory.GROUNDNUT_DIGGER
            listOf("దుంప తవ్వే", "పసుపు తవ్వే", "బంగాళాదుంప", "potato digger", "turmeric digger", "root digger").any { text.contains(it) } -> ServiceCategory.POTATO_DIGGER
            listOf("జేసీబీ", "జెసిబి", "ఎక్స్‌కవేటర్", "లోడర్", "jcb", "excavator", "backhoe", "farm loader").any { text.contains(it) } -> ServiceCategory.JCB_LOADER
            listOf("ట్రాలీ", "ట్రైలర్", "ట్రాక్టర్ ట్రాలీ", "trailer", "trolley", "tipper").any { text.contains(it) } -> ServiceCategory.TRAILER
            listOf("నీటి ట్యాంకర్", "వాటర్ ట్యాంకర్", "ట్యాంకర్", "water tanker", "tanker").any { text.contains(it) } -> ServiceCategory.WATER_TANKER
            (text.contains("plough") && text.contains("paddy")) ||
                listOf("వరి దున్ను", "వరి దుక్కి", "దమ్ము", "ploughing paddy", "paddy ploughing", "plough paddy", "puddling", "దున్నుట", "దుక్కి").any { text.contains(it) } -> ServiceCategory.PADDY_PLOUGHING
            listOf("ట్రాక్టర్", "tractor").any { text.contains(it) } -> ServiceCategory.TRACTOR
            listOf("హార్వెస్టర్", "కోత యంత్ర", "harvester", "combine").any { text.contains(it) } -> ServiceCategory.HARVESTER
            listOf("స్ప్రేయర్", "స్ప్రే", "డ్రోన్", "మందు", "sprayer", "spray", "drone").any { text.contains(it) } -> ServiceCategory.SPRAYER
            listOf("కూలీ", "కూలి", "పనివా", "labour", "labor", "worker", "workers").any { text.contains(it) } -> ServiceCategory.LABOUR
            else -> null
        }
    }

    fun matchVillageQuery(spoken: String): String {
        val text = spoken.trim()
        val lower = text.lowercase()
        val matchedVillage = ApVillages.list.firstOrNull { village ->
            lower.contains(village.nameEn.lowercase()) ||
                text.contains(village.nameTe) ||
                lower.contains(village.district.lowercase())
        }
        return matchedVillage?.nameEn ?: text
    }
}

/**
 * On-device Telugu TextToSpeech controller with safe lifecycle disposal.
 */
class TeluguAudioGuide(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready = false
    var onSpeakingChanged: ((String?) -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val teLocale = Locale.forLanguageTag("te-IN")
                    val result = tts?.setLanguage(teLocale)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        // Graceful fallback to Indian English / device default if Telugu pack isn't installed
                        tts?.setLanguage(Locale.forLanguageTag("en-IN"))
                    }
                    tts?.setSpeechRate(0.92f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            onSpeakingChanged?.invoke(utteranceId)
                        }

                        override fun onDone(utteranceId: String?) {
                            onSpeakingChanged?.invoke(null)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            onSpeakingChanged?.invoke(null)
                        }
                    })
                    ready = true
                }
            }
        } catch (_: Exception) {
            ready = false
        }
    }

    fun speak(utteranceId: String, text: String) {
        if (!ready || tts == null) {
            Toast.makeText(
                appContext,
                "Audio guide ready shortly • ఆడియో సిద్ధమవుతోంది",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        tts?.stop()
        onSpeakingChanged?.invoke(utteranceId)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        onSpeakingChanged?.invoke(null)
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        ready = false
    }
}

@Composable
fun rememberTeluguAudioGuide(): Pair<TeluguAudioGuide, String?> {
    val context = LocalContext.current
    var speakingId by remember { mutableStateOf<String?>(null) }
    val guide = remember {
        TeluguAudioGuide(context).apply {
            onSpeakingChanged = { id -> speakingId = id }
        }
    }
    DisposableEffect(guide) {
        onDispose {
            guide.release()
        }
    }
    return guide to speakingId
}

/**
 * Reusable pill button for Telugu audio guidance playback (Listen / Stop).
 */
@Composable
fun AudioGuideButton(
    isSpeaking: Boolean,
    labelIdle: String = "వినండి • Listen",
    labelSpeaking: String = "ఆపండి • Stop",
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSpeaking) WarningCrimson else LeafMintContainer,
        label = "audio_bg"
    )
    val contentColor = if (isSpeaking) Color.White else OnLeafMint

    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSpeaking) WarningCrimson else PaddyGreen.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                contentDescription = if (isSpeaking) "Stop audio guide" else "Play Telugu audio guide",
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isSpeaking) labelSpeaking else labelIdle,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Launches on-device Telugu SpeechRecognizer with runtime RECORD_AUDIO permission handling
 * and graceful fallback to RecognizerIntent if needed.
 */
@Composable
fun rememberTeluguVoiceInput(
    onResult: (String) -> Unit,
    onError: (String) -> Unit = {}
): Triple<() -> Unit, Boolean, String> {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                activeRecognizer?.destroy()
            } catch (_: Exception) {
            }
            activeRecognizer = null
        }
    }

    val fallbackIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        isListening = false
        statusText = ""
        val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val first = matches?.firstOrNull()
        if (!first.isNullOrBlank()) {
            onResult(first)
        }
    }

    val startRecognition = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "తెలుగులో మాట్లాడండి • Speak in Telugu")
        }

        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            try {
                activeRecognizer?.destroy()
                val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
                activeRecognizer = recognizer
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        statusText = "వింటున్నాను... మాట్లాడండి"
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        statusText = "పరిశీలిస్తున్నాను..."
                    }

                    override fun onError(error: Int) {
                        isListening = false
                        statusText = ""
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "సరిగ్గా వినిపించలేదు, మళ్లీ ప్రయత్నించండి."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "సమయం ముగిసింది, మళ్లీ నొక్కి మాట్లాడండి."
                            else -> "Voice input unavailable • వాయిస్ అందుబాటులో లేదు"
                        }
                        onError(msg)
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        statusText = ""
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull()
                        if (!spoken.isNullOrBlank()) {
                            onResult(spoken)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            statusText = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                isListening = true
                statusText = "వింటున్నాను... మాట్లాడండి"
                recognizer.startListening(intent)
            } catch (_: Exception) {
                isListening = false
                statusText = ""
                try {
                    fallbackIntentLauncher.launch(intent)
                } catch (_: Exception) {
                    val msg = "Voice service unavailable on this device • వాయిస్ సర్వీస్ లేదు"
                    onError(msg)
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            try {
                fallbackIntentLauncher.launch(intent)
            } catch (_: Exception) {
                val msg = "Voice service unavailable on this device • వాయిస్ సర్వీస్ లేదు"
                onError(msg)
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecognition()
        } else {
            val msg = "Mic permission needed for Telugu voice search • మైక్ అనుమతి ఇవ్వండి"
            onError(msg)
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    val trigger: () -> Unit = {
        if (isListening) {
            try {
                activeRecognizer?.stopListening()
            } catch (_: Exception) {
            }
            isListening = false
            statusText = ""
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                startRecognition()
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    return Triple(trigger, isListening, statusText)
}

/**
 * Compact 48.dp-accessible microphone icon button for search bars and voice actions.
 */
@Composable
fun VoiceMicIconButton(
    isListening: Boolean,
    testTag: String,
    contentDescription: String = "Speak in Telugu",
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "mic_pulse")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.15f else 1f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "mic_scale"
    )

    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(if (isListening) WarningCrimson else LeafMintContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                contentDescription = contentDescription,
                tint = if (isListening) Color.White else PaddyGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Prominent pill button for voice selection (e.g., Speak crop name in Crop Doctor).
 */
@Composable
fun VoiceSpeakPillButton(
    isListening: Boolean,
    idleLabel: String,
    listeningLabel: String = "వింటున్నాను... మాట్లాడండి",
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isListening) WarningCrimson else LeafMintSoft,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isListening) WarningCrimson else PaddyGreen.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                contentDescription = "Voice input",
                tint = if (isListening) Color.White else PaddyGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isListening) listeningLabel else idleLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isListening) Color.White else PaddyGreen,
                maxLines = 1
            )
        }
    }
}
