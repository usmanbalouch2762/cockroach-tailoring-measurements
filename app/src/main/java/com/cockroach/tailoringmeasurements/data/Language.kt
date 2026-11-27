package com.cockroach.tailoringmeasurements.data

import android.content.Context

/**
 * دو زبانی UI — انگریزی + اردو (اردو رسم الخط)۔
 * صارف نے کہا: ایپ رومن اردو میں نہ ہو، اردو رسم الخط میں ہو۔
 * پہلے سے طے شدہ زبان اردو ہے، مینیو میں تبدیل کی جا سکتی ہے۔
 * کھیتوں کے نام صارف کے اپنے الفاظ ہیں:
 * نمبر شمار، نام، لمبائی، تیرا، بازو، چھاتی، کمر،
 * ہپ، گلا، گھیرا، شلوار، پونچھا، دیگر تفصیلات۔
 * انتخاب فون پر محفوظ رہتا ہے اور دوبارہ کھولنے پر یاد رہتا ہے۔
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
    val fPhone: String,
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
    val styleTitle: String,
    val fFrontPocket: String,
    val fSidePocket: String,
    val fShalwarPocket: String,
    val fCollarStyle: String,
    val fDaman: String,
    val optYes: String,
    val optNo: String,
    val optSingle: String,
    val optDouble: String,
    val optNone: String,
    val optCollar: String,
    val optBain: String,
    val optStraight: String,
    val optRound: String,
    val slipTitle: String,
    val slipShare: String,
    val slipPrint: String,
    val slipEdit: String,
    val printStarted: String,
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
    // Naap Nama upgrade
    val appName: String,
    val tagline: String,
    val statusTitle: String,
    val optStitching: String,
    val optReady: String,
    val optDelivered: String,
    val optRoundCollar: String,
    val darkMode: String,
    val cuttingMode: String,
    val shareSlipImage: String,
    val readyWhatsApp: String,
    val readyMessage: String,
    val voiceSearch: String,
    val voiceUnavailable: String,
    val tailorName: String,
    val tailorNameHint: String,
    val shopPhone: String,
    val shopPhoneHint: String,
    val next: String,
    val edit: String,
)

val urduStrings = AppStrings(
    signInSubtitle = "درزی کی ناپ کتاب",
    signInBody = "اپنے گاہکوں کی ناپ جی میل سے محفوظ کریں۔ فون خراب ہو یا نیا فون لیں — اسی جی میل سے لاگ ان کرتے ہی پرانی کتاب واپس مل جائے گی۔ کتاب کی کوئی حد نہیں۔",
    signInButton = "جی میل سے لاگ ان کریں",
    signInFree = "لاگ ان مفت ہے — کوئی پیسہ نہیں۔ آپ کی کتاب صرف آپ دیکھ سکتے ہیں۔",
    signInError = "لاگ ان نہیں ہو سکا — انٹرنیٹ چیک کریں اور دوبارہ کوشش کریں",
    myBook = "میری کتاب",
    searchHint = "نام یا نمبر ڈھونڈیں...",
    emptyBook = "ابھی کوئی ناپ نہیں ہے۔\nنیچے + دبائیں اور پہلا گاہک لکھیں۔",
    emptySearch = "کچھ نہیں ملا۔",
    addShopHint = "دکان کا نام اور تصویر شامل کریں",
    noShopName = "دکان کا نام نہیں لکھا",
    newEntry = "نیا گاہک",
    editEntry = "ناپ بدلیں",
    saveHint = "واپس دباتے ہی ناپ محفوظ ہو جائے گی۔",
    deleteTitle = "یہ ناپ حذف کریں؟",
    deleteBody = "یہ ناپ ہمیشہ کے لیے حذف ہو جائے گی۔",
    deleteButton = "حذف کریں",
    cancel = "واپس",
    fNumber = "نمبر شمار",
    fName = "نام",
    fPhone = "موبائل نمبر",
    fLambai = "لمبائی",
    fTera = "تیرا",
    fBazo = "بازو",
    fChati = "چھاتی",
    fKamer = "کمر",
    fHip = "ہپ",
    fGala = "گلا",
    fGhehra = "گھیرا",
    fShalwar = "شلوار",
    fPoncha = "پونچھا",
    fOther = "دیگر تفصیلات",
    styleTitle = "سلائی کی تفصیلات",
    fFrontPocket = "فرنٹ پاکٹ",
    fSidePocket = "سائیڈ پاکٹ",
    fShalwarPocket = "شلوار پاکٹ",
    fCollarStyle = "کالر / بین",
    fDaman = "دامن",
    optYes = "ہاں",
    optNo = "نہیں",
    optSingle = "سنگل",
    optDouble = "ڈبل",
    optNone = "نہیں",
    optCollar = "کالر",
    optBain = "بین",
    optStraight = "سیدھا",
    optRound = "گول",
    slipTitle = "ناپ کی پرچی",
    slipShare = "واٹس ایپ پر بھیجیں",
    slipPrint = "پرنٹ / PDF",
    slipEdit = "ترمیم",
    printStarted = "پرچی پرنٹ کے لیے بھیج دی گئی",
    otherHint = "کچھ خاص ہو تو یہاں لکھیں...",
    measureHint = "ناپ یہاں لکھیں",
    logout = "لاگ آؤٹ کریں",
    shopProfile = "دکان کی پروفائل",
    language = "زبان",
    shopName = "دکان کا نام",
    shopNameHint = "اپنی دکان کا نام لکھیں",
    shopPhoto = "دکان کی تصویر",
    choosePhoto = "تصویر چنیں",
    changePhoto = "تصویر بدلیں",
    save = "محفوظ کریں",
    profileSaved = "دکان کی پروفائل محفوظ ہو گئی",
    uploading = "تصویر محفوظ ہو رہی ہے...",
    appName = "ناپ نامہ",
    tagline = "ہر ناپ محفوظ، ہر سلائی بے عیب",
    statusTitle = "سوٹ کی حالت",
    optStitching = "زیرِ سلائی",
    optReady = "تیار ہے",
    optDelivered = "حوالے کر دیا",
    optRoundCollar = "گول گلا",
    darkMode = "ڈارک موڈ",
    cuttingMode = "کٹنگ ماسٹر موڈ",
    shareSlipImage = "پرچی تصویر بھیجیں",
    readyWhatsApp = "تیار ہے — واٹس ایپ",
    readyMessage = "آپ کا سوٹ تیار ہے",
    voiceSearch = "آواز سے ڈھونڈیں",
    voiceUnavailable = "آواز کی تلاش اس فون پر نہیں چلتی",
    tailorName = "درزی کا نام",
    tailorNameHint = "اپنا نام لکھیں",
    shopPhone = "دکان کا فون نمبر",
    shopPhoneHint = "دکان کا موبائل نمبر لکھیں",
    next = "اگلا",
    edit = "ترمیم",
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
    fPhone = "Mobile Number",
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
    styleTitle = "Stitching Details",
    fFrontPocket = "Front Pocket",
    fSidePocket = "Side Pocket",
    fShalwarPocket = "Shalwar Pocket",
    fCollarStyle = "Collar / Bain",
    fDaman = "Daman",
    optYes = "Yes",
    optNo = "No",
    optSingle = "Single",
    optDouble = "Double",
    optNone = "None",
    optCollar = "Collar",
    optBain = "Bain",
    optStraight = "Straight",
    optRound = "Round",
    slipTitle = "Measurement Slip",
    slipShare = "Share on WhatsApp",
    slipPrint = "Print / PDF",
    slipEdit = "Edit",
    printStarted = "Slip sent to print",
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
    uploading = "Saving photo...",
    appName = "Naap Nama",
    tagline = "Every measurement safe, every stitch flawless",
    statusTitle = "Order Status",
    optStitching = "Stitching",
    optReady = "Ready",
    optDelivered = "Delivered",
    optRoundCollar = "Round Neck",
    darkMode = "Dark Mode",
    cuttingMode = "Cutting Master Mode",
    shareSlipImage = "Share Slip as Image",
    readyWhatsApp = "Suit Ready — WhatsApp",
    readyMessage = "Your suit is ready",
    voiceSearch = "Voice Search",
    voiceUnavailable = "Voice search is not available on this phone",
    tailorName = "Tailor Name",
    tailorNameHint = "Write your name",
    shopPhone = "Shop Phone Number",
    shopPhoneHint = "Write the shop mobile number",
    next = "Next",
    edit = "Edit",
)

fun stringsFor(lang: AppLanguage): AppStrings =
    if (lang == AppLanguage.ENGLISH) englishStrings else urduStrings

/**
 * Style choices store a short key in Firestore ("yes", "single", "collar",
 * ... — the same keys the web version uses). This maps a key to the
 * current language's label. An empty/unknown key shows "—".
 */
