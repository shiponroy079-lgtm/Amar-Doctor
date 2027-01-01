package com.example.ui.admin

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.data.DoctorRecord
import com.example.data.FormatUtils
import com.example.ui.components.DoctorAvatar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBg
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import java.util.Calendar
import java.util.Locale

private data class DoctorAccountSummary(
    val doctorId: String,
    val doctorName: String,
    val specialty: String,
    val photoUrl: String,
    val totalSerials: Int,
    val activeSerials: Int,
    val confirmedSerials: Int,
    val cancelledSerials: Int,
    val totalFee: Int,
    val totalCommission: Int,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDoctorAccountsTab(
    doctors: List<DoctorRecord>,
    bookings: List<BookingRecord>,
) {
    val context = LocalContext.current
    val todayIso = remember { FormatUtils.todayIso() }
    var selectedDate by remember { mutableStateOf<String?>(null) }

    val filteredBookings = remember(bookings, selectedDate) {
        if (selectedDate == null) bookings else bookings.filter { it.date == selectedDate }
    }

    val summaries = remember(doctors, filteredBookings) {
        val byDoctor = filteredBookings.groupBy { it.doctorId }
        val knownIds = doctors.map { it.id }.toSet()

        val docRows = doctors.map { doc ->
            val list = byDoctor[doc.id].orEmpty()
            val nonCancelled = list.filter { it.status != BookingStatus.CANCELLED }
            DoctorAccountSummary(
                doctorId = doc.id,
                doctorName = doc.name,
                specialty = doc.specialty,
                photoUrl = doc.photoUrl,
                totalSerials = list.size,
                activeSerials = nonCancelled.size,
                confirmedSerials = list.count { it.status == BookingStatus.CONFIRMED || it.status == BookingStatus.COMPLETED },
                cancelledSerials = list.count { it.status == BookingStatus.CANCELLED },
                totalFee = nonCancelled.sumOf { it.fee },
                totalCommission = nonCancelled.sumOf { it.commission },
            )
        }

        val orphanRows = byDoctor.entries
            .filter { it.key !in knownIds }
            .map { (docId, list) ->
                val sample = list.first()
                val nonCancelled = list.filter { it.status != BookingStatus.CANCELLED }
                DoctorAccountSummary(
                    doctorId = docId,
                    doctorName = sample.doctorName,
                    specialty = sample.doctorSpecialty,
                    photoUrl = "",
                    totalSerials = list.size,
                    activeSerials = nonCancelled.size,
                    confirmedSerials = list.count { it.status == BookingStatus.CONFIRMED || it.status == BookingStatus.COMPLETED },
                    cancelledSerials = list.count { it.status == BookingStatus.CANCELLED },
                    totalFee = nonCancelled.sumOf { it.fee },
                    totalCommission = nonCancelled.sumOf { it.commission },
                )
            }

        (docRows + orphanRows).sortedByDescending { it.totalSerials }
    }

    val grandSerials = remember(filteredBookings) { filteredBookings.count { it.status != BookingStatus.CANCELLED } }
    val grandFee = remember(filteredBookings) { filteredBookings.filter { it.status != BookingStatus.CANCELLED }.sumOf { it.fee } }
    val grandCommission = remember(filteredBookings) { filteredBookings.filter { it.status != BookingStatus.CANCELLED }.sumOf { it.commission } }

    fun openDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        ).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionHeader(title = "ডাক্তারভিত্তিক হিসাব")
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = selectedDate == null,
                        onClick = { selectedDate = null },
                        label = { Text("সব তারিখ") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                    FilterChip(
                        selected = selectedDate == todayIso,
                        onClick = { selectedDate = todayIso },
                        label = { Text("আজ (${FormatUtils.formatDateBn(todayIso)})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                OutlinedButton(
                    onClick = { openDatePicker() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (selectedDate != null) "তারিখ: ${FormatUtils.formatDateBn(selectedDate!!)}" else "নির্দিষ্ট তারিখ বেছে নিন",
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "মোট সিরিয়াল",
                    value = FormatUtils.toBengaliDigits(grandSerials),
                    icon = Icons.Rounded.ConfirmationNumber,
                    iconTint = AccentBlue,
                    iconBg = AccentBlueBg,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "মোট ফি",
                    value = "৳${FormatUtils.toBengaliDigits(grandFee)}",
                    icon = Icons.Rounded.Payments,
                    iconTint = EmeraldPrimary,
                    iconBg = MintContainer,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "মোট কমিশন",
                    value = "৳${FormatUtils.toBengaliDigits(grandCommission)}",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = AccentTeal,
                    iconBg = AccentTealBg,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (summaries.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "কোনো হিসাব পাওয়া যায়নি",
                    message = "ডাক্তার যোগ করা হলে এবং সিরিয়াল বুকিং এলে এখানে ডাক্তারভিত্তিক হিসাব দেখা যাবে।",
                )
            }
        } else {
            items(summaries, key = { it.doctorId }) { row ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DoctorAvatar(photoUrl = row.photoUrl, name = row.doctorName, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.doctorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(row.specialty, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                            }
                            Surface(shape = RoundedCornerShape(50), color = MintContainer) {
                                Text(
                                    text = "${FormatUtils.toBengaliDigits(row.totalSerials)} সিরিয়াল",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            AccountStatCol("সক্রিয়/কনফার্ম", "${FormatUtils.toBengaliDigits(row.activeSerials)} (${FormatUtils.toBengaliDigits(row.confirmedSerials)})")
                            AccountStatCol("বাতিল", FormatUtils.toBengaliDigits(row.cancelledSerials))
                            AccountStatCol("মোট ফি", FormatUtils.formatTaka(row.totalFee))
                            AccountStatCol("কমিশন", FormatUtils.formatTaka(row.totalCommission), highlight = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountStatCol(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (highlight) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
