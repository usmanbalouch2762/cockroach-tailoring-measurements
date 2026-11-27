package com.cockroach.tailoringmeasurements.data

/**
 * One customer in the tailor's measurement book.
 * Stored in Cloud Firestore at users/{uid}/entries/{id}.
 *
 * Field order follows the user's list exactly:
 * Number Shumar, Name, Phone, Lambai, Tera, Bazo, Chati, Kamer, Hip,
 * Gala, Ghehra, Shalwar, Poncha, 5 style choices, Other Details (2 lines).
 * `numberShumar` is the serial number in the book — auto-assigned
 * as (highest existing number + 1) for a new entry, editable after.
 *
 * Style choices (from the web version of the app):
 * frontPocket: "yes" | "no"           — فرنٹ پاکٹ
 * sidePocket:  "single" | "double" | "none" — سائیڈ پاکٹ
 * shalwarPocket: "yes" | "no"         — شلوار پاکٹ
 * collarStyle: "collar" | "bain"      — کالر / بین
 * daman:       "straight" | "round"   — دامن
 * All six new fields default to "" so entries saved by the old app
 * (v1.0.12 and earlier) keep loading exactly as before.
 */
data class Entry(
    val id: String = "",
    val numberShumar: Long = 0L,
    val name: String = "",
    val phone: String = "",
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
    val frontPocket: String = "",
    val sidePocket: String = "",
    val shalwarPocket: String = "",
    val collarStyle: String = "",
    val daman: String = "",
    val otherDetails: String = "",
    /**
     * Order status — "stitching" | "ready" | "delivered".
     * "" means an entry saved before statuses existed: it is shown
     * as زیرِ سلائی (stitching), so old entries keep loading fine.
     */
    val orderStatus: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)
