package com.example.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PregnantWoman
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.google.firebase.Timestamp
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class IconOption(val key: String, val label: String, val icon: ImageVector)
data class ColorOption(val key: String, val label: String, val fg: Color, val bg: Color)

object BookingStatus {
    const val PENDING = "আবেদন এসেছে"
    const val CONFIRMED = "কনফার্ম"
    const val COMPLETED = "সম্পন্ন"
    const val CANCELLED = "বাতিল"

    val all = listOf(PENDING, CONFIRMED, CANCELLED, COMPLETED)
}

object PaymentMethod {
    const val CHAMBER = "চেম্বারে পেমেন্ট"
    const val BKASH = "বিকাশ"
    const val NAGAD = "নগদ"
    const val ROCKET = "রকেট"

    val all = listOf(CHAMBER, BKASH, NAGAD, ROCKET)

    fun enabledFrom(settings: PublicSettingsRecord): List<String> = buildList {
        if (settings.chamberPaymentEnabled) add(CHAMBER)
        if (settings.bkashEnabled) add(BKASH)
        if (settings.nagadEnabled) add(NAGAD)
        if (settings.rocketEnabled) add(ROCKET)
    }

    fun requiresTransactionId(method: String): Boolean =
        method == BKASH || method == NAGAD || method == ROCKET
}

object HealthcareCatalog {
    val iconOptions: List<IconOption> = listOf(
        IconOption("medical", "মেডিসিন", Icons.Rounded.MedicalServices),
        IconOption("gynecology", "গাইনি", Icons.Rounded.PregnantWoman),
        IconOption("child", "শিশু", Icons.Rounded.ChildCare),
        IconOption("heart", "হার্ট", Icons.Rounded.Favorite),
        IconOption("healing", "সার্জারি", Icons.Rounded.Healing),
        IconOption("bone", "অর্থোপেডিক", Icons.Rounded.AccessibilityNew),
        IconOption("skin", "চর্ম", Icons.Rounded.Spa),
        IconOption("eye", "চোখ", Icons.Rounded.Visibility),
        IconOption("ent", "নাক-কান-গলা", Icons.Rounded.Hearing),
        IconOption("dental", "ডেন্টাল", Icons.Rounded.Vaccines),
        IconOption("hospital", "হাসপাতাল", Icons.Rounded.LocalHospital),
        IconOption("medicine", "ওষুধ", Icons.Rounded.Medication),
        IconOption("mental", "মানসিক", Icons.Rounded.Psychology),
        IconOption("blood", "রক্ত", Icons.Rounded.Bloodtype),
        IconOption("safety", "স্বাস্থ্য", Icons.Rounded.HealthAndSafety),
    )

    val colorOptions: List<ColorOption> = listOf(
        ColorOption("emerald", "সবুজ", EmeraldPrimary, MintContainer),
        ColorOption("teal", "টিল", AccentTeal, AccentTealBg),
        ColorOption("blue", "নীল", AccentBlue, AccentBlueBg),
        ColorOption("rose", "গোলাপি", AccentRose, AccentRoseBg),
        ColorOption("coral", "লাল", AccentCoral, AccentCoralBg),
        ColorOption("amber", "কমলা", AccentAmber, AccentAmberBg),
        ColorOption("purple", "বেগুনি", AccentPurple, AccentPurpleBg),
    )

    fun resolveIcon(iconKey: String): ImageVector =
        iconOptions.firstOrNull { it.key == iconKey }?.icon ?: Icons.Rounded.MedicalServices

    fun resolveColors(colorKey: String): Pair<Color, Color> {
        val match = colorOptions.firstOrNull { it.key == colorKey }
        return if (match != null) match.fg to match.bg else EmeraldPrimary to MintContainer
    }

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

    val defaultSpecialtyNames: List<String> = listOf(
        "মেডিসিন",
        "গাইনি ও প্রসূতি",
        "শিশু রোগ",
        "হৃদরোগ",
        "অর্থোপেডিক",
        "সার্জারি",
        "চর্ম ও যৌন",
        "চক্ষু",
        "নাক-কান-গলা",
        "ডেন্টাল",
    )

    fun doctorInitial(name: String): String {
        val cleaned = name.trim()
            .removePrefix("ডা.")
            .removePrefix("ডাঃ")
            .removePrefix("প্রফেসর")
            .removePrefix("অধ্যাপক")
            .removePrefix("Dr.")
            .trim()
        return if (cleaned.isNotEmpty()) cleaned.take(1) else "ডা"
    }

    fun avatarPalette(name: String): Pair<Color, Color> {
        val index = (name.hashCode().let { if (it < 0) -it else it }) % colorOptions.size
        val opt = colorOptions[index]
        return opt.fg to opt.bg
    }
}

object SecurityUtils {
    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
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

    fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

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

    fun formatTimestampBn(timestamp: Timestamp?): String {
        if (timestamp == null) return "এখনই"
        return try {
            val out = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.forLanguageTag("bn-BD"))
            toBengaliDigits(out.format(timestamp.toDate()))
        } catch (_: Exception) {
            val out = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            toBengaliDigits(out.format(timestamp.toDate()))
        }
    }

    fun formatTimestampDateOnlyBn(timestamp: Timestamp?): String {
        if (timestamp == null) return "আজ"
        return try {
            val out = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("bn-BD"))
            toBengaliDigits(out.format(timestamp.toDate()))
        } catch (_: Exception) {
            "আজ"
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
