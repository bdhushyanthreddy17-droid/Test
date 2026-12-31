package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ApVillage
import com.example.data.model.ApVillages
import com.example.data.model.LocalWeather
import com.example.data.model.RainAlertLevel
import com.example.data.model.WeatherUiState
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
import kotlin.math.roundToInt

private fun weatherIconForCode(code: Int): ImageVector = when (code) {
    0 -> Icons.Rounded.WbSunny
    1, 2, 3, 45, 48 -> Icons.Rounded.Cloud
    else -> Icons.Rounded.Thunderstorm
}

@Composable
fun LocalWeatherWidget(
    selectedVillage: ApVillage,
    weatherState: WeatherUiState,
    isFetchingLocation: Boolean = false,
    isLiveGpsActive: Boolean = false,
    locationMessage: String? = null,
    onVillageSelected: (ApVillage) -> Unit,
    onManualVillageEntered: (String) -> Unit = {},
    onUseLiveLocation: () -> Unit = {},
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showVillageSheet by remember { mutableStateOf(false) }
    val requestLiveLocation = rememberAutoDetectLocationAction(onUseLiveLocation)

    com.example.ui.components.Card3D(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        rimColor = Color(0xFF93D5FA),
        cornerRadius = 22.dp,
        depth = 5.dp,
        testTag = "home_weather_widget"
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Colorful Monsoon Blue → Emerald Weather Header Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF0E9F57))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Village Picker Trigger
                    Surface(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("weather_village_picker_button")
                            .clickable { showVillageSheet = true },
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Change village",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${selectedVillage.nameEn} • ${selectedVillage.nameTe}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Auto-Detect Live GPS & Refresh Actions
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("weather_live_gps_button")
                                .clickable(onClick = requestLiveLocation),
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isFetchingLocation) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = "Auto-detect live location",
                                        tint = if (isLiveGpsActive) Color(0xFFFFE082) else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isLiveGpsActive) "GPS" else "Auto",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLiveGpsActive) Color(0xFFFFE082) else Color.White
                                    )
                                )
                            }
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("weather_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh weather",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            if (!locationMessage.isNullOrBlank()) {
                Surface(
                    color = LeafMintSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = locationMessage,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = OnLeafMint,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Body depending on state
            when (weatherState) {
                is WeatherUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PaddyGreen,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Loading weather... • వాతావరణం చూస్తున్నాం...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is WeatherUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = weatherState.messageEn,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = weatherState.messageTe,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onRefresh,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("weather_retry_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PaddyGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = PaddyGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry • మళ్లీ ప్రయత్నించండి", fontFamily = TeluguFontFamily, color = PaddyGreen)
                        }
                    }
                }

                is WeatherUiState.Success -> {
                    WeatherSuccessContent(
                        weather = weatherState.weather
                    )
                }
            }
        }
    }

    if (showVillageSheet) {
        VillagePickerSheet(
            selectedVillage = selectedVillage,
            onAutoDetect = {
                showVillageSheet = false
                requestLiveLocation()
            },
            onManualSubmit = { typed ->
                onManualVillageEntered(typed)
                showVillageSheet = false
            },
            onSelect = { village ->
                onVillageSelected(village)
                showVillageSheet = false
            },
            onDismiss = { showVillageSheet = false }
        )
    }
}

