package com.example.ui.admin

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BannerRecord
import com.example.data.DoctorRecord
import com.example.data.FormatUtils
import com.example.data.HealthcareCatalog
import com.example.data.HospitalRecord
import com.example.data.ImageUtils
import com.example.data.SpecialtyRecord
import com.example.ui.components.ActiveBadge
import com.example.ui.components.DoctorAvatar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HealthDropdownField
import com.example.ui.components.HealthTextField
import com.example.ui.components.RemoteOrDataImage
import com.example.ui.components.SwitchSettingRow
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledFg
import kotlinx.coroutines.launch

@Composable
fun AdminDoctorsTab(
    doctors: List<DoctorRecord>,
    hospitals: List<HospitalRecord>,
    specialties: List<SpecialtyRecord>,
    defaultCommission: Int,
    onSaveDoctor: (DoctorRecord) -> Unit,
    onToggleDoctor: (DoctorRecord) -> Unit,
    onDeleteDoctor: (DoctorRecord) -> Unit,
) {
    var editingDoctor by remember { mutableStateOf<DoctorRecord?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = { editingDoctor = null; showForm = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_doctor_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন ডাক্তার যোগ করুন")
            }
        }

        if (doctors.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "এখনো কোনো ডাক্তার যোগ করা হয়নি",
                    message = "উপরের বাটনে ক্লিক করে নতুন ডাক্তার যোগ করুন।",
                )
            }
        } else {
            items(doctors, key = { it.id }) { doctor ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DoctorAvatar(photoUrl = doctor.photoUrl, name = doctor.name, size = 58.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(doctor.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                    ActiveBadge(doctor.active)
                                }
                                Text(
                                    text = "${doctor.specialty} • ফি: ${FormatUtils.formatTaka(doctor.fee)} • কমিশন: ${FormatUtils.formatTaka(doctor.commission)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (doctor.bmdcNumber.isNotBlank()) {
                                    Text("BMDC: ${doctor.bmdcNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    listOf(doctor.hospital, doctor.chamber, doctor.upazila).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    listOf(doctor.sittingDays, doctor.scheduleTime).filter { it.isNotBlank() }.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (doctor.active) "User Panel-এ দৃশ্যমান" else "User Panel-এ লুকানো",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Switch(
                                    checked = doctor.active,
                                    onCheckedChange = { onToggleDoctor(doctor) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                                    modifier = Modifier.testTag("toggle_doctor_${doctor.id}"),
                                )
                            }
                            Row {
                                IconButton(onClick = { editingDoctor = doctor; showForm = true }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EmeraldPrimary)
                                }
                                IconButton(onClick = { onDeleteDoctor(doctor) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = StatusCancelledFg)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        DoctorFormSheet(
            doctor = editingDoctor,
            hospitals = hospitals,
            specialties = specialties,
            defaultCommission = defaultCommission,
            onDismiss = { showForm = false },
            onSave = { onSaveDoctor(it); showForm = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DoctorFormSheet(
    doctor: DoctorRecord?,
    hospitals: List<HospitalRecord>,
    specialties: List<SpecialtyRecord>,
    defaultCommission: Int,
    onDismiss: () -> Unit,
    onSave: (DoctorRecord) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val specialtyNames = remember(specialties) {
        specialties.map { it.name }.ifEmpty { HealthcareCatalog.defaultSpecialtyNames }
    }

    var name by remember { mutableStateOf(doctor?.name ?: "") }
    var degree by remember { mutableStateOf(doctor?.degree ?: "") }
    var specialty by remember { mutableStateOf(doctor?.specialty?.ifBlank { specialtyNames.first() } ?: specialtyNames.first()) }
    var bmdcNumber by remember { mutableStateOf(doctor?.bmdcNumber ?: "") }
    var hospital by remember { mutableStateOf(doctor?.hospital ?: hospitals.firstOrNull()?.name ?: "") }
    var chamber by remember { mutableStateOf(doctor?.chamber ?: "") }
    var address by remember { mutableStateOf(doctor?.address ?: "") }
    var upazila by remember { mutableStateOf(doctor?.upazila?.ifBlank { HealthcareCatalog.noakhaliUpazilas.first() } ?: HealthcareCatalog.noakhaliUpazilas.first()) }
    var sittingDays by remember { mutableStateOf(doctor?.sittingDays ?: "") }
    var schedule by remember { mutableStateOf(doctor?.scheduleTime ?: "") }
    var feeText by remember { mutableStateOf(doctor?.fee?.takeIf { it > 0 }?.toString() ?: "") }
    var commissionText by remember { mutableStateOf((doctor?.commission ?: defaultCommission).toString()) }
    var phone by remember { mutableStateOf(doctor?.phone ?: "") }
    var photoUrl by remember { mutableStateOf(doctor?.photoUrl ?: "") }
    var active by remember { mutableStateOf(doctor?.active ?: true) }
    var compressingImage by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            compressingImage = true
            scope.launch {
                ImageUtils.compressUriToDataUrl(context, uri)
                    .onSuccess { encoded ->
                        photoUrl = encoded
                        Toast.makeText(context, "ছবি যুক্ত হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                    .onFailure { err ->
                        Toast.makeText(context, err.message ?: "ছবি প্রক্রিয়া করা যায়নি", Toast.LENGTH_SHORT).show()
                    }
                compressingImage = false
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (doctor == null) "নতুন ডাক্তার যোগ" else "ডাক্তারের তথ্য এডিট",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark,
            )

            // Gallery photo upload with live circular preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                DoctorAvatar(photoUrl = photoUrl, name = name.ifBlank { "ডা" }, size = 68.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !compressingImage,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_doctor_photo_button"),
                    ) {
                        if (compressingImage) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("প্রক্রিয়া চলছে...", color = EmeraldPrimary)
                        } else {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text("গ্যালারি থেকে ছবি আপলোড", color = EmeraldPrimary)
                        }
                    }
                    if (photoUrl.isNotBlank()) {
                        androidx.compose.material3.TextButton(onClick = { photoUrl = "" }) {
                            Text("ছবি সরান", color = StatusCancelledFg, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            HealthTextField(name, { name = it; errorMsg = null }, "ডাক্তারের নাম *", "যেমন: ডা. করিম উদ্দিন")
            HealthTextField(degree, { degree = it; errorMsg = null }, "ডিগ্রি *", "এমবিবিএস, এফসিপিএস")
            HealthDropdownField("বিভাগ *", specialty, specialtyNames, { specialty = it })
            HealthTextField(bmdcNumber, { bmdcNumber = it }, "BMDC নম্বর", "যেমন: A-12345")
            if (hospitals.isNotEmpty()) {
                HealthDropdownField("হাসপাতাল (তালিকা থেকে)", hospital, hospitals.map { it.name }, { hospital = it })
            }
            HealthTextField(hospital, { hospital = it; errorMsg = null }, "চেম্বার / হাসপাতালের নাম *", "হাসপাতাল / ক্লিনিক")
            HealthTextField(chamber, { chamber = it }, "রুম / ফ্লোর নম্বর", "যেমন: রুম ২০৪, ২য় তলা")
            HealthTextField(address, { address = it }, "ঠিকানা", "যেমন: হাসপাতাল রোড, মাইজদী")
            HealthDropdownField("উপজেলা", upazila, HealthcareCatalog.noakhaliUpazilas, { upazila = it })
            HealthTextField(sittingDays, { sittingDays = it }, "বসার বার", "যেমন: শনি - বৃহঃ")
            HealthTextField(schedule, { schedule = it; errorMsg = null }, "বসার সময় *", "বিকাল ৫:০০ – রাত ৯:০০")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HealthTextField(
                    value = feeText,
                    onValueChange = { feeText = it.filter { c -> c.isDigit() }; errorMsg = null },
                    label = "ভিজিটিং ফি (টাকা) *",
                    placeholder = "600",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                )
                HealthTextField(
                    value = commissionText,
                    onValueChange = { commissionText = it.filter { c -> c.isDigit() }; errorMsg = null },
                    label = "কমিশন (টাকা)",
                    placeholder = "50",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                )
            }
            HealthTextField(
                value = phone,
                onValueChange = { phone = it; errorMsg = null },
                label = "মোবাইল নম্বর *",
                placeholder = "017XXXXXXXX",
                keyboardType = KeyboardType.Phone,
            )
            SwitchSettingRow("ডাক্তার চালু রাখুন", "বন্ধ করলে User Panel-এ দেখা যাবে না", active, { active = it })
            errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                enabled = !compressingImage,
                onClick = {
                    val fee = feeText.toIntOrNull()
                    val commission = commissionText.toIntOrNull() ?: 0
                    when {
                        name.isBlank() || degree.isBlank() || hospital.isBlank() || schedule.isBlank() || phone.trim().length < 5 -> {
                            errorMsg = "অনুগ্রহ করে সকল আবশ্যক ঘর পূরণ করুন"
                        }
                        fee == null || fee < 0 -> errorMsg = "সঠিক ভিজিটিং ফি দিন"
                        else -> onSave(
                            DoctorRecord(
                                id = doctor?.id.orEmpty(),
                                name = name.trim(),
                                degree = degree.trim(),
                                specialty = specialty,
                                bmdcNumber = bmdcNumber.trim(),
                                hospital = hospital.trim(),
                                chamber = chamber.trim(),
                                address = address.trim(),
                                upazila = upazila,
                                sittingDays = sittingDays.trim(),
                                scheduleTime = schedule.trim(),
                                fee = fee,
                                commission = commission.coerceAtLeast(0),
                                phone = phone.trim(),
                                photoUrl = photoUrl.trim(),
                                active = active,
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_save_doctor_button"),
            ) {
                Text("সংরক্ষণ করুন")
            }
        }
    }
}

@Composable
fun AdminHospitalsTab(
    hospitals: List<HospitalRecord>,
    onSaveHospital: (HospitalRecord) -> Unit,
    onToggleHospital: (HospitalRecord) -> Unit,
    onDeleteHospital: (HospitalRecord) -> Unit,
) {
    var editing by remember { mutableStateOf<HospitalRecord?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = { editing = null; showForm = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_hospital_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন হাসপাতাল যোগ করুন")
            }
        }

        if (hospitals.isEmpty()) {
            item { EmptyStateCard(title = "কোনো হাসপাতাল নেই", message = "উপরের বাটনে ক্লিক করে নতুন হাসপাতাল যোগ করুন।", icon = Icons.Rounded.Apartment) }
        } else {
            items(hospitals, key = { it.id }) { hospital ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(MintContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Apartment, contentDescription = null, tint = EmeraldPrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(hospital.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                    ActiveBadge(hospital.active)
                                }
                                Text(hospital.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(FormatUtils.toBengaliDigits(hospital.phone), style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Switch(
                                checked = hospital.active,
                                onCheckedChange = { onToggleHospital(hospital) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                            )
                            Row {
                                IconButton(onClick = { editing = hospital; showForm = true }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EmeraldPrimary)
                                }
                                IconButton(onClick = { onDeleteHospital(hospital) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = StatusCancelledFg)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        HospitalFormSheet(
            hospital = editing,
            onDismiss = { showForm = false },
            onSave = { onSaveHospital(it); showForm = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HospitalFormSheet(
    hospital: HospitalRecord?,
    onDismiss: () -> Unit,
    onSave: (HospitalRecord) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(hospital?.name ?: "") }
    var address by remember { mutableStateOf(hospital?.address ?: "") }
    var phone by remember { mutableStateOf(hospital?.phone ?: "") }
    var active by remember { mutableStateOf(hospital?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(if (hospital == null) "নতুন হাসপাতাল যোগ" else "হাসপাতাল এডিট", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
            HealthTextField(name, { name = it; errorMsg = null }, "হাসপাতালের নাম *")
            HealthTextField(address, { address = it; errorMsg = null }, "ঠিকানা *")
            HealthTextField(phone, { phone = it; errorMsg = null }, "মোবাইল / ফোন নম্বর *", keyboardType = KeyboardType.Phone)
            SwitchSettingRow("হাসপাতাল চালু রাখুন", "বন্ধ করলে User Panel-এ দেখা যাবে না", active, { active = it })
            errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    if (name.isBlank() || address.isBlank() || phone.isBlank()) {
                        errorMsg = "সবগুলো তথ্য পূরণ করুন"
                    } else {
                        onSave(HospitalRecord(id = hospital?.id.orEmpty(), name = name.trim(), address = address.trim(), phone = phone.trim(), active = active))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) { Text("সংরক্ষণ করুন") }
        }
    }
}

@Composable
fun AdminBannersTab(
    banners: List<BannerRecord>,
    onSaveBanner: (BannerRecord) -> Unit,
    onToggleBanner: (BannerRecord) -> Unit,
    onDeleteBanner: (BannerRecord) -> Unit,
) {
    var editing by remember { mutableStateOf<BannerRecord?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = { editing = null; showForm = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_banner_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন ব্যানার যোগ করুন")
            }
        }

        if (banners.isEmpty()) {
            item { EmptyStateCard(title = "কোনো ব্যানার নেই", message = "হোম স্ক্রিনে দেখাতে নতুন ব্যানার যোগ করুন।", icon = Icons.Rounded.Image) }
        } else {
            items(banners, key = { it.id }) { banner ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                                .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldPrimary))),
                        ) {
                            if (banner.imageUrl.isNotBlank()) {
                                RemoteOrDataImage(
                                    url = banner.imageUrl,
                                    contentDescription = banner.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(banner.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                ActiveBadge(banner.active)
                            }
                            if (banner.link.isNotBlank()) {
                                Text(banner.link, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Switch(
                                    checked = banner.active,
                                    onCheckedChange = { onToggleBanner(banner) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                                )
                                Row {
                                    IconButton(onClick = { editing = banner; showForm = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EmeraldPrimary)
                                    }
                                    IconButton(onClick = { onDeleteBanner(banner) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = StatusCancelledFg)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        BannerFormSheet(
            banner = editing,
            onDismiss = { showForm = false },
            onSave = { onSaveBanner(it); showForm = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BannerFormSheet(
    banner: BannerRecord?,
    onDismiss: () -> Unit,
    onSave: (BannerRecord) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(banner?.title ?: "") }
    var imageUrl by remember { mutableStateOf(banner?.imageUrl ?: "") }
    var link by remember { mutableStateOf(banner?.link ?: "") }
    var active by remember { mutableStateOf(banner?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                ImageUtils.compressUriToDataUrl(context, uri)
                    .onSuccess { imageUrl = it }
                    .onFailure { Toast.makeText(context, it.message ?: "ছবি পড়া যায়নি", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(if (banner == null) "নতুন ব্যানার যোগ" else "ব্যানার এডিট", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
            HealthTextField(title, { title = it; errorMsg = null }, "ব্যানারের শিরোনাম *")
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MintBorder),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = EmeraldPrimary)
                Spacer(Modifier.width(6.dp))
                Text("গ্যালারি থেকে ব্যানার ছবি নির্বাচন", color = EmeraldPrimary)
            }
            HealthTextField(imageUrl.takeUnless { ImageUtils.isDataUrl(it) } ?: "", { imageUrl = it }, "অথবা ছবির লিংক (ঐচ্ছিক)", "https://example.com/banner.jpg")
            HealthTextField(link, { link = it }, "ক্লিক লিংক (ঐচ্ছিক)", "https://example.com")
            SwitchSettingRow("ব্যানার চালু রাখুন", "বন্ধ করলে হোম পেজে দেখা যাবে না", active, { active = it })
            errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMsg = "ব্যানারের শিরোনাম লিখুন"
                    } else {
                        onSave(
                            BannerRecord(
                                id = banner?.id.orEmpty(),
                                title = title.trim(),
                                imageUrl = imageUrl.trim(),
                                link = link.trim(),
                                active = active,
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) { Text("সংরক্ষণ করুন") }
        }
    }
}
