package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val key: String, val labelEn: String, val labelTe: String) {
    FARMER("FARMER", "Farmer", "రైతు"),
    BUYER("BUYER", "Buyer", "కొనుగోలుదారు");

    companion object {
        fun fromKey(key: String?): UserRole =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: BUYER
    }
}

enum class CropCategory(val key: String, val labelEn: String, val labelTe: String) {
    PADDY("PADDY", "Paddy", "వరి"),
    MIRCHI("MIRCHI", "Mirchi", "మిర్చి"),
    MANGO("MANGO", "Mango", "మామిడి"),
    OTHER("OTHER", "Other", "ఇతర పంట");

    companion object {
        fun fromKey(key: String?): CropCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OTHER
    }
}

enum class ProductStatus(val key: String, val labelEn: String, val labelTe: String) {
    AVAILABLE("AVAILABLE", "Available", "అందుబాటులో ఉంది"),
    SOLD_OUT("SOLD_OUT", "Sold Out", "అయిపోయింది");

    companion object {
        fun fromKey(key: String?): ProductStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: AVAILABLE
    }
}

enum class OrderStatus(val key: String, val labelEn: String, val labelTe: String) {
    PLACED("PLACED", "Placed", "ఆర్డర్ చేయబడింది"),
    CONFIRMED("CONFIRMED", "Confirmed", "నిర్ధారించబడింది"),
    COMPLETED("COMPLETED", "Completed", "పూర్తయింది"),
    CANCELLED("CANCELLED", "Cancelled", "రద్దు చేయబడింది");

    companion object {
        fun fromKey(key: String?): OrderStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PLACED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val role: String = UserRole.FARMER.key,
    val mobileNumber: String = "",
    val village: String = "Tirupati, Andhra Pradesh",
    val aadhaarLast4: String = "",
    val aadhaarHash: String = "",
    val aadhaarVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val roleEnum: UserRole get() = UserRole.fromKey(role)
    val maskedAadhaar: String
        get() = if (aadhaarLast4.length == 4) "XXXX-XXXX-$aadhaarLast4" else "Not Linked"
}

@Keep
@IgnoreExtraProperties
data class MarketProduct(
    @DocumentId val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val cropCategory: String = CropCategory.PADDY.key,
    val title: String = "",
    val titleTe: String = "",
    val pricePerKg: Double = 0.0,
    val quantityKg: Long = 0L,
    val village: String = "Tirupati",
    val status: String = ProductStatus.AVAILABLE.key,
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: CropCategory get() = CropCategory.fromKey(cropCategory)
    val statusEnum: ProductStatus get() = ProductStatus.fromKey(status)
}

@Keep
@IgnoreExtraProperties
data class MarketOrder(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val farmerId: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val cropCategory: String = CropCategory.PADDY.key,
    val quantityKg: Long = 0L,
    val unitPrice: Double = 0.0,
    val totalAmount: Double = 0.0,
    val deliveryVillage: String = "Tirupati, Andhra Pradesh",
    val status: String = OrderStatus.PLACED.key,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: CropCategory get() = CropCategory.fromKey(cropCategory)
    val statusEnum: OrderStatus get() = OrderStatus.fromKey(status)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class LoginLogDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authMethod: String = "AADHAAR_MOBILE_OTP",
    val maskedAadhaar: String = "",
    val aadhaarHash: String = "",
    val maskedMobile: String = "",
    val otpVerified: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PendingAadhaarVerification(
    val mobileNumber: String,
    val aadhaarLast4: String,
    val aadhaarHash: String,
    val maskedAadhaar: String,
    val maskedMobile: String
)

