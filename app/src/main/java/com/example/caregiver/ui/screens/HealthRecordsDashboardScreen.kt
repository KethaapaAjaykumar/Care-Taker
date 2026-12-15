package com.example.caregiver.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.caregiver.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthRecordsDashboardScreen(navController: NavController) {
    val recordCategories = listOf(
        RecordCategory("Prescriptions", Icons.Default.ReceiptLong, Color(0xFFF0FDF4)),
        RecordCategory("Lab Reports", Icons.Default.Science, Color(0xFFFEF2F2)),
        RecordCategory("Medical History", Icons.Default.History, Color(0xFFF5F3FF)),
        RecordCategory("Consultations", Icons.Default.ChatBubble, Color(0xFFFFF7ED)),
        RecordCategory("Diagnoses", Icons.Default.Assignment, Color(0xFFECFEFF)),
        RecordCategory("Vaccinations", Icons.Default.Vaccines, Color(0xFFF0FDF4))
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Health Records") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Manage your parent's medical documents in one place.",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(recordCategories) { category ->
                    CategoryCard(category) {
                        navController.navigate(Screen.MedicalReports.route)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { navController.navigate(Screen.UploadRecord.createRoute("parent_1")) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Upload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload New Record")
            }
        }
    }
}

@Composable
fun CategoryCard(category: RecordCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = category.bgColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = category.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}

data class RecordCategory(val name: String, val icon: ImageVector, val bgColor: Color)
