package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class HealthcareRepository(private val db: AppDatabase) {
    private val seedMutex = Mutex()
    private val bookingMutex = Mutex()

    val doctors: Flow<List<DoctorEntity>> = db.doctorDao().observeAll()
    val hospitals: Flow<List<HospitalEntity>> = db.hospitalDao().observeAll()
    val banners: Flow<List<BannerEntity>> = db.bannerDao().observeAll()
    val specialties: Flow<List<SpecialtyEntity>> = db.specialtyDao().observeAll()
    val diseases: Flow<List<DiseaseEntity>> = db.diseaseDao().observeAll()
    val patients: Flow<List<PatientEntity>> = db.patientDao().observeAll()
    val allBookings: Flow<List<BookingEntity>> = db.bookingDao().observeAll()
    val settings: Flow<SettingsEntity> = db.settingsDao().observeSettings()
        .map { it ?: SeedData.defaultSettings() }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activePatient: Flow<PatientEntity?> = db.settingsDao().observeSettings()
        .flatMapLatest { s ->
            val pid = s?.activePatientId
            if (pid == null) flowOf(null) else db.patientDao().observeById(pid)
        }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val myBookings: Flow<List<BookingEntity>> = db.settingsDao().observeSettings()
        .flatMapLatest { s ->
            val pid = s?.activePatientId
            if (pid == null) flowOf(emptyList()) else db.bookingDao().observeByPatient(pid)
        }

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (db.settingsDao().getSettings() == null) {
                db.settingsDao().upsert(SeedData.defaultSettings())
            }
            if (db.hospitalDao().count() == 0) {
                db.hospitalDao().insertAll(SeedData.defaultHospitals)
            }
            if (db.specialtyDao().count() == 0) {
                db.specialtyDao().insertAll(SeedData.defaultSpecialties)
            }
            if (db.diseaseDao().count() == 0) {
                db.diseaseDao().insertAll(SeedData.defaultDiseases)
            }
            if (db.doctorDao().count() == 0) {
                db.doctorDao().insertAll(SeedData.defaultDoctors)
            }
            if (db.bannerDao().count() == 0) {
                db.bannerDao().insertAll(SeedData.defaultBanners)
            }
        }
    }

    // ---- Patient actions ----

    suspend fun registerOrUpdatePatient(patient: PatientEntity): PatientEntity {
        ensureSeeded()
        val id = if (patient.id > 0) {
            val existing = db.patientDao().getById(patient.id)
            val safe = patient.copy(isBlocked = existing?.isBlocked ?: patient.isBlocked)
            db.patientDao().update(safe)
            safe.id
        } else {
            val existingByMobile = db.patientDao().getByMobile(patient.mobile.trim())
            if (existingByMobile != null) {
                val updated = patient.copy(id = existingByMobile.id, isBlocked = existingByMobile.isBlocked)
                db.patientDao().update(updated)
                updated.id
            } else {
                db.patientDao().insert(patient.copy(isBlocked = false)).toInt()
            }
        }
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        db.settingsDao().upsert(current.copy(activePatientId = id))
        return db.patientDao().getById(id) ?: patient.copy(id = id)
    }

    suspend fun logoutPatient() {
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        db.settingsDao().upsert(current.copy(activePatientId = null))
    }

    // ---- Booking actions ----

    suspend fun createBooking(
        doctor: DoctorEntity,
        patient: PatientEntity,
        date: String,
        problemDescription: String,
        paymentMethod: String,
        transactionId: String,
    ): BookingEntity? {
        return bookingMutex.withLock {
            ensureSeeded()
            val freshPatient = db.patientDao().getById(patient.id) ?: patient
            if (freshPatient.isBlocked) return@withLock null
            val settings = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
            val nextNumber = (db.bookingDao().maxId() ?: 0) + 1
            val serial = "SL-" + nextNumber.toString().padStart(3, '0')
            val chamberLabel = if (doctor.chamber.isNotBlank()) "${doctor.hospital} (${doctor.chamber})" else doctor.hospital
            val booking = BookingEntity(
                serialNumber = serial,
                patientId = freshPatient.id,
                patientName = freshPatient.name,
                patientMobile = freshPatient.mobile,
                doctorId = doctor.id,
                doctorName = doctor.name,
                doctorSpecialty = doctor.specialty,
                hospitalName = chamberLabel,
                date = date,
                problemDescription = problemDescription.trim(),
                fee = doctor.fee,
                commission = settings.commissionPerSerial,
                paymentMethod = paymentMethod,
                transactionId = transactionId.trim(),
                status = BookingStatus.PENDING,
                createdAt = System.currentTimeMillis(),
            )
            val insertedId = db.bookingDao().insert(booking).toInt()
            booking.copy(id = insertedId)
        }
    }

    suspend fun cancelBooking(bookingId: Int) {
        db.bookingDao().updateStatus(bookingId, BookingStatus.CANCELLED)
    }

    // ---- Admin actions ----

    suspend fun verifyAdminPassword(rawPassword: String): Boolean {
        ensureSeeded()
        val settings = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        return PasswordUtils.verify(rawPassword, settings.adminPasswordHash)
    }

    suspend fun saveDoctor(doctor: DoctorEntity) {
        if (doctor.id == 0) db.doctorDao().insert(doctor) else db.doctorDao().update(doctor)
    }

    suspend fun toggleDoctorActive(doctor: DoctorEntity) {
        db.doctorDao().update(doctor.copy(isActive = !doctor.isActive))
    }

    suspend fun deleteDoctor(doctor: DoctorEntity) = db.doctorDao().delete(doctor)

    suspend fun saveHospital(hospital: HospitalEntity) {
        if (hospital.id == 0) db.hospitalDao().insert(hospital) else db.hospitalDao().update(hospital)
    }

    suspend fun toggleHospitalActive(hospital: HospitalEntity) {
        db.hospitalDao().update(hospital.copy(isActive = !hospital.isActive))
    }

    suspend fun deleteHospital(hospital: HospitalEntity) = db.hospitalDao().delete(hospital)

    suspend fun saveBanner(banner: BannerEntity) {
        if (banner.id == 0) db.bannerDao().insert(banner) else db.bannerDao().update(banner)
    }

    suspend fun toggleBannerActive(banner: BannerEntity) {
        db.bannerDao().update(banner.copy(isActive = !banner.isActive))
    }

    suspend fun deleteBanner(banner: BannerEntity) = db.bannerDao().delete(banner)

    suspend fun saveSpecialty(specialty: SpecialtyEntity) {
        if (specialty.id == 0) db.specialtyDao().insert(specialty) else db.specialtyDao().update(specialty)
    }

    suspend fun toggleSpecialtyActive(specialty: SpecialtyEntity) {
        db.specialtyDao().update(specialty.copy(isActive = !specialty.isActive))
    }

    suspend fun deleteSpecialty(specialty: SpecialtyEntity) = db.specialtyDao().delete(specialty)

    suspend fun saveDisease(disease: DiseaseEntity) {
        if (disease.id == 0) db.diseaseDao().insert(disease) else db.diseaseDao().update(disease)
    }

    suspend fun toggleDiseaseActive(disease: DiseaseEntity) {
        db.diseaseDao().update(disease.copy(isActive = !disease.isActive))
    }

    suspend fun deleteDisease(disease: DiseaseEntity) = db.diseaseDao().delete(disease)

    suspend fun setPatientBlocked(patientId: Int, blocked: Boolean) {
        db.patientDao().setBlocked(patientId, blocked)
    }

    suspend fun updateBookingStatus(bookingId: Int, status: String) {
        db.bookingDao().updateStatus(bookingId, status)
    }

    suspend fun updateSettings(updated: SettingsEntity) {
        ensureSeeded()
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        db.settingsDao().upsert(
            updated.copy(
                id = 1,
                adminPasswordHash = current.adminPasswordHash,
                activePatientId = current.activePatientId,
                commissionPerSerial = updated.commissionPerSerial.coerceAtLeast(0),
            ),
        )
    }

    suspend fun changeAdminPassword(currentPassword: String, newPassword: String): Boolean {
        ensureSeeded()
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        if (!PasswordUtils.verify(currentPassword, current.adminPasswordHash)) return false
        db.settingsDao().upsert(current.copy(adminPasswordHash = PasswordUtils.hash(newPassword)))
        return true
    }
}
