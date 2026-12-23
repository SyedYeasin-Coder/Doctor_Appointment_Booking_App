package com.example.appointmentbookingapp.presentation.ui.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.appointmentbookingapp.R
import com.example.appointmentbookingapp.domain.model.DoctorExtras
import com.example.appointmentbookingapp.presentation.state.UiState
import com.example.appointmentbookingapp.presentation.ui.auth.components.ImageWithBorder
import com.example.appointmentbookingapp.presentation.ui.auth.components.TextInputField
import com.example.appointmentbookingapp.presentation.ui.auth.components.WelcomeText
import com.example.appointmentbookingapp.presentation.ui.sharedviewmodel.UserRoleSharedViewModel
import com.example.appointmentbookingapp.util.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel(),
    roleSharedViewModel: UserRoleSharedViewModel = hiltViewModel()
) {
    val userRole by roleSharedViewModel.userRole.collectAsState()
    val signUpResponse by viewModel.signUpState.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var specialization by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var fee by remember { mutableStateOf("") }
    var isExpanded by remember { mutableStateOf(false) }

    val isLoading = signUpResponse is UiState.Loading
    val successResponse = (signUpResponse as? UiState.Success)?.data
    val errorMessage = (signUpResponse as? UiState.Error)?.message
    val context = LocalContext.current

    LaunchedEffect(successResponse, errorMessage) {
        if (successResponse != null) {
            Toast.makeText(context, "SignUp Successful", Toast.LENGTH_SHORT).show()
            navController.navigate(if (userRole == UserRole.DOCTOR) "DoctorHomeScreen" else "HomeScreen")
        }
        errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(50.dp))
        WelcomeText(text = "Create New Account")
        Spacer(modifier = Modifier.height(30.dp))

        TextInputField(tittle = "Full Name", label = "Enter Your Name", isPassword = false, value = name, onValueChange = { name = it })
        Spacer(modifier = Modifier.height(16.dp))
        TextInputField(tittle = "Email", label = "Enter Your Email", isPassword = false, value = email, onValueChange = { email = it })
        Spacer(modifier = Modifier.height(16.dp))
        TextInputField(tittle = "Password", label = "Enter Your Password", isPassword = true, value = password, onValueChange = { password = it })

        if (userRole == UserRole.DOCTOR) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Specialization",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleSmall
            )

            ExposedDropdownMenuBox(
                expanded = isExpanded,
                onExpandedChange = { isExpanded = !isExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = specialization,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Select Specialization") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = { isExpanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(text = category.label) },
                            onClick = {
                                specialization = category.label
                                isExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextInputField(tittle = "Experience (Years)", label = "e.g. 5", isPassword = false, value = experience, onValueChange = { experience = it })

            Spacer(modifier = Modifier.height(16.dp))
            TextInputField(tittle = "Consultation Fee", label = "e.g. $50", isPassword = false, value = fee, onValueChange = { fee = it })
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator(color = colorResource(id = R.color.colorPrimary))
        } else {
            Button(
                onClick = {
                    val extras = if (userRole == UserRole.DOCTOR) {        DoctorExtras(
                        docCategory = specialization,
                        experienceYears = experience.toIntOrNull() ?: 0,
                        consultationFee = fee
                    )
                    } else null

                    // Fix: pass 'userRole' directly because it is already a String ("doctor" or "patient")
                    viewModel.signUp(
                        name = name,
                        email = email,
                        password = password,
                        profilePictureUri = null,
                        role = userRole,
                        doctorExtras = extras
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(id = R.color.colorPrimary)),
                enabled = email.isNotEmpty() && password.isNotEmpty(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Sign Up", color = Color.White)
            }
        }

        Text(
            "OR",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageWithBorder(R.drawable.google)
            ImageWithBorder(R.drawable.facebook)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(horizontalArrangement = Arrangement.Center) {
            Text(
                text = "Already have account?",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Sign In",
                color = colorResource(id = R.color.colorPrimary),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.clickable {
                    navController.navigate("SignIn") {
                        popUpTo("SignUp") { inclusive = true }
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignupScreenPreview() {
    SignupScreen(navController = rememberNavController())
}