package com.cockroach.tailoringmeasurements

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
import com.cockroach.tailoringmeasurements.data.stringsFor
import com.cockroach.tailoringmeasurements.ui.theme.CockroachTailoringTheme
import com.cockroach.tailoringmeasurements.ui.theme.Gold
import com.cockroach.tailoringmeasurements.ui.theme.Ink
import com.cockroach.tailoringmeasurements.ui.theme.InkBlue
import com.cockroach.tailoringmeasurements.ui.theme.MarginRed
import com.cockroach.tailoringmeasurements.ui.theme.MutedInk
import com.cockroach.tailoringmeasurements.ui.theme.PaperCard
import com.cockroach.tailoringmeasurements.ui.theme.PaperCream
import com.cockroach.tailoringmeasurements.ui.theme.RuledBlue
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface Screen {
    data object SignIn : Screen
    data object List : Screen
    data class Editor(val entry: Entry?, val nextNumber: Long = 0L) : Screen
    data object Profile : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var lang by remember { mutableStateOf(LanguagePrefs.load(context)) }
            CockroachTailoringTheme(urdu = lang == AppLanguage.URDU) {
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
                    )
                }
            }
        }
    }
}

/**
 * Paper book page background — cream paper, faint blue ruled lines every
 * 32dp, one red margin line near the START edge (right in Urdu RTL,
 * left in English LTR). Every screen sits on this paper.
 */
@Composable
fun PaperBackground(content: @Composable () -> Unit) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperCream),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 32.dp.toPx()
            var y = step
            while (y < size.height) {
                drawLine(
                    color = RuledBlue,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
                y += step
            }
            val marginX = if (isRtl) size.width - 40.dp.toPx() else 40.dp.toPx()
            drawLine(
                color = MarginRed,
                start = Offset(marginX, 0f),
                end = Offset(marginX, size.height),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TailoringRoot(lang: AppLanguage, onToggleLanguage: () -> Unit) {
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
                        onOpenEntry = { entry -> screen = Screen.Editor(entry) },
                        onNewEntry = { screen = Screen.Editor(null, vm.nextNumber()) },
                        onOpenProfile = { screen = Screen.Profile },
                        onToggleLanguage = onToggleLanguage,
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
            Text(
                text = "Cockroach Tailoring Measurements",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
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
                color = MutedInk,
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
                color = MutedInk,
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
    onNewEntry: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
) {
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperCream),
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
                containerColor = InkBlue,
                contentColor = PaperCard,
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
            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(s.searchHint) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = InkBlue,
                    unfocusedIndicatorColor = RuledBlue,
                    cursorColor = InkBlue,
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (query.isBlank()) s.emptyBook else s.emptySearch,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedInk,
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { entry ->
                        EntryCard(entry = entry, s = s, onClick = { onOpenEntry(entry) })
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
            containerColor = PaperCard,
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
                    text = if (shopName.isNotBlank()) shopName else "Cockroach Tailoring Measurements",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (shopName.isNotBlank()) "Cockroach Tailoring Measurements" else s.addShopHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                )
            }
        }
    }
}

@Composable
fun EntryCard(entry: Entry, s: AppStrings, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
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
                    color = InkBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = formatDate(entry.updatedAt),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
            )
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
    var otherDetails by remember(entry?.id) { mutableStateOf(entry?.otherDetails ?: "") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val saving by vm.saving.collectAsState()

    fun isEmpty(): Boolean {
        return name.isBlank() && lambai.isBlank() && tera.isBlank() && bazo.isBlank() &&
            chati.isBlank() && kamer.isBlank() && hip.isBlank() && gala.isBlank() &&
            ghehra.isBlank() && shalwar.isBlank() && poncha.isBlank() &&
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
            otherDetails = otherDetails.trim(),
        )
        vm.saveEntry(toSave) { onBack() }
    }

    BackHandler { saveAndClose() }

    PaperBackground {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(if (entry == null) s.newEntry else s.editEntry) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperCream),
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
            MeasurementField(label = s.fLambai, value = lambai, onValueChange = { lambai = it }, hint = s.measureHint)
            MeasurementField(label = s.fTera, value = tera, onValueChange = { tera = it }, hint = s.measureHint)
            MeasurementField(label = s.fBazo, value = bazo, onValueChange = { bazo = it }, hint = s.measureHint)
            MeasurementField(label = s.fChati, value = chati, onValueChange = { chati = it }, hint = s.measureHint)
            MeasurementField(label = s.fKamer, value = kamer, onValueChange = { kamer = it }, hint = s.measureHint)
            MeasurementField(label = s.fHip, value = hip, onValueChange = { hip = it }, hint = s.measureHint)
            MeasurementField(label = s.fGala, value = gala, onValueChange = { gala = it }, hint = s.measureHint)
            MeasurementField(label = s.fGhehra, value = ghehra, onValueChange = { ghehra = it }, hint = s.measureHint)
            MeasurementField(label = s.fShalwar, value = shalwar, onValueChange = { shalwar = it }, hint = s.measureHint)
            MeasurementField(label = s.fPoncha, value = poncha, onValueChange = { poncha = it }, hint = s.measureHint)
            TextField(
                value = otherDetails,
                onValueChange = { otherDetails = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(s.fOther) },
                placeholder = { Text(s.otherHint) },
                minLines = 2,
                maxLines = 4,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkBlue),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = InkBlue,
                    unfocusedIndicatorColor = RuledBlue,
                    cursorColor = InkBlue,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = s.saveHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk,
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
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        label = { Text(label) },
        placeholder = hint?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkBlue),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = InkBlue,
            unfocusedIndicatorColor = RuledBlue,
            cursorColor = InkBlue,
        ),
    )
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PaperCream),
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
                        tint = MutedInk,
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
                textStyle = MaterialTheme.typography.titleLarge.copy(color = InkBlue),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = InkBlue,
                    unfocusedIndicatorColor = RuledBlue,
                    cursorColor = InkBlue,
                ),
            )
            Spacer(modifier = Modifier.height(20.dp))
            if (uploading) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = s.uploading, color = MutedInk)
            } else {
                Button(
                    onClick = {
                        vm.saveShopProfile(shopName.trim(), pickedUri, context) { onBack() }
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
                color = MutedInk,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
    }
}

private fun formatDate(millis: Long): String {
    if (millis == 0L) return ""
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
}
