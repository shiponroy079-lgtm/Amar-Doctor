package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBg
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBg
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCoralBg
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentPurpleBg
import com.example.ui.theme.AccentRose
import com.example.ui.theme.AccentRoseBg
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealBg
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SpecialtyInfo(
    val name: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconColor: Color,
    val bgColor: Color,
)

data class DiseaseInfo(
    val name: String,
    val specialty: String,
    val symptoms: String,
    val advice: String,
    val warning: String,
)

object BookingStatus {
    const val PENDING = "অপেক্ষমান"
    const val COMPLETED = "সম্পন্ন"
    const val CANCELLED = "বাতিল"

    val all = listOf(PENDING, COMPLETED, CANCELLED)
}

object PaymentMethod {
    const val CHAMBER = "চেম্বারে পেমেন্ট"
    const val BKASH = "বিকাশ"
    const val NAGAD = "নগদ"
    const val ROCKET = "রকেট"

    val all = listOf(CHAMBER, BKASH, NAGAD, ROCKET)

    fun requiresTransactionId(method: String): Boolean =
        method == BKASH || method == NAGAD || method == ROCKET
}

object HealthcareCatalog {
    val specialties: List<SpecialtyInfo> = listOf(
        SpecialtyInfo("মেডিসিন", "জ্বর, ডায়াবেটিস, প্রেসার", Icons.Rounded.MedicalServices, EmeraldPrimary, MintContainer),
        SpecialtyInfo("গাইনি", "মাতৃসেবা ও স্ত্রীরোগ", Icons.Rounded.PregnantWoman, AccentRose, AccentRoseBg),
        SpecialtyInfo("শিশু", "নবজাতক ও শিশু রোগ", Icons.Rounded.ChildCare, AccentBlue, AccentBlueBg),
        SpecialtyInfo("হার্ট", "হৃদরোগ ও বুক ব্যথা", Icons.Rounded.Favorite, AccentCoral, AccentCoralBg),
        SpecialtyInfo("সার্জারি", "অপারেশন ও ক্ষত চিকিৎসা", Icons.Rounded.Healing, AccentTeal, AccentTealBg),
        SpecialtyInfo("অর্থোপেডিক", "হাড়, জয়েন্ট ও কোমর ব্যথা", Icons.Rounded.AccessibilityNew, AccentAmber, AccentAmberBg),
        SpecialtyInfo("চর্ম", "ত্বক, এলার্জি ও চুল পড়া", Icons.Rounded.Spa, AccentPurple, AccentPurpleBg),
        SpecialtyInfo("চোখ", "দৃষ্টিশক্তি ও চক্ষু রোগ", Icons.Rounded.Visibility, AccentBlue, AccentBlueBg),
        SpecialtyInfo("নাক-কান-গলা", "সাইনাস, টনসিল ও শ্রবণ", Icons.Rounded.Hearing, AccentTeal, AccentTealBg),
        SpecialtyInfo("ডেন্টাল", "দাঁত ও মাড়ির চিকিৎসা", Icons.Rounded.Vaccines, EmeraldPrimary, MintContainer),
    )

    val specialtyNames: List<String> = specialties.map { it.name }

