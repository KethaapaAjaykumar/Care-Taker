package com.example.caregiver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun FindHealthcareScreen(navController: NavController) {
    val categories = listOf(
        HealthCategory("Physician", Icons.Default.Person, Color(0xFFF0FDF4)),
        HealthCategory("Cardiologist", Icons.Default.Favorite, Color(0xFFFEF2F2)),
        HealthCategory("Neurologist", Icons.Default.Psychology, Color(0xFFF5F3FF)),
        HealthCategory("Orthopedic", Icons.Default.Accessibility, Color(0xFFFFF7ED)),
        HealthCategory("Hospitals", Icons.Default.LocalHospital, Color(0xFFECFEFF)),
        HealthCategory("Clinics", Icons.Default.HomeWork, Color(0xFFF0FDF4)),
        HealthCategory("Diagnostics", Icons.Default.Science, Color(0xFFFFF1F2))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Healthcare") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Search for doctors, clinic...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Categories", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories) { category ->
                    CategoryCard(category) {
                        navController.navigate(Screen.Doctors.route)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(category: HealthCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(100.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = category.bgColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(category.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(category.name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}

data class HealthCategory(val name: String, val icon: ImageVector, val bgColor: Color)
