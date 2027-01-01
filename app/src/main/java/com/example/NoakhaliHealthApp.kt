package com.example

import android.app.Application
import com.example.data.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestore

class NoakhaliHealthApp : Application() {
    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
    }

    val repository: FirestoreRepository by lazy {
        FirestoreRepository(firestore)
    }
}
