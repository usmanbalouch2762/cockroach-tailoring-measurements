package com.cockroach.tailoringmeasurements

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

/**
 * Firebase initialises itself from google-services.json.
 * Here we only make sure offline persistence is ON, so the measurement
 * book works without internet and syncs automatically when the phone
 * is back online. (Persistence is on by default on Android; set
 * explicitly so it is never lost.)
 */
class TailoringApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings
    }
}
