package com.example.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BannerRecord
import com.example.data.BookingRecord
import com.example.data.DiseaseRecord
import com.example.data.DoctorRecord
import com.example.data.FirestoreRepository
import com.example.data.HospitalRecord
import com.example.data.PatientRecord
import com.example.data.PublicSettingsRecord
import com.example.data.SpecialtyRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AdminTab(val label: String) {
    DASHBOARD("ড্যাশবোর্ড"),
    BOOKINGS("সব সিরিয়াল"),
    ACCOUNTS("ডাক্তার হিসাব"),
    DOCTORS("ডাক্তার"),
    SPECIALTIES("বিভাগ"),
    HOSPITALS("হাসপাতাল"),
    BANNERS("ব্যানার"),
    DISEASES("রোগ"),
    PATIENTS("রোগী"),
    SETTINGS("সেটিংস"),
}

class AdminViewModel(private val repository: FirestoreRepository) : ViewModel() {

    val doctors: StateFlow<List<DoctorRecord>> = repository.observeAllDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hospitals: StateFlow<List<HospitalRecord>> = repository.observeAllHospitals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banners: StateFlow<List<BannerRecord>> = repository.observeAllBanners()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val specialties: StateFlow<List<SpecialtyRecord>> = repository.observeAllSpecialties()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diseases: StateFlow<List<DiseaseRecord>> = repository.observeAllDiseases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patients: StateFlow<List<PatientRecord>> = repository.observeAllPatients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<BookingRecord>> = repository.observeAllBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<PublicSettingsRecord> = repository.observePublicSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PublicSettingsRecord())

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
            val result = repository.verifyAdminPassword(password)
            result.onSuccess { ok ->
                if (ok) {
                    _isAuthenticated.value = true
                    _authError.value = null
                } else {
                    _isAuthenticated.value = false
                    _authError.value = "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।"
                }
            }.onFailure { err ->
                _isAuthenticated.value = false
                _authError.value = err.message ?: "অ্যাডমিন যাচাই করা যায়নি"
            }
        }
    }

    fun clearAuthError() { _authError.value = null }
    fun lockPanel() { _isAuthenticated.value = false; _currentTab.value = AdminTab.DASHBOARD }
    fun selectTab(tab: AdminTab) { _currentTab.value = tab }
    fun clearMessage() { _message.value = null }

    // Doctors
    fun saveDoctor(doctor: DoctorRecord) = viewModelScope.launch {
        repository.saveDoctor(doctor)
            .onSuccess {
                _message.value = if (doctor.id.isBlank()) "নতুন ডাক্তার যোগ করা হয়েছে" else "ডাক্তারের তথ্য আপডেট হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "সংরক্ষণ করা যায়নি" }
    }

    fun toggleDoctor(doctor: DoctorRecord) = viewModelScope.launch {
        repository.saveDoctor(doctor.copy(active = !doctor.active))
            .onSuccess {
                _message.value = if (!doctor.active) "ডাক্তার চালু করা হয়েছে" else "ডাক্তার বন্ধ করা হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    fun deleteDoctor(doctor: DoctorRecord) = viewModelScope.launch {
        repository.deleteDoctor(doctor.id)
            .onSuccess { _message.value = "ডাক্তার মুছে ফেলা হয়েছে" }
            .onFailure { _message.value = it.message ?: "মুছে ফেলা যায়নি" }
    }

    // Hospitals
    fun saveHospital(hospital: HospitalRecord) = viewModelScope.launch {
        repository.saveHospital(hospital)
            .onSuccess {
                _message.value = if (hospital.id.isBlank()) "নতুন হাসপাতাল যোগ করা হয়েছে" else "হাসপাতালের তথ্য আপডেট হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "সংরক্ষণ করা যায়নি" }
    }

    fun toggleHospital(hospital: HospitalRecord) = viewModelScope.launch {
        repository.saveHospital(hospital.copy(active = !hospital.active))
            .onSuccess {
                _message.value = if (!hospital.active) "হাসপাতাল চালু করা হয়েছে" else "হাসপাতাল বন্ধ করা হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    fun deleteHospital(hospital: HospitalRecord) = viewModelScope.launch {
        repository.deleteHospital(hospital.id)
            .onSuccess { _message.value = "হাসপাতাল মুছে ফেলা হয়েছে" }
            .onFailure { _message.value = it.message ?: "মুছে ফেলা যায়নি" }
    }

    // Banners
    fun saveBanner(banner: BannerRecord) = viewModelScope.launch {
        repository.saveBanner(banner)
            .onSuccess {
                _message.value = if (banner.id.isBlank()) "নতুন ব্যানার যোগ করা হয়েছে" else "ব্যানার আপডেট হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "সংরক্ষণ করা যায়নি" }
    }

    fun toggleBanner(banner: BannerRecord) = viewModelScope.launch {
        repository.saveBanner(banner.copy(active = !banner.active))
            .onSuccess {
                _message.value = if (!banner.active) "ব্যানার চালু করা হয়েছে" else "ব্যানার বন্ধ করা হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    fun deleteBanner(banner: BannerRecord) = viewModelScope.launch {
        repository.deleteBanner(banner.id)
            .onSuccess { _message.value = "ব্যানার মুছে ফেলা হয়েছে" }
            .onFailure { _message.value = it.message ?: "মুছে ফেলা যায়নি" }
    }

    // Specialties
    fun saveSpecialty(specialty: SpecialtyRecord) = viewModelScope.launch {
        repository.saveSpecialty(specialty)
            .onSuccess {
                _message.value = if (specialty.id.isBlank()) "নতুন বিভাগ যোগ করা হয়েছে" else "বিভাগ আপডেট হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "সংরক্ষণ করা যায়নি" }
    }

    fun toggleSpecialty(specialty: SpecialtyRecord) = viewModelScope.launch {
        repository.saveSpecialty(specialty.copy(active = !specialty.active))
            .onSuccess {
                _message.value = if (!specialty.active) "বিভাগ চালু করা হয়েছে" else "বিভাগ বন্ধ করা হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    fun deleteSpecialty(specialty: SpecialtyRecord) = viewModelScope.launch {
        repository.deleteSpecialty(specialty.id)
            .onSuccess { _message.value = "বিভাগ মুছে ফেলা হয়েছে" }
            .onFailure { _message.value = it.message ?: "মুছে ফেলা যায়নি" }
    }

    // Diseases
    fun saveDisease(disease: DiseaseRecord) = viewModelScope.launch {
        repository.saveDisease(disease)
            .onSuccess {
                _message.value = if (disease.id.isBlank()) "নতুন রোগ যোগ করা হয়েছে" else "রোগের তথ্য আপডেট হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "সংরক্ষণ করা যায়নি" }
    }

    fun toggleDisease(disease: DiseaseRecord) = viewModelScope.launch {
        repository.saveDisease(disease.copy(active = !disease.active))
            .onSuccess {
                _message.value = if (!disease.active) "রোগ চালু করা হয়েছে" else "রোগ বন্ধ করা হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    fun deleteDisease(disease: DiseaseRecord) = viewModelScope.launch {
        repository.deleteDisease(disease.id)
            .onSuccess { _message.value = "রোগ মুছে ফেলা হয়েছে" }
            .onFailure { _message.value = it.message ?: "মুছে ফেলা যায়নি" }
    }

    // Patients
    fun togglePatientBlock(patient: PatientRecord) = viewModelScope.launch {
        val next = !patient.blocked
        repository.setPatientBlocked(patient.userId.ifBlank { patient.id }, next)
            .onSuccess {
                _message.value = if (next) "${patient.name}-কে ব্লক করা হয়েছে" else "${patient.name}-কে আনব্লক করা হয়েছে"
            }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    // Bookings
    fun updateBookingStatus(bookingId: String, status: String) = viewModelScope.launch {
        repository.updateBookingStatus(bookingId, status)
            .onSuccess { _message.value = "সিরিয়াল স্ট্যাটাস \"$status\" করা হয়েছে" }
            .onFailure { _message.value = it.message ?: "আপডেট করা যায়নি" }
    }

    // Settings
    fun updateSettings(updated: PublicSettingsRecord) = viewModelScope.launch {
        repository.savePublicSettings(updated)
            .onSuccess { _message.value = "সব সেটিংস সফলভাবে অনলাইনে সংরক্ষণ হয়েছে" }
            .onFailure { _message.value = it.message ?: "সেটিংস সংরক্ষণ করা যায়নি" }
    }

    fun changeAdminPassword(currentPassword: String, newPassword: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val verified = repository.verifyAdminPassword(currentPassword).getOrDefault(false)
            if (!verified) {
                _message.value = "বর্তমান পাসওয়ার্ডটি সঠিক নয়"
                onResult(false)
                return@launch
            }
            repository.updateAdminPassword(newPassword)
                .onSuccess {
                    _message.value = "অ্যাডমিন পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে"
                    onResult(true)
                }
                .onFailure {
                    _message.value = it.message ?: "পাসওয়ার্ড পরিবর্তন করা যায়নি"
                    onResult(false)
                }
        }
    }

    class Factory(private val repository: FirestoreRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AdminViewModel(repository) as T
        }
    }
}
