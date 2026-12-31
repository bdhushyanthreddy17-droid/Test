package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.BookingEntity
import com.example.data.local.ListingEntity
import com.example.data.local.LiveLocationResult
import com.example.data.model.ApVillage
import com.example.data.model.AppTab
import com.example.data.model.FarmerProfile
import com.example.data.model.MapsAgentMessage
import com.example.data.model.PendingAadhaarVerification
import com.example.data.model.ServiceCategory
import com.example.data.model.WeatherUiState
import com.example.data.remote.authStateFlow
import com.example.data.remote.signOutFirebaseAndGoogle
import com.example.data.repository.MarketplaceRepository
import com.example.ui.BookingUiState
import com.example.ui.CropDoctorUiState
import com.example.ui.MarketplaceViewModel
import com.example.ui.RaithuViewModel
import com.example.ui.components.hasLocationPermission
import com.example.ui.screens.AuthGateScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.CropDoctorScreen
import com.example.ui.screens.CustomerSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MapsAgentScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MyBookingsScreen
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.FieldEmerald
import com.example.ui.theme.LeafMintContainer
import com.example.ui.theme.LotusIndigo
import com.example.ui.theme.MonsoonBlue
import com.example.ui.theme.OnLeafMint
import com.example.ui.theme.PaddyGreen
import com.example.ui.theme.RaithuSevaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RaithuSevaTheme {
                RaithuSevaApp()
            }
        }
    }
}

private fun AppTab.selectedIcon(): ImageVector = when (this) {
    AppTab.HOME -> Icons.Rounded.Home
    AppTab.CROP_DOCTOR -> Icons.Rounded.MedicalServices
    AppTab.BOOKING -> Icons.Rounded.Agriculture
    AppTab.MY_BOOKINGS -> Icons.Rounded.BookmarkAdded
    AppTab.MAPS -> Icons.Rounded.Map
}

private fun AppTab.unselectedIcon(): ImageVector = when (this) {
    AppTab.HOME -> Icons.Outlined.Home
    AppTab.CROP_DOCTOR -> Icons.Outlined.MedicalServices
    AppTab.BOOKING -> Icons.Outlined.Agriculture
    AppTab.MY_BOOKINGS -> Icons.Outlined.BookmarkBorder
    AppTab.MAPS -> Icons.Outlined.Map
}

@Composable
fun RaithuSevaApp(
    auth: FirebaseAuth = Firebase.auth,
    viewModel: RaithuViewModel = viewModel()
) {
    val farmerProfile by viewModel.farmerProfile.collectAsStateWithLifecycle()
    val isOtpLoggedIn = farmerProfile.isSignedIn && farmerProfile.isAadhaarVerified
    if (!isOtpLoggedIn) {
        AuthGateScreen(
            hasSavedPassword = viewModel.hasSavedPasswordAccount(),
            onSavePasswordHash = { mobile10, hash ->
                viewModel.saveOneTimePasswordHash(mobile10, hash)
            },
            onLoginWithSavedPassword = { mobile10, password ->
                viewModel.loginWithSavedPassword(mobile10, password)
            },
            onOtpLoginSuccess = { verified ->
                viewModel.syncVerifiedAadhaarFromAuthGate(verified, "")
            }
        )
        return
    }

    AuthenticatedRaithuSevaApp(
        auth = auth,
        viewModel = viewModel
    )
}

