package com.cockroach.tailoringmeasurements

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.cockroach.tailoringmeasurements.data.AppLanguage
import com.cockroach.tailoringmeasurements.data.AppStrings
import com.cockroach.tailoringmeasurements.data.AuthManager
import com.cockroach.tailoringmeasurements.data.base64ToBitmap
import com.cockroach.tailoringmeasurements.data.Entry
import com.cockroach.tailoringmeasurements.data.LanguagePrefs
import com.cockroach.tailoringmeasurements.data.ShopProfile
import com.cockroach.tailoringmeasurements.data.orderStatusKey
import com.cockroach.tailoringmeasurements.data.orderStatusKeys
import com.cockroach.tailoringmeasurements.data.orderStatusLabel
import com.cockroach.tailoringmeasurements.data.stringsFor
import com.cockroach.tailoringmeasurements.data.styleDefaultKey
import com.cockroach.tailoringmeasurements.data.styleOptionKeys
import com.cockroach.tailoringmeasurements.data.styleOptionLabel
import com.cockroach.tailoringmeasurements.ui.theme.Brass
import com.cockroach.tailoringmeasurements.ui.theme.BrassDark
import com.cockroach.tailoringmeasurements.ui.theme.CockroachTailoringTheme
import com.cockroach.tailoringmeasurements.ui.theme.Emerald
import com.cockroach.tailoringmeasurements.ui.theme.EmeraldDeep
import com.cockroach.tailoringmeasurements.ui.theme.Gold
import com.cockroach.tailoringmeasurements.ui.theme.PaperCard
import com.cockroach.tailoringmeasurements.ui.theme.PaperWarm
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface Screen {
    data object SignIn : Screen
    data object List : Screen
    data class Editor(val entry: Entry?, val nextNumber: Long = 0L) : Screen
    data class Slip(val entry: Entry) : Screen
    data object Profile : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var lang by remember { mutableStateOf(LanguagePrefs.load(context)) }
            var dark by remember { mutableStateOf(LanguagePrefs.loadDarkMode(context)) }
            CockroachTailoringTheme(urdu = lang == AppLanguage.URDU, dark = dark) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides
                        if (lang == AppLanguage.URDU) LayoutDirection.Rtl
                        else LayoutDirection.Ltr
                ) {
                    TailoringRoot(
                        lang = lang,
                        onToggleLanguage = {
                            lang = if (lang == AppLanguage.URDU) AppLanguage.ENGLISH
                            else AppLanguage.URDU
                            LanguagePrefs.save(context, lang)
                        },
                        dark = dark,
                        onToggleDark = {
                            dark = !dark
                            LanguagePrefs.saveDarkMode(context, dark)
                        },
                    )
                }
            }
        }
    }
}

/**
 * Naap Nama background — warm paper (#FAF7F0) with a thin brass rule
 * along the top edge. The old ruled-lines cream book look is gone.
 */
@Composable
fun PaperBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = Brass,
                start = Offset(0f, 2.dp.toPx()),
                end = Offset(size.width, 2.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
            )
        }
        content()
    }
}

/**
 * Needle-and-thread logo mark, drawn — no external asset.
 * A brass ring, the Urdu letter "ن" (Naap) in the middle, a needle
 * stroke and a looping thread curve across the ring.
 */
