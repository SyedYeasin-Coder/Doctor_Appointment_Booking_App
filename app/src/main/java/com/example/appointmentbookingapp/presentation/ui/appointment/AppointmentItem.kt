package com.example.appointmentbookingapp.presentation.ui.appointment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import coil3.compose.AsyncImage
import com.example.appointmentbookingapp.R
import com.example.appointmentbookingapp.domain.model.Appointment
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.model.User
import com.example.appointmentbookingapp.domain.util.AppointmentStatusString
import com.example.appointmentbookingapp.util.UserRole
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AppointmentItem(
    appointment: Appointment,
    doctorItem: DoctorItem?,
    user: User?,
    userRole: String,
    onClick: () -> Unit,
    onCancelClick:() -> Unit,
    onRescheduleClick:() -> Unit,
    onConfirmClick: () -> Unit
) {

    val appointmentDate = appointment.appointmentDate
    val appointmentTime = appointment.timeSlot
    val formatedDate = appointmentDate.let {
        SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH).format(it!!)
    }
    // Calculate if the appointment has passed
    val currentHour = java.time.LocalTime.now().hour
    val isToday = android.text.format.DateUtils.isToday(appointmentDate?.time ?: 0)

    // Helper to get start hour (Re-use the getStartHour logic we discussed)
    val slotStartHour = try {
        val hourPart = appointment.timeSlot.split("-")[0].toInt()
        val isPM = appointment.timeSlot.contains("PM")
        when {
            isPM && hourPart != 12 -> hourPart + 12
            !isPM && hourPart == 12 -> 0
            else -> hourPart
        }
    } catch (e: Exception) { 0 }

    val isPassed = isToday && slotStartHour <= currentHour

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.lightPurple))
            .padding(8.dp)
            .clickable { onClick() },
    ) {
        Text(
            text = "$formatedDate   -   $appointmentTime",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Black
        )
        HorizontalDivider(thickness = 1.dp)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),

            ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorResource(R.color.lightPurple))

            ) {
                AsyncImage(
                    modifier = Modifier
                        .matchParentSize()
                        .align(Alignment.Center),
                    model = doctorItem?.imageUrl ?: user?.profileUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = doctorItem?.name ?: user?.name ?: "Unknown",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )
                Spacer(Modifier.height(4.dp))

                // Status Badge
                val statusColor = when (appointment.status) {
                    AppointmentStatusString.PENDING -> Color(0xFFFF9800)   // Orange
                    AppointmentStatusString.CONFIRMED -> Color(0xFF4CAF50) // Green
                    AppointmentStatusString.CANCELLED -> Color.Red         // Red
                    else -> Color.Gray
                }

                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = appointment.status,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = doctorItem?.docCategory ?: "",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black
                )
            }
        }
        HorizontalDivider(thickness = 1.dp)

        // --- BUTTONS ROW ---
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp), // Reduced spacing to give more room
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CANCEL BUTTON
            Button(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp), // Set a fixed height
                onClick = { onCancelClick() },
                contentPadding = PaddingValues(horizontal = 4.dp), // Minimize internal padding
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.LightGray,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = "Cancel",
                    fontSize = 11.sp, // Reduced font size
                    maxLines = 1,
                    softWrap = false
                )
            }

            // RESCHEDULE BUTTON
            Button(
                modifier = Modifier
                    .weight(1.2f)
                    .height(36.dp), // Give Reschedule slightly more weight
                onClick = { onRescheduleClick() },
                contentPadding = PaddingValues(horizontal = 4.dp), // Minimize internal padding
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.darkPurple),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Reschedule",
                    fontSize = 11.sp, // Reduced font size
                    maxLines = 1,
                    softWrap = false // Forces text to stay on one line
                )
            }

            // CONFIRM BUTTON (Only for Doctors and only if PENDING)
            if (userRole == UserRole.DOCTOR && appointment.status == AppointmentStatusString.PENDING) {
                Button(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    onClick = { onConfirmClick() },
                    enabled = !isPassed,
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        disabledContainerColor = Color.Gray,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (isPassed) "Expired" else "Confirm",
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
