package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ApVillage
import com.example.data.model.AppTab
import com.example.data.model.FarmerProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.WeatherUiState
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.FarmerLogoHtmlBadge
import com.example.ui.components.FarmerLogoPreviewDialog
import com.example.ui.components.FloatingGlowOrb
import com.example.ui.components.IconBadge3D
import com.example.ui.components.colorTheme
import com.example.ui.components.icon
import com.example.ui.components.IntentUtils
import com.example.ui.components.LocalWeatherWidget
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralLight
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.FieldEmerald
import com.example.ui.theme.FieldEmeraldSoft
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.HarvestGoldDark
import com.example.ui.theme.HarvestGoldSoft
import com.example.ui.theme.LeafMintSoft
import com.example.ui.theme.LotusIndigo
import com.example.ui.theme.LotusIndigoContainer
import com.example.ui.theme.LotusIndigoDark
import com.example.ui.theme.LotusIndigoLight
import com.example.ui.theme.LotusIndigoSoft
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.MonsoonBlueLight
import com.example.ui.theme.MonsoonBlueSoft
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.OnLotusIndigoContainer
import com.example.ui.theme.OnMonsoonBlueContainer
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily

@Composable
fun HomeScreen(
    bookingCount: Int,
    farmerProfile: FarmerProfile,
    selectedVillage: ApVillage,
    weatherState: WeatherUiState,
    isFetchingLocation: Boolean,
    isLiveGpsActive: Boolean,
    locationMessage: String?,
    onOpenLogin: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenMapsAgent: () -> Unit = {},
    onOpenMarketplace: () -> Unit = {},
    onVillageSelected: (ApVillage) -> Unit,
    onManualVillageEntered: (String) -> Unit,
    onUseLiveLocation: () -> Unit,
    onRefreshWeather: () -> Unit,
    onNavigate: (AppTab, ServiceCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE6FAEE),
                        Color(0xFFF0F9FF),
                        Color(0xFFFFFAF0)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Colorful 3D Farm Hero Header
            item {
                HomeHeroHeader(
                    farmerProfile = farmerProfile,
                    onOpenLogin = onOpenLogin
                )
            }

            // Compact Local Village Weather Forecast Widget (Tirupati, AP default)
            item {
                LocalWeatherWidget(
                    selectedVillage = selectedVillage,
                    weatherState = weatherState,
                    isFetchingLocation = isFetchingLocation,
                    isLiveGpsActive = isLiveGpsActive,
                    locationMessage = locationMessage,
                    onVillageSelected = onVillageSelected,
                    onManualVillageEntered = onManualVillageEntered,
                    onUseLiveLocation = onUseLiveLocation,
                    onRefresh = onRefreshWeather,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // Section Title + Side-by-Side 3D Primary Action Cards (visible without scrolling!)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Services • ఈరోజు మీకు ఏ సేవ కావాలి?",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Compact3DFeatureCard(
                            titleEn = "Crop Doctor",
                            titleTe = "పంట డాక్టర్",
                            descTe = "ఆకు ఫోటోతో వ్యాధి & మందుల వివరాలు",
                            imageRes = R.drawable.img_crop_doctor,
                            colorStart = PaddyGreenLight,
                            colorEnd = PaddyGreen,
                            lipColor = PaddyGreenDark,
                            rimColor = Color(0xFF9BE3BA),
                            icon = Icons.Rounded.MedicalServices,
                            ctaText = "Check Leaf",
                            testTag = "home_crop_doctor_card",
                            onClick = { onNavigate(AppTab.CROP_DOCTOR, null) },
                            modifier = Modifier.weight(1f)
                        )
                        Compact3DFeatureCard(
                            titleEn = "Book Tractor",
                            titleTe = "ట్రాక్టర్ / కూలీలు",
                            descTe = "యంత్రాలు, డ్రైవర్లు & కూలీల బుకింగ్",
                            imageRes = R.drawable.img_tractor_booking,
                            colorStart = HarvestGoldBright,
                            colorEnd = CoralAccent,
                            lipColor = CoralDark,
                            rimColor = Color(0xFFF9C89A),
                            icon = Icons.Rounded.Agriculture,
                            ctaText = "Book Now",
                            testTag = "home_booking_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.TRACTOR) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Colorful 3D Farmer & Buyer Marketplace Banner (Paddy, Mirchi, Mango)
            item {
                Card3D(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    containerColor = Color.White,
                    rimColor = PaddyGreen.copy(alpha = 0.55f),
                    cornerRadius = 20.dp,
                    depth = 5.dp,
                    testTag = "home_marketplace_card",
                    onClick = onOpenMarketplace
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge3D(
                            icon = Icons.Rounded.Storefront,
                            contentDescription = "Farmer Marketplace",
                            colorStart = PaddyGreenLight,
                            colorEnd = CoralAccent,
                            size = 44.dp,
                            iconSize = 23.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Farmer Marketplace • పంటల మార్కెట్",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = PaddyGreenDark
                            )
                            Text(
                                text = "Buy & sell Paddy (వరి), Mirchi (మిర్చి), Mango (మామిడి)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TeluguFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Marketplace",
                            tint = PaddyGreenDark
                        )
                    }
                }
            }

            // Colorful 3D Google Maps & Directions Agent Banner
            item {
                Card3D(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    containerColor = MonsoonBlueContainer,
                    rimColor = MonsoonBlueLight.copy(alpha = 0.65f),
                    cornerRadius = 20.dp,
                    depth = 5.dp,
                    testTag = "home_maps_agent_card",
                    onClick = onOpenMapsAgent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge3D(
                            icon = Icons.Rounded.TravelExplore,
                            contentDescription = "Maps & Directions Agent",
                            colorStart = MonsoonBlueLight,
                            colorEnd = PaddyGreenDark,
                            size = 44.dp,
                            iconSize = 23.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Maps & Directions Agent • దారి & ప్రదేశాలు",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = OnMonsoonBlueContainer
                            )
                            Text(
                                text = "Find fertilizer shops, RBKs & live routes around ${selectedVillage.nameEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnMonsoonBlueContainer.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Maps Agent",
                            tint = MonsoonBlueDark
                        )
                    }
                }
            }

            // Colorful 3D Quick Services Grid
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Quick Services • త్వరగా ఎంచుకోండి",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Quick3DChipCard(
                            labelEn = "Sprayer",
                            labelTe = "స్ప్రేయర్",
                            icon = Icons.Rounded.WaterDrop,
                            colorStart = MonsoonBlueLight,
                            colorEnd = MonsoonBlueDark,
                            cardRim = Color(0xFFA7DDF8),
                            cardBg = MonsoonBlueSoft,
                            testTag = "quick_sprayer_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.SPRAYER) },
                            modifier = Modifier.weight(1f)
                        )
                        Quick3DChipCard(
                            labelEn = "Harvester",
                            labelTe = "హార్వెస్టర్",
                            icon = Icons.Rounded.LocalFlorist,
                            colorStart = CoralLight,
                            colorEnd = CoralDark,
                            cardRim = Color(0xFFFBC7A4),
                            cardBg = CoralSoft,
                            testTag = "quick_harvester_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.HARVESTER) },
                            modifier = Modifier.weight(1f)
                        )
                        Quick3DChipCard(
                            labelEn = "Labour",
                            labelTe = "కూలీలు",
                            icon = Icons.Rounded.Groups,
                            colorStart = LotusIndigoLight,
                            colorEnd = LotusIndigoDark,
                            cardRim = Color(0xFFC2C8FB),
                            cardBg = LotusIndigoSoft,
                            testTag = "quick_labour_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.LABOUR) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Quick3DChipCard(
                            labelEn = "5 Madakalu",
                            labelTe = "5 మడకలు",
                            icon = Icons.Rounded.Build,
                            colorStart = HarvestGoldBright,
                            colorEnd = HarvestGoldDark,
                            cardRim = Color(0xFFFCE09B),
                            cardBg = HarvestGoldSoft,
                            testTag = "quick_five_madakalu_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.FIVE_MADAKALU) },
                            modifier = Modifier.weight(1f)
                        )
                        Quick3DChipCard(
                            labelEn = "9 Madakalu",
                            labelTe = "9 మడకలు",
                            icon = Icons.Rounded.PrecisionManufacturing,
                            colorStart = PaddyGreenLight,
                            colorEnd = PaddyGreenDark,
                            cardRim = Color(0xFF9DE3B9),
                            cardBg = LeafMintSoft,
                            testTag = "quick_nine_madakalu_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.NINE_MADAKALU) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Quick3DChipCard(
                            labelEn = "Rotavator",
                            labelTe = "రోటవేటర్",
                            icon = Icons.Rounded.Grass,
                            colorStart = Color(0xFF2DD4BF),
                            colorEnd = Color(0xFF0F766E),
                            cardRim = Color(0xFF99F6E4),
                            cardBg = FieldEmeraldSoft,
                            testTag = "quick_rotavator_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.ROTAVATOR) },
                            modifier = Modifier.weight(1f)
                        )
                        Quick3DChipCard(
                            labelEn = "Plough Paddy",
                            labelTe = "వరి దున్నుట",
                            icon = Icons.Rounded.Waves,
                            colorStart = Color(0xFF38BDF8),
                            colorEnd = Color(0xFF1D4ED8),
                            cardRim = Color(0xFFBAE6FD),
                            cardBg = MonsoonBlueSoft,
                            testTag = "quick_paddy_ploughing_card",
                            onClick = { onNavigate(AppTab.BOOKING, ServiceCategory.PADDY_PLOUGHING) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Harvesters & Heavy Machines • కోత & భారీ యంత్రాలు",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    val heavyMachines = remember {
                        listOf(
                            ServiceCategory.PADDY_CUTTER,
                            ServiceCategory.PADDY_GRASS_ROLLER,
                            ServiceCategory.REAPER_BINDER,
                            ServiceCategory.SUGARCANE_HARVESTER,
                            ServiceCategory.MAIZE_HARVESTER,
                            ServiceCategory.GROUNDNUT_DIGGER,
                            ServiceCategory.POTATO_DIGGER,
                            ServiceCategory.THRESHER,
                            ServiceCategory.BALER,
                            ServiceCategory.JCB_LOADER
                        )
                    }
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(heavyMachines, key = { it.key }) { cat ->
                            val theme = cat.colorTheme()
                            Quick3DChipCard(
                                labelEn = cat.labelEn,
                                labelTe = cat.labelTe,
                                icon = cat.icon(),
                                colorStart = theme.gradientStart,
                                colorEnd = theme.gradientEnd,
                                cardRim = theme.rimColor,
                                cardBg = theme.containerBg,
                                testTag = "quick_${cat.key.lowercase()}_card",
                                onClick = { onNavigate(AppTab.BOOKING, cat) },
                                modifier = Modifier.width(156.dp)
                            )
                        }
                    }
                    Card3D(
                        containerColor = Color.Transparent,
                        rimColor = MonsoonBlueDark,
                        cornerRadius = 18.dp,
                        depth = 4.dp,
                        testTag = "home_all_machines_card",
                        onClick = { onNavigate(AppTab.BOOKING, null) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(MonsoonBlue, PaddyGreen, HarvestGold)
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PrecisionManufacturing,
                                contentDescription = "All agricultural machines",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "View All ${ServiceCategory.entries.size} Agri Machines • అన్ని వ్యవసాయ యంత్రాలు",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3D My Bookings Banner (Lotus Indigo)
            item {
                Card3D(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    containerColor = LotusIndigoContainer,
                    rimColor = LotusIndigoLight.copy(alpha = 0.6f),
                    cornerRadius = 20.dp,
                    depth = 5.dp,
                    testTag = "home_my_bookings_banner",
                    onClick = { onNavigate(AppTab.MY_BOOKINGS, null) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge3D(
                            icon = Icons.Rounded.BookmarkAdded,
                            contentDescription = "My bookings",
                            colorStart = LotusIndigoLight,
                            colorEnd = LotusIndigoDark,
                            size = 44.dp,
                            iconSize = 23.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "My Bookings • నా బుకింగ్‌లు",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = OnLotusIndigoContainer
                            )
                            Text(
                                text = if (bookingCount == 0) {
                                    "No bookings yet • బుకింగ్‌లు ఇంకా లేవు"
                                } else {
                                    "$bookingCount active booking(s) • $bookingCount బుకింగ్‌లు ఉన్నాయి"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = OnLotusIndigoContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open my bookings",
                            tint = LotusIndigoDark
                        )
                    }
                }
            }

            // 3D Customer Support Card (Monsoon Blue)
            item {
                Card3D(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    containerColor = MonsoonBlueContainer,
                    rimColor = MonsoonBlueLight.copy(alpha = 0.6f),
                    cornerRadius = 20.dp,
                    depth = 5.dp,
                    testTag = "home_customer_support_card",
                    onClick = onOpenSupport
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge3D(
                            icon = Icons.Rounded.SupportAgent,
                            contentDescription = "Customer Support",
                            colorStart = MonsoonBlueLight,
                            colorEnd = MonsoonBlueDark,
                            size = 44.dp,
                            iconSize = 24.dp,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Customer Support • కస్టమర్ సపోర్ట్",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = TeluguFontFamily,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = OnMonsoonBlueContainer
                            )
                            Text(
                                text = "Call, WhatsApp or send a callback request",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnMonsoonBlueContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open Customer Support",
                            tint = MonsoonBlueDark
                        )
                    }
                }
            }

            // 3D Kisan Call Center Helpline Card (Marigold Gold & Coral)
            item {
                Card3D(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    containerColor = HarvestGoldContainer,
                    rimColor = HarvestGoldBright.copy(alpha = 0.7f),
                    cornerRadius = 20.dp,
                    depth = 5.dp,
                    testTag = "home_helpline_card",
                    onClick = { IntentUtils.dialPhone(context, "1551") }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge3D(
                            icon = Icons.Rounded.Call,
                            contentDescription = "Call Kisan Helpline",
                            colorStart = HarvestGoldBright,
                            colorEnd = CoralAccent,
                            size = 44.dp,
                            iconSize = 22.dp,
                            shape = CircleShape
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free Kisan Call Center: 1551",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = OnHarvestGoldContainer
                            )
                            Text(
                                text = "వ్యవసాయ అధికారుల ఉచిత సలహా కోసం కాల్ చేయండి",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = TeluguFontFamily
                                ),
                                color = OnHarvestGoldContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeroHeader(
    farmerProfile: FarmerProfile,
    onOpenLogin: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_farm)
    } else {
        null
    }
    var showLogoPreview by remember { mutableStateOf(false) }

    if (showLogoPreview) {
        FarmerLogoPreviewDialog(onDismiss = { showLogoPreview = false })
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
                ambientColor = PaddyGreenDark.copy(alpha = 0.4f),
                spotColor = LotusIndigo.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_hero_farm,
            contentDescription = "Andhra Pradesh green paddy fields",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Vibrant 3D multi-color translucent overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xD6055C32),
                            Color(0xC20E9F57),
                            Color(0xC90284C7),
                            Color(0xBF4338CA)
                        )
                    )
                )
        )

        FloatingGlowOrb(
            color = HarvestGoldBright,
            size = 110.dp,
            alignment = Alignment.TopEnd,
            offsetX = 28.dp,
            offsetY = (-24).dp
        )
        FloatingGlowOrb(
            color = Color(0xFF5EEAD4),
            size = 90.dp,
            alignment = Alignment.BottomStart,
            offsetX = (-20).dp,
            offsetY = 26.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    FarmerLogoHtmlBadge(
                        size = 70.dp,
                        onClick = { showLogoPreview = true },
                        testTag = "home_farmer_logo"
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Raithu Seva",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "రైతు సేవ • తిరుపతి, ఆంధ్రప్రదేశ్",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TeluguFontFamily,
                                color = Color(0xFFE0F7EC)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_login_button")
                        .clickable(onClick = onOpenLogin),
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (farmerProfile.isSignedIn && farmerProfile.isAadhaarVerified) {
                                Icons.Rounded.VerifiedUser
                            } else {
                                Icons.Rounded.AccountCircle
                            },
                            contentDescription = "Aadhaar OTP login",
                            tint = if (farmerProfile.isSignedIn) HarvestGoldBright else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                farmerProfile.isSignedIn && farmerProfile.fullName.isNotBlank() ->
                                    farmerProfile.fullName.substringBefore(" ")
                                farmerProfile.isSignedIn && farmerProfile.isAadhaarVerified && farmerProfile.aadhaarLast4.length == 4 ->
                                    "XXXX-${farmerProfile.aadhaarLast4}"
                                else -> "Aadhaar Login"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = "నమస్కారం రైతు మిత్రమా! 🙏 • Smart 3D Farm Care",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Compact3DFeatureCard(
    titleEn: String,
    titleTe: String,
    descTe: String,
    imageRes: Int,
    colorStart: Color,
    colorEnd: Color,
    lipColor: Color,
    rimColor: Color,
    icon: ImageVector,
    ctaText: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else {
        null
    }

    Card3D(
        modifier = modifier,
        containerColor = Color.White,
        rimColor = rimColor,
        cornerRadius = 22.dp,
        depth = 6.dp,
        tiltDegrees = 7f,
        testTag = testTag,
        onClick = onClick
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
            ) {
                AsyncImage(
                    model = imageRes,
                    contentDescription = titleEn,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, lipColor.copy(alpha = 0.72f))
                            )
                        )
                )
                IconBadge3D(
                    icon = icon,
                    contentDescription = null,
                    colorStart = colorStart,
                    colorEnd = colorEnd,
                    size = 34.dp,
                    iconSize = 18.dp,
                    shape = RoundedCornerShape(11.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = titleEn,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = titleTe,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorEnd,
                    maxLines = 1
                )
                Text(
                    text = descTe,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 19.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(3.dp))
                Button3D(
                    onClick = onClick,
                    topColor = colorStart,
                    gradientEndColor = colorEnd,
                    lipColor = lipColor,
                    cornerRadius = 12.dp,
                    depth = 3.5.dp,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ctaText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Quick3DChipCard(
    labelEn: String,
    labelTe: String,
    icon: ImageVector,
    colorStart: Color,
    colorEnd: Color,
    cardRim: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardBg: Color = Color.White
) {
    Card3D(
        modifier = modifier,
        containerColor = cardBg,
        rimColor = cardRim,
        cornerRadius = 18.dp,
        depth = 4.5.dp,
        tiltDegrees = 8f,
        testTag = testTag,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 104.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.65f), cardBg)
                    )
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IconBadge3D(
                icon = icon,
                contentDescription = labelEn,
                colorStart = colorStart,
                colorEnd = colorEnd,
                size = 38.dp,
                iconSize = 20.dp,
                shape = CircleShape
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = labelEn,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = labelTe,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp
                ),
                color = colorEnd,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
