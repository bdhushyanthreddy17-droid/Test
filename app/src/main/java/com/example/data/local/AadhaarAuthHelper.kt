package com.example.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

/**
 * Validates Aadhaar card numbers, hashes them with SHA-256 (never persisting raw 12-digit
 * Aadhaar numbers), and manages cryptographically random 6-digit OTP challenges.
 */
object AadhaarAuthHelper {

    const val OTP_RESEND_COOLDOWN_MS = 30_000L // 30 seconds between resends
    const val MAX_RESENDS_PER_SESSION = 3
    private const val HASH_SALT = "RaithuSeva-AP-Aadhaar-v1"
    private const val OTP_EXPIRY_MS = 120_000L // 2 minutes
    private val secureRandom = SecureRandom()

    fun sanitizeDigits(input: String, maxLength: Int): String =
        input.filter { it.isDigit() }.take(maxLength)

    fun formatAadhaarGrouped(rawDigits: String): String {
        val d = sanitizeDigits(rawDigits, 12)
        return d.chunked(4).joinToString(" ")
    }

    /**
     * Standard 12-digit Aadhaar format check (starts with 2-9, not all identical digits).
     * Returns an error message in English + Telugu, or null when valid.
     */
    fun validateAadhaar(raw: String): String? {
        val digits = sanitizeDigits(raw, 12)
        return when {
            digits.length != 12 ->
                "Enter 12-digit Aadhaar number • 12 అంకెల ఆధార్ నంబర్ రాయండి"
            digits.first() == '0' || digits.first() == '1' ->
                "Aadhaar must start with digits 2-9 • ఆధార్ నంబర్ 2-9 తో మొదలవ్వాలి"
            digits.all { it == digits.first() } ->
                "Enter a valid Aadhaar number • సరైన ఆధార్ నంబర్ రాయండి"
            else -> null
        }
    }

    fun validateMobile(raw: String): String? {
        val digits = sanitizeDigits(raw, 10)
        return when {
            digits.length != 10 ->
                "Enter 10-digit Aadhaar-linked mobile • 10 అంకెల మొబైల్ నంబర్ రాయండి"
            digits.first() !in '6'..'9' ->
                "Enter valid Indian mobile (starts 6-9) • సరైన మొబైల్ నంబర్ రాయండి"
            else -> null
        }
    }

    fun maskAadhaar(raw: String): String {
        val digits = sanitizeDigits(raw, 12)
        return if (digits.length == 12) "XXXX-XXXX-${digits.takeLast(4)}" else "XXXX-XXXX-XXXX"
    }

    fun maskMobile(raw: String): String {
        val digits = sanitizeDigits(raw, 10)
        return if (digits.length == 10) "XXXXXX${digits.takeLast(4)}" else raw
    }

    /**
     * One-way SHA-256 hash so the raw 12-digit Aadhaar number is never stored on disk or backend.
     */
    fun hashAadhaar(rawDigits: String): String {
        val normalized = sanitizeDigits(rawDigits, 12)
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$HASH_SALT:$normalized".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * Constant-time OTP comparison to avoid timing side-channel leaks.
     */
    fun verifyOtpConstantTime(enteredOtp: String, expectedOtp: String): Boolean {
        val a = sanitizeDigits(enteredOtp, 6)
        val b = sanitizeDigits(expectedOtp, 6)
        if (a.length != 6 || b.length != 6) return false
        return MessageDigest.isEqual(
            a.toByteArray(Charsets.UTF_8),
            b.toByteArray(Charsets.UTF_8)
        )
    }

    fun generateOtpCode(): String {
        val value = secureRandom.nextInt(900_000) + 100_000
        return value.toString()
    }

    fun newSessionId(): String = UUID.randomUUID().toString()

    fun newExpiryEpochMs(nowMs: Long = System.currentTimeMillis()): Long = nowMs + OTP_EXPIRY_MS
}
