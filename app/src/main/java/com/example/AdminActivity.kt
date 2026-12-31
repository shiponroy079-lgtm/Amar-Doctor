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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.admin.AdminBannersTab
import com.example.ui.admin.AdminBookingsTab
import com.example.ui.admin.AdminDashboardTab
import com.example.ui.admin.AdminDoctorsTab
import com.example.ui.admin.AdminHospitalsTab
import com.example.ui.admin.AdminLoginScreen
import com.example.ui.admin.AdminPatientsTab
import com.example.ui.admin.AdminSettingsTab
import com.example.ui.admin.AdminTab
import com.example.ui.admin.AdminViewModel
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NoakhaliHealthTheme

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
                val vm: AdminViewModel = viewModel(factory = AdminViewModel.Factory(app.repository))
                AdminRoot(
                    viewModel = vm,
                    onExitToUserApp = { finish() },
                )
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
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.White,
                                )
                            }
                            Column {
                                Text(
                                    text = "অ্যাডমিন প্যানেল",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "নোয়াখালী স্বাস্থ্যসেবা",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("admin_logout_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "লগআউট",
                                tint = Color.White,
                            )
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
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
                AdminTab.DOCTORS -> AdminDoctorsTab(
                    doctors = doctors,
                    hospitals = hospitals,
                    onSaveDoctor = { viewModel.saveDoctor(it) },
                    onDeleteDoctor = { viewModel.deleteDoctor(it) },
                )
                AdminTab.HOSPITALS -> AdminHospitalsTab(
                    hospitals = hospitals,
                    onAddHospital = { n, a, p -> viewModel.addHospital(n, a, p) },
                    onDeleteHospital = { viewModel.deleteHospital(it) },
                )
                AdminTab.BANNERS -> AdminBannersTab(
                    banners = banners,
                    onAddBanner = { img, t, l -> viewModel.addBanner(img, t, l) },
                    onDeleteBanner = { viewModel.deleteBanner(it) },
                )
                AdminTab.PATIENTS -> AdminPatientsTab(
                    patients = patients,
                    bookings = bookings,
                )
                AdminTab.SETTINGS -> AdminSettingsTab(
                    settings = settings,
                    onUpdateSettings = { comm, bk, ng, rk -> viewModel.updateSettings(comm, bk, ng, rk) },
                    onChangePassword = { cur, nw, cb -> viewModel.changeAdminPassword(cur, nw, cb) },
                )
            }
        }
    }
}
