package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CropCategory
import com.example.data.model.LoginLogDoc
import com.example.data.model.MarketOrder
import com.example.data.model.MarketProduct
import com.example.data.model.OrderStatus
import com.example.data.model.PendingAadhaarVerification
import com.example.data.model.ProductStatus
import com.example.data.model.UiState
import com.example.data.model.UserProfileDoc
import com.example.data.model.UserRole
import com.example.data.repository.MarketplaceRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfileDoc?>> =
        repository.observeUserProfile(currentUserId).asUiState("user profile")

    val availableProductsState: StateFlow<UiState<List<MarketProduct>>> =
        repository.observeAvailableProducts()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .asUiState("marketplace products")

    val myProductsState: StateFlow<UiState<List<MarketProduct>>> =
        repository.observeMyProducts(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .asUiState("my farm produce")

    val buyerOrdersState: StateFlow<UiState<List<MarketOrder>>> =
        repository.observeBuyerOrders(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .asUiState("buyer orders")

    val farmerOrdersState: StateFlow<UiState<List<MarketOrder>>> =
        repository.observeFarmerOrders(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .asUiState("incoming farmer orders")

    val loginLogsState: StateFlow<UiState<List<LoginLogDoc>>> =
        repository.observeLoginLogs(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .asUiState("verified login history")

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    fun clearMessages() {
        _actionMessage.value = null
        _actionError.value = null
    }

    fun registerProfile(
        fullName: String,
        role: UserRole,
        mobileNumber: String,
        village: String,
        aadhaarLast4: String = "",
        aadhaarHash: String = "",
        aadhaarVerified: Boolean = false
    ) {
        val cleanPhone = mobileNumber.filter(Char::isDigit)
        if (fullName.trim().isEmpty()) {
            _actionError.value = "Enter your full name • పూర్తి పేరు నమోదు చేయండి"
            return
        }
        if (!cleanPhone.matches(Regex("^[6-9][0-9]{9}$"))) {
            _actionError.value = "Enter a valid 10-digit Indian mobile number (starts 6-9) • సరైన 10 అంకెల మొబైల్ నంబర్ నమోదు చేయండి"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.createUserProfile(
                fullName = fullName,
                role = role,
                mobileNumber = cleanPhone,
                village = village,
                aadhaarLast4 = aadhaarLast4,
                aadhaarHash = aadhaarHash,
                aadhaarVerified = aadhaarVerified
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Registered as ${role.labelEn} • ${role.labelTe} గా నమోదు పూర్తయింది!"
                if (aadhaarVerified && aadhaarLast4.length == 4 && aadhaarHash.matches(Regex("^[a-f0-9]{64}$"))) {
                    viewModelScope.launch {
                        repository.recordAadhaarOtpLogin(
                            PendingAadhaarVerification(
                                mobileNumber = cleanPhone,
                                aadhaarLast4 = aadhaarLast4,
                                aadhaarHash = aadhaarHash,
                                maskedAadhaar = "XXXX-XXXX-$aadhaarLast4",
                                maskedMobile = "XXXXXX${cleanPhone.takeLast(4)}"
                            ),
                            syncExistingProfile = false
                        )
                    }
                }
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    fun recordAadhaarOtpLogin(verification: PendingAadhaarVerification, syncExistingProfile: Boolean = true) {
        viewModelScope.launch {
            val res = repository.recordAadhaarOtpLogin(verification, syncExistingProfile)
            res.onSuccess {
                _actionMessage.value = "Aadhaar OTP login saved in secure database • లాగిన్ సేవ్ అయింది"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Could not save login audit record."
            }
        }
    }

    fun updateProfile(
        fullName: String,
        mobileNumber: String,
        village: String
    ) {
        val cleanPhone = mobileNumber.filter(Char::isDigit)
        if (fullName.trim().isEmpty() || !cleanPhone.matches(Regex("^[6-9][0-9]{9}$"))) {
            _actionError.value = "Enter valid name and 10-digit Indian mobile number (starts 6-9)."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.updateUserProfile(fullName, cleanPhone, village)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Profile updated • ప్రొఫైల్ అప్‌డేట్ చేయబడింది"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to update profile."
            }
        }
    }

    fun addProduct(
        farmerName: String,
        category: CropCategory,
        title: String,
        titleTe: String,
        pricePerKg: Double,
        quantityKg: Long,
        village: String,
        description: String
    ) {
        if (title.trim().isEmpty()) {
            _actionError.value = "Enter product name • పంట పేరు రాయండి"
            return
        }
        if (pricePerKg <= 0.0) {
            _actionError.value = "Price per kg must be greater than ₹0"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.createProduct(
                farmerName = farmerName,
                category = category,
                title = title,
                titleTe = titleTe,
                pricePerKg = pricePerKg,
                quantityKg = quantityKg,
                village = village,
                description = description
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "${category.labelEn} listed on Marketplace • ${category.labelTe} మార్కెట్‌లో చేర్చబడింది!"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to add product."
            }
        }
    }

    fun updateProduct(
        productId: String,
        category: CropCategory,
        title: String,
        titleTe: String,
        pricePerKg: Double,
        quantityKg: Long,
        village: String,
        status: ProductStatus,
        description: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.updateProduct(
                productId = productId,
                category = category,
                title = title,
                titleTe = titleTe,
                pricePerKg = pricePerKg,
                quantityKg = quantityKg,
                village = village,
                status = status,
                description = description
            )
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Listing updated • వివరాలు మార్చబడ్డాయి"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to update product."
            }
        }
    }

    fun toggleProductStatus(product: MarketProduct) {
        val nextStatus = if (product.statusEnum == ProductStatus.AVAILABLE) {
            ProductStatus.SOLD_OUT
        } else {
            ProductStatus.AVAILABLE
        }
        updateProduct(
            productId = product.id,
            category = product.categoryEnum,
            title = product.title,
            titleTe = product.titleTe,
            pricePerKg = product.pricePerKg,
            quantityKg = product.quantityKg,
            village = product.village,
            status = nextStatus,
            description = product.description
        )
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.deleteProduct(productId)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Product deleted • పంట తొలగించబడింది"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to delete product."
            }
        }
    }

    fun addStarterFarmProduce(farmerName: String, village: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.addStarterFarmProduce(farmerName, village)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Added Paddy, Mirchi & Mango listings! • వరి, మిర్చి, మామిడి చేర్చబడ్డాయి!"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to add starter listings."
            }
        }
    }

    fun placeOrder(
        product: MarketProduct,
        buyerName: String,
        quantityKg: Long,
        deliveryVillage: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.placeOrder(product, buyerName, quantityKg, deliveryVillage)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Order placed for ${quantityKg} kg ${product.title}! • ఆర్డర్ పూర్తయింది!"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to place order."
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.updateOrderStatus(orderId, newStatus)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Order marked ${newStatus.labelEn} • ${newStatus.labelTe}"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to update order status."
            }
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            clearMessages()
            val res = repository.deleteOrder(orderId)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = "Order removed • ఆర్డర్ తొలగించబడింది"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to delete order."
            }
        }
    }

    private companion object {
        const val TAG = "MarketplaceVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
