package com.example.appointmentbookingapp.presentation.ui.doctorHome

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.example.appointmentbookingapp.presentation.state.UiState
import com.example.appointmentbookingapp.presentation.ui.home.viewModel.HomeViewModel
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.appointmentbookingapp.R
import com.example.appointmentbookingapp.presentation.ui.chat.ChatListViewModel
import com.example.appointmentbookingapp.presentation.ui.appointment.AppointmentViewModel
import com.example.appointmentbookingapp.domain.model.AppointmentWithPatient
import com.example.appointmentbookingapp.domain.model.ChatListItem
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.domain.util.AppointmentStatusString
import com.example.appointmentbookingapp.util.Resource.*
import com.example.appointmentbookingapp.util.UserRole.DOCTOR

data class Appointment(
    val id: String,
    val patientName: String,
    val time: String,
    val reason: String,
    val status: AppointmentStatus
)

enum class AppointmentStatus {
    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELED
}

@Composable
fun DoctorHomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel(),
    chatViewModel: ChatListViewModel = hiltViewModel(),
    appointmentViewModel: AppointmentViewModel = hiltViewModel()
) {
    val doctorState by viewModel.currentDoctorState.collectAsState()

    // Map the Resource from ChatListViewModel to UiState for the UI
    val chatListResource by chatViewModel.chatList.collectAsState()
    val chatListState = when(chatListResource) {
        is Success -> UiState.Success((chatListResource as Success).data)
        is Loading -> UiState.Loading
        is Error -> UiState.Error((chatListResource as Error).message)
        else -> UiState.Initial
    }

    val appointmentsState by appointmentViewModel.appointmentsForDoctor.collectAsState()

    val bookingConfirmState by appointmentViewModel.bookingConfirmState.collectAsState()
    val bookingCancelState by appointmentViewModel.bookingCancelState.collectAsState()

    LaunchedEffect(bookingConfirmState, bookingCancelState) {
        if (bookingConfirmState is UiState.Success || bookingCancelState is UiState.Success) {
            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
            currentUserId?.let {
                appointmentViewModel.getAppointmentsForDoctor()
            }
        }
    }
    val currentUserId = remember { FirebaseAuth.getInstance().currentUser?.uid }


    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(currentUserId, lifecycleOwner) {
        currentUserId?.let { uid ->
            viewModel.getDoctorById(uid)
            appointmentViewModel.getAppointmentsForDoctor()

            // This ensures every time you see the Home Screen, the unread count is updated
            chatViewModel.getChatList(DOCTOR)
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        when (val state = doctorState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success<*> -> {
                val doctor = state.data as? DoctorItem

                if (doctor != null) {
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        DoctorHeaderSection(doctorName = doctor.name, profileUrl = doctor.imageUrl)

                        Spacer(modifier = Modifier.height(24.dp))

                        // 2. Dynamic Last Message Preview
                        RecentConversationsSection(navController, chatListState)

                        Spacer(modifier = Modifier.height(24.dp))

                        // 3. Real Pending Approvals
                        PendingApprovalsSection(
                            navController = navController,
                            state = appointmentsState,
                            appointmentViewModel = appointmentViewModel // Pass the viewmodel
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // 4. Dynamic Today's Appointments (Next 2)
                        UpcomingAppointmentsSection(navController, appointmentsState)

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${state.message}", color = Color.Red)
                }
            }
            else -> {}
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorHeaderSection(
    doctorName: String,
    profileUrl: String = "",
    chatListViewModel: ChatListViewModel = hiltViewModel(),
    appointmentViewModel: AppointmentViewModel = hiltViewModel()
) {
    val chatListResource by chatListViewModel.chatList.collectAsState()
    val appointmentsState by appointmentViewModel.appointmentsForDoctor.collectAsState()

    val totalNotificationCount = remember(chatListResource, appointmentsState) {
        val chats = if (chatListResource is Success) {
            (chatListResource as Success).data.sumOf { it.unreadCount }
        } else 0

        val appts = if (appointmentsState is UiState.Success) {
            (appointmentsState as UiState.Success).data.count { item ->
                val app = item?.appointment
                app?.status == AppointmentStatusString.PENDING && app.isSeen == false
            }
        } else 0

        chats + appts
    }

    val unreadCount = remember(chatListResource) {
        if (chatListResource is Success) {
            (chatListResource as Success)
                .data.sumOf { it.unreadCount }
        } else 0
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Welcome back,",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = doctorName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // BELL ICON WITH BADGE
        BadgedBox(
            badge = {
                if (totalNotificationCount > 0) {
                    Badge(containerColor = Color.Red) {
                        Text(totalNotificationCount.toString(), color = Color.White)
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = null,
                modifier = Modifier
                    .size(30.dp)
                    .padding(end = 4.dp),
                tint = colorResource(R.color.colorPrimary)
            )
        }

        Spacer(Modifier.width(8.dp))

        AsyncImage(
            model = if (profileUrl.isEmpty()) R.drawable.demo_user else profileUrl,
            contentDescription = "Profile Picture",
            placeholder = painterResource(R.drawable.demo_user),
            error = painterResource(R.drawable.demo_user),
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentScale = ContentScale.Crop
        )
    }
}


@Composable
fun PendingApprovalsSection(
navController: NavController,
state: UiState<List<AppointmentWithPatient?>>,
appointmentViewModel: AppointmentViewModel // Add this parameter
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Pending Approvals", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (state is UiState.Success) {
            val pending = state.data.filter { it?.appointment?.status == "pending" }
            if (pending.isEmpty()) {
                Text("No new appointment requests.", color = Color.Gray)
            } else {
                pending.take(2).forEach { item ->
                    item?.let {
                        val originalAppointment = it.appointment
                        val dummy = Appointment(
                            originalAppointment.appointmentId,
                            it.patient?.name ?: "Unknown",
                            originalAppointment.timeSlot,
                            "Consultation",
                            AppointmentStatus.PENDING
                        )

                        AppointmentRequestCard(
                            request = dummy,
                            onApprove = {
                                // CALL VIEWMODEL TO APPROVE
                                appointmentViewModel.confirmAppointment(originalAppointment)
                            },
                            onDecline = {
                                // CALL VIEWMODEL TO CANCEL
                                appointmentViewModel.cancelAppointment(originalAppointment)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        } else if (state is UiState.Loading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun AppointmentRequestCard(request: Appointment, onApprove: () -> Unit, onDecline: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = request.patientName, style = MaterialTheme.typography.titleMedium)
            Text(text = "Time: ${request.time}", color = Color.Gray)
            Text(text = "Reason: ${request.reason}", color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(onClick = onApprove) {
                    Text("Approve")
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = onDecline) {
                    Text("Decline")
                }
            }
        }
    }
}

@Composable
fun UpcomingAppointmentsSection(navController: NavController, state: UiState<List<AppointmentWithPatient?>>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Today's Appointments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        if (state is UiState.Success) {
            val currentHour = java.time.LocalTime.now().hour

            val upcomingToday = state.data.filter { item ->
                val app = item?.appointment
                val isConfirmed = app?.status == "confirmed"
                val isToday = android.text.format.DateUtils.isToday(app?.appointmentDate?.time ?: 0)

                // Calculate if slot hour is >= current hour
                val hour = try {
                    val h = app?.timeSlot?.split("-")?.get(0)?.toInt() ?: 0
                    if (app?.timeSlot?.contains("PM") == true && h != 12) h + 12 else h
                } catch(e: Exception) { 0 }

                isConfirmed && isToday && hour >= currentHour
            }.sortedBy { it?.appointment?.timeSlot }.take(2) // Show only next 2

            if (upcomingToday.isEmpty()) {
                Text("No more appointments for today.", color = Color.Gray)
            } else {
                upcomingToday.forEach { item ->
                    item?.let {
                        val dummy = Appointment(it.appointment.appointmentId, it.patient?.name ?: "Unknown", it.appointment.timeSlot, "Consultation", AppointmentStatus.CONFIRMED)
                        UpcomingAppointmentCard(appointment = dummy)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingAppointmentCard(appointment: Appointment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = appointment.patientName, style = MaterialTheme.typography.titleMedium)
                Text(text = appointment.reason, color = Color.Gray)
            }
            Text(text = appointment.time, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
@Composable
fun RecentConversationsSection(
    navController: NavController,
    state: UiState<List<Any?>>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Recent Conversations",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { navController.navigate("ChatListScreen") }) {
                Text("See All")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (state) {
            is UiState.Success<*> -> {
                val chats = (state.data as? List<*>)
                    ?.filterIsInstance<ChatListItem>()
                    ?.sortedByDescending { it.timestamp } ?: emptyList()

                if (chats.isEmpty()) {
                    Text("No recent messages", color = Color.Gray)
                } else {
                    chats.take(2).forEach { chat ->
                        ConversationItemUI(navController, chat)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
            else -> {}
        }
    }
}

@Composable
fun ConversationItemUI(
    navController: NavController,
    chat: ChatListItem
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("ChatListScreen") },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.patient?.name ?: chat.doctor?.name ?: "User",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // The Unread Badge
                if (chat.unreadCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = chat.unreadCount.toString(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // BOTTOM ROW: Last Message
            Text(
                text = chat.lastMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DoctorHomeScreenPreview() {

    DoctorHomeScreen(navController = rememberNavController())
}