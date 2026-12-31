package com.example.ui.admin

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

enum class AdminTab(val label: String) {
    DASHBOARD("ড্যাশবোর্ড"),
    BOOKINGS("সব সিরিয়াল"),
    DOCTORS("ডাক্তার"),
    HOSPITALS("হাসপাতাল"),
    BANNERS("ব্যানার"),
    PATIENTS("রোগী"),
    SETTINGS("সেটিংস"),
}

class AdminViewModel(private val repository: HealthcareRepository) : ViewModel() {

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    val doctors: StateFlow<List<DoctorEntity>> = repository.doctors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hospitals: StateFlow<List<HospitalEntity>> = repository.hospitals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banners: StateFlow<List<BannerEntity>> = repository.banners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patients: StateFlow<List<PatientEntity>> = repository.patients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<SettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SeedData.defaultSettings())

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _currentTab = MutableStateFlow(AdminTab.DASHBOARD)
    val currentTab: StateFlow<AdminTab> = _currentTab.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun attemptLogin(password: String) {
        if (password.isBlank()) {
            _authError.value = "পাসওয়ার্ড লিখুন"
            return
        }
        viewModelScope.launch {
            val ok = repository.verifyAdminPassword(password)
            if (ok) {
                _isAuthenticated.value = true
                _authError.value = null
            } else {
                _isAuthenticated.value = false
                _authError.value = "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।"
            }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun logout() {
        _isAuthenticated.value = false
        _currentTab.value = AdminTab.DASHBOARD
    }

    fun selectTab(tab: AdminTab) {
        _currentTab.value = tab
    }

    fun clearMessage() {
        _message.value = null
    }

    fun saveDoctor(doctor: DoctorEntity) {
        viewModelScope.launch {
            repository.saveDoctor(doctor)
            _message.value = if (doctor.id == 0) "নতুন ডাক্তার যোগ করা হয়েছে" else "ডাক্তারের তথ্য আপডেট হয়েছে"
        }
    }

    fun deleteDoctor(doctor: DoctorEntity) {
        viewModelScope.launch {
            repository.deleteDoctor(doctor)
            _message.value = "ডাক্তার মুছে ফেলা হয়েছে"
        }
    }

    fun addHospital(name: String, address: String, phone: String) {
        viewModelScope.launch {
            repository.addHospital(name, address, phone)
            _message.value = "নতুন হাসপাতাল যোগ করা হয়েছে"
        }
    }

    fun deleteHospital(hospital: HospitalEntity) {
        viewModelScope.launch {
            repository.deleteHospital(hospital)
            _message.value = "হাসপাতাল মুছে ফেলা হয়েছে"
        }
    }

    fun addBanner(imageUrl: String, title: String, link: String) {
        viewModelScope.launch {
            repository.addBanner(imageUrl, title, link)
            _message.value = "নতুন ব্যানার যোগ করা হয়েছে"
        }
    }

    fun deleteBanner(banner: BannerEntity) {
        viewModelScope.launch {
            repository.deleteBanner(banner)
            _message.value = "ব্যানার মুছে ফেলা হয়েছে"
        }
    }

    fun updateBookingStatus(bookingId: Int, status: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, status)
            _message.value = "সিরিয়াল স্ট্যাটাস \"$status\" করা হয়েছে"
        }
    }

    fun updateSettings(
        commissionPerSerial: Int,
        bkashNumber: String,
        nagadNumber: String,
        rocketNumber: String,
    ) {
        viewModelScope.launch {
            repository.updateSettings(commissionPerSerial, bkashNumber, nagadNumber, rocketNumber)
            _message.value = "সেটিংস সফলভাবে সেভ হয়েছে"
        }
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.changeAdminPassword(currentPassword, newPassword)
            _message.value = if (ok) {
                "অ্যাডমিন পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে"
            } else {
                "বর্তমান পাসওয়ার্ডটি সঠিক নয়"
            }
            onResult(ok)
        }
    }

    class Factory(private val repository: HealthcareRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(repository) as T
        }
    }
}
