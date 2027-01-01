package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.BookingRecord
import com.example.data.FormatUtils
import com.example.data.PatientRecord
import com.example.data.PublicSettingsRecord
import com.example.ui.components.ActiveBadge
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HealthTextField
import com.example.ui.components.SwitchSettingRow
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledFg

@Composable
fun AdminPatientsTab(
    patients: List<PatientRecord>,
    bookings: List<BookingRecord>,
    onToggleBlock: (PatientRecord) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (patients.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "কোনো নিবন্ধিত রোগী নেই",
                    message = "ইউজার প্যানেলে রোগী রেজিস্ট্রেশন করলে এখানে তালিকা দেখা যাবে।",
                    icon = Icons.Rounded.Groups,
                )
            }
        } else {
            items(patients, key = { it.id }) { patient ->
                val bookingCount = bookings.count { it.patientId == patient.userId.ifBlank { patient.id } }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, if (patient.blocked) StatusCancelledFg.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp).clip(CircleShape).background(MintContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldPrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(patient.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    ActiveBadge(isActive = !patient.blocked, activeText = "সক্রিয়", inactiveText = "ব্লকড")
                                }
                                Text(
                                    "মোবাইল: ${FormatUtils.toBengaliDigits(patient.mobile)} • বয়স: ${FormatUtils.toBengaliDigits(patient.age)} • ${patient.gender}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text("উপজেলা: ${patient.upazila} • NID: ${FormatUtils.toBengaliDigits(patient.nid)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("নিবন্ধনের তারিখ: ${FormatUtils.formatTimestampBn(patient.createdAt)}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            }
                        }

                        if (patient.purpose.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MintContainer.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                            ) {
                                Text(
                                    text = "উদ্দেশ্য / সমস্যা: ${patient.purpose}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldDark,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Surface(shape = RoundedCornerShape(50), color = MintContainer) {
                                Text(
                                    text = "মোট সিরিয়াল: ${FormatUtils.toBengaliDigits(bookingCount)}টি",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            OutlinedButton(
                                onClick = { onToggleBlock(patient) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (patient.blocked) EmeraldPrimary else StatusCancelledFg),
                                modifier = Modifier.height(48.dp).testTag("block_patient_${patient.id}"),
                            ) {
                                Icon(
                                    imageVector = if (patient.blocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = if (patient.blocked) EmeraldPrimary else StatusCancelledFg,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (patient.blocked) "আনব্লক করুন" else "ব্লক করুন",
                                    color = if (patient.blocked) EmeraldPrimary else StatusCancelledFg,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    settings: PublicSettingsRecord,
    onUpdateSettings: (PublicSettingsRecord) -> Unit,
    onChangePassword: (current: String, newPass: String, onResult: (Boolean) -> Unit) -> Unit,
) {
    // Payment & commission
    var commissionText by remember { mutableStateOf(settings.commissionPerSerial.toString()) }
    var chamberEnabled by remember { mutableStateOf(settings.chamberPaymentEnabled) }
    var bkashEnabled by remember { mutableStateOf(settings.bkashEnabled) }
    var bkash by remember { mutableStateOf(settings.bkashNumber) }
    var nagadEnabled by remember { mutableStateOf(settings.nagadEnabled) }
    var nagad by remember { mutableStateOf(settings.nagadNumber) }
    var rocketEnabled by remember { mutableStateOf(settings.rocketEnabled) }
    var rocket by remember { mutableStateOf(settings.rocketNumber) }

    // Branding & Home page texts
    var appName by remember { mutableStateOf(settings.appName) }
    var appLogoUrl by remember { mutableStateOf(settings.appLogoUrl) }
    var locationBadge by remember { mutableStateOf(settings.locationBadge) }
    var homeSubtitle by remember { mutableStateOf(settings.homeSubtitle) }
    var searchPlaceholder by remember { mutableStateOf(settings.searchPlaceholder) }
    var bannerBadgeText by remember { mutableStateOf(settings.bannerBadgeText) }
    var diseasesTitle by remember { mutableStateOf(settings.diseasesSectionTitle) }
    var specialtiesTitle by remember { mutableStateOf(settings.specialtiesSectionTitle) }
    var hospitalsTitle by remember { mutableStateOf(settings.hospitalsSectionTitle) }
    var footerText by remember { mutableStateOf(settings.footerText) }

    // Feature toggles
    var showDiseases by remember { mutableStateOf(settings.showDiseasesSection) }
    var showHospitals by remember { mutableStateOf(settings.showHospitalsSection) }
    var showCallBtn by remember { mutableStateOf(settings.showCallButton) }
    var allowCancel by remember { mutableStateOf(settings.allowPatientCancel) }

    LaunchedEffect(settings) {
        commissionText = settings.commissionPerSerial.toString()
        chamberEnabled = settings.chamberPaymentEnabled
        bkashEnabled = settings.bkashEnabled
        bkash = settings.bkashNumber
        nagadEnabled = settings.nagadEnabled
        nagad = settings.nagadNumber
        rocketEnabled = settings.rocketEnabled
        rocket = settings.rocketNumber
        appName = settings.appName
        appLogoUrl = settings.appLogoUrl
        locationBadge = settings.locationBadge
        homeSubtitle = settings.homeSubtitle
        searchPlaceholder = settings.searchPlaceholder
        bannerBadgeText = settings.bannerBadgeText
        diseasesTitle = settings.diseasesSectionTitle
        specialtiesTitle = settings.specialtiesSectionTitle
        hospitalsTitle = settings.hospitalsSectionTitle
        footerText = settings.footerText
        showDiseases = settings.showDiseasesSection
        showHospitals = settings.showHospitalsSection
        showCallBtn = settings.showCallButton
        allowCancel = settings.allowPatientCancel
    }

    fun saveAllSettings() {
        onUpdateSettings(
            settings.copy(
                commissionPerSerial = commissionText.toIntOrNull() ?: 50,
                chamberPaymentEnabled = chamberEnabled,
                bkashEnabled = bkashEnabled,
                bkashNumber = bkash.trim(),
                nagadEnabled = nagadEnabled,
                nagadNumber = nagad.trim(),
                rocketEnabled = rocketEnabled,
                rocketNumber = rocket.trim(),
                appName = appName.trim().ifBlank { "নোয়াখালী স্বাস্থ্যসেবা" },
                appLogoUrl = appLogoUrl.trim(),
                locationBadge = locationBadge.trim(),
                homeSubtitle = homeSubtitle.trim(),
                searchPlaceholder = searchPlaceholder.trim().ifBlank { "ডাক্তার, বিভাগ বা হাসপাতাল খুঁজুন..." },
                bannerBadgeText = bannerBadgeText.trim(),
                diseasesSectionTitle = diseasesTitle.trim().ifBlank { "সাধারণ রোগের তালিকা" },
                specialtiesSectionTitle = specialtiesTitle.trim().ifBlank { "বিশেষজ্ঞ বিভাগসমূহ" },
                hospitalsSectionTitle = hospitalsTitle.trim().ifBlank { "হাসপাতাল ও ক্লিনিক" },
                footerText = footerText.trim(),
                showDiseasesSection = showDiseases,
                showHospitalsSection = showHospitals,
                showCallButton = showCallBtn,
                allowPatientCancel = allowCancel,
            ),
        )
    }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // App Branding & Home Page Copy
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(EmeraldPrimary)) {
                            AppLogoBadge(logoUrl = appLogoUrl, appName = appName, size = 44.dp)
                        }
                        Text("অ্যাপের নাম, লোগো ও হোম লেখা", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    }
                    HealthTextField(appName, { appName = it }, "অ্যাপের নাম", modifier = Modifier.testTag("settings_app_name_input"))
                    HealthTextField(appLogoUrl, { appLogoUrl = it }, "লোগোর ছবির লিংক (ফাঁকা = ডিফল্ট আইকন)", "https://example.com/logo.png")
                    HealthTextField(locationBadge, { locationBadge = it }, "লোকেশন ব্যাজ লেখা")
                    HealthTextField(homeSubtitle, { homeSubtitle = it }, "হোম হেডার সাবটাইটেল")
                    HealthTextField(searchPlaceholder, { searchPlaceholder = it }, "সার্চ বক্সের প্লেসহোল্ডার")
                    HealthTextField(bannerBadgeText, { bannerBadgeText = it }, "ব্যানার ব্যাজ লেখা")
                    HealthTextField(diseasesTitle, { diseasesTitle = it }, "রোগের সেকশন শিরোনাম")
                    HealthTextField(specialtiesTitle, { specialtiesTitle = it }, "বিভাগের সেকশন শিরোনাম")
                    HealthTextField(hospitalsTitle, { hospitalsTitle = it }, "হাসপাতাল সেকশন শিরোনাম")
                    HealthTextField(footerText, { footerText = it }, "ফুটার লেখা")
                }
            }
        }

        // User Panel Feature Toggles
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ইউজার প্যানেল অপশন চালু / বন্ধ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    SwitchSettingRow("হোমে সাধারণ রোগের তালিকা", "বন্ধ করলে হোম থেকে লুকাবে", showDiseases, { showDiseases = it })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("হোমে হাসপাতালের তালিকা", "বন্ধ করলে হোম থেকে লুকাবে", showHospitals, { showHospitals = it })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("কল করুন বাটন", "ডাক্তার ও হাসপাতালের কল বাটন চালু/বন্ধ", showCallBtn, { showCallBtn = it })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("রোগী সিরিয়াল বাতিল করতে পারবে", "বন্ধ করলে বাতিল বাটন লুকিয়ে যাবে", allowCancel, { allowCancel = it })
                }
            }
        }

        // Commission & Payment Methods
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("কমিশন ও পেমেন্ট অপশন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    HealthTextField(
                        value = commissionText,
                        onValueChange = { commissionText = it.filter { c -> c.isDigit() } },
                        label = "প্রতি সিরিয়ালে কমিশন (টাকা)",
                        placeholder = "50",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.testTag("settings_commission_input"),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("চেম্বারে পেমেন্ট", "চালু/বন্ধ করুন", chamberEnabled, { chamberEnabled = it })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("বিকাশ পেমেন্ট", "চালু/বন্ধ করুন", bkashEnabled, { bkashEnabled = it })
                    if (bkashEnabled) {
                        HealthTextField(bkash, { bkash = it }, "বিকাশ নম্বর", keyboardType = KeyboardType.Phone)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("নগদ পেমেন্ট", "চালু/বন্ধ করুন", nagadEnabled, { nagadEnabled = it })
                    if (nagadEnabled) {
                        HealthTextField(nagad, { nagad = it }, "নগদ নম্বর", keyboardType = KeyboardType.Phone)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchSettingRow("রকেট পেমেন্ট", "চালু/বন্ধ করুন", rocketEnabled, { rocketEnabled = it })
                    if (rocketEnabled) {
                        HealthTextField(rocket, { rocket = it }, "রকেট নম্বর", keyboardType = KeyboardType.Phone)
                    }
                    Button(
                        onClick = { saveAllSettings() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_save_button"),
                    ) {
                        Text("সব সেটিংস ও লেখা সেভ করুন")
                    }
                }
            }
        }

        // Password change
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("অ্যাডমিন পাসওয়ার্ড পরিবর্তন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                    HealthTextField(currentPassword, { currentPassword = it; passwordError = null }, "বর্তমান পাসওয়ার্ড", visualTransformation = PasswordVisualTransformation(), keyboardType = KeyboardType.Password)
                    HealthTextField(newPassword, { newPassword = it; passwordError = null }, "নতুন পাসওয়ার্ড (কমপক্ষে ৪ অক্ষর)", visualTransformation = PasswordVisualTransformation(), keyboardType = KeyboardType.Password)
                    HealthTextField(confirmPassword, { confirmPassword = it; passwordError = null }, "নতুন পাসওয়ার্ড নিশ্চিত করুন", visualTransformation = PasswordVisualTransformation(), keyboardType = KeyboardType.Password)
                    passwordError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = {
                            when {
                                currentPassword.isBlank() -> passwordError = "বর্তমান পাসওয়ার্ড লিখুন"
                                newPassword.length < 4 -> passwordError = "নতুন পাসওয়ার্ড কমপক্ষে ৪ অক্ষরের হতে হবে"
                                newPassword != confirmPassword -> passwordError = "নতুন পাসওয়ার্ড দুইটি মেলেনি"
                                else -> onChangePassword(currentPassword, newPassword) { ok ->
                                    if (ok) {
                                        currentPassword = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDark),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_change_password_button"),
                    ) {
                        Text("পাসওয়ার্ড পরিবর্তন করুন")
                    }
                }
            }
        }
    }
}
