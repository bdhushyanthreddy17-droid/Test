package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AadhaarAuthHelper
import com.example.data.model.CropCategory
import com.example.data.model.FarmerProfile
import com.example.data.model.LoginLogDoc
import com.example.data.model.MarketOrder
import java.text.SimpleDateFormat
import java.util.Locale
import com.example.data.model.MarketProduct
import com.example.data.model.OrderStatus
import com.example.data.model.ProductStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfileDoc
import com.example.data.model.UserRole
import com.example.ui.MarketplaceViewModel
import com.example.ui.components.Button3D
import com.example.ui.components.Card3D
import com.example.ui.components.FloatingGlowOrb
import com.example.ui.components.IconBadge3D
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BerryRoseContainer
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDark
import com.example.ui.theme.HarvestGoldBright
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LotusIndigo
import com.example.ui.theme.LotusIndigoContainer
import com.example.ui.theme.LotusIndigoDark
import com.example.ui.theme.LotusIndigoLight
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.MonsoonBlueContainer
import com.example.ui.theme.MonsoonBlueDark
import com.example.ui.theme.OnCoralContainer
import com.example.ui.theme.OnHarvestGoldContainer
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.OnLotusIndigoContainer
import com.example.ui.theme.OnMonsoonBlueContainer
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.PaddyGreenDark
import com.example.ui.theme.PaddyGreenLight
import com.example.ui.theme.TeluguFontFamily
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningCrimson
import com.example.ui.theme.WarningSurface

