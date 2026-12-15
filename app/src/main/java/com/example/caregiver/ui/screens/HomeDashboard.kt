package com.example.caregiver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.caregiver.data.model.HealthMetric
import com.example.caregiver.data.model.ParentProfile
import com.example.caregiver.data.repository.FirebaseRepository
import com.example.caregiver.navigation.Screen
import kotlinx.coroutines.launch

@Composable
fun HomeDashboard(navController: NavController) {
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()
    var parent by remember { mutableStateOf<ParentProfile?>(null) }
    var metrics by remember { mutableStateOf<List<HealthMetric>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        scope.launch {
            val parents = repository.getParents()
            if (parents.isNotEmpty()) {
                parent = parents.first()
                metrics = repository.getLatestHealthMetrics(parent!!.id)
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            HomeHeader { navController.navigate(Screen.Notifications.route) }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.Emergency.route) },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                text = { Text("SOS EMERGENCY") }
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    parent?.let {
                        ParentCard(it, onViewProfile = { navController.navigate(Screen.ParentManagement.route) })
                    } ?: Card(
                        modifier = Modifier.fillMaxWidth().height(100.dp).clickable { 
                            navController.navigate(Screen.AddParentProfile.route)
                        },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Tap to add parent profile", color = Color.Gray)
                        }
                    }
                }
                
                item {
                    SectionHeader(title = "Health Overview", onActionClick = {
                        navController.navigate(Screen.Health.route)
                    })
                    HealthOverviewGrid(metrics) { type ->
                        navController.navigate(Screen.DetailedMetric.createRoute(type))
                    }
                }

                item {
                    SectionHeader(title = "Quick Actions", onActionClick = {})
                    QuickActionsGrid(navController)
                }

                item {
                    UpcomingAppointmentCard {
                        navController.navigate(Screen.AppointmentDetails.route)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeHeader(onNotifyClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Good Morning, Ajay!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Here's your parents' health update",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onNotifyClick) {
            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ParentCard(parent: ParentProfile, onViewProfile: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onViewProfile() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = parent.profileImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(parent.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${parent.age} Years • ${parent.city}", fontSize = 14.sp, color = Color.Gray)
            }
            Button(onClick = onViewProfile) {
                Text("View")
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onActionClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        TextButton(onClick = onActionClick) {
            Text("See All", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun HealthOverviewGrid(metrics: List<HealthMetric>, onMetricClick: (String) -> Unit) {
    val displayMetrics = if (metrics.isEmpty()) {
        listOf(
            HealthMetricItem("BP", "120/80", "mmHg", Color(0xFFF0FDF4)),
            HealthMetricItem("Sugar", "110", "mg/dL", Color(0xFFF0FDF4)),
            HealthMetricItem("Heart", "72", "bpm", Color(0xFFF0FDF4)),
            HealthMetricItem("Weight", "68", "kg", Color(0xFFF0FDF4))
        )
    } else {
        metrics.map { metric ->
            HealthMetricItem(
                label = metric.type,
                value = metric.value,
                unit = metric.unit,
                bgColor = Color(0xFFF0FDF4)
            )
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.height(200.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(displayMetrics) { metric ->
            Card(
                modifier = Modifier.clickable { onMetricClick(metric.label) },
                colors = CardDefaults.cardColors(containerColor = metric.bgColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(metric.label, fontSize = 14.sp, color = Color.Gray)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(metric.value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(metric.unit, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionsGrid(navController: NavController) {
    val actions = listOf(
        QuickAction("Find Doctor", Screen.Doctors.route),
        QuickAction("Book Appt", Screen.AppointmentBooking.route),
        QuickAction("Records", Screen.Records.route),
        QuickAction("Alerts", Screen.HealthAlerts.route)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        actions.forEach { action ->
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { navController.navigate(action.route) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        action.title,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun UpcomingAppointmentCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Upcoming Appointment", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Dr. Sameer Mehta • Cardiologist", fontWeight = FontWeight.Medium)
            Text("Tomorrow, 10:30 AM", fontSize = 14.sp)
        }
    }
}

data class HealthMetricItem(val label: String, val value: String, val unit: String, val bgColor: Color)
data class QuickAction(val title: String, val route: String)
