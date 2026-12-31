package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ListingEntity
import com.example.data.model.FarmerProfile
import com.example.data.model.MachineGroup
import com.example.data.model.ServiceCategory
import com.example.ui.BookingUiState
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.IntentUtils
import com.example.ui.components.colorTheme
import com.example.ui.components.icon
import com.example.ui.components.rememberAutoDetectLocationAction
import com.example.ui.voice.AudioGuideButton
import com.example.ui.voice.TeluguVoiceMatcher
import com.example.ui.voice.VoiceMicIconButton
import com.example.ui.voice.rememberTeluguAudioGuide
import com.example.ui.voice.rememberTeluguVoiceInput
import android.widget.Toast
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.HarvestGoldSoft
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintRim
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueSoft
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WhatsAppGreen

@Composable
fun BookingScreen(
    state: BookingUiState,
    farmerProfile: FarmerProfile,
    listings: List<ListingEntity>,
    isFetchingLocation: Boolean = false,
    isLiveGpsActive: Boolean = false,
    liveLocationLabel: String? = null,
    onUseLiveLocation: () -> Unit = {},
    onAutoDetectPlace: ((String, String) -> Unit) -> Unit = {},
    onSelectCategory: (ServiceCategory) -> Unit,
    onVillageQueryChange: (String) -> Unit,
    onBookNowClick: (ListingEntity) -> Unit,
    onAddOwnerClick: () -> Unit,
    onDeleteUserListing: (Long) -> Unit,
    onDismissOwnerBanner: () -> Unit,
    onDismissBookingForm: () -> Unit,
    onSubmitBooking: (ListingEntity, String, String, String, String, Int) -> Unit,
    onDismissAddOwnerSheet: () -> Unit,
    onSubmitOwnerListing: (
        ServiceCategory, String, String, String, String, String, String, Int, String, String, Boolean
    ) -> Unit,
    onDismissSuccessDialog: () -> Unit,
    onViewMyBookings: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)
    val context = LocalContext.current
    val (audioGuide, speakingId) = rememberTeluguAudioGuide()

    val requestLiveLocation = rememberAutoDetectLocationAction(onUseLiveLocation)

    val (startVoiceSearch, isListeningVoice, voiceStatusText) = rememberTeluguVoiceInput(
        onResult = { spoken ->
            val matchedCat = TeluguVoiceMatcher.matchServiceCategory(spoken)
            val matchedVillage = TeluguVoiceMatcher.matchVillageQuery(spoken)
            if (matchedCat != null) {
                onSelectCategory(matchedCat)
                // If user only said the service name (e.g. "tractor"), don't filter village by it
                val onlyService = spoken.trim().split(" ").size <= 2 &&
                    !com.example.data.model.ApVillages.list.any {
                        spoken.lowercase().contains(it.nameEn.lowercase()) || spoken.contains(it.nameTe)
                    }
                if (!onlyService) {
                    onVillageQueryChange(matchedVillage)
                }
                val confirm = "${matchedCat.labelTe} చూపిస్తున్నాము."
                audioGuide.speak("voice_cat", confirm)
                Toast.makeText(context, "Voice: $spoken → ${matchedCat.labelEn}", Toast.LENGTH_SHORT).show()
            } else {
                onVillageQueryChange(matchedVillage)
                audioGuide.speak("voice_village", "$matchedVillage లో సేవలు వెతుకుతున్నాము.")
                Toast.makeText(context, "Searching village: $matchedVillage", Toast.LENGTH_SHORT).show()
            }
        }
    )

    var selectedGroup by remember { mutableStateOf(MachineGroup.ALL) }
    var showAllMachinesSheet by remember { mutableStateOf(false) }

    val visibleCategories = remember(selectedGroup) {
        if (selectedGroup == MachineGroup.ALL) {
            ServiceCategory.entries
        } else {
            ServiceCategory.entries.filter { it.group == selectedGroup }
        }
    }
    val categoryRowState = rememberLazyListState()
    val groupRowState = rememberLazyListState()

    LaunchedEffect(state.selectedCategory, visibleCategories) {
        val index = visibleCategories.indexOf(state.selectedCategory)
        if (index >= 0) {
            categoryRowState.animateScrollToItem(index)
        }
    }

    val bookingGuideSpeech = "బుకింగ్ స్క్రీన్ కు స్వాగతం. అన్ని ${ServiceCategory.entries.size} వ్యవసాయ యంత్రాలు ఇక్కడ ఉన్నాయి. ట్రాక్టర్, 5 మడకలు, 9 మడకలు, రోటవేటర్, JCB లోడర్, హార్వెస్టర్, వరి కోత యంత్రం, వరి గడ్డి రోల్ యంత్రం, రీపర్ బైండర్, చెరకు హార్వెస్టర్, మొక్కజొన్న హార్వెస్టర్, వేరుశనగ తవ్వే యంత్రం, నూర్పిడి యంత్రం, గడ్డి బేలర్, ట్రాలీ, నీటి ట్యాంకర్ లేదా కూలీలు అని మైక్ నొక్కి చెప్పండి."

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color(0xFFFFF3E0), Color(0xFFF2FBF6), Color(0xFFEFF6FF))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Booking",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "ట్రాక్టర్ / యంత్రాలు / కూలీల బుకింగ్",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    AudioGuideButton(
                        isSpeaking = speakingId == "booking_guide",
                        labelIdle = "తెలుగులో వినండి • Listen Guide",
                        labelSpeaking = "ఆపండి • Stop Audio",
                        testTag = "booking_audio_guide_button",
                        onClick = {
                            if (speakingId == "booking_guide") {
                                audioGuide.stop()
                            } else {
                                audioGuide.speak("booking_guide", bookingGuideSpeech)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Live GPS Nearest-First Distance Trigger
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("booking_live_gps_button")
                            .clickable(onClick = requestLiveLocation),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isLiveGpsActive) LeafMintContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isLiveGpsActive) PaddyGreen else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isFetchingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = PaddyGreen,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Use live location",
                                    tint = PaddyGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isLiveGpsActive && !liveLocationLabel.isNullOrBlank()) {
                                    "Auto-Detected: $liveLocationLabel • Nearest First"
                                } else {
                                    "Auto-Detect Location • నా దగ్గరలో ఉన్నవి"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isLiveGpsActive) OnLeafMint else PaddyGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Prominent Add My Tractor / Labour button for Owners
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("add_owner_listing_button")
                            .clickable(onClick = onAddOwnerClick),
                        shape = RoundedCornerShape(16.dp),
                        color = LeafMintSoft,
                        border = BorderStroke(1.2.dp, PaddyGreen.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircleOutline,
                                contentDescription = "Add owner listing",
                                tint = PaddyGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Add My Machine / Labour • నా యంత్రం / కూలీలు",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PaddyGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Owner Added Confirmation Banner
            item {
                AnimatedVisibility(visible = state.ownerAddedBannerMessage != null) {
                    state.ownerAddedBannerMessage?.let { message ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = LeafMintContainer,
                            border = BorderStroke(1.dp, PaddyGreen.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = PaddyGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = OnLeafMint,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onDismissOwnerBanner) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss message",
                                        tint = OnLeafMint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Search by village name with Telugu Voice Mic
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = state.villageQuery,
                        onValueChange = onVillageQueryChange,
                        placeholder = {
                            Text(
                                text = if (isListeningVoice) {
                                    voiceStatusText.ifBlank { "వింటున్నాను... గ్రామం చెప్పండి" }
                                } else {
                                    "Search or speak village • గ్రామం పేరు"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguFontFamily),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search village",
                                tint = PaddyGreen
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (state.villageQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onVillageQueryChange("") },
                                        modifier = Modifier.testTag("clear_village_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search"
                                        )
                                    }
                                }
                                VoiceMicIconButton(
                                    isListening = isListeningVoice,
                                    testTag = "booking_voice_search_button",
                                    contentDescription = "Voice search village or service in Telugu",
                                    onClick = startVoiceSearch
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = PaddyGreen,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("village_search_input")
                    )
                    if (isListeningVoice) {
                        Text(
                            text = "🎙️ ${voiceStatusText.ifBlank { "వింటున్నాను... తిరుపతి, చంద్రగిరి, ట్రాక్టర్ అని చెప్పండి" }}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = WarningCrimson,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            // Colorful Harvest-Themed Machine Stage Group Filters + All Machines Picker
            item {
                val optionsBackdrop = Brush.linearGradient(
                    colors = listOf(
                        LeafMintSoft,
                        MonsoonBlueSoft,
                        HarvestGoldSoft
                    )
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.25.dp, LeafMintRim)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(optionsBackdrop)
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Agri Machines (${ServiceCategory.entries.size}) • యంత్రాలు",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .testTag("open_all_machines_sheet_button")
                                    .clickable { showAllMachinesSheet = true },
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(MonsoonBlue, PaddyGreen)
                                            )
                                        )
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = "Browse all agricultural machines",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "All ${ServiceCategory.entries.size} • అన్నీ",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = TeluguFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Colorful Farm Stage Filter Pills (LazyRow for smooth scrolling)
                        LazyRow(
                            state = groupRowState,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(MachineGroup.entries, key = { it.key }) { group ->
                                val isSelected = selectedGroup == group
                                val groupTheme = group.colorTheme()
                                val pillShape = RoundedCornerShape(14.dp)
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(pillShape)
                                        .testTag("machine_group_${group.key.lowercase()}")
                                        .clickable {
                                            selectedGroup = group
                                            val groupCats = if (group == MachineGroup.ALL) {
                                                ServiceCategory.entries
                                            } else {
                                                ServiceCategory.entries.filter { it.group == group }
                                            }
                                            if (state.selectedCategory !in groupCats && groupCats.isNotEmpty()) {
                                                onSelectCategory(groupCats.first())
                                            }
                                        },
                                    shape = pillShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        width = if (isSelected) 0.dp else 1.25.dp,
                                        color = if (isSelected) Color.Transparent else groupTheme.rimColor
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (isSelected) {
                                                    Brush.linearGradient(
                                                        listOf(groupTheme.gradientStart, groupTheme.gradientEnd)
                                                    )
                                                } else {
                                                    Brush.linearGradient(
                                                        listOf(groupTheme.softBg, groupTheme.containerBg)
                                                    )
                                                }
                                            )
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${group.labelEn} • ${group.labelTe}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = TeluguFontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (isSelected) Color.White else groupTheme.onContainer,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Colorful Scrollable Machine / Service Category Tabs (LazyRow with auto-scroll)
                        LazyRow(
                            state = categoryRowState,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visibleCategories, key = { it.key }) { cat ->
                                val isSelected = state.selectedCategory == cat
                                val catTheme = cat.colorTheme()
                                val tabShape = RoundedCornerShape(50)
                                Surface(
                                    modifier = Modifier
                                        .height(52.dp)
                                        .clip(tabShape)
                                        .testTag("booking_tab_${cat.key.lowercase()}")
                                        .clickable { onSelectCategory(cat) },
                                    shape = tabShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        width = if (isSelected) 0.dp else 1.25.dp,
                                        color = if (isSelected) Color.Transparent else catTheme.rimColor
                                    ),
                                    shadowElevation = if (isSelected) 3.dp else 0.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .background(
                                                if (isSelected) {
                                                    Brush.horizontalGradient(
                                                        listOf(catTheme.gradientStart, catTheme.gradientEnd)
                                                    )
                                                } else {
                                                    Brush.linearGradient(
                                                        listOf(Color.White, catTheme.containerBg)
                                                    )
                                                }
                                            )
                                            .padding(start = 8.dp, end = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(
                                                    if (isSelected) {
                                                        Brush.linearGradient(listOf(Color.White, Color.White))
                                                    } else {
                                                        Brush.linearGradient(
                                                            listOf(catTheme.gradientStart, catTheme.gradientEnd)
                                                        )
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = cat.icon(),
                                                contentDescription = null,
                                                tint = if (isSelected) catTheme.gradientEnd else Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${cat.labelEn} • ${cat.labelTe}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = TeluguFontFamily,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = if (isSelected) Color.White else catTheme.onContainer,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Results count
            item {
                Text(
                    text = "${listings.size} ${state.selectedCategory.labelEn} (${state.selectedCategory.labelTe}) option(s) found",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = TeluguFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Empty search result state
            if (listings.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = PaddyGreen,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No ${state.selectedCategory.labelEn} found in \"${state.villageQuery}\"",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Try another village name or clear search.\nవేరే గ్రామం పేరు వెతకండి.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { onVillageQueryChange("") },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Show All Villages")
                            }
                        }
                    }
                }
            } else {
                items(listings, key = { it.id }) { item ->
                    ListingCard(
                        listing = item,
                        onCall = { IntentUtils.dialPhone(context, item.phone) },
                        onCallDriver = {
                            IntentUtils.dialPhone(
                                context,
                                item.driverPhone.ifBlank { item.phone }
                            )
                        },
                        onWhatsApp = {
                            IntentUtils.openWhatsApp(
                                context,
                                item.driverPhone.ifBlank { item.phone },
                                "Namaskaram ${item.driverName.ifBlank { item.ownerName }}, I saw your ${item.titleEn} (₹${item.priceAmount}/${item.priceUnit}) on Raithu Seva app. Is it available?"
                            )
                        },
                        onBookNow = { onBookNowClick(item) },
                        onDeleteOwn = { onDeleteUserListing(item.id) }
                    )
                }
            }
        }
    }

    // Book Now Bottom Sheet
    state.selectedListingForBooking?.let { listing ->
        BookNowBottomSheet(
            listing = listing,
            farmerProfile = farmerProfile,
            isFetchingLocation = isFetchingLocation,
            onAutoDetectPlace = onAutoDetectPlace,
            onDismiss = onDismissBookingForm,
            onConfirm = { name, phone, village, date, acres ->
                onSubmitBooking(listing, name, phone, village, date, acres)
            }
        )
    }

    // Booking Success Dialog
    state.lastBookingSuccess?.let { booking ->
        BookingSuccessDialog(
            booking = booking,
            onDismiss = onDismissSuccessDialog,
            onViewMyBookings = onViewMyBookings
        )
    }

    // Add Owner Machine / Tractor / Labour Sheet
    if (state.showAddOwnerSheet) {
        AddOwnerListingSheet(
            isFetchingLocation = isFetchingLocation,
            onAutoDetectPlace = onAutoDetectPlace,
            onDismiss = onDismissAddOwnerSheet,
            onSubmit = onSubmitOwnerListing
        )
    }

    // Browse All Agricultural Machines Modal Sheet
    if (showAllMachinesSheet) {
        AllMachinesPickerSheet(
            selectedCategory = state.selectedCategory,
            onDismiss = { showAllMachinesSheet = false },
            onSelectMachine = { chosen ->
                selectedGroup = chosen.group
                onSelectCategory(chosen)
                showAllMachinesSheet = false
            }
        )
    }
}

private sealed interface MachinePickerItem {
    val stableKey: String

    data class Header(val group: MachineGroup, val count: Int) : MachinePickerItem {
        override val stableKey: String = "hdr_${group.key}"
    }

    data class RowPair(
        val groupKey: String,
        val rowIndex: Int,
        val first: ServiceCategory,
        val second: ServiceCategory?
    ) : MachinePickerItem {
        override val stableKey: String = "row_${groupKey}_$rowIndex"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllMachinesPickerSheet(
    selectedCategory: ServiceCategory,
    onDismiss: () -> Unit,
    onSelectMachine: (ServiceCategory) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val stageRowState = rememberLazyListState()
    val allGroups = remember { MachineGroup.entries.filter { it != MachineGroup.ALL } }
    var activeGroup by remember { mutableStateOf(MachineGroup.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val pickerItems by remember {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            val targetGroups = if (activeGroup == MachineGroup.ALL) allGroups else listOf(activeGroup)
            buildList {
                targetGroups.forEach { group ->
                    val machines = ServiceCategory.entries.filter { cat ->
                        cat.group == group && (
                            q.isEmpty() ||
                                cat.labelEn.lowercase().contains(q) ||
                                cat.labelTe.lowercase().contains(q) ||
                                group.labelEn.lowercase().contains(q) ||
                                group.labelTe.lowercase().contains(q)
                            )
                    }
                    if (machines.isNotEmpty()) {
                        add(MachinePickerItem.Header(group = group, count = machines.size))
                        machines.chunked(2).forEachIndexed { idx, pair ->
                            add(
                                MachinePickerItem.RowPair(
                                    groupKey = group.key,
                                    rowIndex = idx,
                                    first = pair[0],
                                    second = pair.getOrNull(1)
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(activeGroup, searchQuery) {
        if (pickerItems.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LeafMintSoft,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LeafMintSoft,
                            MonsoonBlueSoft,
                            HarvestGoldSoft
                        )
                    )
                )
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Pinned header + search + stage filter bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "All Agricultural Machines (${ServiceCategory.entries.size})",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "అన్ని వ్యవసాయ యంత్రాలు సులువుగా స్క్రోల్ చేసి ఎంచుకోండి",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close all machines picker"
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search machine • యంత్రం వెతకండి",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguFontFamily),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search agricultural machines",
                            tint = PaddyGreen
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear machine search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                        focusedBorderColor = PaddyGreen,
                        unfocusedBorderColor = LeafMintRim
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("all_machines_search_input")
                )

                LazyRow(
                    state = stageRowState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MachineGroup.entries, key = { it.key }) { group ->
                        val isSelected = activeGroup == group
                        val groupTheme = group.colorTheme()
                        val count = if (group == MachineGroup.ALL) {
                            ServiceCategory.entries.size
                        } else {
                            ServiceCategory.entries.count { it.group == group }
                        }
                        val pillShape = RoundedCornerShape(50)
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(pillShape)
                                .testTag("picker_group_${group.key.lowercase()}")
                                .clickable { activeGroup = group },
                            shape = pillShape,
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = if (isSelected) 0.dp else 1.25.dp,
                                color = if (isSelected) Color.Transparent else groupTheme.rimColor
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isSelected) {
                                            Brush.horizontalGradient(
                                                listOf(groupTheme.gradientStart, groupTheme.gradientEnd)
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                listOf(Color.White, groupTheme.containerBg)
                                            )
                                        }
                                    )
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${group.labelEn} ($count)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isSelected) Color.White else groupTheme.onContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Flattened, keyed, recycled LazyColumn for silky-smooth scrolling of all 28 machines
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("all_machines_lazy_list"),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pickerItems.isEmpty()) {
                    item(key = "empty_machines") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = PaddyGreen,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No matching machines found",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "వేరే యంత్రం పేరు వెతకండి.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = pickerItems,
                        key = { it.stableKey },
                        contentType = { item ->
                            when (item) {
                                is MachinePickerItem.Header -> "header"
                                is MachinePickerItem.RowPair -> "pair"
                            }
                        }
                    ) { item ->
                        when (item) {
                            is MachinePickerItem.Header -> {
                                val groupTheme = item.group.colorTheme()
                                Surface(
                                    modifier = Modifier.padding(top = 8.dp),
                                    shape = RoundedCornerShape(50),
                                    color = groupTheme.containerBg,
                                    border = BorderStroke(1.dp, groupTheme.rimColor)
                                ) {
                                    Text(
                                        text = "${item.group.labelEn} • ${item.group.labelTe} (${item.count})",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = TeluguFontFamily,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = groupTheme.onContainer,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            is MachinePickerItem.RowPair -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MachinePickerCard(
                                        category = item.first,
                                        isSelected = item.first == selectedCategory,
                                        onClick = { onSelectMachine(item.first) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (item.second != null) {
                                        MachinePickerCard(
                                            category = item.second,
                                            isSelected = item.second == selectedCategory,
                                            onClick = { onSelectMachine(item.second) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MachinePickerCard(
    category: ServiceCategory,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = category.colorTheme()
    val cardShape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .clip(cardShape)
            .testTag("picker_machine_${category.key.lowercase()}")
            .clickable(onClick = onClick),
        shape = cardShape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.25.dp,
            color = if (isSelected) theme.gradientEnd else theme.rimColor
        ),
        shadowElevation = if (isSelected) 4.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isSelected) {
                        Brush.linearGradient(
                            colors = listOf(theme.gradientStart, theme.gradientEnd)
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(theme.softBg, theme.containerBg)
                        )
                    }
                )
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (isSelected) {
                            Brush.linearGradient(listOf(Color.White, Color.White))
                        } else {
                            Brush.linearGradient(
                                listOf(theme.gradientStart, theme.gradientEnd)
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon(),
                    contentDescription = category.labelEn,
                    tint = if (isSelected) theme.gradientEnd else Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.labelEn,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 19.sp
                    ),
                    color = if (isSelected) Color.White else theme.onContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${category.labelTe} • /${category.defaultPriceUnit}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp
                    ),
                    color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ListingCard(
    listing: ListingEntity,
    onCall: () -> Unit,
    onCallDriver: () -> Unit,
    onWhatsApp: () -> Unit,
    onBookNow: () -> Unit,
    onDeleteOwn: () -> Unit
) {
    val category = ServiceCategory.fromKey(listing.category)
    val catTheme = category.colorTheme()
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("listing_card_${listing.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (listing.isUserAdded) 1.5.dp else 1.25.dp,
            color = if (listing.isUserAdded) PaddyGreen else catTheme.rimColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(catTheme.softBg.copy(alpha = 0.72f), Color.White)
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Category Icon + Title + Availability Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(catTheme.gradientStart, catTheme.gradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon(),
                        contentDescription = category.labelEn,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = listing.titleEn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = listing.titleTe,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Owner: ${listing.ownerName}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PaddyGreen
                    )
                }
                if (listing.isUserAdded) {
                    IconButton(
                        onClick = onDeleteOwn,
                        modifier = Modifier.testTag("delete_owner_listing_${listing.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete my listing",
                            tint = WarningCrimson
                        )
                    }
                }
            }

            // Village, Distance, Rating, Availability Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("listing_directions_${listing.id}")
                        .clickable {
                            IntentUtils.openGoogleMapsDirections(
                                context,
                                "${listing.village}, ${listing.district}, Andhra Pradesh"
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Open Google Maps directions",
                        tint = PaddyGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${listing.village} • ${listing.distanceKm} km • Route",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = PaddyGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AvailabilityBadge(availableToday = listing.availableToday)
            }

            // Price & Rating Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LeafMintSoft,
                    border = BorderStroke(1.dp, LeafMintContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "₹${listing.priceAmount}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp
                            ),
                            color = PaddyGreen
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "/ ${listing.priceUnit}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = OnLeafMint,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = HarvestGoldContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Rating",
                            tint = HarvestGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${listing.rating} (${listing.reviewCount})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = OnHarvestGoldContainer
                        )
                    }
                }
            }

            // Direct Driver Contact Box
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("driver_contact_row_${listing.id}")
                    .clickable(onClick = onCallDriver),
                shape = RoundedCornerShape(12.dp),
                color = LeafMintSoft,
                border = BorderStroke(1.dp, LeafMintContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Driver • డ్రైవర్: ${listing.driverName.ifBlank { listing.ownerName }}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnLeafMint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "📞 ${listing.driverPhone.ifBlank { listing.phone }} • 📍 ${listing.distanceKm} km away (${if (listing.distanceKm <= 4.0) "దగ్గరలో" else "దూరం"})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PaddyGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PaddyGreen
                    ) {
                        Text(
                            text = "Call Driver",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (listing.isUserAdded) {
                Text(
                    text = "Your Listing • మీరు చేర్చిన సేవ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PaddyGreen
                )
            } else {
                Text(
                    text = listing.experienceNote,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Buttons: Call, WhatsApp, Book Now
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("call_button_${listing.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, PaddyGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call owner",
                        tint = PaddyGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call", fontWeight = FontWeight.Bold, color = PaddyGreen, maxLines = 1)
                }

                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("whatsapp_button_${listing.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "WhatsApp owner",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold, maxLines = 1)
                }

                Button(
                    onClick = onBookNow,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("book_now_button_${listing.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = "Book Now",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