@Composable
fun MarketplaceScreen(
    viewModel: MarketplaceViewModel,
    defaultDisplayName: String,
    defaultVillage: String,
    localAadhaarProfile: FarmerProfile,
    onSignOut: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val availableProductsState by viewModel.availableProductsState.collectAsStateWithLifecycle()
    val myProductsState by viewModel.myProductsState.collectAsStateWithLifecycle()
    val buyerOrdersState by viewModel.buyerOrdersState.collectAsStateWithLifecycle()
    val farmerOrdersState by viewModel.farmerOrdersState.collectAsStateWithLifecycle()
    val loginLogsState by viewModel.loginLogsState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) } // 0=Market, 1=My Crops, 2=Orders, 3=Profile
    var selectedCategoryFilter by remember { mutableStateOf<CropCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<MarketProduct?>(null) }
    var orderProduct by remember { mutableStateOf<MarketProduct?>(null) }

    val userProfile = (profileState as? UiState.Success)?.data

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE7FCEF), Color(0xFFF0F8FF), Color(0xFFFFFAF0))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Colorful 3D Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.linearGradient(listOf(PaddyGreenDark, PaddyGreen, MonsoonBlue)))
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                FloatingGlowOrb(HarvestGoldBright, 110.dp, Alignment.TopEnd, 24.dp, (-20).dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("marketplace_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Farmer Marketplace • మార్కెట్",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = TeluguFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = userProfile?.let {
                                "${it.fullName} • ${it.roleEnum.labelEn} (${it.roleEnum.labelTe})"
                            } ?: "Paddy • Mirchi • Mango • Cloud Sync",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = TeluguFontFamily,
                                color = Color(0xFFE0F7EC)
                            ),
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("marketplace_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = Color.White
                        )
                    }
                }
            }

            // Inline Feedback Banners
            if (actionMessage != null || actionError != null) {
                val isErr = actionError != null
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .clickable { viewModel.clearMessages() },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isErr) WarningSurface else LeafMintContainer,
                    border = BorderStroke(1.dp, if (isErr) WarningBorder else PaddyGreen)
                ) {
                    Text(
                        text = actionError ?: actionMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = TeluguFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (isErr) WarningCrimson else OnLeafMint,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            when (val pState = profileState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PaddyGreen)
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = pState.message, color = WarningCrimson)
                    }
                }

                is UiState.Success -> {
                    if (pState.data == null) {
                        MarketplaceRegistrationForm(
                            defaultName = defaultDisplayName.ifBlank { localAadhaarProfile.fullName },
                            defaultMobile = localAadhaarProfile.mobileNumber,
                            defaultVillage = defaultVillage,
                            localAadhaarLast4 = localAadhaarProfile.aadhaarLast4,
                            localAadhaarHash = localAadhaarProfile.aadhaarHash,
                            localAadhaarVerified = localAadhaarProfile.isAadhaarVerified,
                            isBusy = isBusy,
                            onRegister = viewModel::registerProfile,
                            onSignOut = onSignOut
                        )
                    } else {
                        val profile = pState.data
                        val isFarmer = profile.roleEnum == UserRole.FARMER

                        // Segmented 3D Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MarketplaceTabPill("Market", 0, activeTab, PaddyGreen, Modifier.weight(1f)) { activeTab = 0 }
                            if (isFarmer) {
                                MarketplaceTabPill("My Crops", 1, activeTab, CoralAccent, Modifier.weight(1f)) { activeTab = 1 }
                            }
                            MarketplaceTabPill("Orders", 2, activeTab, LotusIndigo, Modifier.weight(1f)) { activeTab = 2 }
                            MarketplaceTabPill("Profile", 3, activeTab, MonsoonBlue, Modifier.weight(1f)) { activeTab = 3 }
                        }

                        when (activeTab) {
                            0 -> BrowseMarketTab(
                                currentUserId = viewModel.currentUserId,
                                productsState = availableProductsState,
                                selectedFilter = selectedCategoryFilter,
                                onFilterChange = { selectedCategoryFilter = it },
                                onOrderClick = { orderProduct = it },
                                onOpenAddProduce = if (isFarmer) ({ showAddDialog = true }) else null
                            )

                            1 -> MyProduceTab(
                                profile = profile,
                                myProductsState = myProductsState,
                                isBusy = isBusy,
                                onAddClick = { showAddDialog = true },
                                onAddStarterClick = {
                                    viewModel.addStarterFarmProduce(profile.fullName, profile.village)
                                },
                                onEditClick = { editingProduct = it },
                                onToggleStatus = viewModel::toggleProductStatus,
                                onDeleteClick = { viewModel.deleteProduct(it.id) }
                            )

                            2 -> OrdersTab(
                                isFarmer = isFarmer,
                                buyerOrdersState = buyerOrdersState,
                                farmerOrdersState = farmerOrdersState,
                                onUpdateOrderStatus = viewModel::updateOrderStatus,
                                onDeleteOrder = viewModel::deleteOrder
                            )

                            3 -> ProfileTab(
                                profile = profile,
                                loginLogsState = loginLogsState,
                                isBusy = isBusy,
                                onSave = viewModel::updateProfile,
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog && userProfile != null) {
        ProductEditorDialog(
            defaultVillage = userProfile.village,
            onDismiss = { showAddDialog = false },
            onSave = { cat, title, titleTe, price, qty, village, desc ->
                viewModel.addProduct(userProfile.fullName, cat, title, titleTe, price, qty, village, desc)
                showAddDialog = false
            }
        )
    }

    val toEdit = editingProduct
    if (toEdit != null) {
        ProductEditorDialog(
            initialProduct = toEdit,
            defaultVillage = toEdit.village,
            onDismiss = { editingProduct = null },
            onSave = { cat, title, titleTe, price, qty, village, desc ->
                viewModel.updateProduct(
                    productId = toEdit.id,
                    category = cat,
                    title = title,
                    titleTe = titleTe,
                    pricePerKg = price,
                    quantityKg = qty,
                    village = village,
                    status = if (qty > 0L) ProductStatus.AVAILABLE else ProductStatus.SOLD_OUT,
                    description = desc
                )
                editingProduct = null
            }
        )
    }

    val toOrder = orderProduct
    if (toOrder != null && userProfile != null) {
        PlaceOrderDialog(
            product = toOrder,
            defaultVillage = userProfile.village,
            onDismiss = { orderProduct = null },
            onConfirm = { qty, village ->
                viewModel.placeOrder(toOrder, userProfile.fullName, qty, village)
                orderProduct = null
            }
        )
    }
}

@Composable
private fun MarketplaceTabPill(
    label: String,
    index: Int,
    activeIndex: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val selected = index == activeIndex
    Surface(
        modifier = modifier
            .height(48.dp)
            .testTag("marketplace_tab_${label.lowercase().replace(" ", "_")}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else Color.White,
        border = BorderStroke(1.dp, if (selected) accent else Color(0xFFD5E6DC)),
        shadowElevation = if (selected) 4.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MarketplaceRegistrationForm(
    defaultName: String,
    defaultMobile: String,
    defaultVillage: String,
    localAadhaarLast4: String,
    localAadhaarHash: String,
    localAadhaarVerified: Boolean,
    isBusy: Boolean,
    onRegister: (String, UserRole, String, String, String, String, Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    var role by remember { mutableStateOf(UserRole.FARMER) }
    var fullName by remember { mutableStateOf(defaultName) }
    var mobile by remember { mutableStateOf(defaultMobile) }
    var village by remember { mutableStateOf(defaultVillage.ifBlank { "Tirupati, Andhra Pradesh" }) }

    LaunchedEffect(defaultName) {
        if (fullName.isBlank() && defaultName.isNotBlank()) fullName = defaultName
    }
    LaunchedEffect(defaultMobile) {
        if (mobile.isBlank() && defaultMobile.isNotBlank()) mobile = defaultMobile
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card3D(containerColor = Color.White, rimColor = Color(0xFFB6E2C8), cornerRadius = 22.dp, depth = 5.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Complete Registration • నమోదు పూర్తి చేయండి",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PaddyGreenDark
                )
                Text(
                    text = "Choose whether you are registering as a Farmer (sell Paddy, Mirchi & Mango) or a Buyer (place orders).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    RoleSelectCard(
                        title = "Farmer • రైతు",
                        subtitle = "Sell crops",
                        selected = role == UserRole.FARMER,
                        accent = PaddyGreen,
                        testTag = "role_farmer_button",
                        onClick = { role = UserRole.FARMER },
                        modifier = Modifier.weight(1f)
                    )
                    RoleSelectCard(
                        title = "Buyer • కొనుగోలు",
                        subtitle = "Buy produce",
                        selected = role == UserRole.BUYER,
                        accent = LotusIndigo,
                        testTag = "role_buyer_button",
                        onClick = { role = UserRole.BUYER },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name • పూర్తి పేరు") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = PaddyGreen) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reg_profile_name")
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = AadhaarAuthHelper.sanitizeDigits(it, 10) },
                    label = { Text("Mobile Number • మొబైల్ నంబర్") },
                    prefix = { Text("+91 ") },
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = PaddyGreen) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reg_profile_mobile")
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text("Village / Town • గ్రామం") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = CoralAccent) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("reg_profile_village")
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (localAadhaarVerified && localAadhaarLast4.length == 4) LeafMintContainer else MonsoonBlueContainer,
                    border = BorderStroke(1.dp, if (localAadhaarVerified && localAadhaarLast4.length == 4) PaddyGreen else MonsoonBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = if (localAadhaarVerified && localAadhaarLast4.length == 4) PaddyGreenDark else MonsoonBlueDark
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (localAadhaarVerified && localAadhaarLast4.length == 4) {
                                "Aadhaar OTP Verified: XXXX-XXXX-$localAadhaarLast4"
                            } else {
                                "Aadhaar not verified yet. Complete OTP verification from the Login screen to link it safely."
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (localAadhaarVerified && localAadhaarLast4.length == 4) OnLeafMint else OnMonsoonBlueContainer
                        )
                    }
                }

                Button3D(
                    onClick = {
                        val validVerified = localAadhaarVerified &&
                            localAadhaarLast4.length == 4 &&
                            localAadhaarHash.matches(Regex("^[a-f0-9]{64}$"))
                        onRegister(
                            fullName,
                            role,
                            mobile,
                            village,
                            if (validVerified) localAadhaarLast4 else "",
                            if (validVerified) localAadhaarHash else "",
                            validVerified
                        )
                    },
                    enabled = !isBusy,
                    topColor = PaddyGreenLight,
                    gradientEndColor = PaddyGreen,
                    lipColor = PaddyGreenDark,
                    height = 52.dp,
                    testTag = "reg_profile_submit",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Save ${role.labelEn} Profile • సేవ్ చేయండి",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = TeluguFontFamily
                    )
                }

                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Disconnect Cloud Sync • డిస్‌కనెక్ట్", color = BerryRose)
                }
            }
        }
    }
}

