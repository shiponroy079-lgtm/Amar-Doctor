package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

private const val DEFAULT_ADMIN_PASSWORD = "admin123"
private const val ADMIN_BOOTSTRAP_EMAIL = "shiponroy079@gmail.com"
private const val DB_UNAVAILABLE_MSG = "অনলাইন ডেটাবেস সংযুক্ত নেই। অনুগ্রহ করে ইন্টারনেট ও Firebase কনফিগারেশন পরীক্ষা করুন।"

class FirestoreRepository(private val db: FirebaseFirestore?) {

    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException(DB_UNAVAILABLE_MSG)

    // Safe numeric conversion for Firestore snapshot fields
    private fun DocumentSnapshot.intField(name: String, default: Int = 0): Int =
        (get(name) as? Number)?.toInt() ?: default

    private fun DocumentSnapshot.stringField(name: String, default: String = ""): String =
        getString(name) ?: default

    private fun DocumentSnapshot.boolField(name: String, default: Boolean = false): Boolean =
        getBoolean(name) ?: default

    private fun DocumentSnapshot.tsField(name: String): Timestamp? =
        getTimestamp(name, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

    private fun docToDoctor(doc: DocumentSnapshot): DoctorRecord = DoctorRecord(
        id = doc.id,
        name = doc.stringField("name"),
        degree = doc.stringField("degree"),
        specialty = doc.stringField("specialty"),
        bmdcNumber = doc.stringField("bmdcNumber"),
        hospital = doc.stringField("hospital"),
        chamber = doc.stringField("chamber"),
        address = doc.stringField("address"),
        upazila = doc.stringField("upazila"),
        sittingDays = doc.stringField("sittingDays"),
        scheduleTime = doc.stringField("scheduleTime"),
        fee = doc.intField("fee"),
        commission = doc.intField("commission"),
        phone = doc.stringField("phone"),
        photoUrl = doc.stringField("photoUrl"),
        active = doc.boolField("active", true),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToHospital(doc: DocumentSnapshot): HospitalRecord = HospitalRecord(
        id = doc.id,
        name = doc.stringField("name"),
        address = doc.stringField("address"),
        phone = doc.stringField("phone"),
        active = doc.boolField("active", true),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToBanner(doc: DocumentSnapshot): BannerRecord = BannerRecord(
        id = doc.id,
        imageUrl = doc.stringField("imageUrl"),
        title = doc.stringField("title"),
        link = doc.stringField("link"),
        active = doc.boolField("active", true),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToSpecialty(doc: DocumentSnapshot): SpecialtyRecord = SpecialtyRecord(
        id = doc.id,
        name = doc.stringField("name"),
        subtitle = doc.stringField("subtitle"),
        iconKey = doc.stringField("iconKey", "medical"),
        colorKey = doc.stringField("colorKey", "emerald"),
        sortOrder = doc.intField("sortOrder"),
        active = doc.boolField("active", true),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToDisease(doc: DocumentSnapshot): DiseaseRecord = DiseaseRecord(
        id = doc.id,
        name = doc.stringField("name"),
        specialty = doc.stringField("specialty"),
        symptoms = doc.stringField("symptoms"),
        advice = doc.stringField("advice"),
        warning = doc.stringField("warning"),
        active = doc.boolField("active", true),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToPatient(doc: DocumentSnapshot): PatientRecord = PatientRecord(
        id = doc.id,
        userId = doc.stringField("userId", doc.id),
        name = doc.stringField("name"),
        mobile = doc.stringField("mobile"),
        nid = doc.stringField("nid"),
        age = doc.intField("age"),
        gender = doc.stringField("gender"),
        district = doc.stringField("district", "নোয়াখালী"),
        upazila = doc.stringField("upazila"),
        address = doc.stringField("address"),
        purpose = doc.stringField("purpose"),
        blocked = doc.boolField("blocked", false),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToBooking(doc: DocumentSnapshot): BookingRecord = BookingRecord(
        id = doc.id,
        userId = doc.stringField("userId"),
        serialNumber = doc.stringField("serialNumber"),
        patientId = doc.stringField("patientId"),
        patientName = doc.stringField("patientName"),
        patientMobile = doc.stringField("patientMobile"),
        doctorId = doc.stringField("doctorId"),
        doctorName = doc.stringField("doctorName"),
        doctorSpecialty = doc.stringField("doctorSpecialty"),
        hospitalName = doc.stringField("hospitalName"),
        date = doc.stringField("date"),
        problemDescription = doc.stringField("problemDescription"),
        fee = doc.intField("fee"),
        commission = doc.intField("commission"),
        paymentMethod = doc.stringField("paymentMethod"),
        transactionId = doc.stringField("transactionId"),
        status = doc.stringField("status", BookingStatus.PENDING),
        createdAt = doc.tsField("createdAt"),
        updatedAt = doc.tsField("updatedAt"),
    )

    private fun docToPublicSettings(doc: DocumentSnapshot): PublicSettingsRecord {
        if (!doc.exists()) return PublicSettingsRecord()
        return PublicSettingsRecord(
            appName = doc.stringField("appName", "নোয়াখালী স্বাস্থ্যসেবা"),
            appLogoUrl = doc.stringField("appLogoUrl"),
            locationBadge = doc.stringField("locationBadge", "নোয়াখালী জেলা"),
            homeSubtitle = doc.stringField("homeSubtitle", "সহজে বিশেষজ্ঞ ডাক্তার খুঁজুন ও সিরিয়াল নিন"),
            searchPlaceholder = doc.stringField("searchPlaceholder", "ডাক্তার, বিভাগ বা হাসপাতাল খুঁজুন..."),
            bannerBadgeText = doc.stringField("bannerBadgeText", "অনলাইন সিরিয়াল চালু"),
            diseasesSectionTitle = doc.stringField("diseasesSectionTitle", "সাধারণ রোগের তালিকা"),
            specialtiesSectionTitle = doc.stringField("specialtiesSectionTitle", "বিশেষজ্ঞ বিভাগসমূহ"),
            hospitalsSectionTitle = doc.stringField("hospitalsSectionTitle", "নোয়াখালীর হাসপাতাল ও ক্লিনিক"),
            footerText = doc.stringField("footerText", "নোয়াখালী স্বাস্থ্যসেবা • সংস্করণ ১.০"),
            showDiseasesSection = doc.boolField("showDiseasesSection", true),
            showHospitalsSection = doc.boolField("showHospitalsSection", true),
            showCallButton = doc.boolField("showCallButton", true),
            allowPatientCancel = doc.boolField("allowPatientCancel", true),
            commissionPerSerial = doc.intField("commissionPerSerial", 0),
            chamberPaymentEnabled = doc.boolField("chamberPaymentEnabled", true),
            bkashEnabled = doc.boolField("bkashEnabled", false),
            bkashNumber = doc.stringField("bkashNumber"),
            nagadEnabled = doc.boolField("nagadEnabled", false),
            nagadNumber = doc.stringField("nagadNumber"),
            rocketEnabled = doc.boolField("rocketEnabled", false),
            rocketNumber = doc.stringField("rocketNumber"),
            updatedAt = doc.tsField("updatedAt"),
        )
    }

    // ---- Real-time Flow listeners ----

    fun observePublicSettings(): Flow<PublicSettingsRecord> = callbackFlow {
        val database = db ?: run {
            trySend(PublicSettingsRecord())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("public_settings").document("app")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.GET, "public_settings/app")
                        return@addSnapshotListener
                    }
                    if (snap != null) {
                        trySend(docToPublicSettings(snap))
                    }
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeActiveDoctors(): Flow<List<DoctorRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("doctors")
                .whereEqualTo("active", true)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "doctors")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToDoctor)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllDoctors(): Flow<List<DoctorRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("doctors")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "doctors")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToDoctor)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeActiveHospitals(): Flow<List<HospitalRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("hospitals")
                .whereEqualTo("active", true)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "hospitals")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    trySend(snap.toListSorted(::docToHospital) { it.name })
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllHospitals(): Flow<List<HospitalRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("hospitals")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "hospitals")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    trySend(snap.toListSorted(::docToHospital) { it.name })
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeActiveBanners(): Flow<List<BannerRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("banners")
                .whereEqualTo("active", true)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "banners")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToBanner)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllBanners(): Flow<List<BannerRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("banners")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "banners")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToBanner)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeActiveSpecialties(): Flow<List<SpecialtyRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("specialties")
                .whereEqualTo("active", true)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "specialties")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToSpecialty)
                        .sortedWith(compareBy({ it.sortOrder }, { it.name }))
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllSpecialties(): Flow<List<SpecialtyRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("specialties")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "specialties")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToSpecialty)
                        .sortedWith(compareBy({ it.sortOrder }, { it.name }))
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeActiveDiseases(): Flow<List<DiseaseRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("diseases")
                .whereEqualTo("active", true)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "diseases")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    trySend(snap.toListSorted(::docToDisease) { it.name })
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllDiseases(): Flow<List<DiseaseRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("diseases")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "diseases")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    trySend(snap.toListSorted(::docToDisease) { it.name })
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observePatient(uid: String): Flow<PatientRecord?> = callbackFlow {
        val database = db ?: run {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("patients").document(uid)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.GET, "patients/$uid")
                        trySend(null)
                        return@addSnapshotListener
                    }
                    if (snap != null && snap.exists()) {
                        trySend(docToPatient(snap))
                    } else {
                        trySend(null)
                    }
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllPatients(): Flow<List<PatientRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("patients")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "patients")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToPatient)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeUserBookings(uid: String): Flow<List<BookingRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("bookings")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "bookings")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToBooking)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    fun observeAllBookings(): Flow<List<BookingRecord>> = callbackFlow {
        val database = db ?: run {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }
        val reg = runCatching {
            database.collection("bookings")
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "bookings")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val list = snap?.documents.orEmpty()
                        .map(::docToBooking)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    trySend(list)
                }
        }.getOrNull()
        awaitClose { reg?.remove() }
    }

    private fun <T, R : Comparable<R>> QuerySnapshot?.toListSorted(
        mapper: (DocumentSnapshot) -> T,
        selector: (T) -> R,
    ): List<T> = this?.documents.orEmpty().map(mapper).sortedBy(selector)

    // ---- Admin role verification ----

    suspend fun isCurrentUserAdmin(): Boolean {
        val database = db ?: return false
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return false
        if (user.email == ADMIN_BOOTSTRAP_EMAIL && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = database.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun verifyAdminPassword(plain: String): Result<Boolean> = runCatching {
        val database = requireDb()
        val doc = database.collection("private_settings").document("admin").get().await()
        val storedHash = doc.getString("adminPasswordHash").orEmpty()
        val effectiveHash = storedHash.ifBlank { SecurityUtils.sha256(DEFAULT_ADMIN_PASSWORD) }
        SecurityUtils.sha256(plain) == effectiveHash
    }

    suspend fun updateAdminPassword(newPlain: String): Result<Unit> {
        return try {
            requireDb().collection("private_settings").document("admin").set(
                hashMapOf(
                    "adminPasswordHash" to SecurityUtils.sha256(newPlain),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "private_settings/admin")))
        }
    }

    // ---- Patient Registration & Profile ----

    suspend fun savePatient(
        uid: String,
        name: String,
        mobile: String,
        nid: String,
        age: Int,
        gender: String,
        district: String,
        upazila: String,
        address: String,
        purpose: String,
    ): Result<Unit> {
        return try {
            val ref = requireDb().collection("patients").document(uid)
            val existing = ref.get().await()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "name" to name.trim(),
                "mobile" to mobile.trim(),
                "nid" to nid.trim(),
                "age" to age,
                "gender" to gender.trim(),
                "district" to district.trim().ifBlank { "নোয়াখালী" },
                "upazila" to upazila.trim(),
                "address" to address.trim(),
                "purpose" to purpose.trim(),
                "blocked" to (existing.getBoolean("blocked") ?: false),
                "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "patients/$uid")))
        }
    }

    suspend fun setPatientBlocked(uid: String, blocked: Boolean): Result<Unit> {
        return try {
            requireDb().collection("patients").document(uid).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.UPDATE, "patients/$uid")))
        }
    }

    // ---- Serial Bookings ----

    suspend fun createBooking(
        uid: String,
        patient: PatientRecord,
        doctor: DoctorRecord,
        defaultCommission: Int,
        date: String,
        problemDescription: String,
        paymentMethod: String,
        transactionId: String,
    ): Result<String> {
        return try {
            val database = requireDb()
            val counterRef = database.collection("counters").document("bookings")
            val nextSerial = database.runTransaction { tx ->
                val snap = tx.get(counterRef)
                val next = if (snap.exists()) {
                    ((snap.get("lastNumber") as? Number)?.toLong() ?: 0L) + 1L
                } else {
                    1L
                }
                val data = hashMapOf<String, Any>(
                    "lastNumber" to next,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                tx.set(counterRef, data)
                next
            }.await()

            val serialNumber = "SL-${nextSerial.toString().padStart(3, '0')}"
            val effectiveCommission = if (doctor.commission > 0) doctor.commission else defaultCommission
            val bookingRef = database.collection("bookings").document()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "serialNumber" to serialNumber,
                "patientId" to uid,
                "patientName" to patient.name,
                "patientMobile" to patient.mobile,
                "doctorId" to doctor.id,
                "doctorName" to doctor.name,
                "doctorSpecialty" to doctor.specialty,
                "hospitalName" to (doctor.chamber.ifBlank { doctor.hospital }),
                "date" to date,
                "problemDescription" to problemDescription.trim(),
                "fee" to doctor.fee,
                "commission" to effectiveCommission,
                "paymentMethod" to paymentMethod,
                "transactionId" to transactionId.trim(),
                "status" to BookingStatus.PENDING,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            bookingRef.set(payload).await()
            Result.success(serialNumber)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.CREATE, "bookings")))
        }
    }

    suspend fun updateBookingStatus(bookingId: String, status: String): Result<Unit> {
        return try {
            requireDb().collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.UPDATE, "bookings/$bookingId")))
        }
    }

    suspend fun deleteBooking(bookingId: String): Result<Unit> {
        return try {
            requireDb().collection("bookings").document(bookingId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.DELETE, "bookings/$bookingId")))
        }
    }

    // ---- Doctors CRUD ----

    suspend fun saveDoctor(doctor: DoctorRecord): Result<Unit> {
        val isNew = doctor.id.isBlank()
        return try {
            val database = requireDb()
            val ref = if (isNew) database.collection("doctors").document() else database.collection("doctors").document(doctor.id)
            val existingCreatedAt = if (!isNew) {
                ref.get().await().getTimestamp("createdAt")
            } else {
                null
            }
            val payload = hashMapOf<String, Any>(
                "name" to doctor.name.trim(),
                "degree" to doctor.degree.trim(),
                "specialty" to doctor.specialty.trim(),
                "bmdcNumber" to doctor.bmdcNumber.trim(),
                "hospital" to doctor.hospital.trim(),
                "chamber" to doctor.chamber.trim(),
                "address" to doctor.address.trim(),
                "upazila" to doctor.upazila.trim(),
                "sittingDays" to doctor.sittingDays.trim(),
                "scheduleTime" to doctor.scheduleTime.trim(),
                "fee" to doctor.fee.coerceAtLeast(0),
                "commission" to doctor.commission.coerceAtLeast(0),
                "phone" to doctor.phone.trim(),
                "photoUrl" to doctor.photoUrl.trim(),
                "active" to doctor.active,
                "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "doctors/${doctor.id}")))
        }
    }

    suspend fun deleteDoctor(doctorId: String): Result<Unit> = runCatchingFirestore("doctors/$doctorId", OperationType.DELETE) {
        requireDb().collection("doctors").document(doctorId).delete().await()
    }

    // ---- Hospitals CRUD ----

    suspend fun saveHospital(hospital: HospitalRecord): Result<Unit> {
        val isNew = hospital.id.isBlank()
        return try {
            val database = requireDb()
            val ref = if (isNew) database.collection("hospitals").document() else database.collection("hospitals").document(hospital.id)
            val existingCreatedAt = if (!isNew) ref.get().await().getTimestamp("createdAt") else null
            ref.set(
                hashMapOf<String, Any>(
                    "name" to hospital.name.trim(),
                    "address" to hospital.address.trim(),
                    "phone" to hospital.phone.trim(),
                    "active" to hospital.active,
                    "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "hospitals/${hospital.id}")))
        }
    }

    suspend fun deleteHospital(id: String): Result<Unit> = runCatchingFirestore("hospitals/$id", OperationType.DELETE) {
        requireDb().collection("hospitals").document(id).delete().await()
    }

    // ---- Banners CRUD ----

    suspend fun saveBanner(banner: BannerRecord): Result<Unit> {
        val isNew = banner.id.isBlank()
        return try {
            val database = requireDb()
            val ref = if (isNew) database.collection("banners").document() else database.collection("banners").document(banner.id)
            val existingCreatedAt = if (!isNew) ref.get().await().getTimestamp("createdAt") else null
            ref.set(
                hashMapOf<String, Any>(
                    "imageUrl" to banner.imageUrl.trim(),
                    "title" to banner.title.trim(),
                    "link" to banner.link.trim(),
                    "active" to banner.active,
                    "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "banners/${banner.id}")))
        }
    }

    suspend fun deleteBanner(id: String): Result<Unit> = runCatchingFirestore("banners/$id", OperationType.DELETE) {
        requireDb().collection("banners").document(id).delete().await()
    }

    // ---- Specialties CRUD ----

    suspend fun saveSpecialty(specialty: SpecialtyRecord): Result<Unit> {
        val isNew = specialty.id.isBlank()
        return try {
            val database = requireDb()
            val ref = if (isNew) database.collection("specialties").document() else database.collection("specialties").document(specialty.id)
            val existingCreatedAt = if (!isNew) ref.get().await().getTimestamp("createdAt") else null
            ref.set(
                hashMapOf<String, Any>(
                    "name" to specialty.name.trim(),
                    "subtitle" to specialty.subtitle.trim(),
                    "iconKey" to specialty.iconKey,
                    "colorKey" to specialty.colorKey,
                    "sortOrder" to specialty.sortOrder,
                    "active" to specialty.active,
                    "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "specialties/${specialty.id}")))
        }
    }

    suspend fun deleteSpecialty(id: String): Result<Unit> = runCatchingFirestore("specialties/$id", OperationType.DELETE) {
        requireDb().collection("specialties").document(id).delete().await()
    }

    // ---- Diseases CRUD ----

    suspend fun saveDisease(disease: DiseaseRecord): Result<Unit> {
        val isNew = disease.id.isBlank()
        return try {
            val database = requireDb()
            val ref = if (isNew) database.collection("diseases").document() else database.collection("diseases").document(disease.id)
            val existingCreatedAt = if (!isNew) ref.get().await().getTimestamp("createdAt") else null
            ref.set(
                hashMapOf<String, Any>(
                    "name" to disease.name.trim(),
                    "specialty" to disease.specialty.trim(),
                    "symptoms" to disease.symptoms.trim(),
                    "advice" to disease.advice.trim(),
                    "warning" to disease.warning.trim(),
                    "active" to disease.active,
                    "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "diseases/${disease.id}")))
        }
    }

    suspend fun deleteDisease(id: String): Result<Unit> = runCatchingFirestore("diseases/$id", OperationType.DELETE) {
        requireDb().collection("diseases").document(id).delete().await()
    }

    // ---- Public Settings ----

    suspend fun savePublicSettings(settings: PublicSettingsRecord): Result<Unit> {
        return try {
            requireDb().collection("public_settings").document("app").set(
                hashMapOf<String, Any>(
                    "appName" to settings.appName.trim().ifBlank { "নোয়াখালী স্বাস্থ্যসেবা" },
                    "appLogoUrl" to settings.appLogoUrl.trim(),
                    "locationBadge" to settings.locationBadge.trim(),
                    "homeSubtitle" to settings.homeSubtitle.trim(),
                    "searchPlaceholder" to settings.searchPlaceholder.trim(),
                    "bannerBadgeText" to settings.bannerBadgeText.trim(),
                    "diseasesSectionTitle" to settings.diseasesSectionTitle.trim(),
                    "specialtiesSectionTitle" to settings.specialtiesSectionTitle.trim(),
                    "hospitalsSectionTitle" to settings.hospitalsSectionTitle.trim(),
                    "footerText" to settings.footerText.trim(),
                    "showDiseasesSection" to settings.showDiseasesSection,
                    "showHospitalsSection" to settings.showHospitalsSection,
                    "showCallButton" to settings.showCallButton,
                    "allowPatientCancel" to settings.allowPatientCancel,
                    "commissionPerSerial" to settings.commissionPerSerial.coerceAtLeast(0),
                    "chamberPaymentEnabled" to settings.chamberPaymentEnabled,
                    "bkashEnabled" to settings.bkashEnabled,
                    "bkashNumber" to settings.bkashNumber.trim(),
                    "nagadEnabled" to settings.nagadEnabled,
                    "nagadNumber" to settings.nagadNumber.trim(),
                    "rocketEnabled" to settings.rocketEnabled,
                    "rocketNumber" to settings.rocketNumber.trim(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, OperationType.WRITE, "public_settings/app")))
        }
    }

    private suspend fun runCatchingFirestore(
        path: String,
        op: OperationType,
        block: suspend () -> Unit,
    ): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(handleFirestoreError(e, op, path)))
        }
    }
}
