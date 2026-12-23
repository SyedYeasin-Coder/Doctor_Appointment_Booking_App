package com.example.appointmentbookingapp.presentation.ui.appointment

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appointmentbookingapp.domain.model.Appointment
import com.example.appointmentbookingapp.domain.model.AppointmentWithDoctor
import com.example.appointmentbookingapp.domain.model.AppointmentWithPatient
import com.example.appointmentbookingapp.domain.util.AppointmentStatusString
import com.example.appointmentbookingapp.presentation.state.UiState
import com.example.appointmentbookingapp.presentation.ui.components.CancelBookingDialog
import com.example.appointmentbookingapp.presentation.ui.home.viewModel.SharedDoctorViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.AppointmentSharedViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.UserRoleSharedViewModel
import com.example.appointmentbookingapp.util.UserRole
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppointments(
    navController: NavController,
    appointmentViewModel: AppointmentViewModel,
    appointmentSharedViewModel: AppointmentSharedViewModel,
    userRoleSharedViewModel: UserRoleSharedViewModel,
    sharedDoctorViewModel: SharedDoctorViewModel
) {
    val context = LocalContext.current

    val appointmentsForPatientState by appointmentViewModel.appointmentsForPatient.collectAsState()
    val appointmentsForDoctorState by appointmentViewModel.appointmentsForDoctor.collectAsState()
    val bookingCancelState by appointmentViewModel.bookingCancelState.collectAsState()
    val userRole by userRoleSharedViewModel.userRole.collectAsState()
    val scope = rememberCoroutineScope()

    Log.d("MyAppointments", "userRole: $userRole")
    var appointmentToCancel by remember { mutableStateOf<Appointment?>(null) }
    val tabItem = listOf("Upcoming", "Approved", "Cancelled")
    var isRefreshing by remember { mutableStateOf(false) }

    // 2. Handle refresh logic
    val onRefresh: () -> Unit = {
        isRefreshing = true
        if (userRole == UserRole.PATIENT) {
            appointmentViewModel.getAppointments()
        } else {
            appointmentViewModel.getAppointmentsForDoctor()
        }
    }
    // 3. Reset refreshing icon when data arrives
    LaunchedEffect(appointmentsForPatientState, appointmentsForDoctorState) {
        if (appointmentsForPatientState !is UiState.Loading &&
            appointmentsForDoctorState !is UiState.Loading) {
            isRefreshing = false
        }
    }
    // Refresh when a cancellation is successful
    LaunchedEffect(bookingCancelState) {
        if (bookingCancelState is UiState.Success) {
            // Automatically refresh the list
            if (userRole == UserRole.PATIENT) {
                appointmentViewModel.getAppointments()
            } else {
                appointmentViewModel.getAppointmentsForDoctor()
            }
            appointmentToCancel = null
            Toast.makeText(context, "Booking canceled", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {    if (userRole == UserRole.PATIENT) {
        appointmentViewModel.getAppointments()
    } else {
        appointmentViewModel.getAppointmentsForDoctor()
    }
        // ADD THIS:
        appointmentViewModel.markAllAppointmentsAsSeen(userRole)
    }

    val bookingConfirmState by appointmentViewModel.bookingConfirmState.collectAsState()

    LaunchedEffect(bookingConfirmState) {
        if (bookingConfirmState is UiState.Success) {
            // Automatically refresh the list
            if (userRole == UserRole.PATIENT) {
                appointmentViewModel.getAppointments()
            } else {
                appointmentViewModel.getAppointmentsForDoctor()
            }
            Toast.makeText(context, "Appointment Confirmed", Toast.LENGTH_SHORT).show()
        }
    }
    appointmentToCancel?.let { appointmentItem ->
        CancelBookingDialog(
            onDismiss = { appointmentToCancel = null },
            onCancelBooking = {
                appointmentViewModel.cancelAppointment(appointmentItem)
                appointmentToCancel = null
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Appointments", fontWeight = FontWeight.Bold) }
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val pagerState = rememberPagerState(initialPage = 0) { tabItem.size }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
            ) {
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                ) {
                    tabItem.forEachIndexed { index, title ->
                        Tab(
                            text = {
                                Text(
                                    title, color = if (pagerState.currentPage == index) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            },
                            selected = pagerState.currentPage == index,
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    val status = when (page) {
                        0 -> AppointmentStatusString.PENDING    // "Upcoming" tab
                        1 -> AppointmentStatusString.CONFIRMED  // "Approved" tab (Fixed hardcoded string)
                        2 -> AppointmentStatusString.CANCELLED  // "Cancelled" tab
                        else -> AppointmentStatusString.PENDING
                    }

                    val uiState = if (userRole == UserRole.PATIENT) {
                        appointmentsForPatientState.filterByStatusOrSelf {
                            it is AppointmentWithDoctor && it.appointment.status == status
                        }.let { state ->
                            if (state is UiState.Success) {
                                UiState.Success(state.data.sortedByDescending {
                                    (it as? AppointmentWithDoctor)?.appointment?.appointmentDate
                                })
                            } else state
                        }
                    } else {
                        // DOCTOR LOGIC:
                        appointmentsForDoctorState.filterByStatusOrSelf {
                            // This ensures the doctor sees the same "cancelled" status as the patient
                            it is AppointmentWithPatient && it.appointment.status == status
                        }.let { state ->
                            if (state is UiState.Success) {
                                UiState.Success(state.data.sortedByDescending {
                                    (it as? AppointmentWithPatient)?.appointment?.appointmentDate
                                })
                            } else state
                        }
                    }

                    AppointmentList(
                        uiState = uiState,
                        userRole = userRole,    onCancel = { appointmentToCancel = it },
                        onItemClick = { item ->
                            if (userRole == UserRole.PATIENT && item is AppointmentWithDoctor) {
                                item.doctor?.let { doctor ->
                                    scope.launch {
                                        sharedDoctorViewModel.setSelectedDoctor(doctor)
                                        navController.navigate("DoctorDetail")
                                    }
                                }
                            } else if (userRole == UserRole.DOCTOR && item is AppointmentWithPatient) {
                                Log.d("MyAppointments", "Doctor clicked on patient: ${item.patient?.name}")
                            }
                        },
                        navController = navController,
                        appointmentViewModel = appointmentViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun AppointmentList(
    uiState: UiState<List<Any?>>,
    userRole: String,
    onCancel: (Appointment) -> Unit,
    onItemClick: (Any) -> Unit,
    navController: NavController,
    appointmentViewModel: AppointmentViewModel
) {
    when (uiState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is UiState.Success -> {
            val appointments = uiState.data
            if (appointments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No appointments found.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
                ) {
                    items(appointments) { item ->
                        item?.let {
                            when (it) {
                                is AppointmentWithDoctor -> {
                                    if (userRole == UserRole.PATIENT) {
                                        AppointmentItem(
                                            appointment = it.appointment,
                                            doctorItem = it.doctor,
                                            user = null,
                                            userRole = userRole,
                                            onClick = { onItemClick(it) },
                                            onCancelClick = { onCancel(it.appointment) },
                                            onRescheduleClick = {
                                                navController.navigate("BookAppointment/${it.appointment.doctorId}")
                                            },
                                            onConfirmClick = {}
                                        )
                                    }
                                }

                                is AppointmentWithPatient -> {
                                    if (userRole == UserRole.DOCTOR) {
                                        AppointmentItem(
                                            appointment = it.appointment,
                                            doctorItem = null,
                                            user = it.patient,
                                            userRole = userRole,
                                            onClick = { onItemClick(it) },
                                            onCancelClick = { onCancel(it.appointment) },
                                            onRescheduleClick = {
                                                navController.navigate("BookAppointment/${it.appointment.doctorId}")
                                            },
                                            onConfirmClick = {
                                                appointmentViewModel.confirmAppointment(it.appointment)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Failed to load appointments: ${uiState.message}", color = Color.Red)
            }
        }

        else -> {}
    }
}


fun <T> UiState<List<T>>.filterByStatusOrSelf(filter: (T) -> Boolean): UiState<List<T>> {
    return when (this) {
        is UiState.Success -> UiState.Success(this.data.filter(filter))
        else -> this
    }
}



