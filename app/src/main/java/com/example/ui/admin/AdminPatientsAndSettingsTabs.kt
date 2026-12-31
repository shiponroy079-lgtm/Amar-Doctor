package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.BookingEntity
import com.example.data.FormatUtils
import com.example.data.PatientEntity
import com.example.data.SettingsEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HealthTextField
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer

@Composable
fun AdminPatientsTab(
    patients: List<PatientEntity>,
    bookings: List<BookingEntity>,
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
                val bookingCount = bookings.count { it.patientId == patient.id }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MintContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldPrimary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(patient.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "মোবাইল: ${FormatUtils.toBengaliDigits(patient.mobile)} • বয়স: ${FormatUtils.toBengaliDigits(patient.age)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "উপজেলা: ${patient.upazila}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MintContainer,
                        ) {
                            Text(
                                text = "${FormatUtils.toBengaliDigits(bookingCount)} সিরিয়াল",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    settings: SettingsEntity,
    onUpdateSettings: (commission: Int, bkash: String, nagad: String, rocket: String) -> Unit,
    onChangePassword: (current: String, newPass: String, onResult: (Boolean) -> Unit) -> Unit,
) {
    var commissionText by remember { mutableStateOf(settings.commissionPerSerial.toString()) }
    var bkash by remember { mutableStateOf(settings.bkashNumber) }
    var nagad by remember { mutableStateOf(settings.nagadNumber) }
    var rocket by remember { mutableStateOf(settings.rocketNumber) }

    LaunchedEffect(settings) {
        commissionText = settings.commissionPerSerial.toString()
        bkash = settings.bkashNumber
        nagad = settings.nagadNumber
        rocket = settings.rocketNumber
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
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "কমিশন ও পেমেন্ট সেটিংস",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                    )
                    HealthTextField(
                        value = commissionText,
                        onValueChange = { commissionText = it.filter { c -> c.isDigit() } },
                        label = "প্রতি সিরিয়ালে কমিশন (টাকা)",
                        placeholder = "50",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.testTag("settings_commission_input"),
                    )
                    HealthTextField(
                        value = bkash,
                        onValueChange = { bkash = it },
                        label = "বিকাশ নম্বর",
                        keyboardType = KeyboardType.Phone,
                    )
                    HealthTextField(
                        value = nagad,
                        onValueChange = { nagad = it },
                        label = "নগদ নম্বর",
                        keyboardType = KeyboardType.Phone,
                    )
                    HealthTextField(
                        value = rocket,
                        onValueChange = { rocket = it },
                        label = "রকেট নম্বর",
                        keyboardType = KeyboardType.Phone,
                    )
                    Button(
                        onClick = {
                            val comm = commissionText.toIntOrNull() ?: 50
                            onUpdateSettings(comm, bkash, nagad, rocket)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_save_button"),
                    ) {
                        Text("সেটিংস সেভ করুন")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "অ্যাডমিন পাসওয়ার্ড পরিবর্তন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                    )
                    HealthTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it; passwordError = null },
                        label = "বর্তমান পাসওয়ার্ড",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardType = KeyboardType.Password,
                    )
                    HealthTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it; passwordError = null },
                        label = "নতুন পাসওয়ার্ড (কমপক্ষে ৪ অক্ষর)",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardType = KeyboardType.Password,
                    )
                    HealthTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; passwordError = null },
                        label = "নতুন পাসওয়ার্ড নিশ্চিত করুন",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardType = KeyboardType.Password,
                    )
                    passwordError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_change_password_button"),
                    ) {
                        Text("পাসওয়ার্ড পরিবর্তন করুন")
                    }
                }
            }
        }
    }
}
