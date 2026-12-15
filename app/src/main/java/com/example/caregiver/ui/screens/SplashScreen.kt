package com.example.caregiver.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caregiver.data.MockDataService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(Unit) {
        Log.d("CareGiver", "Splash started")
        
        // Seed mock data in a detached scope so it doesn't block navigation
        launch(Dispatchers.IO) {
            try {
                MockDataService().seedMockData()
                Log.d("CareGiver", "Mock data seeding triggered")
            } catch (e: Exception) {
                Log.e("CareGiver", "Seeding failed: ${e.message}")
            }
        }
        
        // Wait for 2 seconds
        delay(2000)
        
        Log.d("CareGiver", "Transitioning from Splash")
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "The Invisible Caregiver",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Caring for them, even when you're away.",
                color = Color.Gray,
                fontSize = 16.sp
            )
        }
    }
}
