package com.example.appointmentbookingapp.presentation.ui.home

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.appointmentbookingapp.R
import com.example.appointmentbookingapp.domain.model.DoctorCategory
import com.example.appointmentbookingapp.domain.model.DoctorItem
import com.example.appointmentbookingapp.presentation.state.UiState
import com.example.appointmentbookingapp.presentation.ui.components.DocCard
import com.example.appointmentbookingapp.presentation.ui.components.SearchDoctorField
import com.example.appointmentbookingapp.presentation.ui.favorite.viewModel.FavoriteViewModel
import com.example.appointmentbookingapp.presentation.ui.home.viewModel.HomeViewModel
import com.example.appointmentbookingapp.presentation.ui.home.viewModel.SharedDoctorViewModel
import com.example.appointmentbookingapp.presentation.ui.profile.ProfileViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.SharedCategoryViewModel
import kotlinx.coroutines.launch
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.ColorFilter
import androidx.core.graphics.toColorInt
import com.example.appointmentbookingapp.domain.model.AppointmentWithDoctor
import com.example.appointmentbookingapp.presentation.ui.appointment.AppointmentViewModel
import com.example.appointmentbookingapp.presentation.ui.chat.ChatListViewModel
import com.example.appointmentbookingapp.util.ChatUtils.generateChatId

@Composable
fun HomeScreen(
    navController: NavHostController,
    sharedDoctorViewModel: SharedDoctorViewModel,
    homeViewModel: HomeViewModel,
    favoriteViewModel: FavoriteViewModel,
    profileViewModel: ProfileViewModel,
    sharedCategoryViewModel: SharedCategoryViewModel
) {

    val userName by profileViewModel.userName.collectAsState()
    val profileImageUrl by profileViewModel.photoUrl.collectAsState()
    val bannerState by homeViewModel.bannerFlow.collectAsState()
    val doctorState by homeViewModel.topDoctorState.collectAsState()
    val categoryState by homeViewModel.categories.collectAsState()

    val favoriteIds by favoriteViewModel.favoriteIds.collectAsState()

    var search by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            HomeHeaderSection(profileViewModel)
            Spacer(modifier = Modifier.height(16.dp))

            SearchSection(navController, sharedCategoryViewModel)
            Spacer(modifier = Modifier.height(16.dp))

            BannerSection {
                navController.navigate("DoctorScreen")
            }
            Spacer(modifier = Modifier.height(16.dp))

            CategorySection(categoryState, navController, sharedCategoryViewModel)
            Spacer(modifier = Modifier.height(16.dp))

            DoctorSection(
                state = doctorState,
                onDoctorClick = { currentDoctor ->
                    scope.launch {
                        sharedDoctorViewModel.setSelectedDoctor(currentDoctor)
                    }
                    navController.navigate("DoctorDetail")
                    Log.d("HomeScreen", "HomeScreen: ${currentDoctor.id}")
                },
                onSeeAllClicked = {
                    sharedCategoryViewModel.setSelectedCategory(null)
                    navController.navigate("DoctorScreen")
                },
                favoriteViewModel = favoriteViewModel,
                favoriteIds = favoriteIds
            )
            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeHeaderSection(
    profileViewModel: ProfileViewModel = hiltViewModel(),
    chatListViewModel: ChatListViewModel = hiltViewModel(),
    appointmentViewModel: AppointmentViewModel = hiltViewModel()
) {
    val userName by profileViewModel.userName.collectAsState()
    val profileUrl by profileViewModel.photoUrl.collectAsState()

    val chatListResource by chatListViewModel.chatList.collectAsState()
    val appointmentsState by appointmentViewModel.appointmentsForPatient.collectAsState()

    val totalNotificationCount = remember(chatListResource, appointmentsState) {
        val chats = if (chatListResource is com.example.appointmentbookingapp.util.Resource.Success) {
            (chatListResource as com.example.appointmentbookingapp.util.Resource.Success).data.sumOf { it.unreadCount }
        } else 0

        val appts = if (appointmentsState is UiState.Success) {
            (appointmentsState as UiState.Success).data.count {
                val status = (it as? AppointmentWithDoctor)?.appointment?.status
                status == com.example.appointmentbookingapp.domain.util.AppointmentStatusString.CONFIRMED
            }
        } else 0

        chats + appts
    }

    // Calculate total unread count from all conversations
    val unreadCount = remember(chatListResource) {
        if (chatListResource is com.example.appointmentbookingapp.util.Resource.Success) {
            (chatListResource as com.example.appointmentbookingapp.util.Resource.Success)
                .data.sumOf { it.unreadCount }
        } else 0
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = if (profileUrl.isNullOrEmpty()) R.drawable.demo_user else profileUrl,
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.demo_user),
            error = painterResource(R.drawable.demo_user)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Hi, Welcome Back,", color = colorResource(id = R.color.gray), style = MaterialTheme.typography.bodySmall)
            Text(
                text = userName ?: "Guest",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // NOTIFICATION BELL WITH BADGE
        BadgedBox(
            badge = {
                if (totalNotificationCount > 0) {
                    Badge(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ) {
                        Text(totalNotificationCount.toString())
                    }
                }
            },
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "Notifications",
                modifier = Modifier.size(28.dp),
                tint = colorResource(R.color.colorPrimary)
            )
        }
    }
}

