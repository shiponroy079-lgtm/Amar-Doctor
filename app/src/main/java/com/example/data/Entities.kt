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
    val scheduleTime: String,
    val fee: Int,
    val phone: String,
    val photoUrl: String = "",
)

@Entity(tableName = "hospitals")
data class HospitalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val phone: String,
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUrl: String,
    val title: String,
    val link: String = "",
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
    val bkashNumber: String = "01700-000000",
    val nagadNumber: String = "01800-000000",
    val rocketNumber: String = "01900-000000",
    val adminPasswordHash: String = "",
    val activePatientId: Int? = null,
)
