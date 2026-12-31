package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CropDiseaseResult
import com.example.data.model.CropType
import com.example.ui.CropDoctorUiState
import com.example.ui.voice.AudioGuideButton
import com.example.ui.voice.TeluguVoiceMatcher
import com.example.ui.voice.VoiceSpeakPillButton
import com.example.ui.voice.rememberTeluguAudioGuide
import com.example.ui.voice.rememberTeluguVoiceInput
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WarningSurface

@Composable
fun CropDoctorScreen(
    state: CropDoctorUiState,
    onSelectCrop: (CropType) -> Unit,
    onPhotoPicked: (android.net.Uri?) -> Unit,
    onUseSampleLeaf: () -> Unit,
    onCheckDisease: () -> Unit,
    onReset: () -> Unit,
    onBookSprayer: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        onPhotoPicked(uri)
    }

    val launchPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val hasPhoto = state.selectedImageUri != null || state.useSampleLeaf
    val context = LocalContext.current
    val (audioGuide, speakingId) = rememberTeluguAudioGuide()

    val (startCropVoice, isListeningCrop, voiceStatusCrop) = rememberTeluguVoiceInput(
        onResult = { spoken ->
            val matched = TeluguVoiceMatcher.matchCrop(spoken)
            if (matched != null) {
                onSelectCrop(matched)
                val msg = "${matched.labelTe} పంట ఎంచుకోబడింది. ఇప్పుడు వ్యాధిని తనిఖీ చేయండి నొక్కండి."
                audioGuide.speak("crop_selected", msg)
                Toast.makeText(context, "${matched.labelEn} • ${matched.labelTe} selected", Toast.LENGTH_SHORT).show()
            } else {
                val msg = "\"$spoken\" గుర్తించబడలేదు. టమాటా, వరి, వేరుశనగ, మిర్చి, అరటి, లేదా మామిడి అని చెప్పండి."
                audioGuide.speak("crop_unmatched", msg)
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    )

    val guideSpeech = "పంట డాక్టర్ కు స్వాగతం. మొదట ఆకు ఫోటో అప్‌లోడ్ చేయండి. తర్వాత మీ పంట పేరు ఎంచుకోండి లేదా మైక్ నొక్కి చెప్పండి. చివరగా వ్యాధిని తనిఖీ చేయండి బటన్ నొక్కండి."

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color(0xFFE0F2FE), Color(0xFFEAFDF2), Color(0xFFFFFAF0))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Telugu Audio Guide
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = LeafMintContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MedicalServices,
                                        contentDescription = "Crop Doctor",
                                        tint = PaddyGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Crop Doctor",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "పంట డాక్టర్ • ఆకు వ్యాధి తనిఖీ",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    AudioGuideButton(
                        isSpeaking = speakingId == "doctor_guide",
                        labelIdle = "తెలుగులో వినండి • Listen Guide",
                        labelSpeaking = "ఆపండి • Stop Audio",
                        testTag = "doctor_audio_guide_button",
                        onClick = {
                            if (speakingId == "doctor_guide") {
                                audioGuide.stop()
                            } else {
                                audioGuide.speak("doctor_guide", guideSpeech)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Step 1: Upload Leaf Photo Card with preview
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Upload Leaf Photo • ఆకు ఫోటో",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (hasPhoto) {
                            // Photo Preview
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(2.dp, PaddyGreen, RoundedCornerShape(18.dp))
                            ) {
                                val previewPainter = if (LocalInspectionMode.current && state.useSampleLeaf) {
                                    painterResource(R.drawable.img_crop_doctor)
                                } else {
                                    null
                                }
                                AsyncImage(
                                    model = state.selectedImageUri ?: R.drawable.img_crop_doctor,
                                    contentDescription = "Selected leaf photo preview",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp),
                                    shape = RoundedCornerShape(50),
                                    color = PaddyGreen
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (state.useSampleLeaf) "Sample Leaf" else "Photo Ready",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = launchPicker,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("change_leaf_photo_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, PaddyGreen)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Image,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Change Photo", fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = onReset,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("clear_leaf_photo_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Clear photo",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            // Upload Dropzone
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .testTag("upload_leaf_photo_button")
                                    .clickable { launchPicker() },
                                shape = RoundedCornerShape(18.dp),
                                color = LeafMintSoft,
                                border = BorderStroke(1.5.dp, PaddyGreen.copy(alpha = 0.45f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(LeafMintContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddAPhoto,
                                            contentDescription = "Upload leaf photo",
                                            tint = PaddyGreen,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Tap to Upload Leaf Photo",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PaddyGreen
                                    )
                                    Text(
                                        text = "ఆకు ఫోటోను ఎంచుకోవడానికి నొక్కండి",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = TeluguFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onUseSampleLeaf,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("try_sample_leaf_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = PaddyGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Try Sample Leaf • నమూనా ఆకుతో చూడండి",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = TeluguFontFamily
                                    ),
                                    color = PaddyGreen
                                )
                            }
                        }
                    }
                }
            }

            // Step 2: Select Crop (6 crops in clean 2x3 grid)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "2. Select Crop • పంటను ఎంచుకోండి",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        VoiceSpeakPillButton(
                            isListening = isListeningCrop,
                            idleLabel = "పంట పేరు చెప్పండి • Speak Crop",
                            listeningLabel = voiceStatusCrop.ifBlank { "వింటున్నాను... మాట్లాడండి" },
                            testTag = "doctor_voice_crop_button",
                            onClick = startCropVoice,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val crops = CropType.entries
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            crops.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { crop ->
                                        val isSelected = state.selectedCrop == crop
                                        CropSelectTile(
                                            crop = crop,
                                            isSelected = isSelected,
                                            onClick = { onSelectCrop(crop) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Error message if no photo selected
            if (state.errorMessage != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = WarningSurface,
                        border = BorderStroke(1.dp, WarningBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = WarningCrimson,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = WarningCrimson
                            )
                        }
                    }
                }
            }

            // Step 3: Big Primary Check Disease Button
            item {
                Button(
                    onClick = onCheckDisease,
                    enabled = !state.isChecking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("check_disease_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PaddyGreen,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                ) {
                    if (state.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Checking Leaf... • తనిఖీ జరుగుతోంది...",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MedicalServices,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Check Disease • వ్యాధిని తనిఖీ చేయండి",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        )
                    }
                }
            }

            // Sample Disease Result Card
            item {
                AnimatedVisibility(
                    visible = state.result != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 5 })
                ) {
                    state.result?.let { result ->
                        val resultSpeech = buildString {
                            append("పంట: ${result.crop.labelTe}. ")
                            append("వ్యాధి పేరు: ${result.diseaseNameTe}. ")
                            append("లక్షణాలు: ${result.symptomsTe.joinToString(". ")}. ")
                            append("సేంద్రీయ చికిత్స: ${result.organicTreatmentTe}. ")
                            append("స్ప్రే మోతాదు: ${result.sprayDosageTe}. ")
                            append("ముఖ్య గమనిక: మందు పిచికారీ చేసే ముందు మీ స్థానిక వ్యవసాయ అధికారి లేదా రైతు భరోసా కేంద్రాన్ని సంప్రదించి నిర్ధారించుకోండి.")
                        }
                        DiseaseResultCard(
                            result = result,
                            isSpeakingResult = speakingId == "doctor_result",
                            onToggleSpeakResult = {
                                if (speakingId == "doctor_result") {
                                    audioGuide.stop()
                                } else {
                                    audioGuide.speak("doctor_result", resultSpeech)
                                }
                            },
                            onBookSprayer = onBookSprayer,
                            onCheckAnother = {
                                audioGuide.stop()
                                onReset()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CropSelectTile(
    crop: CropType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(62.dp)
            .testTag("crop_chip_${crop.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) LeafMintContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PaddyGreen else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = crop.emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = crop.labelEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) OnLeafMint else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = crop.labelTe,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = if (isSelected) PaddyGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = PaddyGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun DiseaseResultCard(
    result: CropDiseaseResult,
    isSpeakingResult: Boolean,
    onToggleSpeakResult: () -> Unit,
    onBookSprayer: () -> Unit,
    onCheckAnother: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("disease_result_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.5.dp, PaddyGreen.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Result Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PaddyGreen)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "SAMPLE RESULT • ${result.crop.emoji} ${result.crop.labelEn}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = HarvestGoldContainer
                        ) {
                            Text(
                                text = result.severityLabelEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = OnHarvestGoldContainer,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = result.diseaseNameEn,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = result.diseaseNameTe,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = TeluguFontFamily,
                            color = Color(0xFFD9F3E0),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AudioGuideButton(
                    isSpeaking = isSpeakingResult,
                    labelIdle = "ఫలితం తెలుగులో వినండి • Listen Result",
                    labelSpeaking = "ఆపండి • Stop Reading",
                    testTag = "doctor_listen_result_button",
                    onClick = onToggleSpeakResult,
                    modifier = Modifier.fillMaxWidth()
                )

                // Symptoms
                ResultSectionHeader(
                    icon = Icons.Rounded.Eco,
                    title = "Symptoms • లక్షణాలు",
                    tint = PaddyGreen
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    result.symptomsEn.zip(result.symptomsTe).forEach { (en, te) ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.titleMedium.copy(color = PaddyGreen),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Column {
                                Text(
                                    text = en,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = te,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TeluguFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Organic Treatment Box
                InfoTreatmentBox(
                    icon = Icons.Rounded.Eco,
                    title = "Organic Treatment • సేంద్రీయ చికిత్స",
                    bodyEn = result.organicTreatmentEn,
                    bodyTe = result.organicTreatmentTe,
                    containerColor = LeafMintSoft,
                    borderColor = LeafMintContainer,
                    accentColor = PaddyGreen
                )

                // Chemical Treatment Box
                InfoTreatmentBox(
                    icon = Icons.Rounded.Science,
                    title = "Chemical Treatment • రసాయన చికిత్స",
                    bodyEn = result.chemicalTreatmentEn,
                    bodyTe = result.chemicalTreatmentTe,
                    containerColor = MaterialTheme.colorScheme.background,
                    borderColor = MaterialTheme.colorScheme.outline,
                    accentColor = Color(0xFF1E5D70)
                )

                // Spray Dosage per acre Box
                InfoTreatmentBox(
                    icon = Icons.Rounded.WaterDrop,
                    title = "Spray Dosage per Acre • ఎకరానికి స్ప్రే మోతాదు",
                    bodyEn = result.sprayDosageEn,
                    bodyTe = result.sprayDosageTe,
                    containerColor = HarvestGoldContainer,
                    borderColor = HarvestGold.copy(alpha = 0.35f),
                    accentColor = OnHarvestGoldContainer
                )

                // Mandatory Agriculture Officer Warning Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("agri_officer_warning"),
                    shape = RoundedCornerShape(16.dp),
                    color = WarningSurface,
                    border = BorderStroke(1.5.dp, WarningBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Important warning",
                            tint = WarningCrimson,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Confirm Before Spraying • ముఖ్య గమనిక",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = WarningCrimson
                            )
                            Text(
                                text = "This is a sample guide only. Always confirm disease and chemical dosage with your local Agriculture Officer / Rythu Bharosa Kendra (RBK) before spraying.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    lineHeight = 18.sp
                                ),
                                color = Color(0xFF6B2210)
                            )
                            Text(
                                text = "మందు పిచికారీ చేసే ముందు మీ స్థానిక వ్యవసాయ అధికారి / RBK ని సంప్రదించి నిర్ధారించుకోండి.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 19.sp
                                ),
                                color = WarningCrimson
                            )
                        }
                    }
                }

                // Helpful CTAs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBookSprayer,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_book_sprayer_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Book Sprayer", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onCheckAnother,
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("result_check_another_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("New Photo")
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultSectionHeader(
    icon: ImageVector,
    title: String,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = TeluguFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = tint
        )
    }
}

@Composable
private fun InfoTreatmentBox(
    icon: ImageVector,
    title: String,
    bodyEn: String,
    bodyTe: String,
    containerColor: Color,
    borderColor: Color,
    accentColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ResultSectionHeader(icon = icon, title = title, tint = accentColor)
            Text(
                text = bodyEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = bodyTe,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = TeluguFontFamily,
                    lineHeight = 19.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
