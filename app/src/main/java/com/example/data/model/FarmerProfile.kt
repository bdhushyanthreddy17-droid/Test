package com.example.data.model

data class FarmerProfile(
    val fullName: String,
    val mobileNumber: String,
    val aadhaarLast4: String = "",
    val aadhaarHash: String = "",
    val village: String = "",
    val isAadhaarVerified: Boolean = false,
    val isSignedIn: Boolean = false
) {
    val maskedAadhaar: String
        get() = if (aadhaarLast4.length == 4) "XXXX-XXXX-$aadhaarLast4" else "Not Linked"

    val maskedMobile: String
        get() = if (mobileNumber.length == 10) "XXXXXX${mobileNumber.takeLast(4)}" else mobileNumber
}

data class OtpChallenge(
    val sessionId: String,
    val isRegisterFlow: Boolean,
    val maskedAadhaar: String,
    val maskedMobile: String,
    val previewOtpCode: String,
    val expiresAtEpochMs: Long,
    val remainingAttempts: Int = 5
)

data class SupportTicket(
    val id: String,
    val category: String,
    val farmerName: String,
    val phone: String,
    val message: String,
    val createdAtLabel: String
)
