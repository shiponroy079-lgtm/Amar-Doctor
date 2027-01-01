package com.example.ui.user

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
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
import com.example.data.FormatUtils
import com.example.data.PatientEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusChip
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledFg

@Composable
fun MySerialsScreen(
    activePatient: PatientEntity?,
    bookings: List<BookingEntity>,
    allowCancel: Boolean,
    onCancelBooking: (Int) -> Unit,
    onGoToDoctors: () -> Unit,
    onOpenRegistration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var statusFilter by remember { mutableStateOf("সব") }
    var bookingToCancel by remember { mutableStateOf<BookingEntity?>(null) }

    val filterOptions = remember { listOf("সব") + BookingStatus.all }
    val filtered = remember(bookings, statusFilter) {
        if (statusFilter == "সব") bookings else bookings.filter { it.status == statusFilter }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "আমার সিরিয়ালসমূহ",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (activePatient != null) {
                            "${activePatient.name} — মোট ${FormatUtils.toBengaliDigits(bookings.size)}টি বুকিং"
                        } else {
                            "আপনার বুক করা সব সিরিয়ালের তালিকা"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (activePatient != null) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filterOptions) { option ->
                            val selected = statusFilter == option
                            FilterChip(
                                selected = selected,
                                onClick = { statusFilter = option },
                                label = { Text(option) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MintBorder,
                                    selectedBorderColor = EmeraldPrimary,
                                ),
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (activePatient?.isBlocked == true) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StatusCancelledBg,
                        border = BorderStroke(1.dp, StatusCancelledFg.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = StatusCancelledFg)
                            Text(
                                text = "আপনার অ্যাকাউন্টটি অ্যাডমিন কর্তৃক সাময়িকভাবে ব্লক করা হয়েছে। নতুন সিরিয়াল নেওয়া যাবে না।",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusCancelledFg,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            when {
                activePatient == null -> {
                    item {
                        EmptyStateCard(
                            title = "এখনো রেজিস্ট্রেশন করা হয়নি",
                            message = "আপনার সিরিয়াল দেখতে এবং নতুন বুকিং করতে প্রথমে রোগী রেজিস্ট্রেশন সম্পন্ন করুন।",
                            icon = Icons.Rounded.ConfirmationNumber,
                            action = {
                                Button(
                                    onClick = onOpenRegistration,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("রেজিস্ট্রেশন করুন")
                                }
                            },
                        )
                    }
                }
                filtered.isEmpty() -> {
                    item {
                        EmptyStateCard(
                            title = "কোনো সিরিয়াল পাওয়া যায়নি",
                            message = "বিশেষজ্ঞ ডাক্তার তালিকা থেকে সহজেই নতুন সিরিয়াল বুক করুন।",
                            icon = Icons.Rounded.ConfirmationNumber,
                            action = {
                                Button(
                                    onClick = onGoToDoctors,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("ডাক্তার দেখুন")
                                }
                            },
                        )
                    }
                }
                else -> {
                    items(filtered, key = { it.id }) { booking ->
                        BookingCard(
                            booking = booking,
                            allowCancel = allowCancel,
                            onCancelClick = { bookingToCancel = booking },
                        )
                    }
                }
            }
        }
    }

    bookingToCancel?.let { target ->
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text("সিরিয়াল বাতিল করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("${target.doctorName}-এর সাথে আপনার ${target.serialNumber} নম্বর সিরিয়ালটি বাতিল করতে চান?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(target.id)
                        bookingToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCancelledFg),
                ) {
                    Text("হ্যাঁ, বাতিল করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("না", color = EmeraldPrimary)
                }
            },
            containerColor = Color.White,
        )
    }
}

@Composable
private fun BookingCard(
    booking: BookingEntity,
    allowCancel: Boolean,
    onCancelClick: () -> Unit,
) {
    val canCancel = allowCancel &&
        (booking.status == BookingStatus.PENDING || booking.status == BookingStatus.CONFIRMED)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_booking_${booking.serialNumber}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = MintContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = EmeraldDark, modifier = Modifier.size(16.dp))
                        Text(
                            text = booking.serialNumber,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark,
                        )
                    }
                }
                StatusChip(status = booking.status)
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = booking.doctorName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = booking.doctorSpecialty,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPrimary,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Apartment, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text(booking.hospitalName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text("তারিখ: ${FormatUtils.formatDateBn(booking.date)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Payment, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${booking.paymentMethod} • ${FormatUtils.formatTaka(booking.fee)}" +
                            if (booking.transactionId.isNotBlank()) " • TrxID: ${booking.transactionId}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (booking.problemDescription.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                ) {
                    Text("সমস্যা: ${booking.problemDescription}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            if (canCancel) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StatusCancelledFg.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cancel_booking_${booking.id}"),
                    ) {
                        Icon(Icons.Rounded.Cancel, contentDescription = null, tint = StatusCancelledFg, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("সিরিয়াল বাতিল", color = StatusCancelledFg)
                    }
                }
            }
        }
    }
}
