package com.example.data.local

import android.content.Context
import android.util.Log
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.PasswordCredential
import androidx.credentials.exceptions.CreateCredentialCancellationException
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.CreateCredentialProviderConfigurationException
import androidx.credentials.exceptions.CreateCredentialUnsupportedException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.data.remote.findActivity
import java.security.MessageDigest
import java.security.SecureRandom
import kotlinx.coroutines.CancellationException

sealed interface SavePasswordOutcome {
    data object Saved : SavePasswordOutcome
    data object Cancelled : SavePasswordOutcome
    data class Unavailable(val reason: String) : SavePasswordOutcome
}

sealed interface RetrievePasswordOutcome {
    data class Found(val mobile10: String, val password: String) : RetrievePasswordOutcome
    data object Cancelled : RetrievePasswordOutcome
    data object NoneFound : RetrievePasswordOutcome
    data class Error(val message: String) : RetrievePasswordOutcome
}

/**
 * Manages cryptographically random device-generated session passkeys saved in Android's
 * Password Manager (Jetpack Credential Manager) so users can enjoy one-time login without
 * ever storing raw 12-digit Aadhaar numbers or OTP codes as passwords.
 */
object SavedPasswordHelper {
    private const val TAG = "SavedPasswordHelper"
    private const val PASSWORD_SALT = "RaithuSeva-AP-SavedPwd-v1"
    private val secureRandom = SecureRandom()

    fun generateSessionPassword(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        val hex = bytes.joinToString("") { "%02x".format(it) }
        return "RS-$hex"
    }

    fun hashPassword(rawPassword: String): String {
        val normalized = rawPassword.trim()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$PASSWORD_SALT:$normalized".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyPasswordConstantTime(rawPassword: String, expectedHashHex: String): Boolean {
        if (rawPassword.isBlank() || expectedHashHex.length != 64) return false
        val computed = hashPassword(rawPassword)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8)
        )
    }

    fun normalizeIndianMobile10(rawId: String): String {
        val digits = rawId.filter(Char::isDigit)
        return if (digits.length >= 10) digits.takeLast(10) else digits
    }

    /**
     * Prompts Android Password Manager (Google Password Manager / device credential provider)
     * to auto-save the user's one-time Raithu Seva login (+91 mobile + random session passkey).
     */
    suspend fun saveToPasswordManager(
        context: Context,
        mobile10: String,
        sessionPassword: String
    ): SavePasswordOutcome {
        val activity = context.findActivity()
            ?: return SavePasswordOutcome.Unavailable("No active screen for password manager.")
        val cleanMobile = normalizeIndianMobile10(mobile10)
        if (cleanMobile.length != 10) {
            return SavePasswordOutcome.Unavailable("Valid 10-digit mobile required.")
        }
        return try {
            val credentialManager = CredentialManager.create(activity)
            val request = CreatePasswordRequest(
                id = "+91$cleanMobile",
                password = sessionPassword
            )
            credentialManager.createCredential(activity, request)
            SavePasswordOutcome.Saved
        } catch (_: CreateCredentialCancellationException) {
            Log.i(TAG, "User dismissed save-password prompt")
            SavePasswordOutcome.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: CreateCredentialUnsupportedException) {
            Log.w(TAG, "Password Manager unsupported (${e.type})")
            SavePasswordOutcome.Unavailable("Password Manager not available on this device.")
        } catch (e: CreateCredentialProviderConfigurationException) {
            Log.w(TAG, "Password Manager provider config missing (${e.type})")
            SavePasswordOutcome.Unavailable("Password Manager service unavailable.")
        } catch (e: CreateCredentialException) {
            Log.w(TAG, "Could not save password (${e.type})")
            SavePasswordOutcome.Unavailable("Could not save to device Passwords right now.")
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected save-password error (${e.javaClass.simpleName})")
            SavePasswordOutcome.Unavailable("One-time login kept safely on this device.")
        }
    }

    /**
     * Retrieves a previously saved Raithu Seva login from Android Password Manager.
     */
    suspend fun retrieveFromPasswordManager(context: Context): RetrievePasswordOutcome {
        val activity = context.findActivity()
            ?: return RetrievePasswordOutcome.Error("Unable to open Passwords from this screen.")
        return try {
            val credentialManager = CredentialManager.create(activity)
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(GetPasswordOption())
                .build()
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is PasswordCredential) {
                val mobile10 = normalizeIndianMobile10(credential.id)
                RetrievePasswordOutcome.Found(mobile10 = mobile10, password = credential.password)
            } else {
                RetrievePasswordOutcome.NoneFound
            }
        } catch (_: GetCredentialCancellationException) {
            RetrievePasswordOutcome.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            RetrievePasswordOutcome.NoneFound
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Password retrieval error (${e.type})")
            RetrievePasswordOutcome.Error("Could not read saved password. Please use OTP login.")
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected retrieve-password error (${e.javaClass.simpleName})")
            RetrievePasswordOutcome.Error("Could not access device Passwords. Please use OTP login.")
        }
    }
}
