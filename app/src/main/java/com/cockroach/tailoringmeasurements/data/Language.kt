package com.cockroach.tailoringmeasurements.data

import android.content.Context

/**
 * Bilingual UI — English + Roman Urdu (Urdu written in Latin letters).
 * The user asked for both, default Roman Urdu, with a toggle in the menu.
 * Field labels use the user's exact spellings:
 * Number Shumar, Name, Lambai, Tera, Bazo, Chati, Kamer, Hip,
 * Gala, Ghehra, Shalwar, Poncha, Other Details.
 * The choice is saved on the phone and remembered after restart.
 */
enum class AppLanguage { URDU, ENGLISH }

data class AppStrings(
    val signInSubtitle: String,
    val signInBody: String,
    val signInButton: String,
    val signInFree: String,
    val signInError: String,
    val myBook: String,
    val searchHint: String,
    val emptyBook: String,
    val emptySearch: String,
    val addShopHint: String,
    val noShopName: String,
    val newEntry: String,
    val editEntry: String,
    val saveHint: String,
    val deleteTitle: String,
    val deleteBody: String,
    val deleteButton: String,
    val cancel: String,
    val fNumber: String,
    val fName: String,
    val fLambai: String,
    val fTera: String,
    val fBazo: String,
    val fChati: String,
    val fKamer: String,
    val fHip: String,
    val fGala: String,
    val fGhehra: String,
    val fShalwar: String,
    val fPoncha: String,
    val fOther: String,
    val otherHint: String,
    val measureHint: String,
    val logout: String,
    val shopProfile: String,
    val language: String,
    val shopName: String,
    val shopNameHint: String,
    val shopPhoto: String,
    val choosePhoto: String,
    val changePhoto: String,
    val save: String,
    val profileSaved: String,
    val uploading: String,
)

val urduStrings = AppStrings(
    signInSubtitle = "Darzi ki naap kitab",
    signInBody = "Apne grahakon ki naap Gmail se save karein. Phone kharab ho ya naya phone lo — Gmail se login karte hi purani kitab wapas mil jayegi. Kitab ki koi limit nahi.",
    signInButton = "Gmail se Login karein",
    signInFree = "Login free hai — koi paisa nahi. Aapki kitab sirf aap dekh sakte hain.",
    signInError = "Login nahi ho saka — internet check karein aur dobara koshish karein",
    myBook = "Meri Kitab",
    searchHint = "Naam ya number dhoondhein...",
    emptyBook = "Abhi koi naap nahi hai.\nNeeche + dabayein aur pehla grahak likhein.",
    emptySearch = "Kuch nahi mila.",
    addShopHint = "Dukaan ka naam aur tasveer add karein",
    noShopName = "Dukaan ka naam nahi likha",
    newEntry = "Naya Grahak",
    editEntry = "Naap badlein",
    saveHint = "Wapas dabate hi naap save ho jayegi.",
    deleteTitle = "Ye naap delete karein?",
    deleteBody = "Ye naap hamesha ke liye delete ho jayegi.",
    deleteButton = "Delete karein",
    cancel = "Wapas",
    fNumber = "Number Shumar",
    fName = "Name",
    fLambai = "Lambai",
    fTera = "Tera",
    fBazo = "Bazo",
    fChati = "Chati",
    fKamer = "Kamer",
    fHip = "Hip",
    fGala = "Gala",
    fGhehra = "Ghehra",
    fShalwar = "Shalwar",
    fPoncha = "Poncha",
    fOther = "Other Details",
    otherHint = "Kuch khaas ho to yahan likhein...",
    measureHint = "Naap yahan likhein",
    logout = "Logout karein",
    shopProfile = "Dukaan ki Profile",
    language = "Language",
    shopName = "Dukaan ka Naam",
    shopNameHint = "Apni dukaan ka naam likhein",
    shopPhoto = "Dukaan ki Tasveer",
    choosePhoto = "Tasveer chunain",
    changePhoto = "Tasveer badlein",
    save = "Save karein",
    profileSaved = "Dukaan ki profile save ho gayi",
    uploading = "Tasveer upload ho rahi hai...",
)

val englishStrings = AppStrings(
    signInSubtitle = "A tailor's measurement book",
    signInBody = "Save your customers' measurements with Gmail. If the phone breaks or you get a new phone — sign in with the same Gmail and your whole book comes back. No limit on entries.",
    signInButton = "Sign in with Gmail",
    signInFree = "Sign-in is free — no payment. Only you can see your book.",
    signInError = "Sign-in failed — check your internet and try again",
    myBook = "My Book",
    searchHint = "Search by name or number...",
    emptyBook = "No entries yet.\nTap + below and add your first customer.",
    emptySearch = "Nothing found.",
    addShopHint = "Add your shop name and photo",
    noShopName = "No shop name yet",
    newEntry = "New Customer",
    editEntry = "Edit Measurements",
    saveHint = "Your entry saves when you go back.",
    deleteTitle = "Delete this entry?",
    deleteBody = "This entry will be deleted forever.",
    deleteButton = "Delete",
    cancel = "Cancel",
    fNumber = "Serial No.",
    fName = "Name",
    fLambai = "Length",
    fTera = "Shoulder",
    fBazo = "Sleeve",
    fChati = "Chest",
    fKamer = "Waist",
    fHip = "Hip",
    fGala = "Collar",
    fGhehra = "Hem Round",
    fShalwar = "Shalwar",
    fPoncha = "Cuff",
    fOther = "Other Details",
    otherHint = "Anything special, write here...",
    measureHint = "Write the measurement here",
    logout = "Sign out",
    shopProfile = "Shop Profile",
    language = "Language",
    shopName = "Shop Name",
    shopNameHint = "Write your shop name",
    shopPhoto = "Shop Photo",
    choosePhoto = "Choose Photo",
    changePhoto = "Change Photo",
    save = "Save",
    profileSaved = "Shop profile saved",
    uploading = "Uploading photo...",
)

fun stringsFor(lang: AppLanguage): AppStrings =
    if (lang == AppLanguage.ENGLISH) englishStrings else urduStrings

object LanguagePrefs {
    private const val PREFS = "cockroach_tailoring"
    private const val KEY = "language"

    fun load(context: Context): AppLanguage {
        val v = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "ur")
        return if (v == "en") AppLanguage.ENGLISH else AppLanguage.URDU
    }

    fun save(context: Context, lang: AppLanguage) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, if (lang == AppLanguage.ENGLISH) "en" else "ur")
            .apply()
    }
}