    val commonDiseases: List<DiseaseInfo> = listOf(
        DiseaseInfo(
            name = "জ্বর, সর্দি ও কাশি",
            specialty = "মেডিসিন",
            symptoms = "শরীর গরম, মাথা ব্যথা, গলা ব্যথা, নাক বন্ধ বা কাশি",
            advice = "পর্যাপ্ত বিশ্রাম নিন, কুসুম গরম পানি ও তরল খাবার বেশি খান এবং চিকিৎসকের পরামর্শ অনুযায়ী ওষুধ সেবন করুন।",
            warning = "৩ দিনের বেশি জ্বর থাকলে বা শ্বাসকষ্ট হলে দ্রুত ডাক্তার দেখান।",
        ),
        DiseaseInfo(
            name = "গ্যাস্ট্রিক ও আলসার",
            specialty = "মেডিসিন",
            symptoms = "বুক জ্বালাপোড়া, পেট ফাঁপা, টক ঢেকুর ও ক্ষুধামন্দা",
            advice = "সময়মতো খাবার খান, অতিরিক্ত তেল-ঝাল এড়িয়ে চলুন এবং খাবার পরপরই শুয়ে পড়বেন না।",
            warning = "তীব্র পেট ব্যথা বা কালো পায়খানা হলে জরুরি চিকিৎসা নিন।",
        ),
        DiseaseInfo(
            name = "ডায়াবেটিস",
            specialty = "মেডিসিন",
            symptoms = "বারবার পিপাসা, ঘন ঘন প্রস্রাব, দুর্বলতা ও ওজন কমে যাওয়া",
            advice = "নিয়মিত সুগার পরীক্ষা করুন, প্রতিদিন ৩০ মিনিট হাঁটুন এবং চিনিযুক্ত খাবার কম খান।",
            warning = "হঠাৎ মাথা ঘোরা, ঘাম বা জ্ঞান হারানোর ভাব হলে দ্রুত ব্যবস্থা নিন।",
        ),
        DiseaseInfo(
            name = "উচ্চ রক্তচাপ ও বুক ব্যথা",
            specialty = "হার্ট",
            symptoms = "ঘাড়ে ব্যথা, মাথা ঝিমঝিম, বুক ধড়ফড় ও শ্বাসকষ্ট",
            advice = "লবণ কম খান, মানসিক চাপ কমান এবং নিয়মিত রক্তচাপ মাপুন।",
            warning = "বুক চেপে ধরা ব্যথা বা বাম হাতে ব্যথা হলে তৎক্ষণাৎ জরুরি বিভাগে যান।",
        ),
        DiseaseInfo(
            name = "গর্ভাবস্থা ও প্রসূতি সেবা",
            specialty = "গাইনি",
            symptoms = "নিয়মিত চেকআপ, বমি ভাব, রক্তস্বল্পতা বা পেট ব্যথা",
            advice = "পুষ্টিকর খাবার গ্রহণ করুন, আয়রন ও ফলিক এসিড নিয়মিত খান এবং নির্ধারিত সময়ে চেকআপ করান।",
            warning = "রক্তপাত, অতিরিক্ত মাথা ব্যথা বা বাচ্চার নড়াচড়া কমে গেলে দ্রুত হাসপাতালে যান।",
        ),
        DiseaseInfo(
            name = "শিশুদের জ্বর ও কাশি",
            specialty = "শিশু",
            symptoms = "জ্বর, সর্দি, খাওয়ায় অরুচি ও ঘুমের সমস্যা",
            advice = "শিশুকে পর্যাপ্ত পানি, মায়ের দুধ বা তরল খাবার দিন এবং হালকা পোশাক পরান।",
            warning = "শিশুর শ্বাস দ্রুত হলে, খিঁচুনি হলে বা ঝিমিয়ে পড়লে জরুরি দেখান।",
        ),
        DiseaseInfo(
            name = "হাড় ও কোমর ব্যথা",
            specialty = "অর্থোপেডিক",
            symptoms = "জয়েন্ট ফুলে যাওয়া, হাঁটতে কষ্ট, পিঠ বা কোমর ব্যথা",
            advice = "ভারী জিনিস তোলা থেকে বিরত থাকুন, সঠিক ভঙ্গিতে বসুন এবং হালকা ব্যায়াম করুন।",
            warning = "আঘাতের পর ফুলে যাওয়া বা নাড়াতে না পারলে এক্স-রে করে বিশেষজ্ঞ দেখান।",
        ),
        DiseaseInfo(
            name = "চর্মরোগ ও এলার্জি",
            specialty = "চর্ম",
            symptoms = "চুলকানি, র‍্যাশ, দাদ, একজিমা বা ফোসকা পড়া",
            advice = "ত্বক পরিষ্কার ও শুষ্ক রাখুন, সুতির কাপড় পরুন এবং অজানা ক্রিম ব্যবহার করবেন না।",
            warning = "চুলকানির সাথে মুখ বা ঠোঁট ফুলে গেলে দ্রুত চিকিৎসকের শরণাপন্ন হন।",
        ),
        DiseaseInfo(
            name = "চোখের সমস্যা ও ঝাপসা দেখা",
            specialty = "চোখ",
            symptoms = "চোখ লাল হওয়া, পানি পড়া, মাথা ব্যথা বা দূরে ঝাপসা দেখা",
            advice = "মোবাইল বা স্ক্রিন ব্যবহারের সময় বিরতি নিন এবং পরিষ্কার পানি দিয়ে চোখ ধুয়ে নিন।",
            warning = "হঠাৎ দৃষ্টি কমে গেলে বা চোখে আঘাত লাগলে দ্রুত চক্ষু বিশেষজ্ঞ দেখান।",
        ),
        DiseaseInfo(
            name = "টনসিল ও কানের ব্যথা",
            specialty = "নাক-কান-গলা",
            symptoms = "গিলতে ব্যথা, গলা ফুলে যাওয়া, কান ব্যথা বা নাক বন্ধ",
            advice = "লবণ-গরম পানি দিয়ে গার্গল করুন এবং ঠান্ডা পানীয় এড়িয়ে চলুন।",
            warning = "কান থেকে পুঁজ পড়া বা ঢোক গিলতে না পারলে বিশেষজ্ঞ দেখান।",
        ),
        DiseaseInfo(
            name = "দাঁত ব্যথা ও মাড়ি ফোলা",
            specialty = "ডেন্টাল",
            symptoms = "দাঁতে শিরশির ভাব, মাড়ি থেকে রক্ত পড়া বা তীব্র ব্যথা",
            advice = "দিনে দুইবার নরম ব্রাশ দিয়ে দাঁত মাজুন এবং মিষ্টি খাবার পর কুলি করুন।",
            warning = "মুখ ফুলে গেলে বা জ্বরের সাথে দাঁত ব্যথা হলে দ্রুত ডেন্টিস্ট দেখান।",
        ),
    )

