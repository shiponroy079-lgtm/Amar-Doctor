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
            isActive = true,
        ),
        HospitalEntity(
            name = "পপুলার ডায়াগনস্টিক সেন্টার, মাইজদী",
            address = "মেইন রোড, মাইজদী বাজার, সদর, নোয়াখালী",
            phone = "01711-223344",
            isActive = true,
        ),
        HospitalEntity(
            name = "প্রাইম হাসপাতাল ও ডায়াগনস্টিক, চৌমুহনী",
            address = "কলেজ রোড, চৌমুহনী, বেগমগঞ্জ, নোয়াখালী",
            phone = "01819-556677",
            isActive = true,
        ),
    )

    val defaultSpecialties = listOf(
        SpecialtyEntity(name = "মেডিসিন", subtitle = "জ্বর, ডায়াবেটিস, প্রেসার", iconKey = "medical", colorKey = "emerald", isActive = true, sortOrder = 1),
        SpecialtyEntity(name = "গাইনি", subtitle = "মাতৃসেবা ও স্ত্রীরোগ", iconKey = "gynecology", colorKey = "rose", isActive = true, sortOrder = 2),
        SpecialtyEntity(name = "শিশু", subtitle = "নবজাতক ও শিশু রোগ", iconKey = "child", colorKey = "blue", isActive = true, sortOrder = 3),
        SpecialtyEntity(name = "হার্ট", subtitle = "হৃদরোগ ও বুক ব্যথা", iconKey = "heart", colorKey = "coral", isActive = true, sortOrder = 4),
        SpecialtyEntity(name = "সার্জারি", subtitle = "অপারেশন ও ক্ষত চিকিৎসা", iconKey = "healing", colorKey = "teal", isActive = true, sortOrder = 5),
        SpecialtyEntity(name = "অর্থোপেডিক", subtitle = "হাড়, জয়েন্ট ও কোমর ব্যথা", iconKey = "bone", colorKey = "amber", isActive = true, sortOrder = 6),
        SpecialtyEntity(name = "চর্ম", subtitle = "ত্বক, এলার্জি ও চুল পড়া", iconKey = "skin", colorKey = "purple", isActive = true, sortOrder = 7),
        SpecialtyEntity(name = "চোখ", subtitle = "দৃষ্টিশক্তি ও চক্ষু রোগ", iconKey = "eye", colorKey = "blue", isActive = true, sortOrder = 8),
        SpecialtyEntity(name = "নাক-কান-গলা", subtitle = "সাইনাস, টনসিল ও শ্রবণ", iconKey = "ent", colorKey = "teal", isActive = true, sortOrder = 9),
        SpecialtyEntity(name = "ডেন্টাল", subtitle = "দাঁত ও মাড়ির চিকিৎসা", iconKey = "dental", colorKey = "emerald", isActive = true, sortOrder = 10),
    )

    val defaultDiseases = listOf(
        DiseaseEntity(
            name = "জ্বর, সর্দি ও কাশি",
            specialty = "মেডিসিন",
            symptoms = "শরীর গরম, মাথা ব্যথা, গলা ব্যথা, নাক বন্ধ বা কাশি",
            advice = "পর্যাপ্ত বিশ্রাম নিন, কুসুম গরম পানি ও তরল খাবার বেশি খান এবং চিকিৎসকের পরামর্শ অনুযায়ী ওষুধ সেবন করুন।",
            warning = "৩ দিনের বেশি জ্বর থাকলে বা শ্বাসকষ্ট হলে দ্রুত ডাক্তার দেখান।",
        ),
        DiseaseEntity(
            name = "গ্যাস্ট্রিক ও আলসার",
            specialty = "মেডিসিন",
            symptoms = "বুক জ্বালাপোড়া, পেট ফাঁপা, টক ঢেকুর ও ক্ষুধামন্দা",
            advice = "সময়মতো খাবার খান, অতিরিক্ত তেল-ঝাল এড়িয়ে চলুন এবং খাবার পরপরই শুয়ে পড়বেন না।",
            warning = "তীব্র পেট ব্যথা বা কালো পায়খানা হলে জরুরি চিকিৎসা নিন।",
        ),
        DiseaseEntity(
            name = "ডায়াবেটিস",
            specialty = "মেডিসিন",
            symptoms = "বারবার পিপাসা, ঘন ঘন প্রস্রাব, দুর্বলতা ও ওজন কমে যাওয়া",
            advice = "নিয়মিত সুগার পরীক্ষা করুন, প্রতিদিন ৩০ মিনিট হাঁটুন এবং চিনিযুক্ত খাবার কম খান।",
            warning = "হঠাৎ মাথা ঘোরা, ঘাম বা জ্ঞান হারানোর ভাব হলে দ্রুত ব্যবস্থা নিন।",
        ),
        DiseaseEntity(
            name = "উচ্চ রক্তচাপ ও বুক ব্যথা",
            specialty = "হার্ট",
            symptoms = "ঘাড়ে ব্যথা, মাথা ঝিমঝিম, বুক ধড়ফড় ও শ্বাসকষ্ট",
            advice = "লবণ কম খান, মানসিক চাপ কমান এবং নিয়মিত রক্তচাপ মাপুন।",
            warning = "বুক চেপে ধরা ব্যথা বা বাম হাতে ব্যথা হলে তৎক্ষণাৎ জরুরি বিভাগে যান।",
        ),
        DiseaseEntity(
            name = "গর্ভাবস্থা ও প্রসূতি সেবা",
            specialty = "গাইনি",
            symptoms = "নিয়মিত চেকআপ, বমি ভাব, রক্তস্বল্পতা বা পেট ব্যথা",
            advice = "পুষ্টিকর খাবার গ্রহণ করুন, আয়রন ও ফলিক এসিড নিয়মিত খান এবং নির্ধারিত সময়ে চেকআপ করান।",
            warning = "রক্তপাত, অতিরিক্ত মাথা ব্যথা বা বাচ্চার নড়াচড়া কমে গেলে দ্রুত হাসপাতালে যান।",
        ),
        DiseaseEntity(
            name = "শিশুদের জ্বর ও কাশি",
            specialty = "শিশু",
            symptoms = "জ্বর, সর্দি, খাওয়ায় অরুচি ও ঘুমের সমস্যা",
            advice = "শিশুকে পর্যাপ্ত পানি, মায়ের দুধ বা তরল খাবার দিন এবং হালকা পোশাক পরান।",
            warning = "শিশুর শ্বাস দ্রুত হলে, খিঁচুনি হলে বা ঝিমিয়ে পড়লে জরুরি দেখান।",
        ),
        DiseaseEntity(
            name = "হাড় ও কোমর ব্যথা",
            specialty = "অর্থোপেডিক",
            symptoms = "জয়েন্ট ফুলে যাওয়া, হাঁটতে কষ্ট, পিঠ বা কোমর ব্যথা",
            advice = "ভারী জিনিস তোলা থেকে বিরত থাকুন, সঠিক ভঙ্গিতে বসুন এবং হালকা ব্যায়াম করুন।",
            warning = "আঘাতের পর ফুলে যাওয়া বা নাড়াতে না পারলে এক্স-রে করে বিশেষজ্ঞ দেখান।",
        ),
        DiseaseEntity(
            name = "চর্মরোগ ও এলার্জি",
            specialty = "চর্ম",
            symptoms = "চুলকানি, র‍্যাশ, দাদ, একজিমা বা ফোসকা পড়া",
            advice = "ত্বক পরিষ্কার ও শুষ্ক রাখুন, সুতির কাপড় পরুন এবং অজানা ক্রিম ব্যবহার করবেন না।",
            warning = "চুলকানির সাথে মুখ বা ঠোঁট ফুলে গেলে দ্রুত চিকিৎসকের শরণাপন্ন হন।",
        ),
        DiseaseEntity(
            name = "চোখের সমস্যা ও ঝাপসা দেখা",
            specialty = "চোখ",
            symptoms = "চোখ লাল হওয়া, পানি পড়া, মাথা ব্যথা বা দূরে ঝাপসা দেখা",
            advice = "মোবাইল বা স্ক্রিন ব্যবহারের সময় বিরতি নিন এবং পরিষ্কার পানি দিয়ে চোখ ধুয়ে নিন।",
            warning = "হঠাৎ দৃষ্টি কমে গেলে বা চোখে আঘাত লাগলে দ্রুত চক্ষু বিশেষজ্ঞ দেখান।",
        ),
        DiseaseEntity(
            name = "টনসিল ও কানের ব্যথা",
            specialty = "নাক-কান-গলা",
            symptoms = "গিলতে ব্যথা, গলা ফুলে যাওয়া, কান ব্যথা বা নাক বন্ধ",
            advice = "লবণ-গরম পানি দিয়ে গার্গল করুন এবং ঠান্ডা পানীয় এড়িয়ে চলুন।",
            warning = "কান থেকে পুঁজ পড়া বা ঢোক গিলতে না পারলে বিশেষজ্ঞ দেখান।",
        ),
        DiseaseEntity(
            name = "দাঁত ব্যথা ও মাড়ি ফোলা",
            specialty = "ডেন্টাল",
            symptoms = "দাঁতে শিরশির ভাব, মাড়ি থেকে রক্ত পড়া বা তীব্র ব্যথা",
            advice = "দিনে দুইবার নরম ব্রাশ দিয়ে দাঁত মাজুন এবং মিষ্টি খাবার পর কুলি করুন।",
            warning = "মুখ ফুলে গেলে বা জ্বরের সাথে দাঁত ব্যথা হলে দ্রুত ডেন্টিস্ট দেখান।",
        ),
    )

    val defaultDoctors = listOf(
        DoctorEntity(
            name = "ডা. মো. কামরুল ইসলাম",
            degree = "এমবিবিএস, এফসিপিএস (মেডিসিন)",
            specialty = "মেডিসিন",
            hospital = "নোয়াখালী ২৫০ শয্যা জেনারেল হাসপাতাল",
            chamber = "রুম ২০৪, বহির্বিভাগ ভবন",
            scheduleTime = "বিকাল ৪:০০ – রাত ৯:০০ (শুক্রবার বন্ধ)",
            fee = 600,
            phone = "01712-345601",
            photoUrl = LOCAL_DOCTOR_MALE,
            isActive = true,
        ),
        DoctorEntity(
            name = "ডা. ফারজানা ইয়াসমিন",
            degree = "এমবিবিএস, ডিজিও, এমএস (গাইনি)",
            specialty = "গাইনি",
            hospital = "পপুলার ডায়াগনস্টিক সেন্টার, মাইজদী",
            chamber = "চেম্বার ৩০২, ৩য় তলা",
            scheduleTime = "বিকাল ৫:০০ – রাত ৮:৩০ (শনি–বৃহঃ)",
            fee = 800,
            phone = "01712-345602",
            photoUrl = LOCAL_DOCTOR_FEMALE,
            isActive = true,
        ),
        DoctorEntity(
            name = "ডা. তারেক মাহমুদ চৌধুরী",
            degree = "এমবিবিএস, ডিসিএইচ, এমডি (শিশু)",
            specialty = "শিশু",
            hospital = "প্রাইম হাসপাতাল ও ডায়াগনস্টিক, চৌমুহনী",
            chamber = "চেম্বার ১০৮, নিচতলা",
            scheduleTime = "বিকাল ৩:৩০ – রাত ৮:০০ (প্রতিদিন)",
            fee = 500,
            phone = "01812-345603",
            photoUrl = LOCAL_DOCTOR_MALE,
            isActive = true,
        ),
        DoctorEntity(
            name = "ডা. সাইফুল আলম ভূঁইয়া",
            degree = "এমবিবিএস, এমডি (কার্ডিওলজি)",
            specialty = "হার্ট",
            hospital = "পপুলার ডায়াগনস্টিক সেন্টার, মাইজদী",
            chamber = "কার্ডিয়াক ইউনিট, ৪র্থ তলা",
            scheduleTime = "সন্ধ্যা ৬:০০ – রাত ৯:৩০ (রবি–বৃহঃ)",
            fee = 1000,
            phone = "01715-345604",
            photoUrl = LOCAL_DOCTOR_MALE,
            isActive = true,
        ),
        DoctorEntity(
            name = "ডা. নাসরিন সুলতানা",
            degree = "এমবিবিএস, এফসিপিএস (সার্জারি)",
            specialty = "সার্জারি",
            hospital = "নোয়াখালী ২৫০ শয্যা জেনারেল হাসপাতাল",
            chamber = "সার্জারি চেম্বার ১১৫",
            scheduleTime = "বিকাল ৪:৩০ – রাত ৮:০০ (শনি–বুধ)",
            fee = 700,
            phone = "01911-345605",
            photoUrl = LOCAL_DOCTOR_FEMALE,
            isActive = true,
        ),
        DoctorEntity(
            name = "ডা. রফিকুল ইসলাম মজুমদার",
            degree = "এমবিবিএস, এমএস (অর্থোপেডিক)",
            specialty = "অর্থোপেডিক",
            hospital = "প্রাইম হাসপাতাল ও ডায়াগনস্টিক, চৌমুহনী",
            chamber = "চেম্বার ২০৫, ২য় তলা",
            scheduleTime = "বিকাল ৫:০০ – রাত ৯:০০ (শুক্রবার বন্ধ)",
            fee = 700,
            phone = "01718-345606",
            photoUrl = LOCAL_DOCTOR_MALE,
            isActive = true,
        ),
    )

    val defaultBanners = listOf(
        BannerEntity(
            imageUrl = LOCAL_BANNER_DEFAULT,
            title = "ঘরে বসেই নোয়াখালীর সেরা বিশেষজ্ঞ ডাক্তারের সিরিয়াল নিন",
            link = "",
            isActive = true,
        ),
    )

    fun defaultSettings(): SettingsEntity = SettingsEntity(
        id = 1,
        commissionPerSerial = 50,
        chamberPaymentEnabled = true,
        bkashEnabled = true,
        bkashNumber = "01700-112233",
        nagadEnabled = true,
        nagadNumber = "01800-112233",
        rocketEnabled = true,
        rocketNumber = "01900-112233",
        appName = "নোয়াখালী স্বাস্থ্যসেবা",
        appLogoUrl = "",
        locationBadge = "নোয়াখালী জেলা",
        homeSubtitle = "সহজে বিশেষজ্ঞ ডাক্তার খুঁজুন ও সিরিয়াল নিন",
        searchPlaceholder = "ডাক্তার, বিভাগ বা হাসপাতাল খুঁজুন...",
        bannerBadgeText = "অনলাইন সিরিয়াল চালু",
        diseasesSectionTitle = "সাধারণ রোগের তালিকা",
        specialtiesSectionTitle = "বিশেষজ্ঞ বিভাগসমূহ",
        hospitalsSectionTitle = "নোয়াখালীর হাসপাতাল ও ক্লিনিক",
        footerText = "নোয়াখালী স্বাস্থ্যসেবা • সংস্করণ ১.০",
        showDiseasesSection = true,
        showHospitalsSection = true,
        showCallButton = true,
        allowPatientCancel = true,
        adminPasswordHash = PasswordUtils.hash(DEFAULT_ADMIN_PASSWORD),
        activePatientId = null,
    )
}
