package com.example.appointmentbookingapp.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appointmentbookingapp.presentation.ui.allCategories.AllDoctorCategories
import com.example.appointmentbookingapp.presentation.ui.allDoctors.DoctorScreen
import com.example.appointmentbookingapp.presentation.ui.appointment.BookAppointmentScreen
import com.example.appointmentbookingapp.presentation.ui.appointment.MyAppointments
import com.example.appointmentbookingapp.presentation.ui.auth.AuthViewModel
import com.example.appointmentbookingapp.presentation.ui.auth.SignInScreen
import com.example.appointmentbookingapp.presentation.ui.auth.SignupScreen
import com.example.appointmentbookingapp.presentation.ui.chat.ChatListScreen
import com.example.appointmentbookingapp.presentation.ui.chat.ChatScreen
import com.example.appointmentbookingapp.presentation.ui.doctorDetail.DocDetailScreen
import com.example.appointmentbookingapp.presentation.ui.doctorHome.DoctorHomeScreen
import com.example.appointmentbookingapp.presentation.ui.favorite.FavoriteScreen
import com.example.appointmentbookingapp.presentation.ui.home.HomeScreen
import com.example.appointmentbookingapp.presentation.ui.home.viewModel.SharedDoctorViewModel
import com.example.appointmentbookingapp.presentation.ui.navigation.BottomNavigationBar
import com.example.appointmentbookingapp.presentation.ui.profile.CompleteProfileScreen
import com.example.appointmentbookingapp.presentation.ui.profile.ProfileScreen
import com.example.appointmentbookingapp.presentation.ui.roleselection.RoleSelectionScreen
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.AppointmentSharedViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.DoctorChatSharedViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.SharedCategoryViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.UserRoleSharedViewModel
import com.example.appointmentbookingapp.util.UserRole

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainApp(startDestination: String) {
    val navController = rememberNavController()


    val roleSharedViewModel: UserRoleSharedViewModel = hiltViewModel()
    val sharedDoctorViewModel: SharedDoctorViewModel = hiltViewModel()
    val sharedCategoryViewModel: SharedCategoryViewModel = hiltViewModel()
    val doctorChatSharedViewModel: DoctorChatSharedViewModel = hiltViewModel()
    val appointmentSharedViewModel: AppointmentSharedViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    // Observe user role to update the Bottom Bar dynamically
    val userRolee by roleSharedViewModel.userRole.collectAsState()

    val bottomBarScreens = if (userRolee == UserRole.DOCTOR) {
        listOf("DoctorHomeScreen", "ChatListScreen", "MyAppointmentsScreen", "ProfileScreen")
    } else {
        listOf("HomeScreen", "ChatListScreen", "MyAppointmentsScreen", "ProfileScreen")
    }

    val showBottomBar = currentRoute in bottomBarScreens
    val bottomPadding = if (showBottomBar) 80.dp else 0.dp

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController = navController, userRole = userRolee)
            }
        }) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(bottom = bottomPadding)
        ) {
            composable("SignUp") { SignupScreen(navController, authViewModel, roleSharedViewModel) }
            composable("SignIn") { SignInScreen(navController, authViewModel, roleSharedViewModel) }

            composable("HomeScreen") {
                // 2. DATA VIEWMODELS initialized here are scoped to this route.
                // They get destroyed and recreated when you log out and log back in.
                HomeScreen(
                    navController,
                    sharedDoctorViewModel,
                    hiltViewModel(), // homeViewModel (Fresh)
                    hiltViewModel(), // favoriteViewModel (Fresh)
                    hiltViewModel(), // profileViewModel (Fresh)
                    sharedCategoryViewModel
                )
            }

            composable("DoctorDetail") {
                DocDetailScreen(
                    navController,
                    sharedDoctorViewModel,
                    hiltViewModel(), // favoriteViewModel (Fresh)
                    doctorChatSharedViewModel
                )
            }

            composable("BookAppointment/{doctorId}") { backStackEntry ->
                val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
                BookAppointmentScreen(navController, sharedDoctorViewModel, doctorId)
            }

            composable("AllDoctorCategories") {
                // homeViewModel initialized locally
                AllDoctorCategories(navController, hiltViewModel(), sharedCategoryViewModel)
            }

            composable("DoctorScreen") {
                DoctorScreen(
                    navController,
                    hiltViewModel(), // homeViewModel
                    sharedDoctorViewModel,
                    hiltViewModel(), // favoriteViewModel
                    sharedCategoryViewModel
                )
            }

            composable("FavoriteScreen") {
                FavoriteScreen(navController, sharedDoctorViewModel, hiltViewModel())
            }

            composable("ProfileScreen") {
                ProfileScreen(
                    navController = navController,
                    profileViewModel = hiltViewModel(),
                    roleSharedViewModel = roleSharedViewModel // Pass this here
                )
            }

            composable("MyAppointmentsScreen") {
                MyAppointments(
                    navController = navController,
                    appointmentViewModel = hiltViewModel(), // Fresh data
                    appointmentSharedViewModel = appointmentSharedViewModel,
                    userRoleSharedViewModel = roleSharedViewModel,
                    sharedDoctorViewModel = sharedDoctorViewModel
                )
            }

            composable("ChatListScreen") {
                ChatListScreen(
                    navController,
                    hiltViewModel(), // chatListViewModel (Fresh)
                    doctorChatSharedViewModel,
                    roleSharedViewModel
                )
            }

            composable("ChatScreen") {
                ChatScreen(navController, hiltViewModel(), doctorChatSharedViewModel)
            }

            composable("DoctorHomeScreen") {
                DoctorHomeScreen(
                    navController = navController,
                    viewModel = hiltViewModel(),     // Fresh data
                    chatViewModel = hiltViewModel(), // Fresh data
                    appointmentViewModel = hiltViewModel() // Fresh data
                )
            }

            composable("RoleSelectionScreen") {
                RoleSelectionScreen(navController, roleSharedViewModel)
            }

            composable("CompleteProfileScreen") {
                CompleteProfileScreen(navController, authViewModel, roleSharedViewModel)
            }
        }
    }
}
