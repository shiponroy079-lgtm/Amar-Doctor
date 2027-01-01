package com.example.ui.user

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
import com.example.data.BookingStatus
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

class UserViewModel(
    private val repository: FirestoreRepository,
    val uid: String,
) : ViewModel() {

    val activeDoctors: StateFlow<List<DoctorRecord>> = repository.observeActiveDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeHospitals: StateFlow<List<HospitalRecord>> = repository.observeActiveHospitals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBanners: StateFlow<List<BannerRecord>> = repository.observeActiveBanners()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSpecialties: StateFlow<List<SpecialtyRecord>> = repository.observeActiveSpecialties()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDiseases: StateFlow<List<DiseaseRecord>> = repository.observeActiveDiseases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePatient: StateFlow<PatientRecord?> = repository.observePatient(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val myBookings: StateFlow<List<BookingRecord>> = repository.observeUserBookings(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<PublicSettingsRecord> = repository.observePublicSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PublicSettingsRecord())

    private val _currentTab = MutableStateFlow(UserTab.HOME)
    val currentTab: StateFlow<UserTab> = _currentTab.asStateFlow()

    private val _doctorSearchQuery = MutableStateFlow("")
    val doctorSearchQuery: StateFlow<String> = _doctorSearchQuery.asStateFlow()

    private val _selectedSpecialty = MutableStateFlow("সব")
    val selectedSpecialty: StateFlow<String> = _selectedSpecialty.asStateFlow()

    private val _pendingDoctorForBooking = MutableStateFlow<DoctorRecord?>(null)
    val pendingDoctorForBooking: StateFlow<DoctorRecord?> = _pendingDoctorForBooking.asStateFlow()

    private val _showRegistrationSheet = MutableStateFlow(false)
    val showRegistrationSheet: StateFlow<Boolean> = _showRegistrationSheet.asStateFlow()

    private val _confirmedSerialNumber = MutableStateFlow<BookingRecord?>(null)
    val confirmedBooking: StateFlow<BookingRecord?> = _confirmedSerialNumber.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun selectTab(tab: UserTab) { _currentTab.value = tab }
    fun updateDoctorSearch(query: String) { _doctorSearchQuery.value = query }
    fun selectSpecialty(specialty: String) { _selectedSpecialty.value = specialty }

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

    fun startBooking(doctor: DoctorRecord) {
        val currentPatient = activePatient.value
        if (currentPatient != null && currentPatient.blocked) {
            _message.value = "আপনার অ্যাকাউন্টটি অ্যাডমিন কর্তৃক ব্লক করা হয়েছে। নতুন সিরিয়াল নেওয়া যাবে না।"
            return
        }
        _pendingDoctorForBooking.value = doctor
        if (currentPatient == null) {
            _showRegistrationSheet.value = true
        }
    }

    fun dismissBookingSheet() { _pendingDoctorForBooking.value = null }
    fun openRegistration() { _showRegistrationSheet.value = true }
    fun dismissRegistration() { _showRegistrationSheet.value = false }
    fun dismissConfirmation() { _confirmedSerialNumber.value = null }
    fun clearMessage() { _message.value = null }

    fun savePatient(patient: PatientRecord) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.savePatient(
                uid = uid,
                name = patient.name,
                mobile = patient.mobile,
                nid = patient.nid,
                age = patient.age,
                gender = patient.gender,
                district = patient.district,
                upazila = patient.upazila,
                address = patient.address,
                purpose = patient.purpose,
            )
            _isSubmitting.value = false
            result.onSuccess {
                _showRegistrationSheet.value = false
                _message.value = "আপনার প্রোফাইল সফলভাবে অনলাইনে সংরক্ষণ করা হয়েছে"
            }.onFailure { err ->
                _message.value = err.message ?: "তথ্য সংরক্ষণ করা যায়নি"
            }
        }
    }

    fun confirmBooking(
        doctor: DoctorRecord,
        date: String,
        problemDescription: String,
        paymentMethod: String,
        transactionId: String,
    ) {
        val patient = activePatient.value ?: run {
            _showRegistrationSheet.value = true
            return
        }
        if (patient.blocked) {
            _pendingDoctorForBooking.value = null
            _message.value = "আপনার অ্যাকাউন্টটি অ্যাডমিন কর্তৃক ব্লক করা হয়েছে।"
            return
        }
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        val defaultCommission = settings.value.commissionPerSerial
        viewModelScope.launch {
            val result = repository.createBooking(
                uid = uid,
                patient = patient,
                doctor = doctor,
                defaultCommission = defaultCommission,
                date = date,
                problemDescription = problemDescription,
                paymentMethod = paymentMethod,
                transactionId = transactionId,
            )
            _isSubmitting.value = false
            _pendingDoctorForBooking.value = null
            result.onSuccess { serialNumber ->
                _confirmedSerialNumber.value = BookingRecord(
                    userId = uid,
                    serialNumber = serialNumber,
                    patientId = uid,
                    patientName = patient.name,
                    patientMobile = patient.mobile,
                    doctorId = doctor.id,
                    doctorName = doctor.name,
                    doctorSpecialty = doctor.specialty,
                    hospitalName = doctor.chamber.ifBlank { doctor.hospital },
                    date = date,
                    problemDescription = problemDescription.trim(),
                    fee = doctor.fee,
                    commission = if (doctor.commission > 0) doctor.commission else defaultCommission,
                    paymentMethod = paymentMethod,
                    transactionId = transactionId.trim(),
                    status = BookingStatus.PENDING,
                )
            }.onFailure { err ->
                _message.value = err.message ?: "সিরিয়াল বুকিং করা যায়নি"
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        if (!settings.value.allowPatientCancel) {
            _message.value = "বর্তমানে সিরিয়াল বাতিল করার সুবিধা অ্যাডমিন কর্তৃক বন্ধ রাখা হয়েছে।"
            return
        }
        viewModelScope.launch {
            val result = repository.updateBookingStatus(bookingId, BookingStatus.CANCELLED)
            result.onSuccess {
                _message.value = "সিরিয়ালটি বাতিল করা হয়েছে"
            }.onFailure { err ->
                _message.value = err.message ?: "সিরিয়াল বাতিল করা যায়নি"
            }
        }
    }

    class Factory(
        private val repository: FirestoreRepository,
        private val uid: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return UserViewModel(repository, uid) as T
        }
    }
}
