package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DiseaseRecord
import com.example.data.HealthcareCatalog
import com.example.data.SpecialtyRecord
import com.example.ui.components.ActiveBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HealthDropdownField
import com.example.ui.components.HealthTextField
import com.example.ui.components.SwitchSettingRow
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledFg

@Composable
fun AdminSpecialtiesTab(
    specialties: List<SpecialtyRecord>,
    onSaveSpecialty: (SpecialtyRecord) -> Unit,
    onToggleSpecialty: (SpecialtyRecord) -> Unit,
    onDeleteSpecialty: (SpecialtyRecord) -> Unit,
) {
    var editing by remember { mutableStateOf<SpecialtyRecord?>(null) }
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
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_specialty_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন বিভাগ যোগ করুন")
            }
        }

        if (specialties.isEmpty()) {
            item { EmptyStateCard(title = "কোনো বিভাগ নেই", message = "উপরের বাটনে ক্লিক করে বিভাগ যোগ করুন।", icon = Icons.Rounded.Category) }
        } else {
            items(specialties, key = { it.id }) { spec ->
                val (fg, bg) = HealthcareCatalog.resolveColors(spec.colorKey)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(bg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(HealthcareCatalog.resolveIcon(spec.iconKey), contentDescription = spec.name, tint = fg, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(spec.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                ActiveBadge(spec.active)
                            }
                            if (spec.subtitle.isNotBlank()) {
                                Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = spec.active,
                            onCheckedChange = { onToggleSpecialty(spec) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                        )
                        IconButton(onClick = { editing = spec; showForm = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EmeraldPrimary)
                        }
                        IconButton(onClick = { onDeleteSpecialty(spec) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = StatusCancelledFg)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        SpecialtyFormSheet(
            specialty = editing,
            nextOrder = (specialties.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            onDismiss = { showForm = false },
            onSave = { onSaveSpecialty(it); showForm = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SpecialtyFormSheet(
    specialty: SpecialtyRecord?,
    nextOrder: Int,
    onDismiss: () -> Unit,
    onSave: (SpecialtyRecord) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(specialty?.name ?: "") }
    var subtitle by remember { mutableStateOf(specialty?.subtitle ?: "") }
    var iconKey by remember { mutableStateOf(specialty?.iconKey ?: HealthcareCatalog.iconOptions.first().key) }
    var colorKey by remember { mutableStateOf(specialty?.colorKey ?: HealthcareCatalog.colorOptions.first().key) }
    var isActive by remember { mutableStateOf(specialty?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val (selectedFg, selectedBg) = HealthcareCatalog.resolveColors(colorKey)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(if (specialty == null) "নতুন বিভাগ যোগ" else "বিভাগ এডিট", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
            HealthTextField(name, { name = it; errorMsg = null }, "বিভাগের নাম *", "যেমন: মেডিসিন")
            HealthTextField(subtitle, { subtitle = it }, "সংক্ষিপ্ত বিবরণ", "যেমন: জ্বর, ডায়াবেটিস, প্রেসার")

            Text("আইকন নির্বাচন করুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HealthcareCatalog.iconOptions.forEach { opt ->
                    val chosen = iconKey == opt.key
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (chosen) selectedBg else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (chosen) 2.dp else 1.dp,
                                color = if (chosen) selectedFg else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { iconKey = opt.key },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(opt.icon, contentDescription = opt.label, tint = if (chosen) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Text("রঙ নির্বাচন করুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HealthcareCatalog.colorOptions.forEach { opt ->
                    val chosen = colorKey == opt.key
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(opt.bg)
                            .border(width = if (chosen) 3.dp else 1.dp, color = if (chosen) opt.fg else opt.fg.copy(alpha = 0.25f), shape = CircleShape)
                            .clickable { colorKey = opt.key },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(opt.fg))
                    }
                }
            }

            SwitchSettingRow("বিভাগ চালু রাখুন", "বন্ধ করলে হোম পেজ ও ফিল্টারে দেখা যাবে না", isActive, { isActive = it })
            errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMsg = "বিভাগের নাম লিখুন"
                    } else {
                        onSave(
                            SpecialtyRecord(
                                id = specialty?.id.orEmpty(),
                                name = name.trim(),
                                subtitle = subtitle.trim(),
                                iconKey = iconKey,
                                colorKey = colorKey,
                                active = isActive,
                                sortOrder = specialty?.sortOrder ?: nextOrder,
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) { Text("সংরক্ষণ করুন") }
        }
    }
}

@Composable
fun AdminDiseasesTab(
    diseases: List<DiseaseRecord>,
    specialties: List<SpecialtyRecord>,
    onSaveDisease: (DiseaseRecord) -> Unit,
    onToggleDisease: (DiseaseRecord) -> Unit,
    onDeleteDisease: (DiseaseRecord) -> Unit,
) {
    var editing by remember { mutableStateOf<DiseaseRecord?>(null) }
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
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_add_disease_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন রোগ যোগ করুন")
            }
        }

        if (diseases.isEmpty()) {
            item { EmptyStateCard(title = "কোনো রোগের তথ্য নেই", message = "উপরের বাটনে ক্লিক করে নতুন রোগ যোগ করুন।", icon = Icons.Rounded.HealthAndSafety) }
        } else {
            items(diseases, key = { it.id }) { disease ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(MintContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(disease.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
                                    ActiveBadge(disease.active)
                                }
                                Text("বিভাগ: ${disease.specialty}", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            }
                        }
                        Text(disease.symptoms, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Switch(
                                checked = disease.active,
                                onCheckedChange = { onToggleDisease(disease) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldPrimary),
                            )
                            Row {
                                IconButton(onClick = { editing = disease; showForm = true }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EmeraldPrimary)
                                }
                                IconButton(onClick = { onDeleteDisease(disease) }) {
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
        DiseaseFormSheet(
            disease = editing,
            specialties = specialties,
            onDismiss = { showForm = false },
            onSave = { onSaveDisease(it); showForm = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiseaseFormSheet(
    disease: DiseaseRecord?,
    specialties: List<SpecialtyRecord>,
    onDismiss: () -> Unit,
    onSave: (DiseaseRecord) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val specOptions = remember(specialties) { specialties.map { it.name }.ifEmpty { HealthcareCatalog.defaultSpecialtyNames } }

    var name by remember { mutableStateOf(disease?.name ?: "") }
    var specialty by remember { mutableStateOf(disease?.specialty?.ifBlank { specOptions.first() } ?: specOptions.first()) }
    var symptoms by remember { mutableStateOf(disease?.symptoms ?: "") }
    var advice by remember { mutableStateOf(disease?.advice ?: "") }
    var warning by remember { mutableStateOf(disease?.warning ?: "") }
    var isActive by remember { mutableStateOf(disease?.active ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Color.White) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(if (disease == null) "নতুন রোগ যোগ" else "রোগের তথ্য এডিট", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = EmeraldDark)
            HealthTextField(name, { name = it; errorMsg = null }, "রোগের নাম *")
            HealthDropdownField("সংশ্লিষ্ট বিভাগ", specialty, specOptions, { specialty = it })
            HealthTextField(symptoms, { symptoms = it; errorMsg = null }, "লক্ষণ *", singleLine = false, maxLines = 2)
            HealthTextField(advice, { advice = it }, "প্রাথমিক পরামর্শ", singleLine = false, maxLines = 3)
            HealthTextField(warning, { warning = it }, "সতর্কতা", singleLine = false, maxLines = 2)
            SwitchSettingRow("রোগটি চালু রাখুন", "বন্ধ করলে User Panel-এ দেখা যাবে না", isActive, { isActive = it })
            errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = {
                    if (name.isBlank() || symptoms.isBlank()) {
                        errorMsg = "রোগের নাম ও লক্ষণ লিখুন"
                    } else {
                        onSave(
                            DiseaseRecord(
                                id = disease?.id.orEmpty(),
                                name = name.trim(),
                                specialty = specialty,
                                symptoms = symptoms.trim(),
                                advice = advice.trim(),
                                warning = warning.trim(),
                                active = isActive,
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) { Text("সংরক্ষণ করুন") }
        }
    }
}