@Composable
fun SearchSection(navController: NavController, sharedCategoryViewModel: SharedCategoryViewModel) {
    var searchText by remember { mutableStateOf("") }

    SearchDoctorField(
        value = searchText,
        onValueChange = { searchText = it },
        onSearchClick = {
            if (searchText.isNotEmpty()) {
                sharedCategoryViewModel.setSearchQuery(searchText)
                navController.navigate("DoctorScreen")
            }
        }
    )
}

@Composable
fun BannerSection(onNearbyClick: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box {
            // 1. Static Local Banner Image
            Image(
                painter = painterResource(id = R.drawable.banner), // Put your banner image in drawables
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 2. Overlay with Text and Button
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)) // Dark tint to make text pop
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Find Best Doctors\nNear Your Location",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        // FIX: Open Google Maps search for doctors
                        val gmmIntentUri = Uri.parse("geo:0,0?q=doctors")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                        mapIntent.setPackage("com.google.android.apps.maps")
                        context.startActivity(mapIntent)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.colorPrimary),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Show Doctors Near Me", fontSize = 12.sp)
                }
            }
        }
    }
}

// Fallback UI if Firebase data fails
@Composable
fun LocalStaticBanner(onNearbyClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.colorPrimary).copy(alpha = 0.1f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.Center) {
            Text("Looking for help?", fontWeight = FontWeight.Bold)
            Button(onClick = onNearbyClick) { Text("Show Doctors Near Me") }
        }
    }
}

@Composable
fun CategorySection(
    categoryState: UiState<List<DoctorCategory>>,
    navController: NavHostController,
    sharedCategoryViewModel: SharedCategoryViewModel
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "See All",
                style = MaterialTheme.typography.titleSmall,
                color = colorResource(id = R.color.gray),
                modifier = Modifier.clickable {
                    navController.navigate("AllDoctorCategories")
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (categoryState) {
            is UiState.Loading -> CircularProgressIndicator()
            is UiState.Success -> {
                // Use LazyRow so categories are scrollable horizontally
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categoryState.data.size) { index ->
                        val category = categoryState.data[index]
                        // Inside CategorySection loop
                        CategoryItem(
                            category = category,
                            onClick = {
                                sharedCategoryViewModel.setSelectedCategory(category.label)
                                navController.navigate("DoctorScreen")
                            }
                        )
                    }
                }
            }
            else -> {}
        }
    }
}



@Composable
fun DoctorSection(
    state: UiState<List<DoctorItem>>,
    onDoctorClick: (DoctorItem) -> Unit,
    onSeeAllClicked: () -> Unit,
    favoriteViewModel: FavoriteViewModel,
    favoriteIds: Set<String>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Doctors",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground

        )
        Text(
            text = "See All",
            style = MaterialTheme.typography.titleSmall,
            color = colorResource(id = R.color.gray),
            modifier = Modifier.clickable {
                onSeeAllClicked()
            }
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    when (state) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is UiState.Success -> {
            val topDoctors = state.data

            topDoctors.forEach { doctor ->
                Spacer(modifier = Modifier.height(8.dp))
                val favorite = favoriteIds.contains(doctor.id)

                DocCard(
                    doctor = doctor,
                    onClick = { onDoctorClick(doctor) },
                    isFavorite = favorite,
                    onToggleFavorite = { favoriteViewModel.toggleFavorite(doctor) }
                )
            }
        }

        is UiState.Error -> Text("Failed to load doctors", color = Color.Red)
        else -> {}

    }
}
@Composable
fun CategoryItem(category: com.example.appointmentbookingapp.domain.model.DoctorCategory, onClick: () -> Unit) {
    // This Log will tell us exactly what text is coming from Firebase
    LaunchedEffect(category.label) {
        Log.d("CategoryDebug", "Loading icon for: '${category.label}'")
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(4.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    try {
                        Color(category.backgroundColor.toColorInt()).copy(alpha = 0.2f)
                    } catch (e: Exception) {
                        colorResource(R.color.colorPrimary).copy(alpha = 0.1f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            // FORCE LOCAL DRAWABLE
            Image(
                painter = painterResource(id = getLocalCategoryIcon(category.label)),
                contentDescription = category.label,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}
private fun getLocalCategoryIcon(label: String): Int {
    // Cleanup the string to ensure a match
    return when (label.trim().lowercase()) {
        "psychiatrist" -> R.drawable.psychiatrist
        "orthopedic" -> R.drawable.orthopedics
        "dermatologist" -> R.drawable.dermatology
        "pediatrician" -> R.drawable.pediatrics
        "cardiologist" -> R.drawable.cardiology
        "neurologist" -> R.drawable.neurology
        "dentist" -> R.drawable.dentistry
        "gastroenterologist" -> R.drawable.gastroenterologist
        "eye specialist" -> R.drawable.eyedrop
        else -> {
            Log.e("CategoryDebug", "No local icon found for: $label")
            R.drawable.demo_user // Fallback
        }
    }
}
