package com.example.attandancesystem.pages

import RegisterViewModel
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

import com.example.attandancesystem.services.DeviceIdManager

@Composable
fun RegistrationScreen(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel()
) {

    val context = LocalContext.current
    val primaryBlue = Color(0xFF2F66D0)

    val name = remember { mutableStateOf("") }
    val enrollment = remember { mutableStateOf("") }
    val loading by viewModel.loading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // 🔝 HEADER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .background(primaryBlue, CircleShape)
                        .padding(8.dp),
                    tint = Color.White
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text("My Haajri", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            }

            Box(
                modifier = Modifier
                    .background(Color.LightGray.copy(0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text("Student", color = primaryBlue)
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // 📝 FORM
        Card(
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text("Full Name")
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = name.value,
                    onValueChange = { name.value = it },
                    placeholder = { Text("e.g. Alex Johnson") },
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Enrollment Number")
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = enrollment.value,
                    onValueChange = { enrollment.value = it },
                    placeholder = { Text("STU-2024-001") },
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {

                        if (name.value.isBlank() || enrollment.value.isBlank()) {
                            Toast.makeText(context, "All fields required", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val deviceId = DeviceIdManager.generateDeviceId(context)

                        viewModel.register(
                            context = context,
                            name = name.value,
                            enrollment = enrollment.value,
                            deviceId = deviceId,
                            onSuccess = {
                                Toast.makeText(context, "Registration Successful", Toast.LENGTH_SHORT).show()

                                navController.navigate("home") {
                                    popUpTo("register") { inclusive = true }
                                }
                            },
                            onError = { message ->
                                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {

                    if (loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Complete Registration →", color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // 🔁 LOGIN NAV
        TextButton(
            onClick = { navController.navigate("login") },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Already have an account? Login", color = primaryBlue)
        }
    }
}