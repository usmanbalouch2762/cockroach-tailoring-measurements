package com.cockroach.tailoringmeasurements.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

/**
 * Measurement-book entries live in Cloud Firestore under users/{uid}/entries.
 * Every tailor only ever sees their own book (see firestore.rules).
 * Firestore's offline persistence keeps the book working without internet
 * and syncs it automatically when the phone is back online.
 * Entries are ordered by Number Shumar, newest (highest number) first.
 */
class EntriesRepository(uid: String) {

    private val entriesRef = FirebaseFirestore.getInstance()
        .collection("users").document(uid).collection("entries")

    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries

    private var listener: ListenerRegistration? = null

    fun startListening() {
        if (listener != null) return
        listener = entriesRef
            .orderBy("numberShumar", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                _entries.value = snapshot?.documents?.mapNotNull { doc ->
                    Entry(
                        id = doc.id,
                        numberShumar = doc.getLong("numberShumar") ?: 0L,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: "",
                        lambai = doc.getString("lambai") ?: "",
                        tera = doc.getString("tera") ?: "",
                        bazo = doc.getString("bazo") ?: "",
                        chati = doc.getString("chati") ?: "",
                        kamer = doc.getString("kamer") ?: "",
                        hip = doc.getString("hip") ?: "",
                        gala = doc.getString("gala") ?: "",
                        ghehra = doc.getString("ghehra") ?: "",
                        shalwar = doc.getString("shalwar") ?: "",
                        poncha = doc.getString("poncha") ?: "",
                        frontPocket = doc.getString("frontPocket") ?: "",
                        sidePocket = doc.getString("sidePocket") ?: "",
                        shalwarPocket = doc.getString("shalwarPocket") ?: "",
                        collarStyle = doc.getString("collarStyle") ?: "",
                        daman = doc.getString("daman") ?: "",
                        otherDetails = doc.getString("otherDetails") ?: "",
                        orderStatus = doc.getString("orderStatus") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        updatedAt = doc.getLong("updatedAt") ?: 0L,
                    )
                } ?: emptyList()
            }
    }

    fun stopListening() {
        listener?.remove()
        listener = null
    }

    /** Creates a new entry (blank id) or updates an existing one. Returns the entry id. */
    suspend fun saveEntry(entry: Entry): Result<String> = try {
        val now = System.currentTimeMillis()
        val data = mapOf(
            "numberShumar" to entry.numberShumar,
            "name" to entry.name,
            "phone" to entry.phone,
            "lambai" to entry.lambai,
            "tera" to entry.tera,
            "bazo" to entry.bazo,
            "chati" to entry.chati,
            "kamer" to entry.kamer,
            "hip" to entry.hip,
            "gala" to entry.gala,
            "ghehra" to entry.ghehra,
            "shalwar" to entry.shalwar,
            "poncha" to entry.poncha,
            "frontPocket" to entry.frontPocket,
            "sidePocket" to entry.sidePocket,
            "shalwarPocket" to entry.shalwarPocket,
            "collarStyle" to entry.collarStyle,
            "daman" to entry.daman,
            "otherDetails" to entry.otherDetails,
            "orderStatus" to entry.orderStatus,
            "updatedAt" to now,
        )
        if (entry.id.isBlank()) {
            val doc = entriesRef.document()
            doc.set(data + ("createdAt" to now)).await()
            Result.success(doc.id)
        } else {
            entriesRef.document(entry.id).update(data).await()
            Result.success(entry.id)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteEntry(entryId: String): Result<Unit> = try {
        entriesRef.document(entryId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
