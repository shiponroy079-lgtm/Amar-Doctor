package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.security.MessageDigest

@Database(
    entities = [
        DoctorEntity::class,
        HospitalEntity::class,
        BannerEntity::class,
        SpecialtyEntity::class,
        DiseaseEntity::class,
        PatientEntity::class,
        BookingEntity::class,
        SettingsEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun doctorDao(): DoctorDao
    abstract fun hospitalDao(): HospitalDao
    abstract fun bannerDao(): BannerDao
    abstract fun specialtyDao(): SpecialtyDao
    abstract fun diseaseDao(): DiseaseDao
    abstract fun patientDao(): PatientDao
    abstract fun bookingDao(): BookingDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE doctors ADD COLUMN chamber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE doctors ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE hospitals ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE banners ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE patients ADD COLUMN isBlocked INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE settings ADD COLUMN chamberPaymentEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN bkashEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN nagadEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN rocketEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN appName TEXT NOT NULL DEFAULT 'নোয়াখালী স্বাস্থ্যসেবা'")
                db.execSQL("ALTER TABLE settings ADD COLUMN appLogoUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE settings ADD COLUMN locationBadge TEXT NOT NULL DEFAULT 'নোয়াখালী জেলা'")
                db.execSQL("ALTER TABLE settings ADD COLUMN homeSubtitle TEXT NOT NULL DEFAULT 'সহজে বিশেষজ্ঞ ডাক্তার খুঁজুন ও সিরিয়াল নিন'")
                db.execSQL("ALTER TABLE settings ADD COLUMN searchPlaceholder TEXT NOT NULL DEFAULT 'ডাক্তার, বিভাগ বা হাসপাতাল খুঁজুন...'")
                db.execSQL("ALTER TABLE settings ADD COLUMN bannerBadgeText TEXT NOT NULL DEFAULT 'অনলাইন সিরিয়াল চালু'")
                db.execSQL("ALTER TABLE settings ADD COLUMN diseasesSectionTitle TEXT NOT NULL DEFAULT 'সাধারণ রোগের তালিকা'")
                db.execSQL("ALTER TABLE settings ADD COLUMN specialtiesSectionTitle TEXT NOT NULL DEFAULT 'বিশেষজ্ঞ বিভাগসমূহ'")
                db.execSQL("ALTER TABLE settings ADD COLUMN hospitalsSectionTitle TEXT NOT NULL DEFAULT 'নোয়াখালীর হাসপাতাল ও ক্লিনিক'")
                db.execSQL("ALTER TABLE settings ADD COLUMN footerText TEXT NOT NULL DEFAULT 'নোয়াখালী স্বাস্থ্যসেবা • সংস্করণ ১.০'")
                db.execSQL("ALTER TABLE settings ADD COLUMN showDiseasesSection INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN showHospitalsSection INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN showCallButton INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE settings ADD COLUMN allowPatientCancel INTEGER NOT NULL DEFAULT 1")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS specialties (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        subtitle TEXT NOT NULL,
                        iconKey TEXT NOT NULL,
                        colorKey TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        sortOrder INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS diseases (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        specialty TEXT NOT NULL,
                        symptoms TEXT NOT NULL,
                        advice TEXT NOT NULL,
                        warning TEXT NOT NULL,
                        isActive INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "noakhali_health_db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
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
