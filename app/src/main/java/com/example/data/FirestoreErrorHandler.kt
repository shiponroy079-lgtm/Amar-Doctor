package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String?,
): String {
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val providerInfo = JSONArray().apply {
        user?.providerData?.forEach { info ->
            put(
                JSONObject().apply {
                    put("providerId", info.providerId)
                    put("displayName", info.displayName)
                    put("email", info.email)
                    put("photoUrl", info.photoUrl?.toString())
                }
            )
        }
    }
    val payload = JSONObject().apply {
        put("error", error.message ?: error.toString())
        put("operationType", operationType.name)
        put("path", path ?: "")
        put(
            "authInfo",
            JSONObject().apply {
                put("userId", user?.uid)
                put("email", user?.email)
                put("emailVerified", user?.isEmailVerified ?: false)
                put("providerInfo", providerInfo)
            }
        )
    }
    Log.e("FirestoreError", payload.toString(), error)
    return when {
        error is FirebaseFirestoreException &&
            error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "অনুমতি পাওয়া যায়নি। অনুগ্রহ করে সঠিক Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
        error is FirebaseFirestoreException &&
            error.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
            "ইন্টারনেট সংযোগ পরীক্ষা করুন এবং আবার চেষ্টা করুন।"
        else -> error.localizedMessage ?: "সার্ভারের সাথে সংযোগে সমস্যা হয়েছে"
    }
}
