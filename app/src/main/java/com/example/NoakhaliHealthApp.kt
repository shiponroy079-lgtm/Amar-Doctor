package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.data.FirestoreRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class NoakhaliHealthApp : Application() {
    var isFirebaseReady: Boolean = false
        private set

    var firebaseInitError: String? = null
        private set

    override fun onCreate() {
        super.onCreate()
        isFirebaseReady = ensureFirebaseInitialized(this)
    }

    fun ensureFirebaseInitialized(context: Context = this): Boolean {
        val appContext = context.applicationContext
        return try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                firebaseInitError = null
                isFirebaseReady = true
                return true
            }
            val initialized = FirebaseApp.initializeApp(appContext)
            if (initialized != null) {
                firebaseInitError = null
                isFirebaseReady = true
                true
            } else {
                val diag = inspectFirebaseResources(appContext)
                firebaseInitError = diag
                isFirebaseReady = false
                Log.e("NoakhaliHealthApp", "FirebaseApp.initializeApp returned null: $diag")
                false
            }
        } catch (t: Throwable) {
            val msg = "Firebase চালু করা যায়নি (${t::class.java.simpleName}: ${t.localizedMessage ?: t.message})"
            firebaseInitError = msg
            isFirebaseReady = false
            Log.e("NoakhaliHealthApp", msg, t)
            false
        }
    }

    val firestore: FirebaseFirestore? by lazy {
        if (!ensureFirebaseInitialized(this)) {
            Log.w("NoakhaliHealthApp", "Skipping Firestore init: $firebaseInitError")
            return@lazy null
        }
        try {
            val app = FirebaseApp.getInstance()
            val dbId = getString(R.string.firestore_database_id)
            FirebaseFirestore.getInstance(app, dbId)
        } catch (t: Throwable) {
            Log.e("NoakhaliHealthApp", "Firestore initialization failed: ${t.message}", t)
            null
        }
    }

    val repository: FirestoreRepository by lazy {
        FirestoreRepository(firestore)
    }

    companion object {
        fun inspectFirebaseResources(context: Context): String {
            val keys = listOf(
                "google_app_id",
                "google_api_key",
                "project_id",
                "gcm_defaultSenderId",
                "default_web_client_id",
            )
            val missing = keys.filter { key ->
                val id = context.resources.getIdentifier(key, "string", context.packageName)
                id == 0 || runCatching { context.getString(id).isBlank() }.getOrDefault(true)
            }
            return if (missing.isNotEmpty()) {
                "APK-তে Firebase রিসোর্স অনুপস্থিত: ${missing.joinToString(", ")} (বিল্ডে app/google-services.json প্রসেস হয়নি)"
            } else {
                "Firebase রিসোর্স APK-তে আছে, কিন্তু FirebaseApp চালু হয়নি (প্যাকেজ: ${context.packageName})"
            }
        }
    }
}
