package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.ListingEntity
import com.example.data.model.ApVillages
import com.example.data.model.FarmerProfile
import com.example.data.model.MachineGroup
import com.example.data.model.ServiceCategory
import com.example.ui.components.colorTheme
import com.example.ui.components.icon
import com.example.ui.components.rememberAutoDetectLocationAction
import com.example.ui.theme.HarvestGoldSoft
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintRim
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.MonsoonBlueSoft
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun formatDateMillis(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookNowBottomSheet(
    listing: ListingEntity,
    farmerProfile: FarmerProfile,
    isFetchingLocation: Boolean = false,
    onAutoDetectPlace: ((String, String) -> Unit) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (farmerName: String, farmerPhone: String, village: String, date: String, acres: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val todayLabel = remember { formatDateMillis(System.currentTimeMillis()) }
    val tomorrowLabel = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        formatDateMillis(cal.timeInMillis)
    }

    var name by remember { mutableStateOf(farmerProfile.fullName) }
    var phone by remember { mutableStateOf(farmerProfile.mobileNumber) }
    var village by remember {
        mutableStateOf(
            ApVillages.sanitizeVillageOrDefault(
                farmerProfile.village,
                "Tirupati, Andhra Pradesh"
            )
        )
    }
    var dateText by remember { mutableStateOf(todayLabel) }
    var acres by remember { mutableIntStateOf(2) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val autoDetectVillage = rememberAutoDetectLocationAction {
        onAutoDetectPlace { place, _ ->
            village = place
            validationError = null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Book Now • బుక్ చేయండి",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${listing.titleEn} • ₹${listing.priceAmount}/${listing.priceUnit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaddyGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Driver: ${listing.driverName.ifBlank { listing.ownerName }} • 📍 ${listing.distanceKm} km away • 📞 ${listing.driverPhone.ifBlank { listing.phone }}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_booking_sheet_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; validationError = null },
                label = { Text("Your Name • మీ పేరు") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { value ->
                    phone = value.filter { it.isDigit() }.take(10)
                    validationError = null
                },
                label = { Text("Mobile Number • ఫోన్ నంబర్") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_phone_input")
            )

            OutlinedTextField(
                value = village,
                onValueChange = { village = it; validationError = null },
                label = { Text("Village • గ్రామం") },
                trailingIcon = {
                    IconButton(
                        onClick = autoDetectVillage,
                        modifier = Modifier.testTag("booking_auto_detect_location_button")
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
                                contentDescription = "Auto-detect village",
                                tint = PaddyGreen
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_village_input")
            )

            // Date selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select Date • తేదీ ఎంచుకోండి",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = TeluguFontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickDateChip(
                        label = "Today",
                        selected = dateText == todayLabel,
                        onClick = { dateText = todayLabel },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDateChip(
                        label = "Tomorrow",
                        selected = dateText == tomorrowLabel,
                        onClick = { dateText = tomorrowLabel },
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("booking_pick_date_button")
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = LeafMintSoft,
                        border = BorderStroke(1.dp, PaddyGreen.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Pick date",
                                tint = PaddyGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Other",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PaddyGreen
                            )
                        }
                    }
                }
                Text(
                    text = "Selected: $dateText",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = PaddyGreen
                )
            }

            // Acres Stepper (48.dp touch targets!)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = LeafMintSoft,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Acres • ఎకరాలు",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = OnLeafMint
                        )
                        Text(
                            text = "Farm size for booking",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (acres > 1) acres -= 1 },
                            modifier = Modifier.testTag("acres_minus_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease acres",
                                    tint = PaddyGreen
                                )
                            }
                        }
                        Text(
                            text = "$acres",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = OnLeafMint,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        IconButton(
                            onClick = { if (acres < 50) acres += 1 },
                            modifier = Modifier.testTag("acres_plus_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(PaddyGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase acres",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = WarningCrimson
                )
            }

            Button(
                onClick = {
                    when {
                        name.isBlank() -> validationError = "Please enter your name • దయచేసి మీ పేరు రాయండి"
                        phone.length < 10 -> validationError = "Enter 10-digit phone number • 10 అంకెల నంబర్ రాయండి"
                        village.isBlank() -> validationError = "Please enter village name • గ్రామం పేరు రాయండి"
                        else -> onConfirm(name, phone, village, dateText, acres)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_booking_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen)
            ) {
                Text(
                    text = "Confirm Booking • బుకింగ్ నిర్ధారించండి",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dateText = formatDateMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun QuickDateChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) LeafMintContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) PaddyGreen else MaterialTheme.colorScheme.outline
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) OnLeafMint else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun BookingSuccessDialog(
    booking: BookingEntity,
    onDismiss: () -> Unit,
    onViewMyBookings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(LeafMintContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Booking Confirmed",
                    tint = PaddyGreen,
                    modifier = Modifier.size(38.dp)
                )
            }
        },
        title = {
            Text(
                text = "Booking Successful!\nబుకింగ్ విజయవంతమైంది!",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                color = PaddyGreen
            )
        },
        text = {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LeafMintSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = booking.serviceTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Owner: ${booking.providerName} (${booking.providerPhone})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Driver: ${booking.driverName.ifBlank { booking.providerName }} • 📞 ${booking.driverPhone.ifBlank { booking.providerPhone }}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = PaddyGreen
                    )
                    if (booking.driverDistanceKm > 0.0) {
                        Text(
                            text = "Driver Distance • డ్రైవర్ దూరం: ${booking.driverDistanceKm} km away",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = OnLeafMint
                        )
                    }
                    Text(
                        text = "Farmer: ${booking.farmerName} (${booking.farmerPhone})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Village: ${booking.village} • ${booking.acres} acre(s)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Date: ${booking.bookingDate} • Rate: ${booking.priceLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PaddyGreen
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onViewMyBookings,
                modifier = Modifier.testTag("success_view_my_bookings_button"),
                colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("My Bookings • నా బుకింగ్‌లు", fontFamily = TeluguFontFamily)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Done")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOwnerListingSheet(
    isFetchingLocation: Boolean = false,
    onAutoDetectPlace: ((String, String) -> Unit) -> Unit = {},
    onDismiss: () -> Unit,
    onSubmit: (
        category: ServiceCategory,
        ownerName: String,
        driverName: String,
        driverPhone: String,
        title: String,
        village: String,
        district: String,
        priceAmount: Int,
        priceUnit: String,
        phone: String,
        availableToday: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeGroup by remember { mutableStateOf(MachineGroup.ALL) }
    var category by remember { mutableStateOf(ServiceCategory.TRACTOR) }
    val stageRowState = rememberLazyListState()
    val categoryRowState = rememberLazyListState()
    val visibleCategories = remember(activeGroup) {
        if (activeGroup == MachineGroup.ALL) {
            ServiceCategory.entries
        } else {
            ServiceCategory.entries.filter { it.group == activeGroup }
        }
    }
    LaunchedEffect(activeGroup) {
        val groupIdx = MachineGroup.entries.indexOf(activeGroup)
        if (groupIdx >= 0) {
            stageRowState.animateScrollToItem(groupIdx)
        }
        val catIdx = visibleCategories.indexOf(category)
        if (catIdx >= 0) {
            categoryRowState.animateScrollToItem(catIdx)
        } else if (visibleCategories.isNotEmpty()) {
            categoryRowState.scrollToItem(0)
        }
    }
    var ownerName by remember { mutableStateOf("") }
    var driverName by remember { mutableStateOf("") }
    var driverPhone by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("Tirupati") }
    var district by remember { mutableStateOf("Tirupati, Andhra Pradesh") }
    var priceText by remember { mutableStateOf("") }
    var priceUnit by remember { mutableStateOf("hour") }
    var availableToday by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val autoDetectOwnerPlace = rememberAutoDetectLocationAction {
        onAutoDetectPlace { detectedVillage, detectedDistrict ->
            village = detectedVillage
            district = detectedDistrict
            errorMsg = null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Add My Machine / Labour",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "నా యంత్రం / ట్రాక్టర్ / కూలీల వివరాలు చేర్చండి",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Colorful stage filter + smoothly scrollable machine selector for all 28 agricultural machines
            val selectedTheme = category.colorTheme()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.25.dp, LeafMintRim)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(LeafMintSoft, MonsoonBlueSoft, HarvestGoldSoft)
                            )
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Machine / Service (${ServiceCategory.entries.size}) • యంత్రం రకం",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Colorful active selection summary badge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, selectedTheme.gradientEnd.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(selectedTheme.gradientStart, selectedTheme.gradientEnd)
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon(),
                                    contentDescription = category.labelEn,
                                    tint = selectedTheme.gradientEnd,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Selected: ${category.labelEn}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${category.labelTe} • స్క్రోల్ చేసి మార్చవచ్చు",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Colorful farm stage filter pills
                    LazyRow(
                        state = stageRowState,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MachineGroup.entries, key = { it.key }) { group ->
                            val isGroupSelected = activeGroup == group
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
                                    .testTag("owner_group_${group.key.lowercase()}")
                                    .clickable { activeGroup = group },
                                shape = pillShape,
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = if (isGroupSelected) 0.dp else 1.25.dp,
                                    color = if (isGroupSelected) Color.Transparent else groupTheme.rimColor
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isGroupSelected) {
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
                                        color = if (isGroupSelected) Color.White else groupTheme.onContainer,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Colorful scrollable machine cards
                    LazyRow(
                        state = categoryRowState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_category_lazy_row"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleCategories, key = { it.key }) { cat ->
                            val selected = cat == category
                            val catTheme = cat.colorTheme()
                            val cardShape = RoundedCornerShape(14.dp)
                            Surface(
                                modifier = Modifier
                                    .widthIn(min = 152.dp, max = 186.dp)
                                    .heightIn(min = 74.dp)
                                    .clip(cardShape)
                                    .testTag("owner_cat_${cat.key.lowercase()}")
                                    .clickable {
                                        category = cat
                                        priceUnit = cat.defaultPriceUnit
                                    },
                                shape = cardShape,
                                color = Color.Transparent,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.25.dp,
                                    color = if (selected) catTheme.gradientEnd else catTheme.rimColor
                                ),
                                shadowElevation = if (selected) 3.dp else 1.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (selected) {
                                                Brush.linearGradient(
                                                    listOf(catTheme.gradientStart, catTheme.gradientEnd)
                                                )
                                            } else {
                                                Brush.linearGradient(
                                                    listOf(catTheme.softBg, catTheme.containerBg)
                                                )
                                            }
                                        )
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (selected) {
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
                                            contentDescription = cat.labelEn,
                                            tint = if (selected) catTheme.gradientEnd else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = cat.labelEn,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (selected) Color.White else catTheme.onContainer,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = cat.labelTe,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                                            color = if (selected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it; errorMsg = null },
                label = { Text("Owner / Leader Name • యజమాని పేరు") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_name_input")
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text("Machine / Team Name • యంత్రం / బృందం పేరు") },
                placeholder = { Text("e.g., Mahindra 575 DI Tractor") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_title_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); errorMsg = null },
                label = { Text("Owner Phone Number • యజమాని ఫోన్") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_phone_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = driverName,
                    onValueChange = { driverName = it },
                    label = { Text("Driver Name • డ్రైవర్ పేరు") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("owner_driver_name_input")
                )
                OutlinedTextField(
                    value = driverPhone,
                    onValueChange = { driverPhone = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("Driver Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("owner_driver_phone_input")
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("owner_auto_detect_location_button")
                    .clickable(onClick = autoDetectOwnerPlace),
                shape = RoundedCornerShape(12.dp),
                color = LeafMintSoft,
                border = BorderStroke(1.dp, PaddyGreen.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isFetchingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = PaddyGreen,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Auto-detect village and district",
                            tint = PaddyGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Auto-Detect Village & District • నా లొకేషన్",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PaddyGreen
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it; errorMsg = null },
                    label = { Text("Village • గ్రామం") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("owner_village_input")
                )
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("District • జిల్లా") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() }.take(5); errorMsg = null },
                    label = { Text("Price (₹) • ధర") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("owner_price_input")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("hour", "acre", "day").forEach { unit ->
                        val selected = priceUnit == unit
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { priceUnit = unit },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) PaddyGreen else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (selected) PaddyGreen else MaterialTheme.colorScheme.outline)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "/$unit",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Available Today • నేడు అందుబాటులో ఉంది",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Medium
                    )
                )
                Switch(
                    checked = availableToday,
                    onCheckedChange = { availableToday = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = PaddyGreen)
                )
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = WarningCrimson
                )
            }

            Button(
                onClick = {
                    val price = priceText.toIntOrNull() ?: 0
                    when {
                        ownerName.isBlank() -> errorMsg = "Enter owner name • యజమాని పేరు రాయండి"
                        title.isBlank() -> errorMsg = "Enter machine/team name • యంత్రం పేరు రాయండి"
                        phone.length < 10 -> errorMsg = "Enter 10-digit phone • 10 అంకెల ఫోన్ నంబర్"
                        village.isBlank() -> errorMsg = "Enter village name • గ్రామం పేరు రాయండి"
                        price <= 0 -> errorMsg = "Enter valid price • సరైన ధర రాయండి"
                        else -> onSubmit(
                            category,
                            ownerName,
                            driverName,
                            driverPhone,
                            title,
                            village,
                            district,
                            price,
                            priceUnit,
                            phone,
                            availableToday
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("owner_submit_listing_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen)
            ) {
                Text(
                    text = "Add Listing • సేవను చేర్చండి",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