@Composable
private fun AuthenticatedRaithuSevaApp(
    auth: FirebaseAuth,
    viewModel: RaithuViewModel
) {
    val firebaseUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var showMarketplaceScreen by remember { mutableStateOf(false) }
    var syncedCloudKey by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val doctorState by viewModel.doctorState.collectAsStateWithLifecycle()
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()
    val filteredListings by viewModel.filteredListings.collectAsStateWithLifecycle()
    val allBookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val selectedVillage by viewModel.selectedVillage.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val farmerProfile by viewModel.farmerProfile.collectAsStateWithLifecycle()
    val otpChallenge by viewModel.otpChallenge.collectAsStateWithLifecycle()
    val showLoginScreen by viewModel.showLoginScreen.collectAsStateWithLifecycle()
    val showSupportScreen by viewModel.showSupportScreen.collectAsStateWithLifecycle()
    val showMapsAgentScreen by viewModel.showMapsAgentScreen.collectAsStateWithLifecycle()
    val mapsMessages by viewModel.mapsMessages.collectAsStateWithLifecycle()
    val isMapsAgentLoading by viewModel.isMapsAgentLoading.collectAsStateWithLifecycle()
    val supportTickets by viewModel.supportTickets.collectAsStateWithLifecycle()
    val liveLocation by viewModel.liveLocation.collectAsStateWithLifecycle()
    val isFetchingLocation by viewModel.isFetchingLocation.collectAsStateWithLifecycle()
    val locationMessage by viewModel.locationMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val performFullSignOut: () -> Unit = {
        scope.launch {
            viewModel.signOutFarmerProfile()
            if (auth.currentUser != null) {
                signOutFirebaseAndGoogle(context, auth)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (context.hasLocationPermission()) {
            viewModel.autoDetectLocationIfPermitted()
        }
    }

    if (showMarketplaceScreen) {
        BackHandler(onBack = { showMarketplaceScreen = false })
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            val activeCloudUser = firebaseUser
            if (activeCloudUser == null) {
                com.example.ui.screens.MarketplaceCloudConnectScreen(
                    farmerProfile = farmerProfile,
                    auth = auth,
                    onBack = { showMarketplaceScreen = false }
                )
            } else {
                key(activeCloudUser.uid) {
                    val marketplaceViewModel: MarketplaceViewModel = viewModel(
                        key = activeCloudUser.uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY]) {
                                    "APPLICATION_KEY missing from CreationExtras"
                                }
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                MarketplaceViewModel(MarketplaceRepository(db, auth), activeCloudUser.uid)
                            }
                        }
                    )
                    val cloudProfileState by marketplaceViewModel.profileState.collectAsStateWithLifecycle()
                    LaunchedEffect(activeCloudUser.uid, farmerProfile.aadhaarHash) {
                        val syncKey = "${activeCloudUser.uid}:${farmerProfile.aadhaarHash}"
                        if (syncedCloudKey != syncKey &&
                            farmerProfile.isAadhaarVerified &&
                            farmerProfile.aadhaarLast4.length == 4 &&
                            farmerProfile.aadhaarHash.matches(Regex("^[a-f0-9]{64}$")) &&
                            farmerProfile.mobileNumber.matches(Regex("^[6-9][0-9]{9}$"))
                        ) {
                            syncedCloudKey = syncKey
                            marketplaceViewModel.recordAadhaarOtpLogin(
                                PendingAadhaarVerification(
                                    mobileNumber = farmerProfile.mobileNumber,
                                    aadhaarLast4 = farmerProfile.aadhaarLast4,
                                    aadhaarHash = farmerProfile.aadhaarHash,
                                    maskedAadhaar = farmerProfile.maskedAadhaar,
                                    maskedMobile = farmerProfile.maskedMobile
                                ),
                                syncExistingProfile = true
                            )
                        }
                    }
                    LaunchedEffect(cloudProfileState) {
                        val doc = (cloudProfileState as? com.example.data.model.UiState.Success)?.data
                        if (doc != null) {
                            viewModel.syncProfileFromCloud(doc)
                        }
                    }
                    MarketplaceScreen(
                        viewModel = marketplaceViewModel,
                        defaultDisplayName = activeCloudUser.displayName.orEmpty(),
                        defaultVillage = selectedVillage.nameEn,
                        localAadhaarProfile = farmerProfile,
                        onSignOut = {
                            scope.launch {
                                signOutFirebaseAndGoogle(context, auth)
                            }
                        },
                        onClose = { showMarketplaceScreen = false }
                    )
                }
            }
        }
        return
    }

    if (showLoginScreen) {
        BackHandler(onBack = viewModel::closeLoginScreen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            LoginScreen(
                currentProfile = farmerProfile,
                otpChallenge = otpChallenge,
                isFetchingLocation = isFetchingLocation,
                onAutoDetectVillage = { onDetected ->
                    viewModel.fetchLiveLocation(autoTriggered = false) { loc ->
                        onDetected(loc.placeName)
                    }
                },
                onSendLoginOtp = viewModel::sendLoginOtp,
                onSendRegisterOtp = viewModel::sendRegisterOtp,
                onVerifyOtp = { otp ->
                    viewModel.verifyOtpAndAuthenticate(otp) { verified ->
                        scope.launch {
                            val passkey = com.example.data.local.SavedPasswordHelper.generateSessionPassword()
                            val hash = com.example.data.local.SavedPasswordHelper.hashPassword(passkey)
                            viewModel.saveOneTimePasswordHash(verified.mobileNumber, hash)
                            com.example.data.local.SavedPasswordHelper.saveToPasswordManager(
                                context = context,
                                mobile10 = verified.mobileNumber,
                                sessionPassword = passkey
                            )
                        }
                        if (auth.currentUser != null) {
                            val databaseId = context.getString(R.string.firestore_database_id)
                            val repo = MarketplaceRepository(FirebaseFirestore.getInstance(databaseId), auth)
                            scope.launch {
                                repo.recordAadhaarOtpLogin(verified, syncExistingProfile = true)
                            }
                        }
                    }
                },
                onResendOtp = viewModel::resendActiveOtp,
                onCancelOtp = viewModel::clearOtpChallenge,
                onSignOut = performFullSignOut,
                onOpenSupport = viewModel::openSupportScreen,
                onClose = viewModel::closeLoginScreen
            )
        }
        return
    }

    if (showSupportScreen) {
        BackHandler(onBack = viewModel::closeSupportScreen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            CustomerSupportScreen(
                farmerProfile = farmerProfile,
                tickets = supportTickets,
                onSubmitTicket = viewModel::submitSupportTicket,
                onDeleteTicket = viewModel::deleteSupportTicket,
                onClose = viewModel::closeSupportScreen
            )
        }
        return
    }

    if (showMapsAgentScreen) {
        BackHandler(onBack = viewModel::closeMapsAgentScreen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            MapsAgentScreen(
                selectedVillage = selectedVillage,
                messages = mapsMessages,
                isLoading = isMapsAgentLoading,
                dataSourceLabel = viewModel.mapsAgentService.activeSourceLabel,
                hasGoogleMapsKey = viewModel.mapsAgentService.hasGoogleMapsKey,
                onSendQuery = viewModel::sendMapsAgentQuery,
                onClose = viewModel::closeMapsAgentScreen
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.navigateTo(tab) },
                            modifier = Modifier.testTag("nav_${tab.route}"),
                            icon = {
                                NavTabIcon(
                                    tab = tab,
                                    selected = selected,
                                    bookingCount = allBookings.size
                                )
                            },
                            label = {
                                Text(
                                    text = tab.labelEn,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PaddyGreen,
                                selectedTextColor = PaddyGreen,
                                indicatorColor = LeafMintContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    RaithuScreenHost(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        doctorState = doctorState,
                        bookingState = bookingState,
                        farmerProfile = farmerProfile,
                        filteredListings = filteredListings,
                        allBookings = allBookings,
                        selectedVillage = selectedVillage,
                        weatherState = weatherState,
                        liveLocation = liveLocation,
                        isFetchingLocation = isFetchingLocation,
                        locationMessage = locationMessage,
                        mapsMessages = mapsMessages,
                        isMapsAgentLoading = isMapsAgentLoading,
                        onOpenMarketplace = { showMarketplaceScreen = true }
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 10.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            val accent = when (tab) {
                                AppTab.HOME -> PaddyGreen
                                AppTab.CROP_DOCTOR -> MonsoonBlue
                                AppTab.BOOKING -> CoralAccent
                                AppTab.MY_BOOKINGS -> LotusIndigo
                                AppTab.MAPS -> FieldEmerald
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab) },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    NavTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        bookingCount = allBookings.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            letterSpacing = androidx.compose.ui.unit.TextUnit(0.2f, androidx.compose.ui.unit.TextUnitType.Sp)
                                        ),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                    RaithuScreenHost(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        doctorState = doctorState,
                        bookingState = bookingState,
                        farmerProfile = farmerProfile,
                        filteredListings = filteredListings,
                        allBookings = allBookings,
                        selectedVillage = selectedVillage,
                        weatherState = weatherState,
                        liveLocation = liveLocation,
                        isFetchingLocation = isFetchingLocation,
                        locationMessage = locationMessage,
                        mapsMessages = mapsMessages,
                        isMapsAgentLoading = isMapsAgentLoading,
                        onOpenMarketplace = { showMarketplaceScreen = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(
    tab: AppTab,
    selected: Boolean,
    bookingCount: Int
) {
    val iconVector = if (selected) tab.selectedIcon() else tab.unselectedIcon()
    if (tab == AppTab.MY_BOOKINGS && bookingCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = PaddyGreen,
                    contentColor = Color.White
                ) {
                    Text(text = if (bookingCount > 9) "9+" else bookingCount.toString())
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = tab.labelEn)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = tab.labelEn)
    }
}

@Composable
private fun RaithuScreenHost(
    currentTab: AppTab,
    viewModel: RaithuViewModel,
    doctorState: CropDoctorUiState,
    bookingState: BookingUiState,
    farmerProfile: FarmerProfile,
    filteredListings: List<ListingEntity>,
    allBookings: List<BookingEntity>,
    selectedVillage: ApVillage,
    weatherState: WeatherUiState,
    liveLocation: LiveLocationResult?,
    isFetchingLocation: Boolean,
    locationMessage: String?,
    mapsMessages: List<MapsAgentMessage>,
    isMapsAgentLoading: Boolean,
    onOpenMarketplace: () -> Unit
) {
    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
        when (tab) {
            AppTab.HOME -> {
                HomeScreen(
                    bookingCount = allBookings.size,
                    farmerProfile = farmerProfile,
                    selectedVillage = selectedVillage,
                    weatherState = weatherState,
                    isFetchingLocation = isFetchingLocation,
                    isLiveGpsActive = liveLocation != null,
                    locationMessage = locationMessage,
                    onOpenLogin = viewModel::openLoginScreen,
                    onOpenSupport = viewModel::openSupportScreen,
                    onOpenMapsAgent = { viewModel.openMapsAgentScreen() },
                    onOpenMarketplace = onOpenMarketplace,
                    onVillageSelected = viewModel::selectVillage,
                    onManualVillageEntered = viewModel::selectManualVillage,
                    onUseLiveLocation = { viewModel.fetchLiveLocation(autoTriggered = false) },
                    onRefreshWeather = viewModel::refreshWeather,
                    onNavigate = { target, category ->
                        viewModel.navigateTo(target, category)
                    }
                )
            }

            AppTab.CROP_DOCTOR -> {
                CropDoctorScreen(
                    state = doctorState,
                    onSelectCrop = viewModel::selectCrop,
                    onPhotoPicked = viewModel::onPhotoPicked,
                    onUseSampleLeaf = viewModel::useSampleLeafPhoto,
                    onCheckDisease = viewModel::checkDisease,
                    onReset = viewModel::resetDoctorCheck,
                    onBookSprayer = {
                        viewModel.navigateTo(AppTab.BOOKING, ServiceCategory.SPRAYER)
                    },
                    onBackHome = { viewModel.navigateTo(AppTab.HOME) }
                )
            }

            AppTab.BOOKING -> {
                BookingScreen(
                    state = bookingState,
                    farmerProfile = farmerProfile,
                    listings = filteredListings,
                    isFetchingLocation = isFetchingLocation,
                    isLiveGpsActive = liveLocation != null,
                    liveLocationLabel = liveLocation?.placeName,
                    onUseLiveLocation = { viewModel.fetchLiveLocation(autoTriggered = false) },
                    onAutoDetectPlace = { onDetected ->
                        viewModel.fetchLiveLocation(autoTriggered = false) { loc ->
                            onDetected(loc.placeName, loc.district)
                        }
                    },
                    onSelectCategory = viewModel::selectServiceCategory,
                    onVillageQueryChange = viewModel::updateVillageQuery,
                    onBookNowClick = viewModel::openBookingForm,
                    onAddOwnerClick = viewModel::openAddOwnerSheet,
                    onDeleteUserListing = viewModel::deleteUserListing,
                    onDismissOwnerBanner = viewModel::clearOwnerAddedBanner,
                    onDismissBookingForm = viewModel::closeBookingForm,
                    onSubmitBooking = viewModel::submitBooking,
                    onDismissAddOwnerSheet = viewModel::closeAddOwnerSheet,
                    onSubmitOwnerListing = viewModel::addOwnerListing,
                    onDismissSuccessDialog = viewModel::dismissBookingSuccess,
                    onViewMyBookings = {
                        viewModel.dismissBookingSuccess()
                        viewModel.navigateTo(AppTab.MY_BOOKINGS)
                    },
                    onBackHome = { viewModel.navigateTo(AppTab.HOME) }
                )
            }

            AppTab.MY_BOOKINGS -> {
                MyBookingsScreen(
                    bookings = allBookings,
                    onCancelBooking = viewModel::cancelBooking,
                    onExploreBooking = {
                        viewModel.navigateTo(AppTab.BOOKING, ServiceCategory.TRACTOR)
                    },
                    onBackHome = { viewModel.navigateTo(AppTab.HOME) }
                )
            }

            AppTab.MAPS -> {
                MapsAgentScreen(
                    selectedVillage = selectedVillage,
                    messages = mapsMessages,
                    isLoading = isMapsAgentLoading,
                    dataSourceLabel = viewModel.mapsAgentService.activeSourceLabel,
                    hasGoogleMapsKey = viewModel.mapsAgentService.hasGoogleMapsKey,
                    onSendQuery = viewModel::sendMapsAgentQuery,
                    onClose = { viewModel.navigateTo(AppTab.HOME) }
                )
            }
        }
    }
}
