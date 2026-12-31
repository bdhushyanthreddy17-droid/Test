package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmerProfile
import com.example.data.model.SupportTicket
import com.example.ui.components.IntentUtils
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerSupportScreen(
    farmerProfile: FarmerProfile,
    tickets: List<SupportTicket>,
    onSubmitTicket: (category: String, name: String, phone: String, message: String) -> Unit,
    onDeleteTicket: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val categories = remember {
        listOf(
            "Booking Help • బుకింగ్",
            "Driver Contact • డ్రైవర్",
            "Crop Doctor • పంట డాక్టర్",
            "Weather / GPS • వాతావరణం",
            "Add Machine • యంత్రం"
        )
    }

    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var name by remember(farmerProfile) { mutableStateOf(farmerProfile.fullName) }
    var phone by remember(farmerProfile) { mutableStateOf(farmerProfile.mobileNumber) }
    var message by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var ticketSavedBanner by remember { mutableStateOf(false) }

    val faqs = remember {
        listOf(
            Triple(
                "How do I contact the tractor driver directly?",
                "డ్రైవర్‌తో నేరుగా ఎలా మాట్లాడాలి?",
                "Open Booking or My Bookings and tap Call Driver to dial the driver's mobile number directly."
            ),
            Triple(
                "How do I use Telugu voice search?",
                "తెలుగు వాయిస్ సెర్చ్ ఎలా వాడాలి?",
                "Tap the mic icon in Booking search or 'Speak Crop' in Crop Doctor and speak words like Tirupati, Chandragiri, Tractor, Tomato, or Paddy."
            ),
            Triple(
                "Why should I confirm Crop Doctor results?",
                "పంట డాక్టర్ ఫలితం ఎందుకు నిర్ధారించాలి?",
                "Crop Doctor gives sample guidance only. Always confirm with your local Agriculture Officer / RBK before spraying."
            ),
            Triple(
                "How does live GPS weather work?",
                "లైవ్ GPS వాతావరణం ఎలా పనిచేస్తుంది?",
                "Tap the target/GPS icon inside the Home weather card and allow location permission to see temperature and rain alerts near you."
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE0F2FE), Color(0xFFF2FBF6), Color(0xFFEEF2FF))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Colorful 3D Support Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    com.example.ui.theme.MonsoonBlueDark,
                                    com.example.ui.theme.LotusIndigo,
                                    PaddyGreen
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                com.example.ui.components.IconBadge3D(
                                    icon = Icons.Rounded.SupportAgent,
                                    contentDescription = "Customer Support",
                                    colorStart = com.example.ui.theme.HarvestGoldBright,
                                    colorEnd = com.example.ui.theme.CoralAccent,
                                    size = 46.dp,
                                    iconSize = 26.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Customer Support",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    Text(
                                        text = "కస్టమర్ సపోర్ట్ • రైతు సహాయ కేంద్రం",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = TeluguFontFamily,
                                            color = Color(0xFFD9F3E0)
                                        )
                                    )
                                }
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("support_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close support",
                                    tint = Color.White
                                )
                            }
                        }

                        Text(
                            text = "We are here to help with bookings, driver contacts, crop info, and weather alerts.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE7F5EB))
                        )
                    }
                }
            }

            // Quick Call / WhatsApp / Email Buttons
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Instant Help • తక్షణ సహాయం",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { IntentUtils.dialPhone(context, "1551") },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("support_call_kisan_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call 1551", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                IntentUtils.openWhatsApp(
                                    context,
                                    "9848001551",
                                    "Namaskaram Raithu Seva Support, I need help with my farm app booking/crop query."
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("support_whatsapp_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                        ) {
                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { IntentUtils.dialPhone(context, "18004251551") },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("support_tollfree_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, PaddyGreen)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = PaddyGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AP Toll-Free", color = PaddyGreen, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:support@raithuseva.app")
                                    putExtra(Intent.EXTRA_SUBJECT, "Raithu Seva Support Request")
                                }
                                try {
                                    context.startActivity(emailIntent)
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(context, "Email app unavailable", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("support_email_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, PaddyGreen)
                        ) {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = PaddyGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Email Us", color = PaddyGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Callback / Support Request Form
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Submit Request / Callback • సమస్య రాయండి",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                val selected = cat == selectedCategory
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { selectedCategory = cat },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) LeafMintContainer else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) PaddyGreen else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = TeluguFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (selected) OnLeafMint else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; formError = null; ticketSavedBanner = false },
                            label = { Text("Your Name • మీ పేరు") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_name_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it.filter { ch -> ch.isDigit() }.take(10)
                                formError = null
                                ticketSavedBanner = false
                            },
                            label = { Text("Callback Number • ఫోన్ నంబర్") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_phone_input")
                        )

                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it; formError = null; ticketSavedBanner = false },
                            label = { Text("How can we help? • మీ సమస్య రాయండి") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_message_input")
                        )

                        if (formError != null) {
                            Text(
                                text = formError!!,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = WarningCrimson
                            )
                        }

                        if (ticketSavedBanner) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = LeafMintContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PaddyGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Request saved locally! Use Call 1551 or WhatsApp for immediate help.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = OnLeafMint
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                when {
                                    name.isBlank() -> formError = "Enter your name • మీ పేరు రాయండి"
                                    phone.length < 10 -> formError = "Enter 10-digit phone number • 10 అంకెల నంబర్"
                                    message.isBlank() -> formError = "Write your issue • సమస్యను రాయండి"
                                    else -> {
                                        onSubmitTicket(selectedCategory, name.trim(), phone, message.trim())
                                        message = ""
                                        ticketSavedBanner = true
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("support_submit_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen)
                        ) {
                            Text(
                                text = "Save Request • సమర్పించండి",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Saved Tickets
            if (tickets.isNotEmpty()) {
                item {
                    Text(
                        text = "My Requests • నా అభ్యర్థనలు (${tickets.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(tickets, key = { it.id }) { ticket ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HarvestGoldContainer
                                ) {
                                    Text(
                                        text = "${ticket.id} • ${ticket.category}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = TeluguFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = OnHarvestGoldContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteTicket(ticket.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete ticket",
                                        tint = WarningCrimson
                                    )
                                }
                            }
                            Text(
                                text = ticket.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${ticket.farmerName} (${ticket.phone}) • ${ticket.createdAtLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Helpful Bilingual FAQs
            item {
                Text(
                    text = "Common Questions • తరచుగా అడిగే ప్రశ్నలు",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(faqs) { (qEn, qTe, answer) ->
                FaqExpandableCard(
                    questionEn = qEn,
                    questionTe = qTe,
                    answer = answer,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun FaqExpandableCard(
    questionEn: String,
    questionTe: String,
    answer: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        color = if (expanded) LeafMintSoft else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(LeafMintContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("?", fontWeight = FontWeight.ExtraBold, color = PaddyGreen)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = questionEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = questionTe,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = PaddyGreen
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnLeafMint,
                    modifier = Modifier.padding(top = 10.dp, start = 40.dp)
                )
            }
        }
    }
}