fun styleOptionLabel(s: AppStrings, field: String, key: String): String = when (field) {
    "frontPocket", "shalwarPocket" -> when (key) {
        "yes" -> s.optYes
        "no" -> s.optNo
        else -> "—"
    }
    "sidePocket" -> when (key) {
        "single" -> s.optSingle
        "double" -> s.optDouble
        "none" -> s.optNone
        else -> "—"
    }
    "collarStyle" -> when (key) {
        "collar" -> s.optCollar
        "bain" -> s.optBain
        "round" -> s.optRoundCollar
        else -> "—"
    }
    "daman" -> when (key) {
        "straight" -> s.optStraight
        "round" -> s.optRound
        else -> "—"
    }
    else -> "—"
}

/** The option keys for each style field, in the web version's order. */
fun styleOptionKeys(field: String): List<String> = when (field) {
    "frontPocket", "shalwarPocket" -> listOf("yes", "no")
    "sidePocket" -> listOf("single", "double", "none")
    "collarStyle" -> listOf("collar", "bain", "round")
    "daman" -> listOf("straight", "round")
    else -> emptyList()
}

/** The default option key for a style field (what a new entry starts with). */
fun styleDefaultKey(field: String): String = styleOptionKeys(field).firstOrNull() ?: ""

/** Order status keys, in the register's order. */
fun orderStatusKeys(): List<String> = listOf("stitching", "ready", "delivered")

/** Normalises a stored status — "" (old entries) means زیرِ سلائی. */
fun orderStatusKey(raw: String): String =
    if (raw in orderStatusKeys()) raw else "stitching"

fun orderStatusLabel(s: AppStrings, key: String): String = when (orderStatusKey(key)) {
    "ready" -> s.optReady
    "delivered" -> s.optDelivered
    else -> s.optStitching
}

object LanguagePrefs {
    private const val PREFS = "cockroach_tailoring"
    private const val KEY = "language"
    private const val DARK_KEY = "dark_mode"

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

    fun loadDarkMode(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(DARK_KEY, false)

    fun saveDarkMode(context: Context, dark: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(DARK_KEY, dark)
            .apply()
    }
}
