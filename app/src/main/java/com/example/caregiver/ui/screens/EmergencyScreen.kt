package com.example.caregiver.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.caregiver.navigation.Screen
import com.example.caregiver.ui.theme.EmergencyRed

@Composable
fun EmergencyScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF1F2)) // Very light red/white
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        Text(
            text = "Emergency Assistance",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = EmergencyRed
        )
        
        Text(
            text = "Help is just a tap away",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.weight(1f))

        // SOS Button navigates to confirmation
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .background(EmergencyRed.copy(alpha = 0.1f))
                .padding(20.dp)
                .clip(CircleShape)
                .background(EmergencyRed)
                .clickable { navController.navigate(Screen.SOSConfirmation.route) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SOS",
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            EmergencyActionItem(Icons.Default.Call, "Call Primary Caregiver", "Ajay (You)")
            EmergencyActionItem(Icons.Default.LocalHospital, "Call Nearby Hospital", "Apollo Hospital")
            EmergencyActionItem(Icons.Default.LocationOn, "Share Current Location", "Vasant Kunj, Delhi")
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun EmergencyActionItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = EmergencyRed, 
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}
