package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AadhaarAuthHelper
import com.example.data.local.BookingEntity
import com.example.data.local.ListingEntity
import com.example.data.local.LiveLocationResult
import com.example.data.local.LocationHelper
import com.example.data.local.RaithuDatabase
import com.example.data.model.ApVillage
import com.example.data.model.ApVillages
import com.example.data.model.AppTab
import com.example.data.model.CropDiseaseResult
import com.example.data.model.CropType
import com.example.data.model.FarmerProfile
import com.example.data.model.MapsAgentMessage
import com.example.data.model.MapsAgentQueryIntent
import com.example.data.model.OtpChallenge
import com.example.data.model.ServiceCategory
import com.example.data.model.SupportTicket
import com.example.data.model.WeatherUiState
import com.example.data.remote.MapsAgentService
import com.example.data.remote.WeatherService
import com.example.data.repository.RaithuRepository
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CropDoctorUiState(
    val selectedCrop: CropType = CropType.TOMATO,
    val selectedImageUri: Uri? = null,
    val useSampleLeaf: Boolean = false,
    val isChecking: Boolean = false,
    val result: CropDiseaseResult? = null,
    val errorMessage: String? = null
)

data class BookingUiState(
    val selectedCategory: ServiceCategory = ServiceCategory.TRACTOR,
    val villageQuery: String = "",
    val selectedListingForBooking: ListingEntity? = null,
    val showAddOwnerSheet: Boolean = false,
    val lastBookingSuccess: BookingEntity? = null,
    val ownerAddedBannerMessage: String? = null
)

class RaithuViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RaithuRepository
    private val weatherService = WeatherService()
    private val prefs = application.getSharedPreferences("raithu_prefs", Context.MODE_PRIVATE)

    // --- Farmer Profile (Aadhaar Card + Linked Mobile Number + OTP) ---
    private val _farmerProfile = MutableStateFlow(loadFarmerProfile())
    val farmerProfile: StateFlow<FarmerProfile> = _farmerProfile.asStateFlow()

    private val _otpChallenge = MutableStateFlow<OtpChallenge?>(null)
    val otpChallenge: StateFlow<OtpChallenge?> = _otpChallenge.asStateFlow()

    private var pendingRegistration: FarmerProfile? = null
    private var pendingLoginAccount: FarmerProfile? = null
    private var lastOtpSentEpochMs: Long = 0L
    private var otpResendCount: Int = 0

    private val _showLoginScreen = MutableStateFlow(false)
    val showLoginScreen: StateFlow<Boolean> = _showLoginScreen.asStateFlow()

    private val _showSupportScreen = MutableStateFlow(false)
    val showSupportScreen: StateFlow<Boolean> = _showSupportScreen.asStateFlow()

    // --- Real-Time Google Maps Places & Directions Agent ---
    val mapsAgentService = MapsAgentService()

    private val _showMapsAgentScreen = MutableStateFlow(false)
    val showMapsAgentScreen: StateFlow<Boolean> = _showMapsAgentScreen.asStateFlow()

    private val _isMapsAgentLoading = MutableStateFlow(false)
    val isMapsAgentLoading: StateFlow<Boolean> = _isMapsAgentLoading.asStateFlow()

    private val _mapsMessages = MutableStateFlow<List<MapsAgentMessage>>(
        listOf(
            MapsAgentMessage.AgentReply(
                msgId = "welcome",
                title = "Namaskaram! Maps & Directions Agent",
                bodyEn = "Ask me for nearby places (fertilizer shops, tractor service, agriculture offices) or road routes & driving directions around Tirupati and Andhra Pradesh.",
                bodyTe = "తిరుపతి మరియు ఆంధ్రప్రదేశ్‌లో ఎరువుల షాపులు, ట్రాక్టర్ సర్వీస్, రైతు భరోసా కేంద్రాలు లేదా ఏదైనా ఊరికి దారి / దూరం అడగండి.",
                sourceLabel = mapsAgentService.activeSourceLabel
            )
        )
    )
    val mapsMessages: StateFlow<List<MapsAgentMessage>> = _mapsMessages.asStateFlow()

    private var mapsMsgCounter = 1

    private val _supportTickets = MutableStateFlow(loadSupportTickets())
    val supportTickets: StateFlow<List<SupportTicket>> = _supportTickets.asStateFlow()

    // --- Selected Village (strictly Andhra Pradesh; default Tirupati) & Live GPS ---
    private val _selectedVillage = MutableStateFlow(loadSafeInitialVillage())
    val selectedVillage: StateFlow<ApVillage> = _selectedVillage.asStateFlow()

    private fun loadSafeInitialVillage(): ApVillage {
        val saved = prefs.getString("selected_village", null).orEmpty().trim()
        if (saved.isBlank() || ApVillages.isBlockedForeignLocation(saved)) {
            prefs.edit().putString("selected_village", ApVillages.defaultVillage.nameEn).apply()
            return ApVillages.defaultVillage
        }
        return ApVillages.resolveManualVillage(saved)
    }

    private val _liveLocation = MutableStateFlow<LiveLocationResult?>(null)
    val liveLocation: StateFlow<LiveLocationResult?> = _liveLocation.asStateFlow()

    private val _isFetchingLocation = MutableStateFlow(false)
    val isFetchingLocation: StateFlow<Boolean> = _isFetchingLocation.asStateFlow()

    private val _locationMessage = MutableStateFlow<String?>(null)
    val locationMessage: StateFlow<String?> = _locationMessage.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    init {
        val db = RaithuDatabase.getInstance(application)
        repository = RaithuRepository(db.listingDao(), db.bookingDao())
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        refreshWeather()
    }

    private fun loadFarmerProfile(): FarmerProfile {
        // Purge any legacy email key from earlier app versions
        if (prefs.contains("farmer_email")) {
            prefs.edit().remove("farmer_email").apply()
        }
        val rawVillage = prefs.getString("farmer_village", "") ?: ""
        val safeVillage = ApVillages.sanitizeVillageOrDefault(rawVillage, "Tirupati, Andhra Pradesh")
        if (rawVillage != safeVillage && rawVillage.isNotBlank()) {
            prefs.edit().putString("farmer_village", safeVillage).apply()
        }
        val signedIn = prefs.getBoolean("farmer_signed_in", false)
        return FarmerProfile(
            fullName = prefs.getString("farmer_name", "") ?: "",
            mobileNumber = prefs.getString("farmer_mobile", "") ?: "",
            aadhaarLast4 = prefs.getString("farmer_aadhaar_last4", "") ?: "",
            aadhaarHash = prefs.getString("farmer_aadhaar_hash", "") ?: "",
            village = if (rawVillage.isBlank() && !signedIn) "" else safeVillage,
            isAadhaarVerified = prefs.getBoolean("farmer_aadhaar_verified", false),
            isSignedIn = signedIn
        )
    }

    private fun loadRegisteredAccounts(): MutableList<FarmerProfile> {
        val raw = prefs.getString("registered_accounts_json", "[]") ?: "[]"
        val list = mutableListOf<FarmerProfile>()
        var changed = false
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val v = obj.optString("village")
                val safeV = ApVillages.sanitizeVillageOrDefault(v, "Tirupati, Andhra Pradesh")
                if (v != safeV || obj.has("email")) changed = true
                list.add(
                    FarmerProfile(
                        fullName = obj.optString("name"),
                        mobileNumber = obj.optString("mobile"),
                        aadhaarLast4 = obj.optString("aadhaarLast4"),
                        aadhaarHash = obj.optString("aadhaarHash"),
                        village = safeV,
                        isAadhaarVerified = obj.optBoolean("isAadhaarVerified", false),
                        isSignedIn = true
                    )
                )
            }
        } catch (_: Exception) {
        }
        if (changed) saveRegisteredAccounts(list)
        return list
    }

    private fun saveRegisteredAccounts(accounts: List<FarmerProfile>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("name", acc.fullName)
                    put("mobile", acc.mobileNumber)
                    put("aadhaarLast4", acc.aadhaarLast4)
                    put("aadhaarHash", acc.aadhaarHash)
                    put("village", acc.village)
                    put("isAadhaarVerified", acc.isAadhaarVerified)
                }
            )
        }
        prefs.edit().putString("registered_accounts_json", arr.toString()).apply()
    }

    private fun loadSupportTickets(): List<SupportTicket> {
        val raw = prefs.getString("support_tickets_json", "[]") ?: "[]"
        val list = mutableListOf<SupportTicket>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SupportTicket(
                        id = obj.optString("id"),
                        category = obj.optString("category"),
                        farmerName = obj.optString("farmerName"),
                        phone = obj.optString("phone"),
                        message = obj.optString("message"),
                        createdAtLabel = obj.optString("createdAtLabel")
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }

    private fun saveSupportTickets(tickets: List<SupportTicket>) {
        val arr = JSONArray()
        tickets.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("category", t.category)
                    put("farmerName", t.farmerName)
                    put("phone", t.phone)
                    put("message", t.message)
                    put("createdAtLabel", t.createdAtLabel)
                }
            )
        }
        prefs.edit().putString("support_tickets_json", arr.toString()).apply()
    }

    fun openLoginScreen() {
        _showSupportScreen.value = false
        _showLoginScreen.value = true
    }

    fun closeLoginScreen() {
        clearOtpChallenge()
        _showLoginScreen.value = false
    }

    fun clearOtpChallenge() {
        _otpChallenge.value = null
        pendingRegistration = null
        pendingLoginAccount = null
        lastOtpSentEpochMs = 0L
        otpResendCount = 0
    }

    fun openSupportScreen() {
        clearOtpChallenge()
        _showLoginScreen.value = false
        _showSupportScreen.value = true
    }

    fun closeSupportScreen() {
        _showSupportScreen.value = false
    }

    fun openMapsAgentScreen(initialQuery: String? = null) {
        _showLoginScreen.value = false
        _showSupportScreen.value = false
        _showMapsAgentScreen.value = true
        if (!initialQuery.isNullOrBlank()) {
            sendMapsAgentQuery(initialQuery)
        }
    }

    fun closeMapsAgentScreen() {
        _showMapsAgentScreen.value = false
    }

    fun sendMapsAgentQuery(rawQuery: String) {
        val clean = rawQuery.trim()
        if (clean.isBlank() || _isMapsAgentLoading.value) return
        val userMsgId = "u_${mapsMsgCounter++}"
        _mapsMessages.update { it + MapsAgentMessage.UserQuery(userMsgId, clean) }

        val anchor = _selectedVillage.value
        val intent = MapsAgentService.parseQuery(clean, anchor.nameEn)

        viewModelScope.launch {
            _isMapsAgentLoading.value = true
            when (intent) {
                is MapsAgentQueryIntent.Directions -> {
                    val result = mapsAgentService.computeDirections(
                        originText = intent.originText,
                        destinationText = intent.destinationText,
                        anchorVillage = anchor
                    )
                    _isMapsAgentLoading.value = false
                    result.onSuccess { route ->
                        val reply = MapsAgentMessage.AgentReply(
                            msgId = "a_${mapsMsgCounter++}",
                            title = "Route: ${route.originLabel} → ${route.destinationLabel}",
                            bodyEn = "Road distance is ${route.distanceKm} km (about ${route.durationMinutes} min drive). ${route.summary}.",
                            bodyTe = "${route.originLabel} నుండి ${route.destinationLabel} వరకు ${route.distanceKm} కి.మీ. ప్రయాణ సమయం సుమారు ${route.durationMinutes} నిమిషాలు.",
                            route = route,
                            sourceLabel = route.sourceLabel
                        )
                        _mapsMessages.update { it + reply }
                    }.onFailure { err ->
                        _mapsMessages.update {
                            it + MapsAgentMessage.AgentReply(
                                msgId = "a_${mapsMsgCounter++}",
                                title = "Could not load route",
                                bodyEn = err.message ?: "Check internet connection or try a nearby town like Tirupati, Chandragiri, Renigunta, Puttur, or Srikalahasti.",
                                bodyTe = "దారి వివరాలు రాలేదు. ఇంటర్నెట్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి.",
                                sourceLabel = mapsAgentService.activeSourceLabel,
                                isError = true
                            )
                        }
                    }
                }

                is MapsAgentQueryIntent.PlacesSearch -> {
                    val result = mapsAgentService.searchPlaces(intent.query, anchor)
                    _isMapsAgentLoading.value = false
                    result.onSuccess { places ->
                        val reply = if (places.isEmpty()) {
                            MapsAgentMessage.AgentReply(
                                msgId = "a_${mapsMsgCounter++}",
                                title = "No places found",
                                bodyEn = "No matching places found for \"${intent.query}\" near ${anchor.nameEn}. Try \"fertilizer shop\", \"tractor service\", or \"agriculture office\".",
                                bodyTe = "\"${intent.query}\" కోసం దగ్గర్లో ప్రదేశాలు దొరకలేదు. వేరే పేరు ప్రయత్నించండి.",
                                sourceLabel = mapsAgentService.activeSourceLabel
                            )
                        } else {
                            MapsAgentMessage.AgentReply(
                                msgId = "a_${mapsMsgCounter++}",
                                title = "Found ${places.size} places near ${anchor.nameEn}",
                                bodyEn = "Showing closest live results for \"${intent.query}\" around ${anchor.nameEn}, Andhra Pradesh.",
                                bodyTe = "${anchor.nameTe} దగ్గర్లో \"${intent.query}\" కోసం ${places.size} ప్రదేశాలు దొరికాయి.",
                                places = places,
                                sourceLabel = places.first().sourceLabel
                            )
                        }
                        _mapsMessages.update { it + reply }
                    }.onFailure { err ->
                        _mapsMessages.update {
                            it + MapsAgentMessage.AgentReply(
                                msgId = "a_${mapsMsgCounter++}",
                                title = "Place search error",
                                bodyEn = err.message ?: "Unable to connect to maps service. Check internet connection.",
                                bodyTe = "మ్యాప్ సర్వీస్ కనెక్ట్ కాలేదు. ఇంటర్నెట్ తనిఖీ చేయండి.",
                                sourceLabel = mapsAgentService.activeSourceLabel,
                                isError = true
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Step 1 of Registration: Validates Name, 12-digit Aadhaar, 10-digit linked mobile,
     * and Village, then issues an OTP challenge for the linked mobile number.
     * Raw 12-digit Aadhaar is immediately hashed with SHA-256 and never stored in plaintext.
     */
    fun sendRegisterOtp(
        name: String,
        aadhaarRaw: String,
        mobileRaw: String,
        village: String
    ): String? {
        if (name.trim().isBlank()) {
            return "Enter your full name • పూర్తి పేరు రాయండి"
        }
        AadhaarAuthHelper.validateAadhaar(aadhaarRaw)?.let { return it }
        AadhaarAuthHelper.validateMobile(mobileRaw)?.let { return it }
        if (village.trim().isBlank()) {
            return "Enter village name • గ్రామం పేరు రాయండి"
        }

        val aadhaarDigits = AadhaarAuthHelper.sanitizeDigits(aadhaarRaw, 12)
        val mobileDigits = AadhaarAuthHelper.sanitizeDigits(mobileRaw, 10)
        val aadhaarHash = AadhaarAuthHelper.hashAadhaar(aadhaarDigits)
        val accounts = loadRegisteredAccounts()
        val duplicate = accounts.any {
            (it.aadhaarHash.isNotBlank() && it.aadhaarHash == aadhaarHash) ||
                it.mobileNumber == mobileDigits
        }
        if (duplicate) {
            return "Aadhaar or mobile already registered. Please use the Login tab.\nఈ ఆధార్ / ఫోన్ ఇప్పటికే నమోదైంది. లాగిన్ చేయండి."
        }

        val safeVillage = ApVillages.sanitizeVillageOrDefault(village, "Tirupati, Andhra Pradesh")
        pendingRegistration = FarmerProfile(
            fullName = name.trim(),
            mobileNumber = mobileDigits,
            aadhaarLast4 = aadhaarDigits.takeLast(4),
            aadhaarHash = aadhaarHash,
            village = safeVillage,
            isAadhaarVerified = true,
            isSignedIn = true
        )
        pendingLoginAccount = null
        lastOtpSentEpochMs = System.currentTimeMillis()
        otpResendCount = 0
        _otpChallenge.value = OtpChallenge(
            sessionId = AadhaarAuthHelper.newSessionId(),
            isRegisterFlow = true,
            maskedAadhaar = AadhaarAuthHelper.maskAadhaar(aadhaarDigits),
            maskedMobile = AadhaarAuthHelper.maskMobile(mobileDigits),
            previewOtpCode = AadhaarAuthHelper.generateOtpCode(),
            expiresAtEpochMs = AadhaarAuthHelper.newExpiryEpochMs()
        )
        return null
    }

    /**
     * Step 1 of Login: Looks up registered account requiring BOTH Aadhaar number AND linked
     * 10-digit mobile number to match before issuing an OTP challenge.
     */
    fun sendLoginOtp(aadhaarRaw: String, mobileRaw: String): String? {
        val aadhaarDigits = AadhaarAuthHelper.sanitizeDigits(aadhaarRaw, 12)
        val mobileDigits = AadhaarAuthHelper.sanitizeDigits(mobileRaw, 10)
        AadhaarAuthHelper.validateAadhaar(aadhaarDigits)?.let { return it }
        AadhaarAuthHelper.validateMobile(mobileDigits)?.let { return it }

        val aadhaarHash = AadhaarAuthHelper.hashAadhaar(aadhaarDigits)
        val accounts = loadRegisteredAccounts()
        val found = accounts.firstOrNull { acc ->
            acc.aadhaarHash == aadhaarHash && acc.mobileNumber == mobileDigits
        } ?: return "No matching Aadhaar + linked mobile found. Tap Register to link your Aadhaar.\nఆధార్ మరియు మొబైల్ నంబర్ సరిపోలలేదు. ముందు నమోదు చేసుకోండి."

        pendingLoginAccount = found
        pendingRegistration = null
        lastOtpSentEpochMs = System.currentTimeMillis()
        otpResendCount = 0
        _otpChallenge.value = OtpChallenge(
            sessionId = AadhaarAuthHelper.newSessionId(),
            isRegisterFlow = false,
            maskedAadhaar = found.maskedAadhaar,
            maskedMobile = found.maskedMobile,
            previewOtpCode = AadhaarAuthHelper.generateOtpCode(),
            expiresAtEpochMs = AadhaarAuthHelper.newExpiryEpochMs()
        )
        return null
    }

    fun resendActiveOtp(): String? {
        val current = _otpChallenge.value ?: return "Request OTP first • ముందు OTP పంపండి"
        val now = System.currentTimeMillis()
        val elapsedMs = now - lastOtpSentEpochMs
        if (otpResendCount >= AadhaarAuthHelper.MAX_RESENDS_PER_SESSION) {
            return "OTP resend limit reached. Edit details to start a new session."
        }
        if (elapsedMs < AadhaarAuthHelper.OTP_RESEND_COOLDOWN_MS) {
            val waitSec = ((AadhaarAuthHelper.OTP_RESEND_COOLDOWN_MS - elapsedMs) / 1000L).coerceAtLeast(1L)
            return "Please wait ${waitSec}s before resending OTP."
        }
        otpResendCount += 1
        lastOtpSentEpochMs = now
        _otpChallenge.value = current.copy(
            sessionId = AadhaarAuthHelper.newSessionId(),
            previewOtpCode = AadhaarAuthHelper.generateOtpCode(),
            expiresAtEpochMs = AadhaarAuthHelper.newExpiryEpochMs(now),
            remainingAttempts = 5
        )
        return null
    }

    /**
     * Step 2 of both Login & Register: Validates the 6-digit OTP using constant-time comparison.
     */
    fun verifyOtpAndAuthenticate(
        enteredOtp: String,
        onVerifiedSync: ((com.example.data.model.PendingAadhaarVerification) -> Unit)? = null
    ): String? {
        val challenge = _otpChallenge.value
            ?: return "No active OTP request. Tap Send OTP first.\nముందు OTP పంపండి బటన్ నొక్కండి."

        val cleanOtp = AadhaarAuthHelper.sanitizeDigits(enteredOtp, 6)
        if (cleanOtp.length != 6) {
            return "Enter 6-digit OTP • 6 అంకెల OTP రాయండి"
        }
        if (System.currentTimeMillis() > challenge.expiresAtEpochMs) {
            return "OTP expired. Tap Resend OTP.\nOTP గడువు ముగిసింది. మళ్లీ పంపండి."
        }
        if (challenge.remainingAttempts <= 0) {
            return "Too many wrong attempts. Tap Resend OTP.\nచాలా తప్పు ప్రయత్నాలు. మళ్లీ OTP పంపండి."
        }
        if (!AadhaarAuthHelper.verifyOtpConstantTime(cleanOtp, challenge.previewOtpCode)) {
            val left = (challenge.remainingAttempts - 1).coerceAtLeast(0)
            _otpChallenge.value = challenge.copy(remainingAttempts = left)
            return "Wrong OTP ($left tries left) • తప్పు OTP ($left ప్రయత్నాలు ఉన్నాయి)"
        }

        val verifiedProfile: FarmerProfile = if (challenge.isRegisterFlow) {
            val profile = pendingRegistration ?: return "Registration data missing. Try again."
            val accounts = loadRegisteredAccounts()
            accounts.add(profile)
            saveRegisteredAccounts(accounts)
            persistActiveProfile(profile)
            val matchedVillage = ApVillages.list.firstOrNull {
                it.nameEn.equals(profile.village, ignoreCase = true) || profile.village.contains(it.nameTe)
            }
            if (matchedVillage != null) {
                selectVillage(matchedVillage)
            }
            profile
        } else {
            val account = pendingLoginAccount ?: return "Account lookup missing. Try again."
            val updated = account.copy(isAadhaarVerified = true, isSignedIn = true)
            persistActiveProfile(updated)
            updated
        }

        if (verifiedProfile.aadhaarLast4.length == 4 &&
            verifiedProfile.aadhaarHash.matches(Regex("^[a-f0-9]{64}$")) &&
            verifiedProfile.mobileNumber.length == 10
        ) {
            onVerifiedSync?.invoke(
                com.example.data.model.PendingAadhaarVerification(
                    mobileNumber = verifiedProfile.mobileNumber,
                    aadhaarLast4 = verifiedProfile.aadhaarLast4,
                    aadhaarHash = verifiedProfile.aadhaarHash,
                    maskedAadhaar = verifiedProfile.maskedAadhaar,
                    maskedMobile = verifiedProfile.maskedMobile
                )
            )
        }

        clearOtpChallenge()
        _showLoginScreen.value = false
        return null
    }

    private fun persistActiveProfile(profile: FarmerProfile) {
        prefs.edit()
            .remove("farmer_email")
            .putString("farmer_name", profile.fullName)
            .putString("farmer_mobile", profile.mobileNumber)
            .putString("farmer_aadhaar_last4", profile.aadhaarLast4)
            .putString("farmer_aadhaar_hash", profile.aadhaarHash)
            .putString("farmer_village", profile.village)
            .putBoolean("farmer_aadhaar_verified", profile.isAadhaarVerified)
            .putBoolean("farmer_signed_in", profile.isSignedIn)
            .commit()
        _farmerProfile.value = profile
    }

    private fun savePasswordHashMap(map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (mobile, hash) -> obj.put(mobile, hash) }
        prefs.edit().putString("saved_password_hashes_json", obj.toString()).commit()
    }

    private fun loadPasswordHashMap(): MutableMap<String, String> {
        val raw = prefs.getString("saved_password_hashes_json", "{}") ?: "{}"
        val out = mutableMapOf<String, String>()
        try {
            val obj = JSONObject(raw)
            obj.keys().forEach { key ->
                val value = obj.optString(key)
                if (value.matches(Regex("^[a-f0-9]{64}$"))) {
                    out[key] = value
                }
            }
        } catch (_: Exception) {
        }
        return out
    }

    fun saveOneTimePasswordHash(mobile10: String, passwordHash: String) {
        val cleanMobile = com.example.data.local.SavedPasswordHelper.normalizeIndianMobile10(mobile10)
        if (cleanMobile.length != 10 || !passwordHash.matches(Regex("^[a-f0-9]{64}$"))) return
        val map = loadPasswordHashMap()
        map[cleanMobile] = passwordHash
        savePasswordHashMap(map)
        prefs.edit()
            .putBoolean("has_saved_password", true)
            .putString("last_saved_password_mobile", cleanMobile)
            .commit()
    }

    fun hasSavedPasswordAccount(): Boolean =
        prefs.getBoolean("has_saved_password", false) || loadPasswordHashMap().isNotEmpty()

    fun isCurrentAccountPasswordSaved(): Boolean {
        val mobile = _farmerProfile.value.mobileNumber
        return mobile.length == 10 && loadPasswordHashMap().containsKey(mobile)
    }

    /**
     * Authenticates using a passkey retrieved from Android Password Manager (constant-time SHA-256 check).
     */
    fun loginWithSavedPassword(mobileRaw: String, rawPassword: String): String? {
        val cleanMobile = com.example.data.local.SavedPasswordHelper.normalizeIndianMobile10(mobileRaw)
        if (cleanMobile.length != 10) {
            return "Saved login mobile number is invalid. Please sign in with Aadhaar + OTP."
        }
        val expectedHash = loadPasswordHashMap()[cleanMobile]
            ?: return "No matching saved one-time login found on this device. Please sign in with Aadhaar + OTP."
        if (!com.example.data.local.SavedPasswordHelper.verifyPasswordConstantTime(rawPassword, expectedHash)) {
            return "Saved password did not match this device. Please sign in with Aadhaar + OTP."
        }
        val matched = loadRegisteredAccounts().firstOrNull { it.mobileNumber == cleanMobile }
            ?: return "Account record missing. Please sign in with Aadhaar + OTP."
        persistActiveProfile(matched.copy(isAadhaarVerified = true, isSignedIn = true))
        return null
    }

    fun syncVerifiedAadhaarFromAuthGate(
        verification: com.example.data.model.PendingAadhaarVerification,
        displayName: String
    ) {
        val current = _farmerProfile.value
        val resolvedName = current.fullName.ifBlank { displayName.trim() }
        val resolvedVillage = ApVillages.sanitizeVillageOrDefault(
            current.village.ifBlank { _selectedVillage.value.nameEn },
            "Tirupati, Andhra Pradesh"
        )
        val updated = FarmerProfile(
            fullName = resolvedName,
            mobileNumber = verification.mobileNumber,
            aadhaarLast4 = verification.aadhaarLast4,
            aadhaarHash = verification.aadhaarHash,
            village = resolvedVillage,
            isAadhaarVerified = true,
            isSignedIn = true
        )
        val accounts = loadRegisteredAccounts()
        val existingIdx = accounts.indexOfFirst {
            it.aadhaarHash == updated.aadhaarHash && it.mobileNumber == updated.mobileNumber
        }
        if (existingIdx >= 0) {
            accounts[existingIdx] = updated
        } else {
            accounts.add(updated)
        }
        saveRegisteredAccounts(accounts)
        persistActiveProfile(updated)
    }

    fun syncProfileFromCloud(doc: com.example.data.model.UserProfileDoc) {
        val current = _farmerProfile.value
        val validCloudAadhaar = doc.aadhaarVerified &&
            doc.aadhaarLast4.length == 4 &&
            doc.aadhaarHash.matches(Regex("^[a-f0-9]{64}$"))
        val updated = FarmerProfile(
            fullName = doc.fullName.ifBlank { current.fullName },
            mobileNumber = doc.mobileNumber.ifBlank { current.mobileNumber },
            aadhaarLast4 = if (validCloudAadhaar) doc.aadhaarLast4 else current.aadhaarLast4,
            aadhaarHash = if (validCloudAadhaar) doc.aadhaarHash else current.aadhaarHash,
            village = ApVillages.sanitizeVillageOrDefault(doc.village, "Tirupati, Andhra Pradesh"),
            isAadhaarVerified = validCloudAadhaar || current.isAadhaarVerified,
            isSignedIn = true
        )
        persistActiveProfile(updated)
    }

    fun signOutFarmerProfile() {
        clearOtpChallenge()
        prefs.edit()
            .remove("farmer_email")
            .remove("farmer_name")
            .remove("farmer_mobile")
            .remove("farmer_aadhaar_last4")
            .remove("farmer_aadhaar_hash")
            .remove("farmer_village")
            .remove("farmer_aadhaar_verified")
            .putBoolean("farmer_signed_in", false)
            .commit()
        _farmerProfile.value = FarmerProfile(
            fullName = "",
            mobileNumber = "",
            aadhaarLast4 = "",
            aadhaarHash = "",
            village = "",
            isAadhaarVerified = false,
            isSignedIn = false
        )
    }

    fun submitSupportTicket(category: String, name: String, phone: String, message: String) {
        val ticketNum = 1001 + _supportTickets.value.size
        val now = SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()).format(Date())
        val newTicket = SupportTicket(
            id = "RS-$ticketNum",
            category = category,
            farmerName = name,
            phone = phone,
            message = message,
            createdAtLabel = now
        )
        val updated = listOf(newTicket) + _supportTickets.value
        _supportTickets.value = updated
        saveSupportTickets(updated)
    }

    fun deleteSupportTicket(id: String) {
        val updated = _supportTickets.value.filterNot { it.id == id }
        _supportTickets.value = updated
        saveSupportTickets(updated)
    }

    fun selectVillage(village: ApVillage) {
        val safeVillage = if (ApVillages.isInsideAndhraPradesh(village.latitude, village.longitude)) {
            village
        } else {
            ApVillages.defaultVillage
        }
        _liveLocation.value = null
        _locationMessage.value = null
        _selectedVillage.value = safeVillage
        prefs.edit().putString("selected_village", safeVillage.nameEn).apply()
        refreshWeather()
    }

    fun selectManualVillage(typedName: String) {
        val clean = typedName.trim()
        if (clean.isBlank()) return
        val resolved = ApVillages.resolveManualVillage(clean)
        _liveLocation.value = null
        _selectedVillage.value = resolved
        prefs.edit().putString("selected_village", resolved.nameEn).apply()
        _locationMessage.value = "Village set: ${resolved.nameEn} • ${resolved.district}"
        refreshWeather()
    }

    private var hasAttemptedAutoDetect = false

    fun autoDetectLocationIfPermitted() {
        if (hasAttemptedAutoDetect || _liveLocation.value != null || _isFetchingLocation.value) return
        hasAttemptedAutoDetect = true
        fetchLiveLocation(autoTriggered = true)
    }

    fun fetchLiveLocation(
        autoTriggered: Boolean = false,
        onDetected: ((LiveLocationResult) -> Unit)? = null
    ) {
        if (_isFetchingLocation.value) return
        val app = getApplication<Application>()
        viewModelScope.launch {
            _isFetchingLocation.value = true
            if (!autoTriggered) {
                _locationMessage.value = null
            }
            val res = LocationHelper.fetchCurrentLocation(app)
            _isFetchingLocation.value = false
            res.onSuccess { loc ->
                val safeLoc = if (ApVillages.isInsideAndhraPradesh(loc.latitude, loc.longitude)) {
                    loc
                } else {
                    LocationHelper.tirupatiFallback()
                }
                _liveLocation.value = if (safeLoc.isFallbackDefault) null else safeLoc
                val village = ApVillage(
                    nameEn = safeLoc.placeName,
                    nameTe = safeLoc.placeNameTe,
                    district = safeLoc.district,
                    latitude = safeLoc.latitude,
                    longitude = safeLoc.longitude
                )
                _selectedVillage.value = village
                prefs.edit().putString("selected_village", village.nameEn).apply()
                _locationMessage.value = when {
                    safeLoc.isFallbackDefault && !autoTriggered ->
                        "Default: Tirupati, Andhra Pradesh • GPS బయట / అందుబాటులో లేదు"
                    safeLoc.isFallbackDefault -> null
                    else ->
                        "AP GPS: ${safeLoc.placeName} (${safeLoc.district})"
                }
                onDetected?.invoke(safeLoc)
                _weatherState.value = WeatherUiState.Loading
                val weatherRes = weatherService.fetchWeatherByCoordinates(
                    latitude = safeLoc.latitude,
                    longitude = safeLoc.longitude,
                    displayVillage = village
                )
                _weatherState.value = weatherRes.fold(
                    onSuccess = { WeatherUiState.Success(it) },
                    onFailure = {
                        WeatherUiState.Error(
                            village = village,
                            messageEn = "Unable to load live weather for ${village.nameEn}, Andhra Pradesh.",
                            messageTe = "${village.nameTe} వాతావరణం లోడ్ కాలేదు."
                        )
                    }
                )
            }.onFailure {
                val fallback = ApVillages.defaultVillage
                _liveLocation.value = null
                _selectedVillage.value = fallback
                if (!autoTriggered) {
                    _locationMessage.value = "Default: Tirupati, Andhra Pradesh • తిరుపతి చూపిస్తున్నాం"
                }
                refreshWeather()
            }
        }
    }

    fun clearLocationMessage() {
        _locationMessage.value = null
    }

    fun refreshWeather() {
        val village = _selectedVillage.value
        val live = _liveLocation.value
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            val result = if (live != null) {
                weatherService.fetchWeatherByCoordinates(live.latitude, live.longitude, village)
            } else {
                weatherService.fetchVillageWeather(village)
            }
            _weatherState.value = result.fold(
                onSuccess = { WeatherUiState.Success(it) },
                onFailure = {
                    WeatherUiState.Error(
                        village = village,
                        messageEn = "Unable to load live weather for ${village.nameEn}. Check internet connection.",
                        messageTe = "${village.nameTe} వాతావరణం లోడ్ కాలేదు. ఇంటర్నెట్ కనెక్షన్ తనిఖీ చేయండి."
                    )
                }
            )
        }
    }

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _doctorState = MutableStateFlow(CropDoctorUiState())
    val doctorState: StateFlow<CropDoctorUiState> = _doctorState.asStateFlow()

    private val _bookingState = MutableStateFlow(BookingUiState())
    val bookingState: StateFlow<BookingUiState> = _bookingState.asStateFlow()

    val allBookings: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredListings: StateFlow<List<ListingEntity>> = combine(
        repository.allListings,
        _bookingState,
        _liveLocation
    ) { listings, bookingUi, live ->
        val q = bookingUi.villageQuery.trim().lowercase()
        val withDistances = if (live != null) {
            listings.map { item ->
                val vCoords = ApVillages.findByName(item.village)
                val km = LocationHelper.calculateDistanceKm(
                    live.latitude,
                    live.longitude,
                    vCoords.latitude,
                    vCoords.longitude
                )
                item.copy(distanceKm = km)
            }.sortedWith(
                compareByDescending<ListingEntity> { it.isUserAdded }
                    .thenByDescending { it.availableToday }
                    .thenBy { it.distanceKm }
            )
        } else {
            listings
        }

        withDistances.filter { item ->
            item.category.equals(bookingUi.selectedCategory.key, ignoreCase = true) &&
                (q.isEmpty() ||
                    item.village.lowercase().contains(q) ||
                    item.district.lowercase().contains(q) ||
                    item.ownerName.lowercase().contains(q) ||
                    item.driverName.lowercase().contains(q) ||
                    item.titleEn.lowercase().contains(q) ||
                    item.titleTe.lowercase().contains(q))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun navigateTo(tab: AppTab, preselectedCategory: ServiceCategory? = null) {
        if (preselectedCategory != null) {
            _bookingState.update { it.copy(selectedCategory = preselectedCategory) }
        }
        _currentTab.value = tab
    }

    // --- Crop Doctor Actions ---
    fun selectCrop(crop: CropType) {
        _doctorState.update {
            it.copy(selectedCrop = crop, result = null, errorMessage = null)
        }
    }

    fun onPhotoPicked(uri: Uri?) {
        if (uri != null) {
            _doctorState.update {
                it.copy(
                    selectedImageUri = uri,
                    useSampleLeaf = false,
                    result = null,
                    errorMessage = null
                )
            }
        }
    }

    fun useSampleLeafPhoto() {
        _doctorState.update {
            it.copy(
                selectedImageUri = null,
                useSampleLeaf = true,
                result = null,
                errorMessage = null
            )
        }
    }

    fun checkDisease() {
        val current = _doctorState.value
        if (current.selectedImageUri == null && !current.useSampleLeaf) {
            _doctorState.update {
                it.copy(
                    errorMessage = "Please upload a leaf photo (or tap Try Sample Leaf) first.\nమొదట ఆకు ఫోటో ఎంచుకోండి (లేదా నమూనా ఆకు నొక్కండి)."
                )
            }
            return
        }

        viewModelScope.launch {
            _doctorState.update { it.copy(isChecking = true, result = null, errorMessage = null) }
            delay(1050)
            val sampleResult = repository.diagnoseCropSample(current.selectedCrop)
            _doctorState.update { it.copy(isChecking = false, result = sampleResult) }
        }
    }

    fun resetDoctorCheck() {
        _doctorState.update {
            it.copy(
                selectedImageUri = null,
                useSampleLeaf = false,
                result = null,
                errorMessage = null,
                isChecking = false
            )
        }
    }

    // --- Booking Actions ---
    fun selectServiceCategory(category: ServiceCategory) {
        _bookingState.update { it.copy(selectedCategory = category) }
    }

    fun updateVillageQuery(query: String) {
        _bookingState.update { it.copy(villageQuery = query) }
    }

    fun openBookingForm(listing: ListingEntity) {
        _bookingState.update { it.copy(selectedListingForBooking = listing) }
    }

    fun closeBookingForm() {
        _bookingState.update { it.copy(selectedListingForBooking = null) }
    }

    fun submitBooking(
        listing: ListingEntity,
        farmerName: String,
        farmerPhone: String,
        village: String,
        date: String,
        acres: Int
    ) {
        val booking = BookingEntity(
            listingId = listing.id,
            category = listing.category,
            serviceTitle = listing.titleEn,
            providerName = listing.ownerName,
            providerPhone = listing.phone,
            driverName = listing.driverName.ifBlank { listing.ownerName },
            driverPhone = listing.driverPhone.ifBlank { listing.phone },
            driverDistanceKm = listing.distanceKm,
            farmerName = farmerName.trim(),
            farmerPhone = farmerPhone.trim(),
            village = ApVillages.sanitizeVillageOrDefault(village, "Tirupati, Andhra Pradesh"),
            bookingDate = date.trim(),
            acres = acres.coerceAtLeast(1),
            priceLabel = "₹${listing.priceAmount}/${listing.priceUnit}"
        )
        viewModelScope.launch {
            val id = repository.createBooking(booking)
            _bookingState.update {
                it.copy(
                    selectedListingForBooking = null,
                    lastBookingSuccess = booking.copy(id = id)
                )
            }
        }
    }

    fun dismissBookingSuccess() {
        _bookingState.update { it.copy(lastBookingSuccess = null) }
    }

    fun openAddOwnerSheet() {
        _bookingState.update { it.copy(showAddOwnerSheet = true) }
    }

    fun closeAddOwnerSheet() {
        _bookingState.update { it.copy(showAddOwnerSheet = false) }
    }

    fun addOwnerListing(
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
    ) {
        val finalDriverName = driverName.trim().ifBlank { ownerName.trim() }
        val finalDriverPhone = driverPhone.trim().ifBlank { phone.trim() }
        val entity = ListingEntity(
            category = category.key,
            ownerName = ownerName.trim(),
            driverName = finalDriverName,
            driverPhone = finalDriverPhone,
            titleEn = title.trim(),
            titleTe = category.labelTe,
            village = ApVillages.sanitizeVillageOrDefault(village, "Tirupati"),
            district = ApVillages.sanitizeVillageOrDefault(district, "Tirupati, Andhra Pradesh"),
            distanceKm = 0.5,
            priceAmount = priceAmount,
            priceUnit = priceUnit,
            rating = 5.0,
            reviewCount = 1,
            availableToday = availableToday,
            phone = phone.trim(),
            experienceNote = "Added by owner • యజమాని చేర్చిన సేవ",
            isUserAdded = true
        )
        viewModelScope.launch {
            repository.addListing(entity)
            _bookingState.update {
                it.copy(
                    showAddOwnerSheet = false,
                    selectedCategory = category,
                    villageQuery = "",
                    ownerAddedBannerMessage = "${entity.ownerName}'s ${category.labelEn} added! • ${category.labelTe} చేర్చబడింది!"
                )
            }
        }
    }

    fun clearOwnerAddedBanner() {
        _bookingState.update { it.copy(ownerAddedBannerMessage = null) }
    }

    fun deleteUserListing(id: Long) {
        viewModelScope.launch {
            repository.deleteUserListing(id)
        }
    }

    fun cancelBooking(id: Long) {
        viewModelScope.launch {
            repository.deleteBooking(id)
        }
    }
}
