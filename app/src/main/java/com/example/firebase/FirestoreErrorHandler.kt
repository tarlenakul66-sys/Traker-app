package com.example.firebase

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

/**
 * Formats and logs Firestore diagnostics without leaking emails, tokens, or personal identifiers
 * into production logs or error messages.
 */
fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val isSignedIn = try {
        Firebase.auth.currentUser != null
    } catch (_: Exception) {
        false
    }

    val errorCode = (rootError as? FirebaseFirestoreException)?.code?.name ?: rootError::class.java.simpleName
    val safePath = sanitizeFirestorePath(path)

    val errorInfoJson = JSONObject().apply {
        put("code", errorCode)
        put("operationType", operationType.value)
        put("path", safePath)
        put("isSignedIn", isSignedIn)
        if (BuildConfig.DEBUG) {
            put("debugDetail", rootError.message?.take(240).orEmpty())
        }
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore operation failed: $jsonString")
    return jsonString
}

/** Redacts user UID path segments and email-like substrings so logs never expose PII. */
internal fun sanitizeFirestorePath(path: String?): String {
    if (path.isNullOrBlank()) return "unknown"
    return path
        .replace(Regex("""users/[^/]+"""), "users/<redacted>")
        .replace(Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}"""), "<redacted-email>")
}
