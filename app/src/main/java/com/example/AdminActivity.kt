package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GoogleSignInGateScreen
import com.example.data.safeFirebaseAuth
import com.example.data.signInWithGoogleInteractive
import com.example.data.signOutUser
import com.example.ui.admin.AdminBannersTab
import com.example.ui.admin.AdminBookingsTab
import com.example.ui.admin.AdminDashboardTab
import com.example.ui.admin.AdminDiseasesTab
import com.example.ui.admin.AdminDoctorAccountsTab
import com.example.ui.admin.AdminDoctorsTab
import com.example.ui.admin.AdminHospitalsTab
import com.example.ui.admin.AdminLoginScreen
import com.example.ui.admin.AdminPatientsTab
import com.example.ui.admin.AdminSettingsTab
import com.example.ui.admin.AdminSpecialtiesTab
import com.example.ui.admin.AdminTab
import com.example.ui.admin.AdminViewModel
import com.example.ui.components.AppLogoBadge
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NoakhaliHealthTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )
        val app = application as NoakhaliHealthApp
        setContent {
            NoakhaliHealthTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val firebaseAuth = remember(context) { safeFirebaseAuth(context) }
                var currentUid by remember {
                    mutableStateOf(runCatching { firebaseAuth?.currentUser?.uid }.getOrNull())
                }
                var checkingAdmin by remember { mutableStateOf(false) }
                var isAdminAccount by remember { mutableStateOf(false) }
                var signInLoading by remember { mutableStateOf(false) }
                var signInError by remember {
                    mutableStateOf<String?>(
                        if (firebaseAuth == null) {
                            "অনলাইন Firebase কনফিগারেশন পাওয়া যায়নি। APK বিল্ডে app/google-services.json যুক্ত করুন।"
                        } else {
                            null
                        }
                    )
                }

                DisposableEffect(firebaseAuth) {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentUid = auth.currentUser?.uid
                    }
                    runCatching { firebaseAuth?.addAuthStateListener(listener) }
                    onDispose {
                        runCatching { firebaseAuth?.removeAuthStateListener(listener) }
                    }
                }

                LaunchedEffect(currentUid, firebaseAuth) {
                    if (firebaseAuth != null && currentUid != null) {
                        checkingAdmin = true
                        isAdminAccount = app.repository.isCurrentUserAdmin()
                        if (!isAdminAccount) {
                            val email = runCatching { firebaseAuth.currentUser?.email.orEmpty() }.getOrDefault("")
                            signInError = "এই অ্যাকাউন্টটি ($email) অ্যাডমিন হিসেবে অনুমোদিত নয়। অনুগ্রহ করে অ্যাডমিন Google অ্যাকাউন্ট দিয়ে সাইন ইন করুন।"
                        } else {
                            signInError = null
                        }
                        checkingAdmin = false
                    } else {
                        isAdminAccount = false
                    }
                }

                val uid = currentUid
                when {
                    checkingAdmin -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                        }
                    }
                    uid == null || !isAdminAccount -> {
                        GoogleSignInGateScreen(
                            title = "অ্যাডমিন প্যানেল",
                            subtitle = getString(R.string.app_name),
                            isAdminMode = true,
                            isLoading = signInLoading,
                            errorMessage = signInError,
                            onSignInClick = {
                                if (!signInLoading) {
                                    signInLoading = true
                                    signInError = null
                                    scope.launch {
                                        if (uid != null && !isAdminAccount) {
                                            signOutUser(context)
                                        }
                                        signInWithGoogleInteractive(context)
                                            .onFailure { signInError = it.message }
                                        signInLoading = false
                                    }
                                }
                            },
                            onBackClick = { finish() },
                        )
                    }
                    else -> {
                        key(uid) {
                            val vm: AdminViewModel = viewModel(
                                key = "admin_$uid",
                                factory = AdminViewModel.Factory(app.repository),
                            )
                            AdminRoot(viewModel = vm, onExitToUserApp = { finish() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRoot(
    viewModel: AdminViewModel,
    onExitToUserApp: () -> Unit,
) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    if (!isAuthenticated) {
        AdminLoginScreen(
            errorMessage = authError,
            onLoginSubmit = { viewModel.attemptLogin(it) },
            onClearError = { viewModel.clearAuthError() },
            onBackToUserApp = onExitToUserApp,
        )
        return
    }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val doctors by viewModel.doctors.collectAsStateWithLifecycle()
    val hospitals by viewModel.hospitals.collectAsStateWithLifecycle()
    val banners by viewModel.banners.collectAsStateWithLifecycle()
    val specialties by viewModel.specialties.collectAsStateWithLifecycle()
    val diseases by viewModel.diseases.collectAsStateWithLifecycle()
    val patients by viewModel.patients.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldPrimary)))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            AppLogoBadge(
                                logoUrl = settings.appLogoUrl,
                                appName = settings.appName,
                                size = 40.dp,
                            )
                            Column {
                                Text(
                                    text = "অ্যাডমিন প্যানেল",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = settings.appName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.lockPanel() },
                            modifier = Modifier.testTag("admin_logout_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "লক করুন", tint = Color.White)
                        }
                    }
                }

                Surface(color = Color.White, shadowElevation = 2.dp) {
                    PrimaryScrollableTabRow(
                        selectedTabIndex = currentTab.ordinal,
                        containerColor = Color.White,
                        contentColor = EmeraldPrimary,
                        edgePadding = 12.dp,
                        indicator = {
                            TabRowDefaults.PrimaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(currentTab.ordinal),
                                color = EmeraldPrimary,
                                height = 3.dp,
                            )
                        },
                    ) {
                        AdminTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            Tab(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                text = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (currentTab) {
                AdminTab.DASHBOARD -> AdminDashboardTab(
                    doctors = doctors,
                    hospitals = hospitals,
                    patients = patients,
                    bookings = bookings,
                    onGoToBookings = { viewModel.selectTab(AdminTab.BOOKINGS) },
                    onGoToDoctors = { viewModel.selectTab(AdminTab.DOCTORS) },
                )
                AdminTab.BOOKINGS -> AdminBookingsTab(
                    bookings = bookings,
                    onUpdateStatus = { id, status -> viewModel.updateBookingStatus(id, status) },
                )
                AdminTab.ACCOUNTS -> AdminDoctorAccountsTab(
                    doctors = doctors,
                    bookings = bookings,
                )
                AdminTab.DOCTORS -> AdminDoctorsTab(
                    doctors = doctors,
                    hospitals = hospitals,
                    specialties = specialties,
                    defaultCommission = settings.commissionPerSerial,
                    onSaveDoctor = { viewModel.saveDoctor(it) },
                    onToggleDoctor = { viewModel.toggleDoctor(it) },
                    onDeleteDoctor = { viewModel.deleteDoctor(it) },
                )
                AdminTab.SPECIALTIES -> AdminSpecialtiesTab(
                    specialties = specialties,
                    onSaveSpecialty = { viewModel.saveSpecialty(it) },
                    onToggleSpecialty = { viewModel.toggleSpecialty(it) },
                    onDeleteSpecialty = { viewModel.deleteSpecialty(it) },
                )
                AdminTab.HOSPITALS -> AdminHospitalsTab(
                    hospitals = hospitals,
                    onSaveHospital = { viewModel.saveHospital(it) },
                    onToggleHospital = { viewModel.toggleHospital(it) },
                    onDeleteHospital = { viewModel.deleteHospital(it) },
                )
                AdminTab.BANNERS -> AdminBannersTab(
                    banners = banners,
                    onSaveBanner = { viewModel.saveBanner(it) },
                    onToggleBanner = { viewModel.toggleBanner(it) },
                    onDeleteBanner = { viewModel.deleteBanner(it) },
                )
                AdminTab.DISEASES -> AdminDiseasesTab(
                    diseases = diseases,
                    specialties = specialties,
                    onSaveDisease = { viewModel.saveDisease(it) },
                    onToggleDisease = { viewModel.toggleDisease(it) },
                    onDeleteDisease = { viewModel.deleteDisease(it) },
                )
                AdminTab.PATIENTS -> AdminPatientsTab(
                    patients = patients,
                    bookings = bookings,
                    onToggleBlock = { viewModel.togglePatientBlock(it) },
                )
                AdminTab.SETTINGS -> AdminSettingsTab(
                    settings = settings,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onChangePassword = { cur, nw, cb -> viewModel.changeAdminPassword(cur, nw, cb) },
                )
            }
        }
    }
}
