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
            db.patientDao().update(patient)
            patient.id
        } else {
            val existingByMobile = db.patientDao().getByMobile(patient.mobile.trim())
            if (existingByMobile != null) {
                val updated = patient.copy(id = existingByMobile.id)
                db.patientDao().update(updated)
                updated.id
            } else {
                db.patientDao().insert(patient).toInt()
            }
        }
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        db.settingsDao().upsert(current.copy(activePatientId = id))
        return patient.copy(id = id)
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
    ): BookingEntity {
        return bookingMutex.withLock {
            ensureSeeded()
            val settings = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
            val nextNumber = (db.bookingDao().maxId() ?: 0) + 1
            val serial = "SL-" + nextNumber.toString().padStart(3, '0')
            val booking = BookingEntity(
                serialNumber = serial,
                patientId = patient.id,
                patientName = patient.name,
                patientMobile = patient.mobile,
                doctorId = doctor.id,
                doctorName = doctor.name,
                doctorSpecialty = doctor.specialty,
                hospitalName = doctor.hospital,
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
        if (doctor.id == 0) {
            db.doctorDao().insert(doctor)
        } else {
            db.doctorDao().update(doctor)
        }
    }

    suspend fun deleteDoctor(doctor: DoctorEntity) {
        db.doctorDao().delete(doctor)
    }

    suspend fun addHospital(name: String, address: String, phone: String) {
        db.hospitalDao().insert(
            HospitalEntity(
                name = name.trim(),
                address = address.trim(),
                phone = phone.trim(),
            ),
        )
    }

    suspend fun deleteHospital(hospital: HospitalEntity) {
        db.hospitalDao().delete(hospital)
    }

    suspend fun addBanner(imageUrl: String, title: String, link: String) {
        db.bannerDao().insert(
            BannerEntity(
                imageUrl = imageUrl.trim(),
                title = title.trim(),
                link = link.trim(),
            ),
        )
    }

    suspend fun deleteBanner(banner: BannerEntity) {
        db.bannerDao().delete(banner)
    }

    suspend fun updateBookingStatus(bookingId: Int, status: String) {
        db.bookingDao().updateStatus(bookingId, status)
    }

    suspend fun updateSettings(
        commissionPerSerial: Int,
        bkashNumber: String,
        nagadNumber: String,
        rocketNumber: String,
    ) {
        ensureSeeded()
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        db.settingsDao().upsert(
            current.copy(
                commissionPerSerial = commissionPerSerial.coerceAtLeast(0),
                bkashNumber = bkashNumber.trim(),
                nagadNumber = nagadNumber.trim(),
                rocketNumber = rocketNumber.trim(),
            ),
        )
    }

    suspend fun changeAdminPassword(currentPassword: String, newPassword: String): Boolean {
        ensureSeeded()
        val current = db.settingsDao().getSettings() ?: SeedData.defaultSettings()
        if (!PasswordUtils.verify(currentPassword, current.adminPasswordHash)) {
            return false
        }
        db.settingsDao().upsert(
            current.copy(adminPasswordHash = PasswordUtils.hash(newPassword)),
        )
        return true
    }
}