@Composable
private fun WeatherSuccessContent(weather: LocalWeather) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Temp + Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LeafMintContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = weatherIconForCode(weather.weatherCode),
                        contentDescription = weather.conditionEn,
                        tint = PaddyGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "${weather.temperatureC.roundToInt()}°C",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${weather.conditionEn} • ${weather.conditionTe}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = PaddyGreen,
                        maxLines = 1
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Andhra Pradesh, India",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnLeafMint
                )
                Text(
                    text = weather.updatedAtLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Humidity, Rain Chance & Wind chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WeatherMetricPill(
                icon = Icons.Rounded.WaterDrop,
                label = "Humidity • తేమ",
                value = "${weather.humidityPercent}%",
                modifier = Modifier.weight(1f)
            )
            WeatherMetricPill(
                icon = Icons.Rounded.Thermostat,
                label = "Rain • వర్షం",
                value = "${weather.rainProbabilityNext6h}%",
                modifier = Modifier.weight(1f)
            )
            WeatherMetricPill(
                icon = Icons.Rounded.Air,
                label = "Wind • గాలి",
                value = "${weather.windSpeedKmh.roundToInt()} km/h",
                modifier = Modifier.weight(1f)
            )
        }

        // Rain Alert Warning Banner in Telugu & English
        val (alertBg, alertBorder, alertTextColor, alertTitle) = when (weather.rainAlertLevel) {
            RainAlertLevel.HEAVY_RAIN -> Quad(
                WarningSurface,
                WarningBorder,
                WarningCrimson,
                "Rain Alert • వర్ష హెచ్చరిక"
            )
            RainAlertLevel.LIGHT_RAIN -> Quad(
                HarvestGoldContainer,
                HarvestGold.copy(alpha = 0.4f),
                OnHarvestGoldContainer,
                "Rain Watch • చిరుజల్లుల సూచన"
            )
            RainAlertLevel.NONE -> Quad(
                LeafMintSoft,
                LeafMintContainer,
                OnLeafMint,
                "Clear • వర్ష సూచన లేదు"
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weather_rain_alert_banner"),
            shape = RoundedCornerShape(12.dp),
            color = alertBg,
            border = BorderStroke(1.dp, alertBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (weather.rainAlertLevel == RainAlertLevel.NONE) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.WarningAmber
                    },
                    contentDescription = "Rain alert",
                    tint = alertTextColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "$alertTitle (${weather.rainProbabilityNext6h}%)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = alertTextColor,
                        maxLines = 1
                    )
                    Text(
                        text = weather.rainAlertTe,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = alertTextColor,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun WeatherMetricPill(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PaddyGreen,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontSize = 9.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VillagePickerSheet(
    selectedVillage: ApVillage,
    onAutoDetect: () -> Unit,
    onManualSubmit: (String) -> Unit,
    onSelect: (ApVillage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var typedVillage by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Andhra Pradesh Village",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "మీ గ్రామం ఎంచుకోండి లేదా టైప్ చేయండి",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Manual Village Entry Field (in case GPS fails or village isn't listed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = typedVillage,
                    onValueChange = { typedVillage = it },
                    placeholder = {
                        Text(
                            text = "Type village name • గ్రామం పేరు",
                            fontFamily = TeluguFontFamily,
                            maxLines = 1
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("weather_manual_village_input")
                )
                Button(
                    onClick = {
                        if (typedVillage.isNotBlank()) {
                            onManualSubmit(typedVillage.trim())
                        }
                    },
                    enabled = typedVillage.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PaddyGreen),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("weather_manual_village_save_button")
                ) {
                    Text("Set", fontWeight = FontWeight.Bold)
                }
            }

            // Auto-Detect Location option (AP-only, Tirupati fallback)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("weather_picker_auto_detect_button")
                    .clickable(onClick = onAutoDetect),
                shape = RoundedCornerShape(14.dp),
                color = LeafMintSoft,
                border = BorderStroke(1.2.dp, PaddyGreen.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = "Auto-detect Andhra Pradesh location",
                        tint = PaddyGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Auto-Detect Nearest AP Town (Default: Tirupati)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = PaddyGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ApVillages.list, key = { it.nameEn }) { village ->
                    val selected = village.nameEn == selectedVillage.nameEn
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("weather_village_option_${village.nameEn.lowercase()}")
                            .clickable { onSelect(village) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) LeafMintContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) PaddyGreen else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = PaddyGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${village.nameEn} • ${village.nameTe}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = TeluguFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (selected) OnLeafMint else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = village.district,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
