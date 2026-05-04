package com.example.attandancesystem.pages

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.attandancesystem.ViewModel.AttendanceViewModel
import com.example.attandancesystem.ViewModel.HomeViewModel
import com.example.attandancesystem.services.LocationHelper
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.attandancesystem.ViewModel.ProfileViewModel


@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel(), navController: NavController,
               profileViewModel: ProfileViewModel) {




    val context = LocalContext.current
    val primaryBlue = Color(0xFF2F66D0)

    val lectures by viewModel.lectures.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    val attendanceViewModel: AttendanceViewModel = viewModel()

    // 📍 Store location
    var currentLat by remember { mutableStateOf(0.0) }
    var currentLng by remember { mutableStateOf(0.0) }


    // 🔐 Permission
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        Log.d("API_DEBUG", if (granted) "Permission GRANTED" else "Permission DENIED")
    }

    // 📍 Location + API
    LaunchedEffect(Unit) {

        permissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)

        LocationHelper.getCurrentLocation(context) { lat, lng ->

            Log.d("LOCATION", "$lat , $lng")

            // ✅ SAVE LOCATION (THIS WAS MISSING)
            currentLat = lat
            currentLng = lng

            if (lat != 0.0 && lng != 0.0) {
                viewModel.fetchLecture(context, lat, lng)
            } else {
                Toast.makeText(context, "Getting location...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(lectures) {
       profileViewModel.fetchProfile(context)
    }

    val profileData = profileViewModel.profile


    LaunchedEffect(lectures) {
        attendanceViewModel.resetAttendanceState()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF2F4F8))
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // 🔝 HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(primaryBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = Color.White)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        "MyHaajri",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = primaryBlue
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFE6EAF2), RoundedCornerShape(20.dp))
                        .clickable { navController.navigate("profile") }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Student", color = primaryBlue, fontSize = 12.sp)
                }
            }
        }

        // 👋 Greeting
        item {
            Column {
                Text(text = profileData?.student?.name?: "", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(text = profileData?.student?.enrollment_no?: "", fontSize = 15.sp,color = Color.Gray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "It's a great day to be in class.",
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
            }
        }

        // 📊 Attendance Card
        item {

            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column {
                        Text("OVERALL ATTENDANCE", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text =  profileData?.attendance_overview?.total_attended?.toString()?:"",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue,

                        )
                    }


                }
            }
        }

        // 🔴 Active Lecture Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active Lecture", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

                Box(
                    modifier = Modifier
                        .background(Color(0xFFD1FAE5), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("● Live Now", color = Color(0xFF059669), fontSize = 12.sp)
                }
            }
        }

        // 🔥 Dynamic Content (NO LOGIC CHANGE)
        if (loading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HistorySkeleton()
                }
            }
        } else if (lectures.isEmpty()) {
            item {
                Text("No Active Lecture Found", color = Color.Gray)
            }
        } else {
            items(lectures) { lecture ->

                val isNear = lecture.distance < 100
                val isMarked = attendanceViewModel.markedLectureId == lecture.id

                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = primaryBlue),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        Text("Current Session", color = Color.White.copy(0.7f), fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            lecture.subject_name,
                            fontSize = 22.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("Faculty", color = Color.White.copy(0.6f), fontSize = 12.sp)

                        Text(
                            lecture.faculty_name,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                Column {
                                    Text("PROXIMITY", fontSize = 10.sp, color = Color.White.copy(0.7f))
                                    Text("${lecture.distance} meters", color = Color.White)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("SIGNAL", fontSize = 10.sp, color = Color.White.copy(0.7f))
                                    Text(
                                        if (isNear) "Strong" else "Weak",
                                        color = if (isNear) Color(0xFF00E676) else Color.Red
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                val lectureId = lecture.id

                                if (lectureId.isNullOrEmpty()) {
                                    Toast.makeText(context, "Lecture not started", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                if (currentLat == 0.0 && currentLng == 0.0) {
                                    Toast.makeText(context, "Fetching location... wait", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                attendanceViewModel.markAttendance(
                                    context,
                                    lectureId,
                                    currentLat,
                                    currentLng,
                                    lecture.faculty_name,
                                    lecture.subject_name
                                )
                            },
                            enabled = isNear &&
                                    !attendanceViewModel.isLoading &&
                                    !isMarked,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {

                            when {
                                attendanceViewModel.isLoading -> {
                                    CircularProgressIndicator(
                                        color = primaryBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                isMarked -> {
                                    Text("Attendance Marked ✅", color = primaryBlue)
                                }

                                else -> {
                                    Text("Mark Attendance ✔", color = primaryBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 🔄 Refresh Button
        item {
            Button(
                onClick = {
                    LocationHelper.getCurrentLocation(context) { lat, lng ->
                        viewModel.fetchLecture(context, lat, lng)
                    }
                },
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
            ) {
                Text("Refresh", color = Color.White)
            }
        }
    }

}

