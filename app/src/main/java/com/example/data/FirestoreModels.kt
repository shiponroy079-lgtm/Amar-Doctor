package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class DoctorRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val degree: String = "",
    val specialty: String = "",
    val bmdcNumber: String = "",
    val hospital: String = "",
    val chamber: String = "",
    val address: String = "",
    val upazila: String = "",
    val sittingDays: String = "",
    val scheduleTime: String = "",
    val fee: Int = 0,
    val commission: Int = 0,
    val phone: String = "",
    val photoUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class HospitalRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BannerRecord(
    @DocumentId val id: String = "",
    val imageUrl: String = "",
    val title: String = "",
    val link: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SpecialtyRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val subtitle: String = "",
    val iconKey: String = "medical",
    val colorKey: String = "emerald",
    val sortOrder: Int = 0,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DiseaseRecord(
    @DocumentId val id: String = "",
    val name: String = "",
    val specialty: String = "",
    val symptoms: String = "",
    val advice: String = "",
    val warning: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PatientRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mobile: String = "",
    val nid: String = "",
    val age: Int = 0,
    val gender: String = "",
    val district: String = "নোয়াখালী",
    val upazila: String = "",
    val address: String = "",
    val purpose: String = "",
    val blocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BookingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val serialNumber: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val patientMobile: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorSpecialty: String = "",
    val hospitalName: String = "",
    val date: String = "",
    val problemDescription: String = "",
    val fee: Int = 0,
    val commission: Int = 0,
    val paymentMethod: String = "",
    val transactionId: String = "",
    val status: String = BookingStatus.PENDING,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PublicSettingsRecord(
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
    val commissionPerSerial: Int = 0,
    val chamberPaymentEnabled: Boolean = true,
    val bkashEnabled: Boolean = false,
    val bkashNumber: String = "",
    val nagadEnabled: Boolean = false,
    val nagadNumber: String = "",
    val rocketEnabled: Boolean = false,
    val rocketNumber: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
