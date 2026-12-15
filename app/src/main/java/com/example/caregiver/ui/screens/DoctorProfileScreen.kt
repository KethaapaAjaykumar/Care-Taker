package com.example.caregiver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.caregiver.data.model.Doctor
import com.example.caregiver.data.repository.FirebaseRepository
import com.example.caregiver.navigation.Screen
import com.example.caregiver.ui.components.InfoRow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorProfileScreen(navController: NavController, doctorId: String) {
    val repository = remember { FirebaseRepository() }
    var doctor by remember { mutableStateOf<Doctor?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(doctorId) {
        scope.launch {
            doctor = repository.getDoctorById(doctorId)
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Doctor Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (doctor == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Doctor details not found.")
            }
        } else {
            val doc = doctor!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(Color.LightGray, RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text(doc.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(doc.specialization, color = MaterialTheme.colorScheme.primary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(" 4.9 (120 reviews)", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text("About", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    text = "Dr. ${doc.name.split(" ").last()} is a highly experienced ${doc.specialization.lowercase()} with ${doc.experience} of practice in treating complex conditions.",
                    color = Color.Gray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                InfoRow(label = "Experience", value = doc.experience)
                InfoRow(label = "Consultation Fee", value = doc.fee)
                InfoRow(label = "Hospital", value = doc.hospital)
                InfoRow(label = "Location", value = doc.address)

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { navController.navigate(Screen.AppointmentBooking.route) },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Book Appointment")
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = { /* Save to Firestore as Trusted */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Save as Trusted Doctor")
                }
            }
        }
    }
}
