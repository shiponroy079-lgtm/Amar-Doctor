package com.example.data

object SeedData {
    const val DEFAULT_ADMIN_PASSWORD = "admin123"
    const val LOCAL_BANNER_DEFAULT = "local://img_health_banner"
    const val LOCAL_DOCTOR_MALE = "local://img_doctor_male"
    const val LOCAL_DOCTOR_FEMALE = "local://img_doctor_female"

    val defaultHospitals = listOf(
        HospitalEntity(
            name = "নোয়াখালী ২৫০ শয্যা জেনারেল হাসপাতাল",
            address = "হাসপাতাল রোড, মাইজদী কোর্ট, সদর, নোয়াখালী",
            phone = "0321-61222",
        ),
        HospitalEntity(
            name = "পপুলার ডায়াগনস্টিক সেন্টার, মাইজদী",
            address = "মেইন রোড, মাইজদী বাজার, সদর, নোয়াখালী",
            phone = "01711-223344",
        ),
        HospitalEntity(
            name = "প্রাইম হাসপাতাল ও ডায়াগনস্টিক, চৌমুহনী",
            address = "কলেজ রোড, চৌমুহনী, বেগমগঞ্জ, নোয়াখালী",
            phone = "01819-556677",
        ),
    )

    val defaultDoctors = listOf(
        DoctorEntity(
            name = "ডা. মো. কামরুল ইসলাম",
            degree = "এমবিবিএস, এফসিপিএস (মেডিসিন)",
            specialty = "মেডিসিন",
            hospital = "নোয়াখালী ২৫০ শয্যা জেনারেল হাসপাতাল",
            scheduleTime = "বিকাল ৪:০০ – রাত ৯:০০ (শুক্রবার বন্ধ)",
            fee = 600,
            phone = "01712-345601",
            photoUrl = LOCAL_DOCTOR_MALE,
        ),
        DoctorEntity(
            name = "ডা. ফারজানা ইয়াসমিন",
            degree = "এমবিবিএস, ডিজিও, এমএস (গাইনি)",
            specialty = "গাইনি",
            hospital = "পপুলার ডায়াগনস্টিক সেন্টার, মাইজদী",
            scheduleTime = "বিকাল ৫:০০ – রাত ৮:৩০ (শনি–বৃহঃ)",
            fee = 800,
            phone = "01712-345602",
            photoUrl = LOCAL_DOCTOR_FEMALE,
        ),
        DoctorEntity(
            name = "ডা. তারেক মাহমুদ চৌধুরী",
            degree = "এমবিবিএস, ডিসিএইচ, এমডি (শিশু)",
            specialty = "শিশু",
            hospital = "প্রাইম হাসপাতাল ও ডায়াগনস্টিক, চৌমুহনী",
            scheduleTime = "বিকাল ৩:৩০ – রাত ৮:০০ (প্রতিদিন)",
            fee = 500,
            phone = "01812-345603",
            photoUrl = LOCAL_DOCTOR_MALE,
        ),
        DoctorEntity(
            name = "ডা. সাইফুল আলম ভূঁইয়া",
            degree = "এমবিবিএস, এমডি (কার্ডিওলজি)",
            specialty = "হার্ট",
            hospital = "পপুলার ডায়াগনস্টিক সেন্টার, মাইজদী",
            scheduleTime = "সন্ধ্যা ৬:০০ – রাত ৯:৩০ (রবি–বৃহঃ)",
            fee = 1000,
            phone = "01715-345604",
            photoUrl = LOCAL_DOCTOR_MALE,
        ),
        DoctorEntity(
            name = "ডা. নাসরিন সুলতানা",
            degree = "এমবিবিএস, এফসিপিএস (সার্জারি)",
            specialty = "সার্জারি",
            hospital = "নোয়াখালী ২৫০ শয্যা জেনারেল হাসপাতাল",
            scheduleTime = "বিকাল ৪:৩০ – রাত ৮:০০ (শনি–বুধ)",
            fee = 700,
            phone = "01911-345605",
            photoUrl = LOCAL_DOCTOR_FEMALE,
        ),
        DoctorEntity(
            name = "ডা. রফিকুল ইসলাম মজুমদার",
            degree = "এমবিবিএস, এমএস (অর্থোপেডিক)",
            specialty = "অর্থোপেডিক",
            hospital = "প্রাইম হাসপাতাল ও ডায়াগনস্টিক, চৌমুহনী",
            scheduleTime = "বিকাল ৫:০০ – রাত ৯:০০ (শুক্রবার বন্ধ)",
            fee = 700,
            phone = "01718-345606",
            photoUrl = LOCAL_DOCTOR_MALE,
        ),
    )

    val defaultBanners = listOf(
        BannerEntity(
            imageUrl = LOCAL_BANNER_DEFAULT,
            title = "ঘরে বসেই নোয়াখালীর সেরা বিশেষজ্ঞ ডাক্তারের সিরিয়াল নিন",
            link = "",
        ),
    )

    fun defaultSettings(): SettingsEntity = SettingsEntity(
        id = 1,
        commissionPerSerial = 50,
        bkashNumber = "01700-112233",
        nagadNumber = "01800-112233",
        rocketNumber = "01900-112233",
        adminPasswordHash = PasswordUtils.hash(DEFAULT_ADMIN_PASSWORD),
        activePatientId = null,
    )
}
