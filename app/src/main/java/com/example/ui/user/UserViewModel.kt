package com.example.ui.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BannerEntity
import com.example.data.BookingEntity
import com.example.data.DoctorEntity
import com.example.data.HealthcareRepository
import com.example.data.HospitalEntity
import com.example.data.PatientEntity
import com.example.data.SeedData
import com.example.data.SettingsEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UserTab(val label: String) {
    HOME("হোম"),
    DISEASES("রোগ"),
    DOCTORS("ডাক্তার"),
    MY_SERIALS("আমার সিরিয়াল"),
    PROFILE("প্রোফাইল"),
}

class UserViewModel(private val repository: HealthcareRepository) : ViewModel() {

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    val doctors: StateFlow<List<DoctorEntity>> = repository.doctors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hospitals: StateFlow<List<HospitalEntity>> = repository.hospitals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banners: StateFlow<List<BannerEntity>> = repository.banners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePatient: StateFlow<PatientEntity?> = repository.activePatient
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val myBookings: StateFlow<List<BookingEntity>> = repository.myBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<SettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.defaultSettings())

    private val _currentTab = MutableStateFlow(UserTab.HOME)
    val currentTab: StateFlow<UserTab> = _currentTab.asStateFlow()

    private val _doctorSearchQuery = MutableStateFlow("")
    val doctorSearchQuery: StateFlow<String> = _doctorSearchQuery.asStateFlow()

    private val _selectedSpecialty = MutableStateFlow("সব")
    val selectedSpecialty: StateFlow<String> = _selectedSpecialty.asStateFlow()

    private val _pendingDoctorForBooking = MutableStateFlow<DoctorEntity?>(null)
    val pendingDoctorForBooking: StateFlow<DoctorEntity?> = _pendingDoctorForBooking.asStateFlow()

    private val _showRegistrationSheet = MutableStateFlow(false)
    val showRegistrationSheet: StateFlow<Boolean> = _showRegistrationSheet.asStateFlow()

    private val _confirmedBooking = MutableStateFlow<BookingEntity?>(null)
    val confirmedBooking: StateFlow<BookingEntity?> = _confirmedBooking.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun selectTab(tab: UserTab) {
        _currentTab.value = tab
    }

    fun updateDoctorSearch(query: String) {
        _doctorSearchQuery.value = query
    }

    fun selectSpecialty(specialty: String) {
        _selectedSpecialty.value = specialty
    }

    fun openDoctorsWithSpecialty(specialty: String) {
        _selectedSpecialty.value = specialty
        _doctorSearchQuery.value = ""
        _currentTab.value = UserTab.DOCTORS
    }

    fun openDoctorsWithSearch(query: String) {
        _doctorSearchQuery.value = query
        _selectedSpecialty.value = "সব"
        _currentTab.value = UserTab.DOCTORS
    }

    fun startBooking(doctor: DoctorEntity) {
        _pendingDoctorForBooking.value = doctor
        if (activePatient.value == null) {
            _showRegistrationSheet.value = true
        }
    }

    fun dismissBookingSheet() {
        _pendingDoctorForBooking.value = null
    }

    fun openRegistration() {
        _showRegistrationSheet.value = true
    }

    fun dismissRegistration() {
        _showRegistrationSheet.value = false
    }

    fun dismissConfirmation() {
        _confirmedBooking.value = null
    }

    fun clearMessage() {
        _message.value = null
    }

    fun savePatient(patient: PatientEntity, onDone: (PatientEntity) -> Unit = {}) {
        viewModelScope.launch {
            val saved = repository.registerOrUpdatePatient(patient)
            _showRegistrationSheet.value = false
            _message.value = "আপনার প্রোফাইল সফলভাবে সংরক্ষণ করা হয়েছে"
            onDone(saved)
        }
    }

    fun confirmBooking(
        doctor: DoctorEntity,
        date: String,
        problemDescription: String,
        paymentMethod: String,
        transactionId: String,
    ) {
        val patient = activePatient.value ?: run {
            _showRegistrationSheet.value = true
            return
        }
        viewModelScope.launch {
            val booking = repository.createBooking(
                doctor = doctor,
                patient = patient,
                date = date,
                problemDescription = problemDescription,
                paymentMethod = paymentMethod,
                transactionId = transactionId,
            )
            _pendingDoctorForBooking.value = null
            _confirmedBooking.value = booking
        }
    }

    fun cancelBooking(bookingId: Int) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId)
            _message.value = "সিরিয়ালটি বাতিল করা হয়েছে"
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutPatient()
            _message.value = "সফলভাবে লগআউট হয়েছে"
        }
    }

    class Factory(private val repository: HealthcareRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UserViewModel(repository) as T
        }
    }
}
