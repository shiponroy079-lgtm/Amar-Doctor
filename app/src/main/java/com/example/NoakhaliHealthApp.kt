package com.example

import android.app.Application
import android.util.Log
import com.example.data.FirestoreRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class NoakhaliHealthApp : Application() {
    var isFirebaseReady: Boolean = false
        private set

    override fun onCreate() {
        super.onCreate()
        isFirebaseReady = initializeFirebaseSafely()
    }

    private fun initializeFirebaseSafely(): Boolean {
        return try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(this) != null
            }
        } catch (t: Throwable) {
            Log.e("NoakhaliHealthApp", "Firebase initialization failed: ${t.message}", t)
            false
        }
    }

    val firestore: FirebaseFirestore? by lazy {
        if (!isFirebaseReady) {
            Log.w("NoakhaliHealthApp", "Skipping Firestore init because FirebaseApp is not initialized")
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
}