    val noakhaliUpazilas: List<String> = listOf(
        "নোয়াখালী সদর (মাইজদী)",
        "বেগমগঞ্জ (চৌমুহনী)",
        "চাটখিল",
        "কোম্পানীগঞ্জ",
        "হাতিয়া",
        "কবিরহাট",
        "সেনবাগ",
        "সোনাইমুড়ী",
        "সুবর্ণচর",
    )

    val genders: List<String> = listOf("পুরুষ", "মহিলা", "অন্যান্য")

    fun resolveImageModel(photoUrl: String, fallbackRes: Int): Any {
        return when (photoUrl.trim()) {
            SeedData.LOCAL_BANNER_DEFAULT -> R.drawable.img_health_banner
            SeedData.LOCAL_DOCTOR_MALE -> R.drawable.img_doctor_male
            SeedData.LOCAL_DOCTOR_FEMALE -> R.drawable.img_doctor_female
            "" -> fallbackRes
            else -> photoUrl.trim()
        }
    }
}

object FormatUtils {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(value: Any): String {
        val raw = value.toString()
        val out = StringBuilder(raw.length)
        for (c in raw) {
            if (c in '0'..'9') {
                out.append(bnDigits[c - '0'])
            } else {
                out.append(c)
            }
        }
        return out.toString()
    }

    fun formatTaka(amount: Int): String = "${toBengaliDigits(amount)} টাকা"

    fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun offsetDateIso(daysOffset: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, daysOffset)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun formatDateBn(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoDate) ?: return isoDate
            val out = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("bn-BD"))
            toBengaliDigits(out.format(date))
        } catch (_: Exception) {
            toBengaliDigits(isoDate)
        }
    }

    fun openDialer(context: Context, phone: String) {
        val cleaned = phone.replace("[^0-9+]".toRegex(), "")
        if (cleaned.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "ফোন ডায়ালার খোলা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun openSafeUrl(context: Context, rawUrl: String) {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "লিংকটি খোলা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "নম্বর কপি হয়েছে: $text", Toast.LENGTH_SHORT).show()
    }
}
