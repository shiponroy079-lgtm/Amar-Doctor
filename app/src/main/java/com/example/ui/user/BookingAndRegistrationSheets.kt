package com.example.ui.user

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BookingRecord
import com.example.data.DoctorRecord
import com.example.data.FormatUtils
import com.example.data.HealthcareCatalog
import com.example.data.PatientRecord
import com.example.data.PaymentMethod
import com.example.data.PublicSettingsRecord
import com.example.ui.components.DoctorAvatar
import com.example.ui.components.HealthDropdownField
import com.example.ui.components.HealthTextField
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledFg
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientRegistrationSheet(
    existingPatient: PatientRecord?,
    onDismiss: () -> Unit,
    onSave: (PatientRecord) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingPatient?.name ?: "") }
    var mobile by remember { mutableStateOf(existingPatient?.mobile ?: "") }
    var nid by remember { mutableStateOf(existingPatient?.nid ?: "") }
    var ageText by remember { mutableStateOf(existingPatient?.age?.takeIf { it > 0 }?.toString() ?: "") }
    var gender by remember { mutableStateOf(existingPatient?.gender?.ifBlank { "পুরুষ" } ?: "পুরুষ") }
    var district by remember { mutableStateOf(existingPatient?.district?.ifBlank { "নোয়াখালী" } ?: "নোয়াখালী") }
    var upazila by remember { mutableStateOf(existingPatient?.upazila?.ifBlank { HealthcareCatalog.noakhaliUpazilas.first() } ?: HealthcareCatalog.noakhaliUpazilas.first()) }
    var address by remember { mutableStateOf(existingPatient?.address ?: "") }
    var purpose by remember { mutableStateOf(existingPatient?.purpose ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (existingPatient == null) "রোগী রেজিস্ট্রেশন" else "প্রোফাইল তথ্য এডিট",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark,
            )
            Text(
                text = "সিরিয়াল বুকিংয়ের জন্য নিচের তথ্যগুলো সঠিকভাবে পূরণ করুন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            HealthTextField(name, { name = it; errorMsg = null }, "রোগীর পূর্ণ নাম *", "যেমন: মো. আব্দুর রহমান", modifier = Modifier.testTag("reg_name_input"))
            HealthTextField(mobile, { mobile = it; errorMsg = null }, "মোবাইল নম্বর *", "017XXXXXXXX", keyboardType = KeyboardType.Phone, modifier = Modifier.testTag("reg_mobile_input"))
            HealthTextField(nid, { nid = it; errorMsg = null }, "NID / জন্মনিবন্ধন নম্বর *", "১০ বা ১৭ সংখ্যার নম্বর", keyboardType = KeyboardType.Number, modifier = Modifier.testTag("reg_nid_input"))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HealthTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { c -> c.isDigit() }; errorMsg = null },
                    label = "বয়স *",
                    placeholder = "৩০",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f).testTag("reg_age_input"),
                )
                HealthDropdownField(
                    label = "লিঙ্গ",
                    selected = gender,
                    options = HealthcareCatalog.genders,
                    onSelected = { gender = it },
                    modifier = Modifier.weight(1f),
                )
            }
            HealthTextField(district, { district = it }, "জেলা", "নোয়াখালী")
            HealthDropdownField("উপজেলা", upazila, HealthcareCatalog.noakhaliUpazilas, { upazila = it })
            HealthTextField(address, { address = it; errorMsg = null }, "বিস্তারিত ঠিকানা", "গ্রাম/মহল্লা, রোড, পোস্ট অফিস", singleLine = false, maxLines = 2, modifier = Modifier.testTag("reg_address_input"))
            HealthTextField(
                value = purpose,
                onValueChange = { purpose = it; errorMsg = null },
                label = "কিসের জন্য অ্যাকাউন্ট / কী সমস্যার জন্য ডাক্তার দেখাতে চান *",
                placeholder = "যেমন: দীর্ঘদিনের জ্বর, গ্যাস্ট্রিক বা নিয়মিত চেকআপ",
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.testTag("reg_purpose_input"),
            )

            errorMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    val age = ageText.toIntOrNull()
                    when {
                        name.trim().length < 2 -> errorMsg = "অনুগ্রহ করে রোগীর নাম লিখুন"
                        mobile.trim().length < 10 -> errorMsg = "সঠিক মোবাইল নম্বর দিন"
                        nid.trim().length < 10 -> errorMsg = "NID বা জন্মনিবন্ধন নম্বর দিন (কমপক্ষে ১০ সংখ্যা)"
                        age == null || age !in 1..130 -> errorMsg = "সঠিক বয়স লিখুন (১–১৩০)"
                        purpose.isBlank() -> errorMsg = "কিসের জন্য অ্যাকাউন্ট করছেন তা লিখুন"
                        else -> onSave(
                            PatientRecord(
                                id = existingPatient?.id.orEmpty(),
                                userId = existingPatient?.userId.orEmpty(),
                                name = name.trim(),
                                mobile = mobile.trim(),
                                nid = nid.trim(),
                                age = age,
                                gender = gender,
                                district = district.trim().ifBlank { "নোয়াখালী" },
                                upazila = upazila,
                                address = address.trim(),
                                purpose = purpose.trim(),
                                blocked = existingPatient?.blocked ?: false,
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reg_save_button"),
            ) {
                Text("তথ্য সংরক্ষণ করুন", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SerialBookingSheet(
    doctor: DoctorRecord,
    patient: PatientRecord,
    settings: PublicSettingsRecord,
    onDismiss: () -> Unit,
    onConfirm: (date: String, description: String, paymentMethod: String, trxId: String) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val today = remember { FormatUtils.offsetDateIso(0) }
    val tomorrow = remember { FormatUtils.offsetDateIso(1) }
    val dayAfter = remember { FormatUtils.offsetDateIso(2) }
    val enabledMethods = remember(settings) { PaymentMethod.enabledFrom(settings) }

    var selectedDate by remember { mutableStateOf(today) }
    var problemDescription by remember { mutableStateOf("") }
    var selectedPayment by remember(enabledMethods) { mutableStateOf(enabledMethods.firstOrNull() ?: "") }
    var transactionId by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(enabledMethods) {
        if (selectedPayment !in enabledMethods) {
            selectedPayment = enabledMethods.firstOrNull() ?: ""
        }
    }

    val paymentNumber = when (selectedPayment) {
        PaymentMethod.BKASH -> settings.bkashNumber
        PaymentMethod.NAGAD -> settings.nagadNumber
        PaymentMethod.ROCKET -> settings.rocketNumber
        else -> ""
    }

    fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
            show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "সিরিয়াল বুকিং নিশ্চিত করুন",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark,
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MintBorder),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DoctorAvatar(photoUrl = doctor.photoUrl, name = doctor.name, size = 56.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doctor.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${doctor.specialty} • ${doctor.hospital}" +
                                if (doctor.chamber.isNotBlank()) " (${doctor.chamber})" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "সময়: ${doctor.scheduleTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "ভিজিট ফি: ${FormatUtils.formatTaka(doctor.fee)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Text(
                text = "রোগী: ${patient.name} (${FormatUtils.toBengaliDigits(patient.mobile)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("সাক্ষাতের তারিখ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("আজ" to today, "আগামীকাল" to tomorrow, "পরশু" to dayAfter).forEach { (label, iso) ->
                        FilterChip(
                            selected = selectedDate == iso,
                            onClick = { selectedDate = iso },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showDatePicker() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("নির্বাচিত তারিখ: ${FormatUtils.formatDateBn(selectedDate)}", color = MaterialTheme.colorScheme.onSurface)
                }
            }

            HealthTextField(
                value = problemDescription,
                onValueChange = { problemDescription = it; errorMsg = null },
                label = "রোগের বিবরণ / সমস্যা *",
                placeholder = "যেমন: ৩ দিন ধরে জ্বর ও মাথা ব্যথা",
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.testTag("booking_problem_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("পেমেন্ট মাধ্যম", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                if (enabledMethods.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusCancelledBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "বর্তমানে সব পেমেন্ট মাধ্যম অ্যাডমিন কর্তৃক বন্ধ রাখা হয়েছে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusCancelledFg,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        enabledMethods.forEach { method ->
                            FilterChip(
                                selected = selectedPayment == method,
                                onClick = { selectedPayment = method; errorMsg = null },
                                label = { Text(method) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White,
                                ),
                                modifier = Modifier.testTag("payment_chip_$method"),
                            )
                        }
                    }
                }
            }

            if (PaymentMethod.requiresTransactionId(selectedPayment)) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MintContainer),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$selectedPayment নম্বর (Send Money)", style = MaterialTheme.typography.labelSmall, color = EmeraldDark)
                            Text(paymentNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDark)
                        }
                        IconButton(onClick = { FormatUtils.copyToClipboard(context, selectedPayment, paymentNumber) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "নম্বর কপি করুন", tint = EmeraldPrimary)
                        }
                    }
                }

                HealthTextField(
                    value = transactionId,
                    onValueChange = { transactionId = it; errorMsg = null },
                    label = "$selectedPayment Transaction ID *",
                    placeholder = "যেমন: BL4K9X7P2M",
                    modifier = Modifier.testTag("booking_trx_input"),
                )
            }

            errorMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }

            Button(
                enabled = enabledMethods.isNotEmpty() && !patient.blocked,
                onClick = {
                    when {
                        selectedPayment.isBlank() -> errorMsg = "একটি পেমেন্ট মাধ্যম নির্বাচন করুন"
                        problemDescription.isBlank() -> errorMsg = "অনুগ্রহ করে রোগের সংক্ষিপ্ত বিবরণ লিখুন"
                        PaymentMethod.requiresTransactionId(selectedPayment) && transactionId.trim().length < 4 -> {
                            errorMsg = "$selectedPayment পেমেন্টের সঠিক Transaction ID দিন"
                        }
                        else -> onConfirm(
                            selectedDate,
                            problemDescription.trim(),
                            selectedPayment,
                            if (PaymentMethod.requiresTransactionId(selectedPayment)) transactionId.trim() else "",
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_booking_button"),
            ) {
                Text("সিরিয়াল কনফার্ম করুন (${FormatUtils.formatTaka(doctor.fee)})", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
fun BookingConfirmationDialog(
    booking: BookingRecord,
    onViewMySerials: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(MintContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(38.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "সিরিয়াল সফলভাবে গৃহীত!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDark,
                    textAlign = TextAlign.Center,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(shape = RoundedCornerShape(14.dp), color = EmeraldPrimary) {
                    Text(
                        text = booking.serialNumber,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    )
                }
                Text(booking.doctorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(
                    text = "তারিখ: ${FormatUtils.formatDateBn(booking.date)}\nপেমেন্ট: ${booking.paymentMethod} • ${FormatUtils.formatTaka(booking.fee)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
        confirmButton = {
            Button(onClick = onViewMySerials, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary), shape = RoundedCornerShape(12.dp)) {
                Text("আমার সিরিয়াল দেখুন")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, border = BorderStroke(1.dp, EmeraldPrimary), shape = RoundedCornerShape(12.dp)) {
                Text("ঠিক আছে", color = EmeraldPrimary)
            }
        },
    )
}
