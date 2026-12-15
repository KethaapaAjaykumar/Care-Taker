package com.example.caregiver.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthAlertsScreen(navController: NavController) {
    val alerts = listOf(
        HealthAlert("Abnormal BP", "BP recorded was 150/95 mmHg which is higher than normal.", "Oct 24, 09:15 AM", Color(0xFFDC2626)),
        HealthAlert("Missed Medication", "Metformin 500mg was not marked as taken.", "Oct 23, 08:30 PM", Color(0xFFF59E0B)),
        HealthAlert("High Heart Rate", "Resting heart rate reached 105 bpm.", "Oct 22, 11:45 AM", Color(0xFFDC2626))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Alerts") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(alerts) { alert ->
                AlertCard(alert)
            }
        }
    }
}

@Composable
fun AlertCard(alert: HealthAlert) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = alert.color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = alert.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = alert.color)
                Text(text = alert.message, fontSize = 14.sp, color = Color.Gray)
                Text(text = alert.time, fontSize = 12.sp, color = Color.LightGray, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

data class HealthAlert(val title: String, val message: String, val time: String, val color: Color)
