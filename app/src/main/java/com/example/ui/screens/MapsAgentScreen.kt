package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ApVillage
import com.example.data.model.MapsAgentMessage
import com.example.data.model.MapsPlaceResult
import com.example.data.model.MapsRouteResult
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.FloatingGlowOrb
import com.example.ui.components.IconBadge3D
import com.example.ui.components.IntentUtils
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.LotusIndigo
import com.example.ui.theme.LotusIndigoContainer
import com.example.ui.theme.LotusIndigoDark
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.MonsoonBlueLight
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.OnLotusIndigoContainer
import com.example.ui.theme.OnMonsoonBlueContainer
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WarningSurface
import com.example.ui.voice.VoiceMicIconButton
import com.example.ui.voice.rememberTeluguAudioGuide
import com.example.ui.voice.rememberTeluguVoiceInput

@Composable
fun MapsAgentScreen(
    selectedVillage: ApVillage,
    messages: List<MapsAgentMessage>,
    isLoading: Boolean,
    dataSourceLabel: String,
    hasGoogleMapsKey: Boolean,
    onSendQuery: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    var queryText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val (audioGuide, speakingId) = rememberTeluguAudioGuide()

    val (startVoice, isListeningVoice, voiceStatus) = rememberTeluguVoiceInput(
        onResult = { spoken ->
            queryText = spoken
            onSendQuery(spoken)
        }
    )

    val quickPrompts = remember(selectedVillage.nameEn) {
        listOf(
            "Fertilizer shop" to "ఎరువుల షాపు",
            "Tractor service" to "ట్రాక్టర్ సర్వీస్",
            "Agriculture office" to "రైతు భరోసా",
            "Route ${selectedVillage.nameEn} to Chandragiri" to "చంద్రగిరి దారి",
            "Route ${selectedVillage.nameEn} to Renigunta" to "రేణిగుంట దారి",
            "Route ${selectedVillage.nameEn} to Srikalahasti" to "శ్రీకాళహస్తి దారి"
        )
    }

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size + if (isLoading) 1 else 0).coerceAtLeast(0))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE0F2FE), Color(0xFFF2FBF6), Color(0xFFEEF2FF))
                )
            )
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            // Colorful 3D Maps Agent Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(MonsoonBlueDark, MonsoonBlue, PaddyGreen)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                FloatingGlowOrb(
                    color = HarvestGoldBright,
                    size = 110.dp,
                    alignment = Alignment.TopEnd,
                    offsetX = 24.dp,
                    offsetY = (-24).dp
                )
                FloatingGlowOrb(
                    color = Color(0xFF818CF8),
                    size = 95.dp,
                    alignment = Alignment.BottomStart,
                    offsetX = (-24).dp,
                    offsetY = 26.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("maps_agent_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        IconBadge3D(
                            icon = Icons.Rounded.TravelExplore,
                            contentDescription = "Maps & Directions Agent",
                            colorStart = HarvestGoldBright,
                            colorEnd = CoralAccent,
                            size = 42.dp,
                            iconSize = 22.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Maps & Directions Agent",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "ప్రదేశాలు & దారి సమాచారం • ${selectedVillage.nameEn}, AP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    color = Color(0xFFE0F2FE)
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    // Live data source badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = null,
                                tint = HarvestGoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasGoogleMapsKey) {
                                    "Connected: $dataSourceLabel"
                                } else {
                                    "$dataSourceLabel • Set GOOGLE_MAPS_API_KEY in Secrets for Google Maps API"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Quick Prompt 3D Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { (enPrompt, teLabel) ->
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("maps_quick_prompt_${enPrompt.take(12).lowercase().replace(" ", "_")}")
                            .clickable { onSendQuery(enPrompt) },
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        border = BorderStroke(1.2.dp, MonsoonBlue.copy(alpha = 0.35f)),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = enPrompt,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MonsoonBlueDark
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = teLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontSize = 10.sp,
                                    color = PaddyGreenDark
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    when (msg) {
                        is MapsAgentMessage.UserQuery -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
                                    color = LotusIndigo,
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.widthIn(max = 300.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = TeluguFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        ),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        is MapsAgentMessage.AgentReply -> {
                            AgentReplyCard(
                                reply = msg,
                                anchorVillage = selectedVillage,
                                isSpeaking = speakingId == msg.id,
                                onSpeak = {
                                    if (speakingId == msg.id) {
                                        audioGuide.stop()
                                    } else {
                                        audioGuide.speak(msg.id, msg.bodyTe.ifBlank { msg.bodyEn })
                                    }
                                },
                                onAskRouteToPlace = { place ->
                                    onSendQuery("Route from ${selectedVillage.nameEn} to ${place.name}")
                                },
                                onOpenPlace = { place ->
                                    IntentUtils.openGoogleMapsPlace(context, place.latitude, place.longitude, place.name)
                                },
                                onOpenRoute = { route ->
                                    IntentUtils.openGoogleMapsDirectionsCoords(
                                        context,
                                        route.originLat,
                                        route.originLon,
                                        route.destLat,
                                        route.destLon
                                    )
                                }
                            )
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Card3D(
                            containerColor = Color.White,
                            rimColor = MonsoonBlueLight.copy(alpha = 0.5f),
                            cornerRadius = 18.dp,
                            depth = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MonsoonBlue,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Fetching live map data... • లైవ్ మ్యాప్ వివరాలు తెస్తున్నాం...",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = OnMonsoonBlueContainer
                                )
                            }
                        }
                    }
                }
            }

            if (!voiceStatus.isNullOrBlank()) {
                Text(
                    text = voiceStatus,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MonsoonBlueDark
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Bottom Input Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VoiceMicIconButton(
                        isListening = isListeningVoice,
                        contentDescription = "Speak place or route in Telugu or English",
                        testTag = "maps_agent_mic_button",
                        onClick = startVoice
                    )

                    OutlinedTextField(
                        value = queryText,
                        onValueChange = { queryText = it },
                        placeholder = {
                            Text(
                                text = "Ask place or route... • దారి లేదా ప్రదేశం",
                                fontFamily = TeluguFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MonsoonBlue,
                            unfocusedBorderColor = Color(0xFFBAE6FD)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("maps_agent_query_input")
                    )

                    Button3D(
                        onClick = {
                            val clean = queryText.trim()
                            if (clean.isNotEmpty()) {
                                queryText = ""
                                onSendQuery(clean)
                            }
                        },
                        topColor = PaddyGreenLight,
                        gradientEndColor = PaddyGreen,
                        lipColor = PaddyGreenDark,
                        cornerRadius = 16.dp,
                        depth = 3.5.dp,
                        height = 48.dp,
                        enabled = !isLoading && queryText.isNotBlank(),
                        testTag = "maps_agent_send_button"
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send maps query",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentReplyCard(
    reply: MapsAgentMessage.AgentReply,
    anchorVillage: ApVillage,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onAskRouteToPlace: (MapsPlaceResult) -> Unit,
    onOpenPlace: (MapsPlaceResult) -> Unit,
    onOpenRoute: (MapsRouteResult) -> Unit
) {
    Card3D(
        containerColor = if (reply.isError) WarningSurface else Color.White,
        rimColor = if (reply.isError) WarningCrimson.copy(alpha = 0.45f) else Color(0xFFA7DDF8),
        cornerRadius = 22.dp,
        depth = 5.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconBadge3D(
                        icon = if (reply.route != null) Icons.Rounded.Route else Icons.Rounded.LocationOn,
                        contentDescription = null,
                        colorStart = if (reply.isError) CoralLight else MonsoonBlueLight,
                        colorEnd = if (reply.isError) WarningCrimson else LotusIndigoDark,
                        size = 34.dp,
                        iconSize = 18.dp,
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = reply.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (reply.isError) WarningCrimson else OnMonsoonBlueContainer
                    )
                }

                if (reply.bodyTe.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onSpeak),
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (isSpeaking) "Stop • ఆపు" else "🔊 వినండి",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = PaddyGreenDark
                                )
                            )
                        }
                    }
                }
            }

            Text(
                text = reply.bodyEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (reply.bodyTe.isNotBlank()) {
                Text(
                    text = reply.bodyTe,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Route Card
            if (reply.route != null) {
                RouteDetailCard(route = reply.route, onOpenRoute = { onOpenRoute(reply.route) })
            }

            // Places Cards
            reply.places.forEach { place ->
                PlaceResultCard(
                    place = place,
                    anchorName = anchorVillage.nameEn,
                    onOpenPlace = { onOpenPlace(place) },
                    onGetRoute = { onAskRouteToPlace(place) }
                )
            }

            if (reply.sourceLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LotusIndigoContainer
                ) {
                    Text(
                        text = "Source: ${reply.sourceLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = OnLotusIndigoContainer
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceResultCard(
    place: MapsPlaceResult,
    anchorName: String,
    onOpenPlace: () -> Unit,
    onGetRoute: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = LeafMintSoft,
        border = BorderStroke(1.dp, PaddyGreen.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                IconBadge3D(
                    icon = Icons.Rounded.Place,
                    contentDescription = null,
                    colorStart = PaddyGreenLight,
                    colorEnd = PaddyGreenDark,
                    size = 36.dp,
                    iconSize = 18.dp,
                    shape = CircleShape
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = OnLeafMint,
                        maxLines = 2
                    )
                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(50), color = MonsoonBlueContainer) {
                            Text(
                                text = "${place.distanceKm} km from $anchorName",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnMonsoonBlueContainer
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (place.rating != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = HarvestGoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${place.rating}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = HarvestGold
                                )
                            }
                        }
                        if (place.openNow != null) {
                            Text(
                                text = if (place.openNow) "Open" else "Closed",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (place.openNow) PaddyGreenDark else WarningCrimson
                                )
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenPlace,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PaddyGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        Icons.Rounded.Map,
                        contentDescription = null,
                        tint = PaddyGreenDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Map", color = PaddyGreenDark, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button3D(
                    onClick = onGetRoute,
                    topColor = MonsoonBlueLight,
                    gradientEndColor = MonsoonBlue,
                    lipColor = MonsoonBlueDark,
                    cornerRadius = 12.dp,
                    depth = 3.dp,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.Directions,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Route • దారి", color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun RouteDetailCard(
    route: MapsRouteResult,
    onOpenRoute: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MonsoonBlueContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.2.dp, MonsoonBlue.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${route.originLabel} → ${route.destinationLabel}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = OnMonsoonBlueContainer
                    )
                    Text(
                        text = route.summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnMonsoonBlueContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // Distance & ETA 3D Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Straighten, contentDescription = null, tint = MonsoonBlueDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Distance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${route.distanceKm} km", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = MonsoonBlueDark)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = CoralDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Est. Drive", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${route.durationMinutes} min", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = CoralDark)
                        }
                    }
                }
            }

            if (route.steps.isNotEmpty()) {
                HorizontalDivider(color = MonsoonBlue.copy(alpha = 0.25f))
                Text(
                    text = "Turn-by-Turn Directions • దారి సూచనలు",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = OnMonsoonBlueContainer
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    route.steps.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = MonsoonBlueDark,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.instruction,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${step.distanceText} • ${step.durationText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Button3D(
                onClick = onOpenRoute,
                topColor = HarvestGoldBright,
                gradientEndColor = CoralAccent,
                lipColor = CoralDark,
                cornerRadius = 14.dp,
                depth = 4.dp,
                height = 48.dp,
                testTag = "maps_start_google_navigation_button",
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Start Navigation in Google Maps • మ్యాప్‌లో తెరవండి",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
