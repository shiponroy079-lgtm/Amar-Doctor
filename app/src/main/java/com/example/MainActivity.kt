package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import com.example.ui.theme.NoakhaliHealthTheme
import com.example.ui.user.BookingConfirmationDialog
import com.example.ui.user.DiseasesScreen
import com.example.ui.user.DoctorsScreen
import com.example.ui.user.HomeScreen
import com.example.ui.user.MySerialsScreen
import com.example.ui.user.PatientRegistrationSheet
import com.example.ui.user.ProfileScreen
import com.example.ui.user.SerialBookingSheet
import com.example.ui.user.UserTab
import com.example.ui.user.UserViewModel

class MainActivity : ComponentActivity() {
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
                val vm: UserViewModel = viewModel(factory = UserViewModel.Factory(app.repository))
                UserAppShell(viewModel = vm)
            }
        }
    }
}

@Composable
private fun UserAppShell(viewModel: UserViewModel) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val doctors by viewModel.activeDoctors.collectAsStateWithLifecycle()
    val hospitals by viewModel.activeHospitals.collectAsStateWithLifecycle()
    val banners by viewModel.activeBanners.collectAsStateWithLifecycle()
    val specialties by viewModel.activeSpecialties.collectAsStateWithLifecycle()
    val diseases by viewModel.activeDiseases.collectAsStateWithLifecycle()
    val activePatient by viewModel.activePatient.collectAsStateWithLifecycle()
    val myBookings by viewModel.myBookings.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.doctorSearchQuery.collectAsStateWithLifecycle()
    val selectedSpecialty by viewModel.selectedSpecialty.collectAsStateWithLifecycle()
    val pendingDoctor by viewModel.pendingDoctorForBooking.collectAsStateWithLifecycle()
    val showRegistration by viewModel.showRegistrationSheet.collectAsStateWithLifecycle()
    val confirmedBooking by viewModel.confirmedBooking.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    BackHandler(enabled = currentTab != UserTab.HOME) {
        viewModel.selectTab(UserTab.HOME)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                UserTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val icon = when (tab) {
                        UserTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                        UserTab.DISEASES -> if (selected) Icons.Rounded.HealthAndSafety else Icons.Outlined.HealthAndSafety
                        UserTab.DOCTORS -> if (selected) Icons.Rounded.MedicalServices else Icons.Outlined.MedicalServices
                        UserTab.MY_SERIALS -> if (selected) Icons.Rounded.ConfirmationNumber else Icons.Outlined.ConfirmationNumber
                        UserTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            indicatorColor = MintContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            when (currentTab) {
                UserTab.HOME -> HomeScreen(
                    settings = settings,
                    doctors = doctors,
                    hospitals = hospitals,
                    banners = banners,
                    specialties = specialties,
                    diseases = diseases,
                    onSearchSubmit = { viewModel.openDoctorsWithSearch(it) },
                    onSpecialtyClick = { viewModel.openDoctorsWithSpecialty(it) },
                    onSeeAllDiseases = { viewModel.selectTab(UserTab.DISEASES) },
                    onSeeAllDoctors = { viewModel.openDoctorsWithSpecialty("সব") },
                )
                UserTab.DISEASES -> DiseasesScreen(
                    diseases = diseases,
                    onFindDoctorBySpecialty = { viewModel.openDoctorsWithSpecialty(it) },
                )
                UserTab.DOCTORS -> DoctorsScreen(
                    doctors = doctors,
                    specialties = specialties,
                    showCallButton = settings.showCallButton,
                    searchQuery = searchQuery,
                    selectedSpecialty = selectedSpecialty,
                    onSearchChange = { viewModel.updateDoctorSearch(it) },
                    onSpecialtySelect = { viewModel.selectSpecialty(it) },
                    onBookClick = { viewModel.startBooking(it) },
                )
                UserTab.MY_SERIALS -> MySerialsScreen(
                    activePatient = activePatient,
                    bookings = myBookings,
                    allowCancel = settings.allowPatientCancel,
                    onCancelBooking = { viewModel.cancelBooking(it) },
                    onGoToDoctors = { viewModel.openDoctorsWithSpecialty("সব") },
                    onOpenRegistration = { viewModel.openRegistration() },
                )
                UserTab.PROFILE -> ProfileScreen(
                    patient = activePatient,
                    settings = settings,
                    totalBookings = myBookings.size,
                    onRegisterOrEditClick = { viewModel.openRegistration() },
                    onLogoutClick = { viewModel.logout() },
                    onOpenAdminPortal = {
                        context.startActivity(Intent(context, AdminActivity::class.java))
                    },
                )
            }
        }
    }

    if (showRegistration) {
        PatientRegistrationSheet(
            existingPatient = activePatient,
            onDismiss = {
                viewModel.dismissRegistration()
                if (activePatient == null) viewModel.dismissBookingSheet()
            },
            onSave = { patient -> viewModel.savePatient(patient) },
        )
    }

    val doctorForBooking = pendingDoctor
    val patientForBooking = activePatient
    if (doctorForBooking != null && patientForBooking != null && !showRegistration && !patientForBooking.isBlocked) {
        SerialBookingSheet(
            doctor = doctorForBooking,
            patient = patientForBooking,
            settings = settings,
            onDismiss = { viewModel.dismissBookingSheet() },
            onConfirm = { date, desc, method, trxId ->
                viewModel.confirmBooking(doctorForBooking, date, desc, method, trxId)
            },
        )
    }

    confirmedBooking?.let { booking ->
        BookingConfirmationDialog(
            booking = booking,
            onViewMySerials = {
                viewModel.dismissConfirmation()
                viewModel.selectTab(UserTab.MY_SERIALS)
            },
            onDismiss = { viewModel.dismissConfirmation() },
        )
    }
}
