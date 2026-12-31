package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BookingEntity
import com.example.data.model.ServiceCategory
import com.example.ui.components.IntentUtils
import com.example.ui.components.icon
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WhatsAppGreen

@Composable
fun MyBookingsScreen(
    bookings: List<BookingEntity>,
    onCancelBooking: (Long) -> Unit,
    onExploreBooking: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackHome)
    val context = LocalContext.current
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color(0xFFEEF2FF), Color(0xFFF2FBF6), Color(0xFFFFFAF0))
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "My Bookings",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = com.example.ui.theme.LotusIndigoDark
                        )
                        Text(
                            text = "నా బుకింగ్‌లు • మీ సేవల జాబితా",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = com.example.ui.theme.LotusIndigo,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${bookings.size} Total",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (bookings.isEmpty()) {
                item {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_empty_bookings)
                    } else {
                        null
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_bookings,
                                contentDescription = "No bookings illustration",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            )
                            Text(
                                text = "No Bookings Yet • బుకింగ్‌లు లేవు",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Book a tractor, harvester, sprayer, or labour team for your farm. All your bookings will stay saved here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "మీ పొలం కోసం ట్రాక్టర్ లేదా కూలీలను బుక్ చేస్తే ఇక్కడ కనిపిస్తాయి.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onExploreBooking,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("empty_bookings_explore_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Agriculture,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Book Tractor / Labour • బుక్ చేయండి",
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                items(bookings, key = { it.id }) { booking ->
                    BookingHistoryCard(
                        booking = booking,
                        onCallProvider = {
                            IntentUtils.dialPhone(
                                context,
                                booking.driverPhone.ifBlank { booking.providerPhone }
                            )
                        },
                        onWhatsAppProvider = {
                            IntentUtils.openWhatsApp(
                                context,
                                booking.driverPhone.ifBlank { booking.providerPhone },
                                "Namaskaram ${booking.driverName.ifBlank { booking.providerName }}, this is ${booking.farmerName} from ${booking.village}. Regarding my booking for ${booking.serviceTitle} on ${booking.bookingDate} (${booking.acres} acres)."
                            )
                        },
                        onCancelClick = { pendingDeleteId = booking.id }
                    )
                }
            }
        }
    }

    pendingDeleteId?.let { idToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = {
                Text(
                    text = "Cancel Booking? • రద్దు చేయాలా?",
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove this booking from My Bookings?\nఈ బుకింగ్‌ను తొలగించాలా?",
                    fontFamily = TeluguFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(idToDelete)
                        pendingDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarningCrimson),
                    modifier = Modifier.testTag("confirm_cancel_booking_button")
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Keep")
                }
            }
        )
    }
}

@Composable
private fun BookingHistoryCard(
    booking: BookingEntity,
    onCallProvider: () -> Unit,
    onWhatsAppProvider: () -> Unit,
    onCancelClick: () -> Unit
) {
    val category = ServiceCategory.fromKey(booking.category)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_booking_card_${booking.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = LeafMintContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = category.icon(),
                            contentDescription = category.labelEn,
                            tint = PaddyGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.serviceTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Owner: ${booking.providerName} • ${booking.priceLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PaddyGreen
                    )
                    Text(
                        text = "Driver: ${booking.driverName.ifBlank { booking.providerName }} • 📞 ${booking.driverPhone.ifBlank { booking.providerPhone }}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = OnLeafMint
                    )
                    if (booking.driverDistanceKm > 0.0) {
                        Text(
                            text = "📍 ${booking.driverDistanceKm} km away • డ్రైవర్ దూరం",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PaddyGreen
                        )
                    }
                }
                IconButton(
                    onClick = onCancelClick,
                    modifier = Modifier.testTag("cancel_booking_icon_${booking.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Cancel booking",
                        tint = WarningCrimson
                    )
                }
            }

            // Status pill
            Surface(
                shape = RoundedCornerShape(50),
                color = LeafMintContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = PaddyGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Confirmed • నిర్ధారించబడింది",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = OnLeafMint
                    )
                }
            }

            // Details Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = LeafMintSoft
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = PaddyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${booking.farmerName} (${booking.farmerPhone})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = PaddyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${booking.village} • ${booking.acres} acre(s) / ఎకరాలు",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = PaddyGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Date: ${booking.bookingDate}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = OnLeafMint
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCallProvider,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, PaddyGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call owner",
                        tint = PaddyGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Driver", fontWeight = FontWeight.Bold, color = PaddyGreen)
                }
                Button(
                    onClick = onWhatsAppProvider,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = "WhatsApp owner",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
