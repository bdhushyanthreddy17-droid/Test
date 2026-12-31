package com.example.data.remote

import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "AuthHelper"
private const val AUTO_SIGN_IN_TIMEOUT_MS = 3_000L

internal tailrec fun Context?.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private fun FirebaseUser.isValidGoogleSession(): Boolean =
    !isAnonymous && providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }

/**
 * Silent Credential Manager auto sign-in for returning authorized Google accounts.
 * Timed out quickly so slow Play Services or clean emulators never block interactive login.
 */
suspend fun attemptAutoSignIn(
    context: Context,
    auth: FirebaseAuth = Firebase.auth,
    onAuthenticated: (FirebaseUser) -> Unit = {}
): FirebaseUser? {
    val existing = auth.currentUser
    if (existing != null && existing.isValidGoogleSession()) {
        onAuthenticated(existing)
        return existing
    }
    val activity = context.findActivity() ?: return null
    val clientId = try {
        activity.getString(R.string.default_web_client_id)
    } catch (e: Exception) {
        Log.w(TAG, "default_web_client_id missing: ${e.javaClass.simpleName}")
        return null
    }
    return withTimeoutOrNull(AUTO_SIGN_IN_TIMEOUT_MS) {
        try {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(true)
                .setServerClientId(clientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                if (googleCred.idToken.isBlank()) return@withTimeoutOrNull null
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val user = withContext(NonCancellable) {
                    val signedInUser = auth.signInWithCredential(firebaseCred).await().user
                    if (signedInUser != null && signedInUser.isValidGoogleSession()) {
                        onAuthenticated(signedInUser)
                    }
                    signedInUser
                }
                if (user != null && !user.isValidGoogleSession()) {
                    auth.signOut()
                    return@withTimeoutOrNull null
                }
                user
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            null
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Auto sign-in cancelled: ${e.type}")
            null
        } catch (e: Exception) {
            Log.w(TAG, "Auto sign-in skipped (${e.javaClass.simpleName}): ${e.message}")
            null
        }
    }
}

/**
 * Interactive Google Sign-In flow using Jetpack Credential Manager GetSignInWithGoogleOption.
 * Invokes [onAuthenticated] immediately upon successful Firebase sign-in before AuthStateListener
 * unmounts the calling screen (preventing LeftCompositionCancellationException from dropping
 * pending Aadhaar OTP verification data).
 */
suspend fun signInWithGoogleInteractive(
    context: Context,
    auth: FirebaseAuth = Firebase.auth,
    onAuthenticated: (FirebaseUser) -> Unit = {}
): Result<FirebaseUser> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Unable to start sign-in from this screen."))
    val clientId = try {
        activity.getString(R.string.default_web_client_id)
    } catch (e: Exception) {
        Log.e(TAG, "Missing default_web_client_id", e)
        return Result.failure(IllegalStateException("Google Sign-In configuration missing. Please contact support."))
    }
    return try {
        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
        val response = credentialManager.getCredential(activity, request)
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            if (googleCred.idToken.isBlank()) {
                return Result.failure(IllegalStateException("Invalid sign-in token received. Please try again."))
            }
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val user = withContext(NonCancellable) {
                val signedInUser = auth.signInWithCredential(firebaseCred).await().user
                if (signedInUser != null && signedInUser.isValidGoogleSession()) {
                    onAuthenticated(signedInUser)
                }
                signedInUser
            } ?: return Result.failure(IllegalStateException("Sign-in did not return an account. Please retry."))
            if (!user.isValidGoogleSession()) {
                auth.signOut()
                return Result.failure(IllegalStateException("Please use a valid Google account to continue."))
            }
            Result.success(user)
        } else {
            Result.failure(IllegalStateException("Unsupported credential returned. Please choose a Google account."))
        }
    } catch (e: GetCredentialCancellationException) {
        Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
        Result.failure(Exception("Sign-in cancelled • సైన్-ఇన్ రద్దు చేయబడింది"))
    } catch (e: CancellationException) {
        throw e
    } catch (e: NoCredentialException) {
        Log.w(TAG, "No Google credentials on device", e)
        Result.failure(Exception("No Google account found on device. Add a Google account in device settings and retry.\nడివైస్‌లో గూగుల్ ఖాతా జోడించి మళ్లీ ప్రయత్నించండి."))
    } catch (e: GetCredentialProviderConfigurationException) {
        Log.e(TAG, "Credential provider config error: ${e.message}", e)
        Result.failure(Exception("Google Play Services sign-in is unavailable or needs updating on this device."))
    } catch (e: GetCredentialUnsupportedException) {
        Log.e(TAG, "Credential Manager unsupported: ${e.message}", e)
        Result.failure(Exception("Google Sign-In is not supported on this device."))
    } catch (e: GetCredentialException) {
        Log.e(TAG, "Credential Manager error (${e.type}): ${e.message}", e)
        Result.failure(Exception("Google Sign-In could not be completed. Please try again.\nసైన్-ఇన్ కాలేదు. మళ్లీ ప్రయత్నించండి."))
    } catch (e: FirebaseNetworkException) {
        Log.e(TAG, "Firebase network error", e)
        Result.failure(Exception("No internet connection. Check your network and retry.\nఇంటర్నెట్ కనెక్షన్ తనిఖీ చేసి మళ్లీ ప్రయత్నించండి."))
    } catch (e: FirebaseAuthException) {
        Log.e(TAG, "Firebase auth error (${e.errorCode}): ${e.message}", e)
        val friendly = when (e.errorCode) {
            "ERROR_USER_DISABLED" -> "This Google account has been disabled."
            "ERROR_OPERATION_NOT_ALLOWED" -> "Google Sign-In is currently disabled in Firebase Console."
            "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_ID_TOKEN" -> "Google sign-in token expired. Please try again."
            "ERROR_NETWORK_REQUEST_FAILED" -> "Network error during sign-in. Check your connection and retry."
            else -> "Authentication failed (${e.errorCode}). Please try again."
        }
        Result.failure(Exception(friendly))
    } catch (e: Exception) {
        Log.e(TAG, "Unexpected auth error (${e.javaClass.simpleName}): ${e.message}", e)
        Result.failure(Exception("Authentication failed. Please check your connection and retry."))
    }
}

/**
 * Signs out of both FirebaseAuth and Credential Manager safely inside NonCancellable.
 */
suspend fun signOutFirebaseAndGoogle(
    context: Context,
    auth: FirebaseAuth = Firebase.auth
) {
    withContext(NonCancellable) {
        try {
            val credentialManager = CredentialManager.create(context.applicationContext)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(TAG, "Failed to clear credential state: ${e.message}")
        } finally {
            auth.signOut()
        }
    }
}
