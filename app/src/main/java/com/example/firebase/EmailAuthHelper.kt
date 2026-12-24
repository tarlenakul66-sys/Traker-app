package com.example.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

object EmailAuthHelper {

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        return try {
            Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("EmailAuth", "Email sign-in failed: ${e::class.java.simpleName}")
            Result.failure(IllegalStateException(mapFriendlyEmailAuthError(e)))
        }
    }

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String = ""
    ): Result<Unit> {
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        return try {
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val cleanName = displayName.trim().take(100)
            if (cleanName.isNotEmpty()) {
                try {
                    result.user?.updateProfile(
                        UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                    )?.await()
                } catch (_: Exception) {
                    // Display name is collected in Step 2 as well
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("EmailAuth", "Email sign-up failed: ${e::class.java.simpleName}")
            Result.failure(IllegalStateException(mapFriendlyEmailAuthError(e)))
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter your email address to reset your password."))
        }
        return try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("EmailAuth", "Password reset failed: ${e::class.java.simpleName}")
            Result.failure(IllegalStateException(mapFriendlyEmailAuthError(e)))
        }
    }

    suspend fun updateCurrentUserDisplayName(name: String): Result<Unit> {
        val user = try {
            Firebase.auth.currentUser
        } catch (_: Exception) {
            null
        } ?: return Result.success(Unit)
        val clean = name.trim().take(100)
        if (clean.isEmpty()) return Result.success(Unit)
        return try {
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(clean).build()
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("EmailAuth", "Display name update failed: ${e::class.java.simpleName}")
            Result.failure(e)
        }
    }

    private fun mapFriendlyEmailAuthError(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Please choose a stronger password (at least 6 characters)."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists. Try signing in instead."
        is FirebaseAuthInvalidUserException -> "No account found for this email. Try creating an account."
        is FirebaseAuthInvalidCredentialsException -> "Incorrect email or password. Please check and try again."
        else -> {
            val lower = e.message.orEmpty().lowercase()
            when {
                "network" in lower || "timeout" in lower || "unable to resolve" in lower ->
                    "No internet connection. Check your network and try again."
                "too many requests" in lower || "too-many-requests" in lower ->
                    "Too many attempts. Please wait a moment and try again."
                "operation-not-allowed" in lower || "operation not allowed" in lower ->
                    "Email sign-in is not enabled on this Firebase project yet. Use Google Sign-In or Guest Mode."
                else -> "Authentication failed. Please check your details and try again."
            }
        }
    }
}
