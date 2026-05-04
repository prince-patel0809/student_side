package com.example.attandancesystem.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.attandancesystem.ViewModel.HistoryViewModel
import com.example.attandancesystem.ViewModel.ProfileViewModel
import com.example.attandancesystem.model.HistoryItem
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: HistoryViewModel,
    profileViewModel: ProfileViewModel
) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.fetchHistory(context)
        profileViewModel.fetchProfile(context)
    }

    val profileData = profileViewModel.profile

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF4F6FA)),
            contentPadding = PaddingValues(16.dp)
        ) {

            item {
                ProfileHeader(profileData)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                GetHistoryButton(viewModel)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                StudentDetails(profileViewModel)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                LogoutButton(navController)
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                HistorySection(viewModel)
            }
        }
    }
}

@Composable
fun ProfileHeader(profileData: Any?) {

    val green = Color(0xFF0F9D58)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(90.dp)
                .background(Color(0xFFEAECEF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .background(green, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text("✔ VERIFIED DEVICE", color = Color.White, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        val data = profileData as? com.example.attandancesystem.model.ProfileResponse

        Text(
            text = data?.student?.name ?: "Loading...",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = data?.student?.enrollment_no ?: "",
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun GetHistoryButton(viewModel: HistoryViewModel) {

    val context = LocalContext.current
    val isDownloading = viewModel.isDownloading

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        OutlinedButton(
            onClick = { viewModel.downloadExcel(context) },
            enabled = !isDownloading,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.height(40.dp)
        ) {
            if (isDownloading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Get All History", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun StudentDetails(profileViewModel: ProfileViewModel) {

    val profileData = profileViewModel.profile

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Text("Student Details", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

            Spacer(modifier = Modifier.height(16.dp))

            if (profileViewModel.isProfileLoading) {
                HistorySkeleton()
            } else {

                DetailRow(
                    Icons.Default.Person,
                    "FULL NAME",
                    profileData?.student?.name ?: "-"
                )

                DetailRow(
                    Icons.Default.Fingerprint,
                    "ENROLLMENT NUMBER",
                    profileData?.student?.enrollment_no ?: "-"
                )
            }
        }
    }
}

@Composable
fun LogoutButton(navController: NavController) {

    OutlinedButton(
        onClick = {
            navController.navigate("login") {
                popUpTo("login") { inclusive = true }
            }
        },
        shape = RoundedCornerShape(30.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
    ) {
        Icon(Icons.Default.ExitToApp, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Logout")
    }
}

@Composable
fun HistorySection(viewModel: HistoryViewModel) {

    val historyList = viewModel.historyList
    val isLoading = viewModel.isLoading

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text("Last 30 Days History", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                HistorySkeleton()
            } else {
                historyList.forEach { item ->
                    HistoryRow(item)
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
fun DetailRow(icon: ImageVector, label: String, value: String) {

    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color(0xFFF1F3F7), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.Gray)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun HistoryRow(item: HistoryItem) {

    Column(modifier = Modifier.fillMaxWidth()) {

        Text("Subject: ${item.subject_name}")
        Text("Faculty: ${item.faculty_name}")

        Text(
            "Status: ${item.status}",
            color = if (item.status == "present") Color(0xFF2E7D32) else Color.Red
        )

        Text("Distance: ${item.distance} m")
        Text("Time: ${formatDate(item.marked_at)}")
    }
}

fun formatDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date!!)
    } catch (e: Exception) {
        dateString
    }
}