@Composable
fun NaapNamaLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(120.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                color = Brass,
                radius = r - 2.dp.toPx(),
                style = Stroke(width = 4.dp.toPx()),
            )
            val w = size.width
            val h = size.height
            // Thread — a loose loop across the lower half of the ring.
            val thread = Path().apply {
                moveTo(w * 0.14f, h * 0.74f)
                quadraticBezierTo(w * 0.42f, h * 0.98f, w * 0.66f, h * 0.78f)
                quadraticBezierTo(w * 0.82f, h * 0.64f, w * 0.88f, h * 0.52f)
            }
            drawPath(thread, color = Brass, style = Stroke(width = 3.dp.toPx()))
            // Needle — a short diagonal stroke, eye end at the top.
            drawLine(
                color = Brass,
                start = Offset(w * 0.60f, h * 0.26f),
                end = Offset(w * 0.84f, h * 0.56f),
                strokeWidth = 4.dp.toPx(),
            )
            drawCircle(
                color = Brass,
                center = Offset(w * 0.60f, h * 0.26f),
                radius = 5.dp.toPx(),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
        Text(
            text = "ن",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 46.sp),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TailoringRoot(
    lang: AppLanguage,
    onToggleLanguage: () -> Unit,
    dark: Boolean,
    onToggleDark: () -> Unit,
) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context.applicationContext) }
    // Generated by the google-services plugin from google-services.json.
    val webClientId = stringResource(R.string.default_web_client_id)
    val scope = rememberCoroutineScope()

    val s = stringsFor(lang)
    var currentUser by remember { mutableStateOf(authManager.currentUser) }
    var screen by remember {
        mutableStateOf<Screen>(
            if (currentUser != null) Screen.List else Screen.SignIn
        )
    }
    var signingIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf<String?>(null) }

    // If the user is ever signed out, always land back on the sign-in screen.
    val currentUid = currentUser?.uid
    LaunchedEffect(currentUid) {
        if (currentUid == null && screen != Screen.SignIn) screen = Screen.SignIn
    }

    val signInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account.idToken
                if (idToken != null) {
                    scope.launch {
                        signingIn = true
                        val res = authManager.signInWithGoogle(idToken)
                        signingIn = false
                        res.onSuccess { user ->
                            currentUser = user
                            signInError = null
                            screen = Screen.List
                        }.onFailure {
                            signInError = s.signInError
                        }
                    }
                } else {
                    signInError = s.signInError
                }
            } catch (e: ApiException) {
                signInError = s.signInError
            }
        }
    }

    when (val sc = screen) {
        is Screen.SignIn -> SignInScreen(
            s = s,
            signingIn = signingIn,
            error = signInError,
            onSignInClick = {
                signInError = null
                signInLauncher.launch(authManager.signInIntent(webClientId))
            },
        )

        is Screen.List -> {
            val uid = currentUid
            if (uid != null) {
                androidx.compose.runtime.key(uid) {
                    val vm: EntriesViewModel = viewModel(factory = EntriesViewModelFactory(uid))
                    BookListScreen(
                        vm = vm,
                        s = s,
                        lang = lang,
                        userEmail = currentUser?.email ?: "",
                        onOpenEntry = { entry -> screen = Screen.Slip(entry) },
                        onEditEntry = { entry -> screen = Screen.Editor(entry) },
                        onNewEntry = { screen = Screen.Editor(null, vm.nextNumber()) },
                        onOpenProfile = { screen = Screen.Profile },
                        onToggleLanguage = onToggleLanguage,
                        dark = dark,
                        onToggleDark = onToggleDark,
                        onSignOut = {
                            authManager.signOut(webClientId)
                            currentUser = null
                            screen = Screen.SignIn
                        },
                    )
                }
            }
        }

        is Screen.Editor -> {
            val uid = currentUid
            if (uid != null) {
                androidx.compose.runtime.key(uid) {
                    val vm: EntriesViewModel = viewModel(factory = EntriesViewModelFactory(uid))
                    EntryEditorScreen(
                        vm = vm,
                        s = s,
                        entry = sc.entry,
                        nextNumber = sc.nextNumber,
                        onBack = { screen = Screen.List },
                    )
                }
            }
        }

        is Screen.Slip -> {
            val uid = currentUid
            if (uid != null) {
                androidx.compose.runtime.key(uid) {
                    val vm: EntriesViewModel = viewModel(factory = EntriesViewModelFactory(uid))
                    SlipScreen(
                        vm = vm,
                        s = s,
                        lang = lang,
                        entry = sc.entry,
                        onBack = { screen = Screen.List },
                        onEdit = { entry -> screen = Screen.Editor(entry) },
                    )
                }
            }
        }

        is Screen.Profile -> {
            val uid = currentUid
            if (uid != null) {
                androidx.compose.runtime.key(uid) {
                    val vm: EntriesViewModel = viewModel(factory = EntriesViewModelFactory(uid))
                    ShopProfileScreen(
                        vm = vm,
                        s = s,
                        onBack = { screen = Screen.List },
                    )
                }
            }
        }
    }
}

