package com.example.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BannerEntity
import com.example.data.BookingEntity
import com.example.data.DiseaseEntity
import com.example.data.DoctorEntity
import com.example.data.HealthcareRepository
import com.example.data.HospitalEntity
import com.example.data.PatientEntity
import com.example.data.SeedData
import com.example.data.SettingsEntity
import com.example.data.SpecialtyEntity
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
    SPECIALTIES("বিভাগ"),
    HOSPITALS("হাসপাতাল"),
    BANNERS("ব্যানার"),
    DISEASES("রোগ"),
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

    val specialties: StateFlow<List<SpecialtyEntity>> = repository.specialties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diseases: StateFlow<List<DiseaseEntity>> = repository.diseases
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
            if (repository.verifyAdminPassword(password)) {
                _isAuthenticated.value = true
                _authError.value = null
            } else {
                _isAuthenticated.value = false
                _authError.value = "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।"
            }
        }
    }

    fun clearAuthError() { _authError.value = null }
    fun logout() { _isAuthenticated.value = false; _currentTab.value = AdminTab.DASHBOARD }
    fun selectTab(tab: AdminTab) { _currentTab.value = tab }
    fun clearMessage() { _message.value = null }

    // Doctors
    fun saveDoctor(doctor: DoctorEntity) = viewModelScope.launch {
        repository.saveDoctor(doctor)
        _message.value = if (doctor.id == 0) "নতুন ডাক্তার যোগ করা হয়েছে" else "ডাক্তারের তথ্য আপডেট হয়েছে"
    }
    fun toggleDoctor(doctor: DoctorEntity) = viewModelScope.launch {
        repository.toggleDoctorActive(doctor)
        _message.value = if (!doctor.isActive) "ডাক্তার চালু করা হয়েছে" else "ডাক্তার বন্ধ করা হয়েছে"
    }
    fun deleteDoctor(doctor: DoctorEntity) = viewModelScope.launch {
        repository.deleteDoctor(doctor)
        _message.value = "ডাক্তার মুছে ফেলা হয়েছে"
    }

    // Hospitals
    fun saveHospital(hospital: HospitalEntity) = viewModelScope.launch {
        repository.saveHospital(hospital)
        _message.value = if (hospital.id == 0) "নতুন হাসপাতাল যোগ করা হয়েছে" else "হাসপাতালের তথ্য আপডেট হয়েছে"
    }
    fun toggleHospital(hospital: HospitalEntity) = viewModelScope.launch {
        repository.toggleHospitalActive(hospital)
        _message.value = if (!hospital.isActive) "হাসপাতাল চালু করা হয়েছে" else "হাসপাতাল বন্ধ করা হয়েছে"
    }
    fun deleteHospital(hospital: HospitalEntity) = viewModelScope.launch {
        repository.deleteHospital(hospital)
        _message.value = "হাসপাতাল মুছে ফেলা হয়েছে"
    }

    // Banners
    fun saveBanner(banner: BannerEntity) = viewModelScope.launch {
        repository.saveBanner(banner)
        _message.value = if (banner.id == 0) "নতুন ব্যানার যোগ করা হয়েছে" else "ব্যানার আপডেট হয়েছে"
    }
    fun toggleBanner(banner: BannerEntity) = viewModelScope.launch {
        repository.toggleBannerActive(banner)
        _message.value = if (!banner.isActive) "ব্যানার চালু করা হয়েছে" else "ব্যানার বন্ধ করা হয়েছে"
    }
    fun deleteBanner(banner: BannerEntity) = viewModelScope.launch {
        repository.deleteBanner(banner)
        _message.value = "ব্যানার মুছে ফেলা হয়েছে"
    }

    // Specialties
    fun saveSpecialty(specialty: SpecialtyEntity) = viewModelScope.launch {
        repository.saveSpecialty(specialty)
        _message.value = if (specialty.id == 0) "নতুন বিভাগ যোগ করা হয়েছে" else "বিভাগ আপডেট হয়েছে"
    }
    fun toggleSpecialty(specialty: SpecialtyEntity) = viewModelScope.launch {
        repository.toggleSpecialtyActive(specialty)
        _message.value = if (!specialty.isActive) "বিভাগ চালু করা হয়েছে" else "বিভাগ বন্ধ করা হয়েছে"
    }
    fun deleteSpecialty(specialty: SpecialtyEntity) = viewModelScope.launch {
        repository.deleteSpecialty(specialty)
        _message.value = "বিভাগ মুছে ফেলা হয়েছে"
    }

    // Diseases
    fun saveDisease(disease: DiseaseEntity) = viewModelScope.launch {
        repository.saveDisease(disease)
        _message.value = if (disease.id == 0) "নতুন রোগ যোগ করা হয়েছে" else "রোগের তথ্য আপডেট হয়েছে"
    }
    fun toggleDisease(disease: DiseaseEntity) = viewModelScope.launch {
        repository.toggleDiseaseActive(disease)
        _message.value = if (!disease.isActive) "রোগ চালু করা হয়েছে" else "রোগ বন্ধ করা হয়েছে"
    }
    fun deleteDisease(disease: DiseaseEntity) = viewModelScope.launch {
        repository.deleteDisease(disease)
        _message.value = "রোগ মুছে ফেলা হয়েছে"
    }

    // Patients
    fun togglePatientBlock(patient: PatientEntity) = viewModelScope.launch {
        val next = !patient.isBlocked
        repository.setPatientBlocked(patient.id, next)
        _message.value = if (next) "${patient.name}-কে ব্লক করা হয়েছে" else "${patient.name}-কে আনব্লক করা হয়েছে"
    }

    // Bookings
    fun updateBookingStatus(bookingId: Int, status: String) = viewModelScope.launch {
        repository.updateBookingStatus(bookingId, status)
        _message.value = "সিরিয়াল স্ট্যাটাস \"$status\" করা হয়েছে"
    }

    // Settings
    fun updateSettings(updated: SettingsEntity) = viewModelScope.launch {
        repository.updateSettings(updated)
        _message.value = "সব সেটিংস সফলভাবে সংরক্ষণ হয়েছে"
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = repository.changeAdminPassword(currentPassword, newPassword)
            _message.value = if (ok) "অ্যাডমিন পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে" else "বর্তমান পাসওয়ার্ডটি সঠিক নয়"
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
