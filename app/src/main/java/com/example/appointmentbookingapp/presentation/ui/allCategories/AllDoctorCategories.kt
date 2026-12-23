package com.example.appointmentbookingapp.presentation.ui.allCategories

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells.Fixed
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.appointmentbookingapp.presentation.state.UiState
import com.example.appointmentbookingapp.presentation.ui.home.viewModel.HomeViewModel
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.SharedCategoryViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.example.appointmentbookingapp.R
import com.example.appointmentbookingapp.domain.model.DoctorCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllDoctorCategories(
    navController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel(),
    sharedCategoryViewModel: SharedCategoryViewModel = viewModel()
) {
    val allCategories by viewModel.allCategoriesState.collectAsState()

    Scaffold(
        Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Doctor Categories", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { contentPadding ->

        when (val state = allCategories) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Failed to fetch server time.",
                        color = Color.Red
                    )
                }
            }

            is UiState.Success -> {
                val categoryList = state.data
                LazyVerticalGrid(
                        columns = Fixed(3),
                modifier = Modifier
                    .padding(contentPadding)
                    .padding(8.dp)
                ) {
                    items(categoryList.size) { index ->
                        val category = categoryList[index]
                        // We are now calling the local CategoryItem defined below
                        CategoryItem(category) {
                            sharedCategoryViewModel.setSelectedCategory(category.label)
                            navController.navigate("DoctorScreen")
                        }
                    }
                }
            }else -> {}

        }
    }

}
@Composable
private fun CategoryItem(category: DoctorCategory, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colorResource(R.color.colorPrimary).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = getLocalCategoryIcon(category.label)),
                contentDescription = category.label,
                modifier = Modifier.size(45.dp)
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
    return when (label.trim().lowercase()) {
        "psychiatrist" -> R.drawable.psychiatrist
        "orthopedic" -> R.drawable.orthopedics
        "dermatologist" -> R.drawable.dermatology
        "pediatrician" -> R.drawable.pediatrics
        "eye specialist" -> R.drawable.eyedrop
        "neurologist" -> R.drawable.neurology
        "cardiologist" -> R.drawable.cardiology
        "dentist" -> R.drawable.dentistry
        "gastroenterologist" -> R.drawable.gastroenterologist
        else -> R.drawable.demo_user
    }
}
