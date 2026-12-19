package com.devekene.happyplace.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val auth = Firebase.auth
    val user = auth.currentUser

    val providerInfoArray = JSONArray().apply {
        user?.providerData?.forEach { profile ->
            put(
                JSONObject().apply {
                    put("providerId", profile.providerId)
                    put("displayName", profile.displayName)
                    put("email", profile.email)
                    put("photoUrl", profile.photoUrl?.toString())
                }
            )
        }
    }

    val authInfo = JSONObject().apply {
        put("userId", user?.uid)
        put("email", user?.email)
        put("emailVerified", user?.isEmailVerified)
        put("isAnonymous", user?.isAnonymous)
        put("tenantId", user?.tenantId)
        put("providerInfo", providerInfoArray)
    }

    val errorPayload = JSONObject().apply {
        put("error", exception.message ?: exception.toString())
        put("operationType", operationType.name.lowercase())
        put("path", path)
        put("authInfo", authInfo)
    }

    val jsonString = errorPayload.toString()
    Log.e("FirestoreError", jsonString, exception)
    return jsonString
}
