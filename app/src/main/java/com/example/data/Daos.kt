package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DoctorDao {
    @Query("SELECT * FROM doctors ORDER BY id DESC")
    fun observeAll(): Flow<List<DoctorEntity>>

    @Query("SELECT COUNT(*) FROM doctors")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doctor: DoctorEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(doctors: List<DoctorEntity>)

    @Update
    suspend fun update(doctor: DoctorEntity)

    @Delete
    suspend fun delete(doctor: DoctorEntity)
}

@Dao
interface HospitalDao {
    @Query("SELECT * FROM hospitals ORDER BY id DESC")
    fun observeAll(): Flow<List<HospitalEntity>>

    @Query("SELECT COUNT(*) FROM hospitals")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(hospital: HospitalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(hospitals: List<HospitalEntity>)

    @Update
    suspend fun update(hospital: HospitalEntity)

    @Delete
    suspend fun delete(hospital: HospitalEntity)
}

@Dao
interface BannerDao {
    @Query("SELECT * FROM banners ORDER BY id DESC")
    fun observeAll(): Flow<List<BannerEntity>>

    @Query("SELECT COUNT(*) FROM banners")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(banner: BannerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(banners: List<BannerEntity>)

    @Update
    suspend fun update(banner: BannerEntity)

    @Delete
    suspend fun delete(banner: BannerEntity)
}

@Dao
interface SpecialtyDao {
    @Query("SELECT * FROM specialties ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<SpecialtyEntity>>

    @Query("SELECT COUNT(*) FROM specialties")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(specialty: SpecialtyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(specialties: List<SpecialtyEntity>)

    @Update
    suspend fun update(specialty: SpecialtyEntity)

    @Delete
    suspend fun delete(specialty: SpecialtyEntity)
}

@Dao
interface DiseaseDao {
    @Query("SELECT * FROM diseases ORDER BY id ASC")
    fun observeAll(): Flow<List<DiseaseEntity>>

    @Query("SELECT COUNT(*) FROM diseases")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(disease: DiseaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(diseases: List<DiseaseEntity>)

    @Update
    suspend fun update(disease: DiseaseEntity)

    @Delete
    suspend fun delete(disease: DiseaseEntity)
}

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY id DESC")
    fun observeAll(): Flow<List<PatientEntity>>

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    fun observeById(id: Int): Flow<PatientEntity?>

    @Query("SELECT * FROM patients WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PatientEntity?

    @Query("SELECT * FROM patients WHERE mobile = :mobile LIMIT 1")
    suspend fun getByMobile(mobile: String): PatientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(patient: PatientEntity): Long

    @Update
    suspend fun update(patient: PatientEntity)

    @Query("UPDATE patients SET isBlocked = :blocked WHERE id = :id")
    suspend fun setBlocked(id: Int, blocked: Boolean)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE patientId = :patientId ORDER BY createdAt DESC, id DESC")
    fun observeByPatient(patientId: Int): Flow<List<BookingEntity>>

    @Query("SELECT MAX(id) FROM bookings")
    suspend fun maxId(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(booking: BookingEntity): Long

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: SettingsEntity)
}
