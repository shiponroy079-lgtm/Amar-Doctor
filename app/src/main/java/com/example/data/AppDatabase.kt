package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.security.MessageDigest

@Database(
    entities = [
        DoctorEntity::class,
        HospitalEntity::class,
        BannerEntity::class,
        PatientEntity::class,
        BookingEntity::class,
        SettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao
    abstract fun hospitalDao(): HospitalDao
    abstract fun bannerDao(): BannerDao
    abstract fun patientDao(): PatientDao
    abstract fun bookingDao(): BookingDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "noakhali_health_db",
                ).build().also { instance = it }
            }
        }
    }
}

object PasswordUtils {
    private const val SALT = "noakhali_swasthya_seba_v1_salt"

    fun hash(rawPassword: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$SALT:$rawPassword".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(rawPassword: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return false
        return MessageDigest.isEqual(
            hash(rawPassword).toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8),
        )
    }
}