@Composable
fun SignInScreen(
    s: AppStrings,
    signingIn: Boolean,
    error: String?,
    onSignInClick: () -> Unit,
) {
    PaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NaapNamaLogo()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.appName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = s.tagline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = s.signInSubtitle,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.signInBody,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(32.dp))
            if (signingIn) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = onSignInClick,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(s.signInButton, style = MaterialTheme.typography.labelLarge)
                }
            }
            if (error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = s.signInFree,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    vm: EntriesViewModel,
    s: AppStrings,
    lang: AppLanguage,
    userEmail: String,
    onOpenEntry: (Entry) -> Unit,
    onEditEntry: (Entry) -> Unit,
    onNewEntry: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleLanguage: () -> Unit,
    dark: Boolean,
    onToggleDark: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val entries by vm.entries.collectAsState()
    val profile by vm.profile.collectAsState()
    val error by vm.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var query by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearError()
        }
    }

    // Voice search (ur-PK) — the user's vivo 1901 has NO working voice
    // recognition, so the mic button is only shown when the phone actually
    // has a recogniser. It never crashes when recognition is unavailable.
    val voiceAvailable = remember {
        try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (e: Exception) {
            false
        }
    }
    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val heard = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!heard.isNullOrBlank()) query = heard
        }
    }

    fun startVoiceSearch() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
                putExtra(RecognizerIntent.EXTRA_PROMPT, s.voiceSearch)
            }
            voiceLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, s.voiceUnavailable, Toast.LENGTH_SHORT).show()
        }
    }

    val filtered = remember(entries, query) {
        if (query.isBlank()) entries
        else entries.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.numberShumar.toString().contains(query)
        }
    }

    PaperBackground {
    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(s.myBook) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = s.shopProfile)
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(userEmail) },
                            onClick = { menuOpen = false },
                            enabled = false,
                        )
                        DropdownMenuItem(
                            text = { Text(s.shopProfile) },
                            leadingIcon = { Icon(Icons.Filled.Store, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onOpenProfile()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    s.language + ": " +
                                        if (lang == AppLanguage.URDU) "English" else "اردو"
                                )
                            },
                            leadingIcon = { Icon(Icons.Filled.Language, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onToggleLanguage()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(s.darkMode) },
                            leadingIcon = {
                                Icon(
                                    if (dark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = null,
                                )
                            },
                            onClick = {
                                menuOpen = false
                                onToggleDark()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(s.logout) },
                            onClick = {
                                menuOpen = false
                                onSignOut()
                            },
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewEntry,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Filled.Add, contentDescription = s.newEntry)
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            // Shop cover — the tailor's own shop name + photo, like a book cover.
            ShopCoverCard(
                shopName = profile.shopName,
                imageBase64 = profile.shopImageBase64,
                s = s,
                onClick = onOpenProfile,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(s.searchHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                        cursorColor = MaterialTheme.colorScheme.primary,
                    ),
                )
                if (voiceAvailable) {
                    IconButton(onClick = { startVoiceSearch() }) {
                        Icon(Icons.Filled.Mic, contentDescription = s.voiceSearch)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (query.isBlank()) s.emptyBook else s.emptySearch,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { entry ->
                        EntryCard(
                            entry = entry,
                            s = s,
                            onClick = { onOpenEntry(entry) },
                            onEdit = { onEditEntry(entry) },
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
fun ShopCoverCard(shopName: String, imageBase64: String, s: AppStrings, onClick: () -> Unit) {
    // Shop photo is stored as a base64 JPEG string in Firestore — decode it here.
    val bitmap = remember(imageBase64) {
        if (imageBase64.isNotBlank()) base64ToBitmap(imageBase64) else null
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = s.shopPhoto,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Gold),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Store,
                        contentDescription = null,
                        tint = PaperCard,
                        modifier = Modifier.size(36.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (shopName.isNotBlank()) shopName else "Naap Nama",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (shopName.isNotBlank()) "Naap Nama" else s.addShopHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Order-status badge — زیرِ سلائی / تیار ہے / حوالے کر دیا. */
@Composable
fun StatusBadge(status: String, s: AppStrings) {
    val key = orderStatusKey(status)
    val (bg, fg) = when (key) {
        "ready" -> Brass to EmeraldDeep
        "delivered" -> Emerald to PaperWarm
        else -> MaterialTheme.colorScheme.surfaceVariant to
            MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = orderStatusLabel(s, key),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun EntryCard(entry: Entry, s: AppStrings, onClick: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${s.fNumber} ${entry.numberShumar} — ${entry.name.ifBlank { "—" }}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val preview = buildString {
                    if (entry.lambai.isNotBlank()) append("${s.fLambai} ${entry.lambai}  ")
                    if (entry.chati.isNotBlank()) append("${s.fChati} ${entry.chati}  ")
                    if (entry.kamer.isNotBlank()) append("${s.fKamer} ${entry.kamer}")
                }.trim()
                if (preview.isNotBlank()) {
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = formatDate(entry.updatedAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusBadge(status = entry.orderStatus, s = s)
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = s.edit)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryEditorScreen(
    vm: EntriesViewModel,
    s: AppStrings,
    entry: Entry?,
    nextNumber: Long,
    onBack: () -> Unit,
) {
    var number by remember(entry?.id) {
        mutableStateOf(
            if (entry != null) entry.numberShumar.toString()
            else if (nextNumber > 0) nextNumber.toString() else ""
        )
    }
    var name by remember(entry?.id) { mutableStateOf(entry?.name ?: "") }
    var phone by remember(entry?.id) { mutableStateOf(entry?.phone ?: "") }
    var lambai by remember(entry?.id) { mutableStateOf(entry?.lambai ?: "") }
    var tera by remember(entry?.id) { mutableStateOf(entry?.tera ?: "") }
    var bazo by remember(entry?.id) { mutableStateOf(entry?.bazo ?: "") }
    var chati by remember(entry?.id) { mutableStateOf(entry?.chati ?: "") }
    var kamer by remember(entry?.id) { mutableStateOf(entry?.kamer ?: "") }
    var hip by remember(entry?.id) { mutableStateOf(entry?.hip ?: "") }
    var gala by remember(entry?.id) { mutableStateOf(entry?.gala ?: "") }
    var ghehra by remember(entry?.id) { mutableStateOf(entry?.ghehra ?: "") }
    var shalwar by remember(entry?.id) { mutableStateOf(entry?.shalwar ?: "") }
    var poncha by remember(entry?.id) { mutableStateOf(entry?.poncha ?: "") }
    // Style choices — a new entry starts on the first option of each;
    // an old entry (saved before styles existed) starts there too.
    var frontPocket by remember(entry?.id) {
        mutableStateOf(entry?.frontPocket?.ifBlank { null } ?: styleDefaultKey("frontPocket"))
    }
    var sidePocket by remember(entry?.id) {
        mutableStateOf(entry?.sidePocket?.ifBlank { null } ?: styleDefaultKey("sidePocket"))
    }
    var shalwarPocket by remember(entry?.id) {
        mutableStateOf(entry?.shalwarPocket?.ifBlank { null } ?: styleDefaultKey("shalwarPocket"))
    }
    var collarStyle by remember(entry?.id) {
        mutableStateOf(entry?.collarStyle?.ifBlank { null } ?: styleDefaultKey("collarStyle"))
    }
    var daman by remember(entry?.id) {
        mutableStateOf(entry?.daman?.ifBlank { null } ?: styleDefaultKey("daman"))
    }
    var otherDetails by remember(entry?.id) { mutableStateOf(entry?.otherDetails ?: "") }
    var orderStatus by remember(entry?.id) {
        mutableStateOf(orderStatusKey(entry?.orderStatus ?: ""))
    }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val saving by vm.saving.collectAsState()

    // Custom tailor numpad — one FocusRequester per measurement field so
    // the numpad's Next key walks لمبائی → بازو → تیرا … → پائنچہ.
    val measureFocus = remember { List(10) { FocusRequester() } }
    var activeMeasure by remember { mutableStateOf<Int?>(null) }
    val focusManager = LocalFocusManager.current
    val measureGetters: List<() -> String> = listOf(
        { lambai }, { tera }, { bazo }, { chati }, { kamer },
        { hip }, { gala }, { ghehra }, { shalwar }, { poncha },
    )
    val measureSetters: List<(String) -> Unit> = listOf(
        { lambai = it }, { tera = it }, { bazo = it }, { chati = it }, { kamer = it },
        { hip = it }, { gala = it }, { ghehra = it }, { shalwar = it }, { poncha = it },
    )

    fun numpadKey(index: Int, key: String) {
        val cur = measureGetters[index]()
        measureSetters[index](if (key == "⌫") cur.dropLast(1) else cur + key)
    }

    fun numpadNext(index: Int) {
        if (index < 9) {
            measureFocus[index + 1].requestFocus()
        } else {
            activeMeasure = null
            focusManager.clearFocus()
        }
    }

    fun isEmpty(): Boolean {
        return name.isBlank() && phone.isBlank() && lambai.isBlank() && tera.isBlank() &&
            bazo.isBlank() && chati.isBlank() && kamer.isBlank() && hip.isBlank() &&
            gala.isBlank() && ghehra.isBlank() && shalwar.isBlank() && poncha.isBlank() &&
            otherDetails.isBlank()
    }

    fun saveAndClose() {
        if (isEmpty()) {
            onBack()
            return
        }
        val toSave = (entry ?: Entry()).copy(
            numberShumar = number.filter { it.isDigit() }.toLongOrNull() ?: 0L,
            name = name.trim(),
            phone = phone.trim(),
            lambai = lambai.trim(),
            tera = tera.trim(),
            bazo = bazo.trim(),
            chati = chati.trim(),
            kamer = kamer.trim(),
            hip = hip.trim(),
            gala = gala.trim(),
            ghehra = ghehra.trim(),
            shalwar = shalwar.trim(),
            poncha = poncha.trim(),
            frontPocket = frontPocket,
            sidePocket = sidePocket,
            shalwarPocket = shalwarPocket,
            collarStyle = collarStyle,
            daman = daman,
            otherDetails = otherDetails.trim(),
            orderStatus = orderStatus,
        )
        vm.saveEntry(toSave) { onBack() }
    }

    BackHandler { saveAndClose() }

    /** One measurement row wired to the tailor numpad (focus + Next key). */
    @Composable
    fun MeasureField(index: Int, label: String, value: String, onValueChange: (String) -> Unit) {
        MeasurementField(
            label = label,
            value = value,
            onValueChange = onValueChange,
            hint = s.measureHint,
            onAppendFraction = { onValueChange(value + it) },
            focusRequester = measureFocus[index],
            onFocusChanged = { focused -> if (focused) activeMeasure = index },
            numpad = if (activeMeasure == index) {
                {
                    TailorNumpad(
                        nextLabel = s.next,
                        onKey = { key -> numpadKey(index, key) },
                        onNext = { numpadNext(index) },
                        onDone = { activeMeasure = null; focusManager.clearFocus() },
                    )
                }
            } else null,
        )
    }

    PaperBackground {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(if (entry == null) s.newEntry else s.editEntry) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = { saveAndClose() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = s.cancel)
                    }
                },
                actions = {
                    if (entry != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = s.deleteButton)
                        }
                    }
                    IconButton(onClick = { saveAndClose() }, enabled = !saving) {
                        Icon(Icons.Filled.Check, contentDescription = s.save)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Fields in the user's exact order.
            MeasurementField(
                label = s.fNumber,
                value = number,
                onValueChange = { number = it.filter { c -> c.isDigit() } },
                keyboardType = KeyboardType.Number,
            )
            MeasurementField(label = s.fName, value = name, onValueChange = { name = it })
            MeasurementField(
                label = s.fPhone,
                value = phone,
                onValueChange = { phone = it },
                keyboardType = KeyboardType.Phone,
            )
            MeasureField(0, s.fLambai, lambai) { lambai = it }
            MeasureField(1, s.fTera, tera) { tera = it }
            MeasureField(2, s.fBazo, bazo) { bazo = it }
            MeasureField(3, s.fChati, chati) { chati = it }
            MeasureField(4, s.fKamer, kamer) { kamer = it }
            MeasureField(5, s.fHip, hip) { hip = it }
            MeasureField(6, s.fGala, gala) { gala = it }
            MeasureField(7, s.fGhehra, ghehra) { ghehra = it }
            MeasureField(8, s.fShalwar, shalwar) { shalwar = it }
            MeasureField(9, s.fPoncha, poncha) { poncha = it }
            // Style choices — segmented pills, after Poncha, before Other Details.
            Text(
                text = s.styleTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
            )
            SegmentedPills(
                label = s.fFrontPocket,
                options = styleOptionKeys("frontPocket")
                    .map { it to styleOptionLabel(s, "frontPocket", it) },
                selected = frontPocket,
                onSelect = { frontPocket = it },
            )
            SegmentedPills(
                label = s.fSidePocket,
                options = styleOptionKeys("sidePocket")
                    .map { it to styleOptionLabel(s, "sidePocket", it) },
                selected = sidePocket,
                onSelect = { sidePocket = it },
            )
            SegmentedPills(
                label = s.fShalwarPocket,
                options = styleOptionKeys("shalwarPocket")
                    .map { it to styleOptionLabel(s, "shalwarPocket", it) },
                selected = shalwarPocket,
                onSelect = { shalwarPocket = it },
            )
            SegmentedPills(
                label = s.fCollarStyle,
                options = styleOptionKeys("collarStyle")
                    .map { it to styleOptionLabel(s, "collarStyle", it) },
                selected = collarStyle,
                onSelect = { collarStyle = it },
            )
            SegmentedPills(
                label = s.fDaman,
                options = styleOptionKeys("daman")
                    .map { it to styleOptionLabel(s, "daman", it) },
                selected = daman,
                onSelect = { daman = it },
            )
            // Order status — زیرِ سلائی / تیار ہے / حوالے کر دیا.
            SegmentedPills(
                label = s.statusTitle,
                options = orderStatusKeys().map { it to orderStatusLabel(s, it) },
                selected = orderStatus,
                onSelect = { orderStatus = it },
            )
            TextField(
                value = otherDetails,
                onValueChange = { otherDetails = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.fOther) },
                placeholder = { Text(s.otherHint) },
                minLines = 2,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.primary),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.saveHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    }

    if (showDeleteDialog && entry != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(s.deleteTitle) },
            text = { Text(s.deleteBody) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.deleteEntry(entry.id)
                    onBack()
                }) {
                    Text(s.deleteButton, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(s.cancel)
                }
            },
        )
    }
}

@Composable
fun MeasurementField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    hint: String? = null,
    /** When set, ¼ ½ ¾ buttons appear above the field; tapping one appends it. */
    onAppendFraction: ((String) -> Unit)? = null,
    /** When set, the field joins the tailor numpad (focus tracking + Next key). */
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    /** The tailor numpad, shown under this field while it is focused. */
    numpad: (@Composable () -> Unit)? = null,
) {
    Column(modifier = Modifier.padding(bottom = 10.dp)) {
        if (onAppendFraction != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                for (frac in listOf("¼", "½", "¾")) {
                    OutlinedButton(
                        onClick = { onAppendFraction(frac) },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 10.dp, vertical = 2.dp
                        ),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Text(frac, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { onFocusChanged?.invoke(it.isFocused) },
            label = { Text(label) },
            placeholder = hint?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.primary),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.primary,
            ),
        )
        if (numpad != null) {
            Spacer(modifier = Modifier.height(8.dp))
            numpad()
        }
    }
}

/**
 * Custom tailor numpad for the measurement fields — big keys for
 * 1–9, 0, decimal point, the ¼ ½ ¾ fractions, backspace, a Next key
 * that walks to the next measurement, and a Done key that hides it.
 */
@Composable
fun TailorNumpad(
    nextLabel: String,
    onKey: (String) -> Unit,
    onNext: () -> Unit,
    onDone: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("¼", "0", "½"),
                listOf("¾", ".", "⌫"),
            )
            for (row in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (key in row) {
                        OutlinedButton(
                            onClick = { onKey(key) },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                        ) {
                            Text(key, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp),
                ) {
                    Text("$nextLabel ›", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(
                    onClick = onDone,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                }
            }
        }
    }
}

/**
 * One choice as segmented pills — the selected pill is emerald,
 * the rest are brass-outlined. Used for the 5 style choices and
 * the order status. No dropdowns anywhere in the register.
 */
@Composable
fun SegmentedPills(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 6.dp),
        ) {
            for ((key, text) in options) {
                val isSelected = key == selected
                Surface(
                    onClick = { onSelect(key) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) Emerald
                        else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isSelected) PaperWarm
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    border = if (isSelected) null
                        else BorderStroke(1.dp, Brass),
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopProfileScreen(vm: EntriesViewModel, s: AppStrings, onBack: () -> Unit) {
    val context = LocalContext.current
    val profile by vm.profile.collectAsState()
    val error by vm.error.collectAsState()
    val uploading by vm.uploading.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var shopName by remember(profile.shopName) { mutableStateOf(profile.shopName) }
    var tailorName by remember(profile.tailorName) { mutableStateOf(profile.tailorName) }
    var shopPhone by remember(profile.shopPhone) { mutableStateOf(profile.shopPhone) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) pickedUri = uri
    }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearError()
        }
    }

    BackHandler { onBack() }

    PaperBackground {
    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(s.shopProfile) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = s.cancel)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = s.shopPhoto,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Saved shop photo (base64 in Firestore) or the freshly picked one.
            val savedBitmap = remember(profile.shopImageBase64) {
                if (profile.shopImageBase64.isNotBlank()) base64ToBitmap(profile.shopImageBase64)
                else null
            }
            if (pickedUri != null) {
                AsyncImage(
                    model = pickedUri,
                    contentDescription = s.shopPhoto,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            } else if (savedBitmap != null) {
                Image(
                    bitmap = savedBitmap.asImageBitmap(),
                    contentDescription = s.shopPhoto,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Store,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(64.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { pickImageLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (pickedUri == null && savedBitmap == null) s.choosePhoto else s.changePhoto)
            }
            Spacer(modifier = Modifier.height(20.dp))
            TextField(
                value = shopName,
                onValueChange = { shopName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.shopName) },
                placeholder = { Text(s.shopNameHint) },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
            Spacer(modifier = Modifier.height(20.dp))
            TextField(
                value = tailorName,
                onValueChange = { tailorName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.tailorName) },
                placeholder = { Text(s.tailorNameHint) },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = shopPhone,
                onValueChange = { shopPhone = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.shopPhone) },
                placeholder = { Text(s.shopPhoneHint) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                textStyle = MaterialTheme.typography.titleLarge.copy(color = MaterialTheme.colorScheme.primary),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (uploading) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = s.uploading, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Button(
                    onClick = {
                        vm.saveShopProfile(
                            shopName.trim(),
                            tailorName.trim(),
                            shopPhone.trim(),
                            pickedUri,
                            context,
                        ) { onBack() }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(s.save, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.profileSaved,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    }
}

/**
 * The full measurement slip for one entry — shop name + logo, serial, name,
 * phone, all 10 measurements, the 5 style choices and Other Details.
 * Buttons: Edit, Share (plain-text slip, works with WhatsApp), Print/PDF
 * (Android PrintManager — the slip renders as HTML in a WebView).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlipScreen(
    vm: EntriesViewModel,
    s: AppStrings,
    lang: AppLanguage,
    entry: Entry,
    onBack: () -> Unit,
    onEdit: (Entry) -> Unit,
) {
    val context = LocalContext.current
    val profile by vm.profile.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    // Cutting Master Mode — big type + the screen stays awake while
    // the tailor cuts from the slip.
    var cuttingMode by remember { mutableStateOf(false) }
    val activity = context as? Activity
    DisposableEffect(cuttingMode) {
        if (cuttingMode) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    // Strong reference to the print WebView — without it the WebView can be
    // garbage-collected before the page finishes loading and nothing prints.
    val printWebView = remember { mutableStateOf<WebView?>(null) }

    fun shareSlip() {
        val text = buildSlipText(s, profile.shopName, entry)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, s.slipShare))
    }

    /** Renders the slip to a PNG and shares it as an image (WhatsApp etc.). */
    fun shareSlipImage() {
        try {
            val bitmap = renderSlipBitmap(context, s, profile, entry)
            val file = File(context.cacheDir, "naap-nama-slip-${entry.numberShumar}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, s.shareSlipImage))
        } catch (e: Exception) {
            // Image render/share failed — fall back to the plain-text slip.
            shareSlip()
        }
    }

    /** "Suit is ready" WhatsApp message for تیار ہے entries. */
    fun sendReadyMessage() {
        val shop = profile.shopName.ifBlank { "Naap Nama" }
        val text = if (lang == AppLanguage.URDU) {
            "السلام علیکم ${entry.name}، آپ کا سوٹ تیار ہے۔ $shop سے آ کر لے لیں۔ شکریہ!"
        } else {
            "Hello ${entry.name}, your suit is ready! Please collect it from $shop. Thank you!"
        }
        val phone = entry.phone.filter { it.isDigit() }
        try {
            if (phone.isNotBlank()) {
                val uri = Uri.parse(
                    "https://wa.me/$phone?text=${Uri.encode(text)}"
                )
                val intent = Intent(Intent.ACTION_VIEW, uri)
                context.startActivity(intent)
            } else {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, s.readyWhatsApp))
            }
        } catch (e: Exception) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, s.readyWhatsApp))
        }
    }

    fun printSlip() {
        val webView = WebView(context)
        printWebView.value = webView
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager =
                    context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val jobName = "Naap Nama Slip ${entry.numberShumar}"
                printManager.print(
                    jobName,
                    view.createPrintDocumentAdapter(),
                    PrintAttributes.Builder().build(),
                )
                Toast.makeText(context, s.printStarted, Toast.LENGTH_SHORT).show()
            }
        }
        webView.loadDataWithBaseURL(
            null,
            buildSlipHtml(s, profile, entry, lang == AppLanguage.URDU),
            "text/html",
            "UTF-8",
            null,
        )
    }

    BackHandler { onBack() }

    PaperBackground {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(s.slipTitle) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = s.cancel)
                    }
                },
                actions = {
                    IconButton(onClick = { cuttingMode = !cuttingMode }) {
                        Icon(
                            Icons.Filled.ContentCut,
                            contentDescription = s.cuttingMode,
                            tint = if (cuttingMode) Brass else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = s.deleteButton)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Cutting Master Mode — everything on the slip gets much bigger.
            val nameStyle = if (cuttingMode) MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp)
                else MaterialTheme.typography.headlineSmall
            val labelStyle = if (cuttingMode) MaterialTheme.typography.titleMedium
                else MaterialTheme.typography.bodyMedium
            val valueStyle = if (cuttingMode) MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp)
                else MaterialTheme.typography.titleMedium
            // Shop header — logo + shop name, like the top of a paper slip.
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val bitmap = remember(profile.shopImageBase64) {
                        if (profile.shopImageBase64.isNotBlank())
                            base64ToBitmap(profile.shopImageBase64) else null
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = s.shopPhoto,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profile.shopName.isNotBlank()) profile.shopName
                                else "Naap Nama",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (profile.tailorName.isNotBlank()) {
                            Text(
                                text = profile.tailorName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (profile.shopPhone.isNotBlank()) {
                            Text(
                                text = profile.shopPhone,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${s.fNumber} ${entry.numberShumar}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = entry.name.ifBlank { "—" },
                style = nameStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (entry.phone.isNotBlank()) {
                Text(
                    text = entry.phone,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            StatusBadge(status = entry.orderStatus, s = s)
            Spacer(modifier = Modifier.height(12.dp))
            // Measurements — two per row, label small, value blue ink.
            val measures = listOf(
                s.fLambai to entry.lambai,
                s.fTera to entry.tera,
                s.fBazo to entry.bazo,
                s.fChati to entry.chati,
                s.fKamer to entry.kamer,
                s.fHip to entry.hip,
                s.fGala to entry.gala,
                s.fGhehra to entry.ghehra,
                s.fShalwar to entry.shalwar,
                s.fPoncha to entry.poncha,
            )
            for (row in measures.chunked(2)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    for ((label, value) in row) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = labelStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = value.ifBlank { "—" },
                                style = valueStyle,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.styleTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val styles = listOf(
                s.fFrontPocket to styleOptionLabel(s, "frontPocket", entry.frontPocket),
                s.fSidePocket to styleOptionLabel(s, "sidePocket", entry.sidePocket),
                s.fShalwarPocket to styleOptionLabel(s, "shalwarPocket", entry.shalwarPocket),
                s.fCollarStyle to styleOptionLabel(s, "collarStyle", entry.collarStyle),
                s.fDaman to styleOptionLabel(s, "daman", entry.daman),
            )
            for ((label, value) in styles) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            if (entry.otherDetails.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = s.fOther,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = entry.otherDetails,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onEdit(entry) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(s.slipEdit, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { shareSlip() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(s.slipShare, style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { printSlip() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(s.slipPrint, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { shareSlipImage() },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.shareSlipImage, style = MaterialTheme.typography.labelLarge)
                }
                if (orderStatusKey(entry.orderStatus) == "ready") {
                    Button(
                        onClick = { sendReadyMessage() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.readyWhatsApp, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(s.deleteTitle) },
            text = { Text(s.deleteBody) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.deleteEntry(entry.id)
                    onBack()
                }) {
                    Text(s.deleteButton, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(s.cancel)
                }
            },
        )
    }
}

/** Plain-text slip for sharing (WhatsApp etc.) — same layout as the web version. */
fun buildSlipText(s: AppStrings, shopName: String, entry: Entry): String {
    val lines = mutableListOf<String>()
    lines += if (shopName.isNotBlank()) shopName else "Naap Nama"
    lines += "${s.fNumber}: ${entry.numberShumar}"
    lines += "${s.fName}: ${entry.name}"
    if (entry.phone.isNotBlank()) lines += "${s.fPhone}: ${entry.phone}"
    lines += "${s.statusTitle}: ${orderStatusLabel(s, entry.orderStatus)}"
    val measures = listOf(
        s.fLambai to entry.lambai,
        s.fTera to entry.tera,
        s.fBazo to entry.bazo,
        s.fChati to entry.chati,
        s.fKamer to entry.kamer,
        s.fHip to entry.hip,
        s.fGala to entry.gala,
        s.fGhehra to entry.ghehra,
        s.fShalwar to entry.shalwar,
        s.fPoncha to entry.poncha,
    )
    for ((label, value) in measures) lines += "$label: ${value.ifBlank { "—" }}"
    lines += "${s.fFrontPocket}: ${styleOptionLabel(s, "frontPocket", entry.frontPocket)}"
    lines += "${s.fSidePocket}: ${styleOptionLabel(s, "sidePocket", entry.sidePocket)}"
    lines += "${s.fShalwarPocket}: ${styleOptionLabel(s, "shalwarPocket", entry.shalwarPocket)}"
    lines += "${s.fCollarStyle}: ${styleOptionLabel(s, "collarStyle", entry.collarStyle)}"
    lines += "${s.fDaman}: ${styleOptionLabel(s, "daman", entry.daman)}"
    lines += "${s.fOther}: ${entry.otherDetails.ifBlank { "—" }}"
    return lines.joinToString("\n")
}

private fun escapeHtml(text: String): String = text
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")

/** Printable HTML slip — shop header, measurements table, styles, notes. */
fun buildSlipHtml(s: AppStrings, profile: ShopProfile, entry: Entry, rtl: Boolean): String {
    val measures = listOf(
        s.fLambai to entry.lambai,
        s.fTera to entry.tera,
        s.fBazo to entry.bazo,
        s.fChati to entry.chati,
        s.fKamer to entry.kamer,
        s.fHip to entry.hip,
        s.fGala to entry.gala,
        s.fGhehra to entry.ghehra,
        s.fShalwar to entry.shalwar,
        s.fPoncha to entry.poncha,
    )
    val measureRows = measures.joinToString("") { (label, value) ->
        "<tr><td>${escapeHtml(label)}</td><td><b>${escapeHtml(value.ifBlank { "—" })}</b></td></tr>"
    }
    val styleRows = listOf(
        s.fFrontPocket to styleOptionLabel(s, "frontPocket", entry.frontPocket),
        s.fSidePocket to styleOptionLabel(s, "sidePocket", entry.sidePocket),
        s.fShalwarPocket to styleOptionLabel(s, "shalwarPocket", entry.shalwarPocket),
        s.fCollarStyle to styleOptionLabel(s, "collarStyle", entry.collarStyle),
        s.fDaman to styleOptionLabel(s, "daman", entry.daman),
    ).joinToString("") { (label, value) ->
        "<tr><td>${escapeHtml(label)}</td><td><b>${escapeHtml(value)}</b></td></tr>"
    }
    val logo = if (profile.shopImageBase64.isNotBlank())
        "<img src=\"data:image/jpeg;base64,${profile.shopImageBase64}\" style=\"width:64px;height:64px;object-fit:cover;\"/>"
    else ""
    val shopName = if (profile.shopName.isNotBlank()) profile.shopName
        else "Naap Nama"
    val dir = if (rtl) "rtl" else "ltr"
    val tailorLine = buildString {
        if (profile.tailorName.isNotBlank()) append(escapeHtml(profile.tailorName))
        if (profile.shopPhone.isNotBlank()) {
            if (isNotEmpty()) append(" — ")
            append(escapeHtml(profile.shopPhone))
        }
    }
    return """<html><head><meta charset="utf-8">
<style>body{font-family:sans-serif;color:#1e2a24;margin:16px}h1{color:#0e3b2e;font-size:22px;margin:4px 0}h2{color:#1e2a24;font-size:20px;margin:8px 0 2px}.head{border-bottom:2px solid #c59b27;padding-bottom:8px;margin-bottom:12px}.serial{color:#0e3b2e;font-weight:bold}.status{color:#9a7b1a;font-weight:bold}table{width:100%;border-collapse:collapse;margin:8px 0}td{border:1px solid #e5dcc8;padding:6px 8px}td:first-child{color:#5a6b60}.notes{border-top:1px solid #e5dcc8;padding-top:8px;white-space:pre-wrap}.phone{direction:ltr;text-align:right;color:#5a6b60}</style>
</head><body dir="$dir"><div class="head">$logo<h1>${escapeHtml(shopName)}</h1>${if (tailorLine.isNotEmpty()) "<div>$tailorLine</div>" else ""}</div>
<h2>${escapeHtml(entry.name.ifBlank { "—" })}</h2><div class="serial">${escapeHtml(s.fNumber)} ${entry.numberShumar}</div><div class="status">${escapeHtml(s.statusTitle)}: ${escapeHtml(orderStatusLabel(s, entry.orderStatus))}</div>
${if (entry.phone.isNotBlank()) "<div class=\"phone\">${escapeHtml(entry.phone)}</div>" else ""}
<table>$measureRows</table>
<h3>${escapeHtml(s.styleTitle)}</h3><table>$styleRows</table>
<div class="notes"><b>${escapeHtml(s.fOther)}</b><br/>${escapeHtml(entry.otherDetails.ifBlank { "—" })}</div>
</body></html>"""
}

/**
 * Renders the slip to a Bitmap (emerald + brass on warm paper) so it can
 * be shared as a PNG image. Drawn with android.graphics.Canvas — no
 * Compose capture needed, so it works from anywhere in the app.
 */
fun renderSlipBitmap(
    context: Context,
    s: AppStrings,
    profile: ShopProfile,
    entry: Entry,
): Bitmap {
    val width = 1080
    val nastaliq = try {
        ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu)
    } catch (e: Exception) {
        null
    }
    val paper = android.graphics.Color.parseColor("#FAF7F0")
    val emerald = android.graphics.Color.parseColor("#0E3B2E")
    val brass = android.graphics.Color.parseColor("#C59B27")
    val ink = android.graphics.Color.parseColor("#1E2A24")
    val muted = android.graphics.Color.parseColor("#5A6B60")

    fun paint(size: Float, color: Int, bold: Boolean = false): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = when {
                nastaliq != null && bold -> Typeface.create(nastaliq, Typeface.BOLD)
                nastaliq != null -> nastaliq
                bold -> Typeface.DEFAULT_BOLD
                else -> Typeface.DEFAULT
            }
            textAlign = Paint.Align.CENTER
        }

    val titlePaint = paint(72f, emerald, bold = true)
    val namePaint = paint(64f, ink, bold = true)
    val rowPaint = paint(52f, ink)
    val smallPaint = paint(44f, muted)
    val statusPaint = paint(52f, brass, bold = true)

    val lines = mutableListOf<Pair<String, Paint>>()
    val shopName = if (profile.shopName.isNotBlank()) profile.shopName else "Naap Nama"
    lines += shopName to titlePaint
    if (profile.tailorName.isNotBlank()) lines += profile.tailorName to smallPaint
    if (profile.shopPhone.isNotBlank()) lines += profile.shopPhone to smallPaint
    lines += "✦" to statusPaint
    lines += "${entry.name.ifBlank { "—" }}" to namePaint
    lines += "${s.fNumber} ${entry.numberShumar}" to rowPaint
    lines += "${s.statusTitle}: ${orderStatusLabel(s, entry.orderStatus)}" to statusPaint
    if (entry.phone.isNotBlank()) lines += entry.phone to smallPaint
    val measures = listOf(
        s.fLambai to entry.lambai,
        s.fTera to entry.tera,
        s.fBazo to entry.bazo,
        s.fChati to entry.chati,
        s.fKamer to entry.kamer,
        s.fHip to entry.hip,
        s.fGala to entry.gala,
        s.fGhehra to entry.ghehra,
        s.fShalwar to entry.shalwar,
        s.fPoncha to entry.poncha,
    )
    for ((label, value) in measures) lines += "$label: ${value.ifBlank { "—" }}" to rowPaint
    lines += "${s.fFrontPocket}: ${styleOptionLabel(s, "frontPocket", entry.frontPocket)}" to rowPaint
    lines += "${s.fSidePocket}: ${styleOptionLabel(s, "sidePocket", entry.sidePocket)}" to rowPaint
    lines += "${s.fShalwarPocket}: ${styleOptionLabel(s, "shalwarPocket", entry.shalwarPocket)}" to rowPaint
    lines += "${s.fCollarStyle}: ${styleOptionLabel(s, "collarStyle", entry.collarStyle)}" to rowPaint
    lines += "${s.fDaman}: ${styleOptionLabel(s, "daman", entry.daman)}" to rowPaint
    if (entry.otherDetails.isNotBlank()) lines += entry.otherDetails to rowPaint
    lines += "ناپ نامہ — ${s.tagline}" to smallPaint

    // Nastaliq is tall: generous line spacing so lines never overlap.
    val lineHeight = 118f
    val topPad = 110f
    val bottomPad = 110f
    val height = (topPad + bottomPad + lines.size * lineHeight).toInt()

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(paper)
    // Emerald frame + brass inner rule.
    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = emerald
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }
    canvas.drawRect(28f, 28f, width - 28f, height - 28f, framePaint)
    val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = brass
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    canvas.drawRect(48f, 48f, width - 48f, height - 48f, rulePaint)
    var y = topPad + 40f
    for ((text, p) in lines) {
        canvas.drawText(text, width / 2f, y, p)
        y += lineHeight
    }
    return bitmap
}

private fun formatDate(millis: Long): String {
    if (millis == 0L) return ""
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
}
