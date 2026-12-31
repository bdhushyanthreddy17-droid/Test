package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ApVillages
import com.example.data.model.CropCategory
import com.example.data.model.LoginLogDoc
import com.example.data.model.MarketOrder
import com.example.data.model.MarketProduct
import com.example.data.model.OrderStatus
import com.example.data.model.PendingAadhaarVerification
import com.example.data.model.ProductStatus
import com.example.data.model.UserProfileDoc
import com.example.data.model.UserRole
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlin.math.roundToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(): String =
        auth.currentUser?.uid ?: error("User must be signed in with Google first.")

    private fun roundCurrency(value: Double): Double =
        (value * 100.0).roundToLong() / 100.0

    // --- Real-time streams (using Query.snapshots() + ServerTimestampBehavior.ESTIMATE) ---

    fun observeUserProfile(userId: String): Flow<UserProfileDoc?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeAvailableProducts(): Flow<List<MarketProduct>> =
        db.collection("products")
            .whereEqualTo("status", ProductStatus.AVAILABLE.key)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MarketProduct::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeMyProducts(farmerId: String): Flow<List<MarketProduct>> =
        db.collection("products")
            .whereEqualTo("farmerId", farmerId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MarketProduct::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeBuyerOrders(buyerId: String): Flow<List<MarketOrder>> =
        db.collection("orders")
            .whereEqualTo("buyerId", buyerId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MarketOrder::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeFarmerOrders(farmerId: String): Flow<List<MarketOrder>> =
        db.collection("orders")
            .whereEqualTo("farmerId", farmerId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MarketOrder::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeLoginLogs(userId: String): Flow<List<LoginLogDoc>> =
        db.collection("users").document(userId).collection("loginLogs")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LoginLogDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    /**
     * Records a verified Aadhaar-linked mobile OTP login into the append-only,
     * firewall-protected /users/{uid}/loginLogs subcollection.
     * Raw 12-digit Aadhaar and raw mobile are never written to loginLogs.
     */
    suspend fun recordAadhaarOtpLogin(
        verification: PendingAadhaarVerification,
        syncExistingProfile: Boolean = true
    ): Result<String> = try {
        val uid = requireUid()
        require(verification.maskedAadhaar.matches(Regex("^XXXX-XXXX-[0-9]{4}$"))) {
            "Aadhaar must be masked before storing."
        }
        require(verification.aadhaarHash.matches(Regex("^[a-f0-9]{64}$"))) {
            "Aadhaar hash must be a valid SHA-256 hex digest."
        }
        require(verification.maskedMobile.matches(Regex("^XXXXXX[0-9]{4}$"))) {
            "Mobile number must be masked in login audit logs."
        }
        val payload = mapOf(
            "userId" to uid,
            "authMethod" to "AADHAAR_MOBILE_OTP",
            "maskedAadhaar" to verification.maskedAadhaar,
            "aadhaarHash" to verification.aadhaarHash,
            "maskedMobile" to verification.maskedMobile,
            "otpVerified" to true,
            "createdAt" to FieldValue.serverTimestamp()
        )
        val ref = db.collection("users").document(uid).collection("loginLogs").add(payload).await()

        if (syncExistingProfile) {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "aadhaarLast4" to verification.aadhaarLast4,
                    "aadhaarHash" to verification.aadhaarHash,
                    "aadhaarVerified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (verification.mobileNumber.matches(Regex("^[6-9][0-9]{9}$"))) {
                    updates["mobileNumber"] = verification.mobileNumber
                }
                userRef.update(updates).await()
            }
        }
        Result.success(ref.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/loginLogs")
        Result.failure(e)
    }

    // --- User Profile Mutations ---

    suspend fun createUserProfile(
        fullName: String,
        role: UserRole,
        mobileNumber: String,
        village: String,
        aadhaarLast4: String = "",
        aadhaarHash: String = "",
        aadhaarVerified: Boolean = false
    ): Result<Unit> = try {
        val uid = requireUid()
        val safeVillage = ApVillages.sanitizeVillageOrDefault(village, "Tirupati, Andhra Pradesh")
        val payload = mapOf(
            "userId" to uid,
            "fullName" to fullName.trim().take(100),
            "role" to role.key,
            "mobileNumber" to mobileNumber.filter(Char::isDigit).take(10),
            "village" to safeVillage.take(120),
            "aadhaarLast4" to aadhaarLast4.filter(Char::isDigit).take(4),
            "aadhaarHash" to aadhaarHash.take(128),
            "aadhaarVerified" to aadhaarVerified,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("users").document(uid).set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun updateUserProfile(
        fullName: String,
        mobileNumber: String,
        village: String,
        aadhaarLast4: String? = null,
        aadhaarHash: String? = null,
        aadhaarVerified: Boolean? = null
    ): Result<Unit> = try {
        val uid = requireUid()
        val safeVillage = ApVillages.sanitizeVillageOrDefault(village, "Tirupati, Andhra Pradesh")
        val updates = mutableMapOf<String, Any>(
            "fullName" to fullName.trim().take(100),
            "mobileNumber" to mobileNumber.filter(Char::isDigit).take(10),
            "village" to safeVillage.take(120),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (aadhaarLast4 != null) updates["aadhaarLast4"] = aadhaarLast4.filter(Char::isDigit).take(4)
        if (aadhaarHash != null) updates["aadhaarHash"] = aadhaarHash.take(128)
        if (aadhaarVerified != null) updates["aadhaarVerified"] = aadhaarVerified
        db.collection("users").document(uid).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    // --- Farmer Product CRUD (Paddy, Mirchi, Mango, Other) ---

    suspend fun createProduct(
        farmerName: String,
        category: CropCategory,
        title: String,
        titleTe: String,
        pricePerKg: Double,
        quantityKg: Long,
        village: String,
        description: String
    ): Result<String> = try {
        val uid = requireUid()
        val safeVillage = ApVillages.sanitizeVillageOrDefault(village, "Tirupati")
        val status = if (quantityKg > 0L) ProductStatus.AVAILABLE.key else ProductStatus.SOLD_OUT.key
        val payload = mapOf(
            "farmerId" to uid,
            "farmerName" to farmerName.trim().ifBlank { "AP Farmer" }.take(100),
            "cropCategory" to category.key,
            "title" to title.trim().take(120),
            "titleTe" to titleTe.trim().take(120),
            "pricePerKg" to roundCurrency(pricePerKg),
            "quantityKg" to quantityKg.coerceAtLeast(0L),
            "village" to safeVillage.take(120),
            "status" to status,
            "description" to description.trim().take(500),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val ref = db.collection("products").add(payload).await()
        Result.success(ref.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "products")
        Result.failure(e)
    }

    suspend fun updateProduct(
        productId: String,
        category: CropCategory,
        title: String,
        titleTe: String,
        pricePerKg: Double,
        quantityKg: Long,
        village: String,
        status: ProductStatus,
        description: String
    ): Result<Unit> = try {
        requireUid()
        require(productId.isNotBlank()) { "Product ID is required." }
        val safeVillage = ApVillages.sanitizeVillageOrDefault(village, "Tirupati")
        val updates = mapOf<String, Any>(
            "cropCategory" to category.key,
            "title" to title.trim().take(120),
            "titleTe" to titleTe.trim().take(120),
            "pricePerKg" to roundCurrency(pricePerKg),
            "quantityKg" to quantityKg.coerceAtLeast(0L),
            "village" to safeVillage.take(120),
            "status" to status.key,
            "description" to description.trim().take(500),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("products").document(productId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "products/$productId")
        Result.failure(e)
    }

    suspend fun deleteProduct(productId: String): Result<Unit> = try {
        requireUid()
        require(productId.isNotBlank()) { "Product ID is required." }
        db.collection("products").document(productId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "products/$productId")
        Result.failure(e)
    }

    /**
     * Convenience action for a signed-in FARMER to list starter paddy, mirchi, and mango harvest
     * documents under their own UID (zero cross-user writes).
     */
    suspend fun addStarterFarmProduce(farmerName: String, village: String): Result<Unit> = try {
        val uid = requireUid()
        val safeName = farmerName.trim().ifBlank { "Tirupati Farmer" }.take(100)
        val safeVillage = ApVillages.sanitizeVillageOrDefault(village, "Tirupati")
        val batch = db.batch()
        val items = listOf(
            Triple(
                CropCategory.PADDY,
                Triple("BPT Sona Masoori Paddy", "బిపిటి సోనా మసూరి వరి", 42.0),
                Pair(500L, "Cleaned Tirupati-region paddy bags ready for farm gate pickup.")
            ),
            Triple(
                CropCategory.MIRCHI,
                Triple("AP Teja Red Mirchi", "తేజ ఎండు మిర్చి", 185.0),
                Pair(200L, "Sun-dried Grade-A spicy red chilli sorted in 25 kg sacks.")
            ),
            Triple(
                CropCategory.MANGO,
                Triple("Banganapalli Mango", "బంగినపల్లి మామిడి", 95.0),
                Pair(350L, "Naturally ripened sweet orchard mangoes harvested near Chandragiri.")
            )
        )
        items.forEach { (category, meta, stockNote) ->
            val docRef = db.collection("products").document()
            batch.set(
                docRef,
                mapOf(
                    "farmerId" to uid,
                    "farmerName" to safeName,
                    "cropCategory" to category.key,
                    "title" to meta.first,
                    "titleTe" to meta.second,
                    "pricePerKg" to meta.third,
                    "quantityKg" to stockNote.first,
                    "village" to safeVillage,
                    "status" to ProductStatus.AVAILABLE.key,
                    "description" to stockNote.second,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "products")
        Result.failure(e)
    }

    // --- Buyer Order Lifecycle ---

    suspend fun placeOrder(
        product: MarketProduct,
        buyerName: String,
        quantityKg: Long,
        deliveryVillage: String
    ): Result<String> = try {
        val uid = requireUid()
        require(product.id.isNotBlank()) { "Invalid product." }
        require(product.farmerId != uid) { "You cannot place an order for your own product." }
        require(quantityKg in 1..product.quantityKg) {
            "Quantity must be between 1 and ${product.quantityKg} kg."
        }
        val safeVillage = ApVillages.sanitizeVillageOrDefault(deliveryVillage, "Tirupati, Andhra Pradesh")
        val totalAmount = roundCurrency(quantityKg * product.pricePerKg)
        val payload = mapOf(
            "buyerId" to uid,
            "buyerName" to buyerName.trim().ifBlank { "AP Buyer" }.take(100),
            "farmerId" to product.farmerId,
            "productId" to product.id,
            "productTitle" to product.title.take(120),
            "cropCategory" to product.cropCategory,
            "quantityKg" to quantityKg,
            "unitPrice" to roundCurrency(product.pricePerKg),
            "totalAmount" to totalAmount,
            "deliveryVillage" to safeVillage.take(120),
            "status" to OrderStatus.PLACED.key,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val ref = db.collection("orders").add(payload).await()
        Result.success(ref.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "orders")
        Result.failure(e)
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): Result<Unit> = try {
        requireUid()
        require(orderId.isNotBlank()) { "Order ID is required." }
        db.collection("orders").document(orderId).update(
            mapOf(
                "status" to newStatus.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId")
        Result.failure(e)
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> = try {
        requireUid()
        require(orderId.isNotBlank()) { "Order ID is required." }
        db.collection("orders").document(orderId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "orders/$orderId")
        Result.failure(e)
    }
}
