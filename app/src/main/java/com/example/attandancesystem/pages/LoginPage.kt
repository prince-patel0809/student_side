package com.example.attandancesystem.pages

// Jetpack Compose UI — Same screen as image (Login / Enrollment Screen)


import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.attandancesystem.ViewModel.LoginViewModel
import com.example.attandancesystem.services.DeviceIdManager
import com.example.attandancesystem.services.DeviceIdManager.KEY
import com.example.attandancesystem.services.DeviceIdManager.PREF

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel()
) {

    val context = LocalContext.current
    val primaryBlue = Color(0xFF2F66D0)

    val enrollment = remember { mutableStateOf("") }
    val loading by viewModel.loading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("My Haajri", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryBlue)
            Text("Student", color = Color.Gray, modifier = Modifier.clickable {
                navController.navigate("Factly_Register")
            })
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Title
        Text("Welcome Back", fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Enter your credentials to mark your attendance",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Card
        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text("ENROLLMENT NUMBER", fontSize = 12.sp, color = Color.Gray)

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = enrollment.value,
                    onValueChange = { enrollment.value = it },
                    placeholder = { Text("e.g. STU-2024-001") },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = {

                        if (enrollment.value.isBlank()) {
                            return@Button
                        }
                        val pref = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)

                        val deviceId = pref.getString(KEY, null)

                        if (deviceId != null) {
                            viewModel.login(
                                context = context,
                                enrollment = enrollment.value,
                                deviceId = deviceId,   // ✅ IMPORTANT
                                onSuccess = {
                                    Toast.makeText(context, "Login Success", Toast.LENGTH_SHORT).show()
                                    navController.navigate("home")
                                },
                                onError = {
                                    Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                                }
                            )
                        } else {
                            Toast.makeText(context, "Device id not found ! Please register again", Toast.LENGTH_SHORT).show()

                        }


                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {

                    if (loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Login →", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Divider()

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "Trouble logging in?",
                    color = primaryBlue,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Row {
            Text("Not registered? ")
            TextButton(onClick = {
                navController.navigate("register")
            }) {
                Text("Sign Up", color = primaryBlue)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("● GPS ACTIVE", color = Color(0xFF4CAF50))
            Text("🔒 ENCRYPTED")
        }
    }
}