@Composable
private fun RoleSelectCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(64.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else Color(0xFFF6F9F7),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else Color(0xFFD5E6DC))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = TeluguFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
            )
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrowseMarketTab(
    currentUserId: String,
    productsState: UiState<List<MarketProduct>>,
    selectedFilter: CropCategory?,
    onFilterChange: (CropCategory?) -> Unit,
    onOrderClick: (MarketProduct) -> Unit,
    onOpenAddProduce: (() -> Unit)?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { onFilterChange(null) },
                label = { Text("All • అన్నీ", fontFamily = TeluguFontFamily) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PaddyGreen, selectedLabelColor = Color.White),
                modifier = Modifier.testTag("filter_crop_all")
            )
            listOf(CropCategory.PADDY, CropCategory.MIRCHI, CropCategory.MANGO).forEach { cat ->
                FilterChip(
                    selected = selectedFilter == cat,
                    onClick = { onFilterChange(cat) },
                    label = { Text("${cat.labelEn} • ${cat.labelTe}", fontFamily = TeluguFontFamily) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = cropColor(cat), selectedLabelColor = Color.White),
                    modifier = Modifier.testTag("filter_crop_${cat.key.lowercase()}")
                )
            }
        }

        when (productsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PaddyGreen)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Text(productsState.message, color = WarningCrimson)
            }
            is UiState.Success -> {
                val filtered = productsState.data.filter {
                    selectedFilter == null || it.categoryEnum == selectedFilter
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            IconBadge3D(Icons.Rounded.Storefront, null, PaddyGreenLight, PaddyGreenDark, 56.dp, 28.dp, CircleShape)
                            Text(
                                text = "No produce listed yet • ఇంకా పంటలు లేవు",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = TeluguFontFamily, fontWeight = FontWeight.Bold)
                            )
                            if (onOpenAddProduce != null) {
                                Button3D(
                                    onClick = onOpenAddProduce,
                                    topColor = PaddyGreenLight,
                                    gradientEndColor = PaddyGreen,
                                    lipColor = PaddyGreenDark
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(6.dp))
                                    Text("List My Crop • పంట చేర్చండి", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { product ->
                            val isMine = product.farmerId == currentUserId
                            ProductCard(
                                product = product,
                                actionContent = {
                                    if (isMine) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = LotusIndigoContainer) {
                                            Text(
                                                text = "Your Listing",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = OnLotusIndigoContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        Button3D(
                                            onClick = { onOrderClick(product) },
                                            topColor = HarvestGoldBright,
                                            gradientEndColor = CoralAccent,
                                            lipColor = CoralDark,
                                            height = 48.dp,
                                            testTag = "order_product_${product.id}"
                                        ) {
                                            Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Order • ఆర్డర్", color = Color.White, fontWeight = FontWeight.ExtraBold, fontFamily = TeluguFontFamily)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyProduceTab(
    profile: UserProfileDoc,
    myProductsState: UiState<List<MarketProduct>>,
    isBusy: Boolean,
    onAddClick: () -> Unit,
    onAddStarterClick: () -> Unit,
    onEditClick: (MarketProduct) -> Unit,
    onToggleStatus: (MarketProduct) -> Unit,
    onDeleteClick: (MarketProduct) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button3D(
                onClick = onAddClick,
                topColor = PaddyGreenLight,
                gradientEndColor = PaddyGreen,
                lipColor = PaddyGreenDark,
                height = 48.dp,
                testTag = "add_product_button",
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Crop", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
            OutlinedButton(
                onClick = onAddStarterClick,
                enabled = !isBusy,
                modifier = Modifier.height(48.dp).testTag("add_starter_crops_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CoralAccent)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CoralAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Quick 3 Crops", color = CoralDark, fontWeight = FontWeight.Bold)
            }
        }

        when (myProductsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PaddyGreen)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                Text(myProductsState.message, color = WarningCrimson)
            }
            is UiState.Success -> {
                if (myProductsState.data.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Tap \"Add Crop\" or \"Quick 3 Crops\" to list Paddy, Mirchi & Mango from ${profile.village}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(myProductsState.data, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                actionContent = {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(
                                            onClick = { onToggleStatus(product) },
                                            modifier = Modifier.height(48.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                if (product.statusEnum == ProductStatus.AVAILABLE) "Mark Sold" else "Re-open",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        IconButton(onClick = { onEditClick(product) }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit listing", tint = MonsoonBlue)
                                        }
                                        IconButton(onClick = { onDeleteClick(product) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete listing", tint = BerryRose)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrdersTab(
    isFarmer: Boolean,
    buyerOrdersState: UiState<List<MarketOrder>>,
    farmerOrdersState: UiState<List<MarketOrder>>,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onDeleteOrder: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isFarmer) {
            item {
                Text(
                    text = "Incoming Crop Orders • వచ్చిన ఆర్డర్లు",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = TeluguFontFamily, fontWeight = FontWeight.ExtraBold),
                    color = PaddyGreenDark
                )
            }
            when (farmerOrdersState) {
                is UiState.Loading -> item { CircularProgressIndicator(color = PaddyGreen) }
                is UiState.Error -> item { Text(farmerOrdersState.message, color = WarningCrimson) }
                is UiState.Success -> {
                    if (farmerOrdersState.data.isEmpty()) {
                        item {
                            Text("No buyer orders received yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(farmerOrdersState.data, key = { "in_${it.id}" }) { order ->
                            OrderCard(
                                order = order,
                                isFarmerView = true,
                                onConfirm = { onUpdateOrderStatus(order.id, OrderStatus.CONFIRMED) },
                                onComplete = { onUpdateOrderStatus(order.id, OrderStatus.COMPLETED) },
                                onCancel = { onUpdateOrderStatus(order.id, OrderStatus.CANCELLED) },
                                onDelete = null
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "My Purchases • నా కొనుగోళ్లు",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = TeluguFontFamily, fontWeight = FontWeight.ExtraBold),
                color = LotusIndigoDark
            )
        }
        when (buyerOrdersState) {
            is UiState.Loading -> item { CircularProgressIndicator(color = LotusIndigo) }
            is UiState.Error -> item { Text(buyerOrdersState.message, color = WarningCrimson) }
            is UiState.Success -> {
                if (buyerOrdersState.data.isEmpty()) {
                    item {
                        Text("You haven't placed any orders yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(buyerOrdersState.data, key = { "out_${it.id}" }) { order ->
                        OrderCard(
                            order = order,
                            isFarmerView = false,
                            onConfirm = null,
                            onComplete = null,
                            onCancel = { onUpdateOrderStatus(order.id, OrderStatus.CANCELLED) },
                            onDelete = { onDeleteOrder(order.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTab(
    profile: UserProfileDoc,
    loginLogsState: UiState<List<LoginLogDoc>>,
    isBusy: Boolean,
    onSave: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var mobile by remember(profile.mobileNumber) { mutableStateOf(profile.mobileNumber) }
    var village by remember(profile.village) { mutableStateOf(profile.village) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card3D(containerColor = Color.White, rimColor = Color(0xFFB5D8F2), cornerRadius = 22.dp, depth = 5.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge3D(Icons.Rounded.VerifiedUser, null, PaddyGreenLight, PaddyGreenDark, 44.dp, 22.dp, CircleShape)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${profile.roleEnum.labelEn} Account • ${profile.roleEnum.labelTe}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = TeluguFontFamily, fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = "Aadhaar: ${profile.maskedAadhaar}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = AadhaarAuthHelper.sanitizeDigits(it, 10) },
                    label = { Text("Mobile Number") },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text("Village / Town") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button3D(
                    onClick = { onSave(name, mobile, village) },
                    enabled = !isBusy,
                    topColor = LotusIndigoLight,
                    gradientEndColor = MonsoonBlueDark,
                    lipColor = LotusIndigoDark,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Changes", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_sign_out_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BerryRose)
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, tint = BerryRose)
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out • లాగ్ అవుట్", color = BerryRose, fontFamily = TeluguFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Firewall-Protected Aadhaar OTP Login Audit History
        Card3D(containerColor = Color.White, rimColor = PaddyGreen.copy(alpha = 0.4f), cornerRadius = 20.dp, depth = 4.dp) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Aadhaar OTP Login History • లాగిన్ చరిత్ర",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = TeluguFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PaddyGreenDark
                )
                Text(
                    text = "Append-only records protected by Firestore firewall rules (masked & SHA-256 hashed only).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when (loginLogsState) {
                    is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PaddyGreen, strokeWidth = 2.dp)
                    is UiState.Error -> Text(loginLogsState.message, style = MaterialTheme.typography.labelSmall, color = WarningCrimson)
                    is UiState.Success -> {
                        if (loginLogsState.data.isEmpty()) {
                            Text(
                                text = "No Aadhaar OTP login records saved yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val fmt = remember { SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()) }
                            loginLogsState.data.take(10).forEach { log ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = LeafMintContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${log.maskedAadhaar} • ${log.maskedMobile}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = OnLeafMint
                                            )
                                            Text(
                                                text = log.createdAt?.toDate()?.let { fmt.format(it) } ?: "Just now",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnLeafMint.copy(alpha = 0.8f)
                                            )
                                        }
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Verified", tint = PaddyGreenDark, modifier = Modifier.size(20.dp))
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
private fun ProductCard(
    product: MarketProduct,
    actionContent: @Composable () -> Unit
) {
    val accent = cropColor(product.categoryEnum)
    val bgTint = cropContainerColor(product.categoryEnum)
    val fgTint = cropOnContainerColor(product.categoryEnum)

    Card3D(containerColor = Color.White, rimColor = accent.copy(alpha = 0.4f), cornerRadius = 20.dp, depth = 5.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = bgTint) {
                    Text(
                        text = "${product.categoryEnum.labelEn} • ${product.categoryEnum.labelTe}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = TeluguFontFamily, fontWeight = FontWeight.ExtraBold),
                        color = fgTint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = if (product.statusEnum == ProductStatus.AVAILABLE) "Available" else "Sold Out",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (product.statusEnum == ProductStatus.AVAILABLE) PaddyGreenDark else BerryRose
                )
            }
            Text(
                text = product.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (product.titleTe.isNotBlank()) {
                Text(
                    text = product.titleTe,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = TeluguFontFamily, fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Text(
                text = "Farmer: ${product.farmerName} • ${product.village}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "₹${formatMoney(product.pricePerKg)} / kg",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PaddyGreenDark
                    )
                    Text(
                        text = "${product.quantityKg} kg in stock",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                actionContent()
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: MarketOrder,
    isFarmerView: Boolean,
    onConfirm: (() -> Unit)?,
    onComplete: (() -> Unit)?,
    onCancel: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val badgeBg = when (order.statusEnum) {
        OrderStatus.PLACED -> MonsoonBlueContainer
        OrderStatus.CONFIRMED -> HarvestGoldContainer
        OrderStatus.COMPLETED -> LeafMintContainer
        OrderStatus.CANCELLED -> BerryRoseContainer
    }
    val badgeFg = when (order.statusEnum) {
        OrderStatus.PLACED -> OnMonsoonBlueContainer
        OrderStatus.CONFIRMED -> OnHarvestGoldContainer
        OrderStatus.COMPLETED -> OnLeafMint
        OrderStatus.CANCELLED -> BerryRose
    }

    Card3D(containerColor = Color.White, rimColor = Color(0xFFC5E1D1), cornerRadius = 18.dp, depth = 4.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = LotusIndigo, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = order.productTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = order.statusEnum.labelEn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "${order.quantityKg} kg × ₹${formatMoney(order.unitPrice)} = ₹${formatMoney(order.totalAmount)}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = PaddyGreenDark
            )
            Text(
                text = if (isFarmerView) "Buyer: ${order.buyerName} • Deliver to: ${order.deliveryVillage}" else "Delivery: ${order.deliveryVillage}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isFarmerView && order.statusEnum == OrderStatus.PLACED && onConfirm != null) {
                    OutlinedButton(onClick = onConfirm, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PaddyGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Confirm", color = PaddyGreenDark)
                    }
                }
                if (isFarmerView && order.statusEnum == OrderStatus.CONFIRMED && onComplete != null) {
                    OutlinedButton(onClick = onComplete, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Text("Mark Completed", color = PaddyGreenDark)
                    }
                }
                if ((order.statusEnum == OrderStatus.PLACED || (isFarmerView && order.statusEnum == OrderStatus.CONFIRMED)) && onCancel != null) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Text("Cancel", color = BerryRose)
                    }
                }
                if (!isFarmerView && order.statusEnum == OrderStatus.PLACED && onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete order", tint = BerryRose)
                    }
                }
            }
        }
    }
}

private fun cropColor(cat: CropCategory): Color = when (cat) {
    CropCategory.PADDY -> PaddyGreen
    CropCategory.MIRCHI -> CoralAccent
    CropCategory.MANGO -> Color(0xFFD97706)
    CropCategory.OTHER -> LotusIndigo
}

private fun cropContainerColor(cat: CropCategory): Color = when (cat) {
    CropCategory.PADDY -> LeafMintContainer
    CropCategory.MIRCHI -> CoralContainer
    CropCategory.MANGO -> HarvestGoldContainer
    CropCategory.OTHER -> LotusIndigoContainer
}

private fun cropOnContainerColor(cat: CropCategory): Color = when (cat) {
    CropCategory.PADDY -> OnLeafMint
    CropCategory.MIRCHI -> OnCoralContainer
    CropCategory.MANGO -> OnHarvestGoldContainer
    CropCategory.OTHER -> OnLotusIndigoContainer
}
