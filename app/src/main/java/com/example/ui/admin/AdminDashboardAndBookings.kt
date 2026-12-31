package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BookingEntity
import com.example.data.BookingStatus
import com.example.data.DoctorEntity
import com.example.data.FormatUtils
import com.example.data.HospitalEntity
import com.example.data.PatientEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusChip
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBg
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBg
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealBg
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledFg
import com.example.ui.theme.StatusDoneFg
import com.example.ui.theme.StatusPendingFg

@Composable
fun AdminDashboardTab(
    doctors: List<DoctorEntity>,
    hospitals: List<HospitalEntity>,
    patients: List<PatientEntity>,
    bookings: List<BookingEntity>,
    onGoToBookings: () -> Unit,
    onGoToDoctors: () -> Unit,
) {
    val todayIso = remember { FormatUtils.todayIso() }
    val activeBookings = remember(bookings) { bookings.filter { it.status != BookingStatus.CANCELLED } }
    val todayCount = remember(bookings, todayIso) { bookings.count { it.date == todayIso } }
    val totalIncome = remember(activeBookings) { activeBookings.sumOf { it.fee } }
    val totalCommission = remember(activeBookings) { activeBookings.sumOf { it.commission } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SectionHeader(title = "ড্যাশবোর্ড সারসংক্ষেপ")
        }

        // Row 1: Total Doctors & Total Patients
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCard(
                    label = "মোট ডাক্তার",
                    value = FormatUtils.toBengaliDigits(doctors.size),
                    icon = Icons.Rounded.MedicalServices,
                    iconTint = EmeraldPrimary,
                    iconBg = MintContainer,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "মোট রোগী",
                    value = FormatUtils.toBengaliDigits(patients.size),
                    icon = Icons.Rounded.Groups,
                    iconTint = AccentBlue,
                    iconBg = AccentBlueBg,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 2: Today's Serial & Hospitals
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCard(
                    label = "আজকের সিরিয়াল",
                    value = FormatUtils.toBengaliDigits(todayCount),
                    icon = Icons.Rounded.Today,
                    iconTint = AccentAmber,
                    iconBg = AccentAmberBg,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "মোট হাসপাতাল",
                    value = FormatUtils.toBengaliDigits(hospitals.size),
                    icon = Icons.Rounded.Apartment,
                    iconTint = AccentTeal,
                    iconBg = AccentTealBg,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 3: Total Income & My Commission
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCard(
                    label = "মোট আয়",
                    value = "৳${FormatUtils.toBengaliDigits(totalIncome)}",
                    icon = Icons.Rounded.Payments,
                    iconTint = EmeraldPrimary,
                    iconBg = MintContainer,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "আমার কমিশন",
                    value = "৳${FormatUtils.toBengaliDigits(totalCommission)}",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = AccentTeal,
                    iconBg = AccentTealBg,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            SectionHeader(
                title = "সাম্প্রতিক সিরিয়ালসমূহ",
                actionLabel = "সব দেখুন",
                onActionClick = onGoToBookings,
            )
        }

        if (bookings.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "এখনো কোনো সিরিয়াল নেই",
                    message = "ইউজার প্যানেল থেকে রোগী বুকিং করলে এখানে সাথে সাথে দেখা যাবে।",
                    icon = Icons.Rounded.ConfirmationNumber,
                )
            }
        } else {
            items(bookings.take(5), key = { it.id }) { booking ->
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${booking.serialNumber} • ${booking.patientName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${booking.doctorName} • ${FormatUtils.formatDateBn(booking.date)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "ফি: ${FormatUtils.formatTaka(booking.fee)} | কমিশন: ${FormatUtils.formatTaka(booking.commission)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                            )
                        }
                        StatusChip(status = booking.status)
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "ডাক্তার তালিকা সংক্ষেপে",
                actionLabel = "ম্যানেজ করুন",
                onActionClick = onGoToDoctors,
            )
        }
        items(doctors.take(3), key = { "dash_doc_${it.id}" }) { doc ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "${doc.specialty} • ${doc.hospital}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        FormatUtils.formatTaka(doc.fee),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminBookingsTab(
    bookings: List<BookingEntity>,
    onUpdateStatus: (bookingId: Int, status: String) -> Unit,
) {
    var filter by remember { mutableStateOf("সব") }
    val options = remember { listOf("সব") + BookingStatus.all }
    val filtered = remember(bookings, filter) {
        if (filter == "সব") bookings else bookings.filter { it.status == filter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(options) { opt ->
                val selected = filter == opt
                FilterChip(
                    selected = selected,
                    onClick = { filter = opt },
                    label = { Text(opt) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "কোনো সিরিয়াল পাওয়া যায়নি",
                        message = "নতুন বুকিং এলে এখানে দেখা যাবে।",
                        icon = Icons.Rounded.ConfirmationNumber,
                    )
                }
            } else {
                items(filtered, key = { it.id }) { booking ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_booking_${booking.serialNumber}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MintContainer,
                                ) {
                                    Text(
                                        text = booking.serialNumber,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                StatusChip(status = booking.status)
                            }

                            Text(
                                text = "রোগী: ${booking.patientName} (${FormatUtils.toBengaliDigits(booking.patientMobile)})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "ডাক্তার: ${booking.doctorName} • ${booking.doctorSpecialty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "তারিখ: ${FormatUtils.formatDateBn(booking.date)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "ফি: ${FormatUtils.formatTaka(booking.fee)}  |  কমিশন: ${FormatUtils.formatTaka(booking.commission)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = EmeraldDark,
                                    )
                                    Text(
                                        text = "পেমেন্ট: ${booking.paymentMethod}" +
                                            if (booking.transactionId.isNotBlank()) "  |  TrxID: ${booking.transactionId}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (booking.problemDescription.isNotBlank()) {
                                        Text(
                                            text = "সমস্যা: ${booking.problemDescription}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = "স্ট্যাটাস বদলান:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                BookingStatus.all.forEach { st ->
                                    val active = booking.status == st
                                    val activeColor = when (st) {
                                        BookingStatus.COMPLETED -> StatusDoneFg
                                        BookingStatus.CANCELLED -> StatusCancelledFg
                                        else -> StatusPendingFg
                                    }
                                    FilterChip(
                                        selected = active,
                                        onClick = { if (!active) onUpdateStatus(booking.id, st) },
                                        label = { Text(st) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = activeColor,
                                            selectedLabelColor = Color.White,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = active,
                                            borderColor = MintBorder,
                                            selectedBorderColor = activeColor,
                                        ),
                                        modifier = Modifier.testTag("admin_status_${booking.id}_$st"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
