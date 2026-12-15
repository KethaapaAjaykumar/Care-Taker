package com.example.caregiver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    val repository = remember { FirebaseRepository() }
    var doctors by remember { mutableStateOf<List<Doctor>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            doctors = repository.getDoctors()
            if (doctors.isEmpty()) {
                // Fallback mock for demo if firestore is empty
                doctors = listOf(
                    Doctor(id = "doc1", name = "Dr. Sameer Mehta", specialization = "Cardiologist", experience = "15 years", fee = "₹800"),
                    Doctor(id = "doc2", name = "Dr. Anjali Rao", specialization = "Neurologist", experience = "10 years", fee = "₹1000")
                )
            }
            isLoading = false
        }
    }
    
    val filteredDoctors = doctors.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || 
        it.specialization.contains(searchQuery, ignoreCase = true) 
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(16.dp)) {
                Text("Find Healthcare", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search doctors or hospitals") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                )
            }
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Nearby Specialists", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                
                items(filteredDoctors) { doctor ->
                    DoctorCard(doctor) {
                        navController.navigate(Screen.DoctorProfile.createRoute(doctor.id))
                    }
                }
            }
        }
    }
}

@Composable
fun DoctorCard(doctor: Doctor, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.LightGray, RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(doctor.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(doctor.specialization, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(" 4.8 • ${doctor.experience}", fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(doctor.fee, fontWeight = FontWeight.Bold)
                    Button(onClick = onClick, shape = RoundedCornerShape(8.dp)) {
                        Text("Book")
                    }
                }
            }
        }
    }
}
