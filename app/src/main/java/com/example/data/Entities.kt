package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "doctors")
data class DoctorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val degree: String,
    val specialty: String,
    val hospital: String,
    val chamber: String = "",
    val scheduleTime: String,
    val fee: Int,
    val phone: String,
    val photoUrl: String = "",
    val isActive: Boolean = true,
)

@Entity(tableName = "hospitals")
data class HospitalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val phone: String,
    val isActive: Boolean = true,
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUrl: String,
    val title: String,
    val link: String = "",
    val isActive: Boolean = true,
)

@Entity(tableName = "specialties")
data class SpecialtyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val subtitle: String = "",
    val iconKey: String = "medical",
    val colorKey: String = "emerald",
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
)

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialty: String,
    val symptoms: String,
    val advice: String,
    val warning: String,
    val isActive: Boolean = true,
)

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mobile: String,
    val nid: String,
    val age: Int,
    val gender: String,
    val district: String = "নোয়াখালী",
    val upazila: String,
    val address: String,
    val isBlocked: Boolean = false,
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serialNumber: String,
    val patientId: Int,
    val patientName: String,
    val patientMobile: String,
    val doctorId: Int,
    val doctorName: String,
    val doctorSpecialty: String,
    val hospitalName: String,
    val date: String,
    val problemDescription: String,
    val fee: Int,
    val commission: Int,
    val paymentMethod: String,
    val transactionId: String,
    val status: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val commissionPerSerial: Int = 50,
    val chamberPaymentEnabled: Boolean = true,
    val bkashEnabled: Boolean = true,
    val bkashNumber: String = "01700-112233",
    val nagadEnabled: Boolean = true,
    val nagadNumber: String = "01800-112233",
    val rocketEnabled: Boolean = true,
    val rocketNumber: String = "01900-112233",
    val appName: String = "নোয়াখালী স্বাস্থ্যসেবা",
    val appLogoUrl: String = "",
    val locationBadge: String = "নোয়াখালী জেলা",
    val homeSubtitle: String = "সহজে বিশেষজ্ঞ ডাক্তার খুঁজুন ও সিরিয়াল নিন",
    val searchPlaceholder: String = "ডাক্তার, বিভাগ বা হাসপাতাল খুঁজুন...",
    val bannerBadgeText: String = "অনলাইন সিরিয়াল চালু",
    val diseasesSectionTitle: String = "সাধারণ রোগের তালিকা",
    val specialtiesSectionTitle: String = "বিশেষজ্ঞ বিভাগসমূহ",
    val hospitalsSectionTitle: String = "নোয়াখালীর হাসপাতাল ও ক্লিনিক",
    val footerText: String = "নোয়াখালী স্বাস্থ্যসেবা • সংস্করণ ১.০",
    val showDiseasesSection: Boolean = true,
    val showHospitalsSection: Boolean = true,
    val showCallButton: Boolean = true,
    val allowPatientCancel: Boolean = true,
    val adminPasswordHash: String = "",
    val activePatientId: Int? = null,
)
