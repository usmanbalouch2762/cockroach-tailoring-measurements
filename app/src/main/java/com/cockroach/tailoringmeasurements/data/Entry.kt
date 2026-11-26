package com.cockroach.tailoringmeasurements.data

/**
 * One customer in the tailor's measurement book.
 * Stored in Cloud Firestore at users/{uid}/entries/{id}.
 *
 * Field order follows the user's list exactly:
 * Number Shumar, Name, Lambai, Tera, Bazo, Chati, Kamer, Hip,
 * Gala, Ghehra, Shalwar, Poncha, Other Details (2 lines).
 * `numberShumar` is the serial number in the book — auto-assigned
 * as (highest existing number + 1) for a new entry, editable after.
 */
data class Entry(
    val id: String = "",
    val numberShumar: Long = 0L,
    val name: String = "",
    val lambai: String = "",
    val tera: String = "",
    val bazo: String = "",
    val chati: String = "",
    val kamer: String = "",
    val hip: String = "",
    val gala: String = "",
    val ghehra: String = "",
    val shalwar: String = "",
    val poncha: String = "",
    val otherDetails: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)
