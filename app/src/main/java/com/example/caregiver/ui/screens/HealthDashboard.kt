package com.example.caregiver.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.caregiver.data.model.HealthMetric
import com.example.caregiver.data.repository.FirebaseRepository
import com.example.caregiver.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthDashboard(navController: NavController) {
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()
    var metrics by remember { mutableStateOf<List<HealthMetric>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        scope.launch {
            metrics = repository.getLatestHealthMetrics("parent_1")
            if (metrics.isEmpty()) {
                metrics = listOf(
                    HealthMetric("BP", "120/80", "mmHg"),
                    HealthMetric("Sugar", "110", "mg/dL"),
                    HealthMetric("HeartRate", "72", "bpm"),
                    HealthMetric("Weight", "68", "kg")
                )
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Health Monitoring") },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.HealthTrends.route) }) {
                        Icon(Icons.Default.Timeline, contentDescription = "Trends")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { HealthSummaryCard() }
                
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vitals", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        TextButton(onClick = { navController.navigate(Screen.HealthTrends.route) }) {
                            Text("View Trends")
                        }
                    }
                }

                items(metrics) { metric ->
                    VitalItem(
                        label = when(metric.type) {
                            "BP" -> "Blood Pressure"
                            "Sugar" -> "Blood Sugar"
                            "HeartRate" -> "Heart Rate"
                            else -> metric.type
                        },
                        value = metric.value,
                        unit = metric.unit,
                        status = "Normal",
                        statusColor = if (metric.type == "HeartRate") Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun HealthSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Health Score", color = Color.White.copy(alpha = 0.8f))
            }
            Text("Excellent", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Last updated: 2 hours ago", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
        }
    }
}

@Composable
fun VitalItem(label: String, value: String, unit: String, status: String, statusColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = Color.Gray, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(unit, fontSize = 14.sp, color = Color.Gray)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(status, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color.LightGray
                )
            }
        }
    }
}
