package com.example.ui.admin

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
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BannerEntity
import com.example.data.DoctorEntity
import com.example.data.FormatUtils
import com.example.data.HealthcareCatalog
import com.example.data.HospitalEntity
import com.example.data.SeedData
import com.example.ui.components.DoctorAvatar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HealthDropdownField
import com.example.ui.components.HealthTextField
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledFg

@Composable
fun AdminDoctorsTab(
    doctors: List<DoctorEntity>,
    hospitals: List<HospitalEntity>,
    onSaveDoctor: (DoctorEntity) -> Unit,
    onDeleteDoctor: (DoctorEntity) -> Unit,
) {
    var editingDoctor by remember { mutableStateOf<DoctorEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = {
                    editingDoctor = null
                    showForm = true
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_add_doctor_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন ডাক্তার যোগ করুন")
            }
        }

        if (doctors.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "কোনো ডাক্তার নেই",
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DoctorAvatar(photoUrl = doctor.photoUrl, name = doctor.name, size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doctor.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${doctor.specialty} • ${FormatUtils.formatTaka(doctor.fee)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                doctor.hospital,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = {
                                editingDoctor = doctor
                                showForm = true
                            },
                        ) {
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

    if (showForm) {
        DoctorFormSheet(
            doctor = editingDoctor,
            hospitals = hospitals,
            onDismiss = { showForm = false },
            onSave = {
                onSaveDoctor(it)
                showForm = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DoctorFormSheet(
    doctor: DoctorEntity?,
    hospitals: List<HospitalEntity>,
    onDismiss: () -> Unit,
    onSave: (DoctorEntity) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(doctor?.name ?: "") }
    var degree by remember { mutableStateOf(doctor?.degree ?: "") }
    var specialty by remember { mutableStateOf(doctor?.specialty ?: HealthcareCatalog.specialtyNames.first()) }
    var hospital by remember {
        mutableStateOf(doctor?.hospital ?: hospitals.firstOrNull()?.name ?: "")
    }
    var schedule by remember { mutableStateOf(doctor?.scheduleTime ?: "") }
    var feeText by remember { mutableStateOf(doctor?.fee?.toString() ?: "") }
    var phone by remember { mutableStateOf(doctor?.phone ?: "") }
    var photoUrl by remember { mutableStateOf(doctor?.photoUrl ?: "") }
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (doctor == null) "নতুন ডাক্তার যোগ" else "ডাক্তারের তথ্য এডিট",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark,
            )
            HealthTextField(name, { name = it; errorMsg = null }, "ডাক্তারের নাম *", "যেমন: ডা. করিম উদ্দিন")
            HealthTextField(degree, { degree = it; errorMsg = null }, "ডিগ্রি *", "এমবিবিএস, এফসিপিএস")
            HealthDropdownField("বিভাগ", specialty, HealthcareCatalog.specialtyNames, { specialty = it })
            if (hospitals.isNotEmpty()) {
                HealthDropdownField("হাসপাতাল (তালিকা থেকে)", hospital, hospitals.map { it.name }, { hospital = it })
            }
            HealthTextField(hospital, { hospital = it; errorMsg = null }, "হাসপাতালের নাম *", "চেম্বার/হাসপাতাল")
            HealthTextField(schedule, { schedule = it; errorMsg = null }, "চেম্বারের সময় *", "বিকাল ৫:০০ – রাত ৯:০০")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HealthTextField(
                    value = feeText,
                    onValueChange = { feeText = it.filter { c -> c.isDigit() }; errorMsg = null },
                    label = "ভিজিট ফি (টাকা) *",
                    placeholder = "600",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f),
                )
                HealthTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMsg = null },
                    label = "মোবাইল *",
                    placeholder = "017XXXXXXXX",
                    keyboardType = KeyboardType.Phone,
                    modifier = Modifier.weight(1f),
                )
            }
            HealthTextField(
                value = photoUrl,
                onValueChange = { photoUrl = it },
                label = "ছবির লিংক (ঐচ্ছিক)",
                placeholder = "https://example.com/doctor.jpg",
            )
            errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Button(
                onClick = {
                    val fee = feeText.toIntOrNull()
                    when {
                        name.isBlank() || degree.isBlank() || hospital.isBlank() || schedule.isBlank() || phone.isBlank() -> {
                            errorMsg = "অনুগ্রহ করে সকল আবশ্যক ঘর পূরণ করুন"
                        }
                        fee == null || fee <= 0 -> errorMsg = "সঠিক ভিজিট ফি দিন"
                        else -> onSave(
                            DoctorEntity(
                                id = doctor?.id ?: 0,
                                name = name.trim(),
                                degree = degree.trim(),
                                specialty = specialty,
                                hospital = hospital.trim(),
                                scheduleTime = schedule.trim(),
                                fee = fee,
                                phone = phone.trim(),
                                photoUrl = photoUrl.trim(),
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_save_doctor_button"),
            ) {
                Text("সংরক্ষণ করুন")
            }
        }
    }
}

@Composable
fun AdminHospitalsTab(
    hospitals: List<HospitalEntity>,
    onAddHospital: (name: String, address: String, phone: String) -> Unit,
    onDeleteHospital: (HospitalEntity) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "নতুন হাসপাতাল যোগ করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                    )
                    HealthTextField(name, { name = it; errorMsg = null }, "হাসপাতালের নাম *")
                    HealthTextField(address, { address = it; errorMsg = null }, "ঠিকানা *")
                    HealthTextField(
                        value = phone,
                        onValueChange = { phone = it; errorMsg = null },
                        label = "মোবাইল / ফোন নম্বর *",
                        keyboardType = KeyboardType.Phone,
                    )
                    errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = {
                            if (name.isBlank() || address.isBlank() || phone.isBlank()) {
                                errorMsg = "সবগুলো তথ্য পূরণ করুন"
                            } else {
                                onAddHospital(name, address, phone)
                                name = ""
                                address = ""
                                phone = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_hospital_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("হাসপাতাল যোগ করুন")
                    }
                }
            }
        }

        if (hospitals.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "কোনো হাসপাতাল নেই",
                    message = "উপরের ফর্ম দিয়ে নতুন হাসপাতাল যোগ করুন।",
                    icon = Icons.Rounded.Apartment,
                )
            }
        } else {
            items(hospitals, key = { it.id }) { hospital ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MintContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Apartment, contentDescription = null, tint = EmeraldPrimary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hospital.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(hospital.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(FormatUtils.toBengaliDigits(hospital.phone), style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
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

@Composable
fun AdminBannersTab(
    banners: List<BannerEntity>,
    onAddBanner: (imageUrl: String, title: String, link: String) -> Unit,
    onDeleteBanner: (BannerEntity) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "নতুন ব্যানার যোগ করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark,
                    )
                    HealthTextField(title, { title = it; errorMsg = null }, "ব্যানারের শিরোনাম *")
                    HealthTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = "ছবির লিংক (ফাঁকা রাখলে ডিফল্ট ছবি)",
                        placeholder = "https://example.com/banner.jpg",
                    )
                    HealthTextField(
                        value = link,
                        onValueChange = { link = it },
                        label = "লিংক (ঐচ্ছিক)",
                        placeholder = "https://example.com",
                    )
                    errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                errorMsg = "ব্যানারের শিরোনাম লিখুন"
                            } else {
                                onAddBanner(
                                    imageUrl.ifBlank { SeedData.LOCAL_BANNER_DEFAULT },
                                    title,
                                    link,
                                )
                                title = ""
                                imageUrl = ""
                                link = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_banner_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("ব্যানার যোগ করুন")
                    }
                }
            }
        }

        if (banners.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "কোনো ব্যানার নেই",
                    message = "হোম স্ক্রিনে দেখাতে নতুন ব্যানার যোগ করুন।",
                    icon = Icons.Rounded.Image,
                )
            }
        } else {
            items(banners, key = { it.id }) { banner ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column {
                        AsyncImage(
                            model = HealthcareCatalog.resolveImageModel(banner.imageUrl, R.drawable.img_health_banner),
                            contentDescription = banner.title,
                            placeholder = painterResource(R.drawable.img_health_banner),
                            error = painterResource(R.drawable.img_health_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(banner.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (banner.link.isNotBlank()) {
                                    Text(banner.link, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                }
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
