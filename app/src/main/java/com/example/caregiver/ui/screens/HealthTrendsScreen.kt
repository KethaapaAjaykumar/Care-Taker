package com.example.caregiver.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTrendsScreen(navController: NavController) {
    var selectedPeriod by remember { mutableStateOf("1 Week") }
    val periods = listOf("1 Week", "1 Month", "3 Months", "6 Months")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Trends") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ScrollableTabRow(
                selectedTabIndex = periods.indexOf(selectedPeriod),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                divider = {},
                indicator = {}
            ) {
                periods.forEach { period ->
                    val isSelected = selectedPeriod == period
                    Tab(
                        selected = isSelected,
                        onClick = { selectedPeriod = period },
                        text = {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray) else null
                            ) {
                                Text(
                                    text = period,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    color = if (isSelected) Color.White else Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TrendChartCard("Blood Pressure (Systolic)", "Average: 124 mmHg", Color(0xFF16A34A))
            Spacer(modifier = Modifier.height(16.dp))
            TrendChartCard("Blood Sugar", "Average: 112 mg/dL", Color(0xFF0D9488))
            Spacer(modifier = Modifier.height(16.dp))
            TrendChartCard("Heart Rate", "Average: 74 bpm", Color(0xFFDC2626))
        }
    }
}

@Composable
fun TrendChartCard(title: String, subtitle: String, chartColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Dummy Line Chart using Canvas
            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                val path = Path()
                val points = listOf(0.8f, 0.4f, 0.6f, 0.3f, 0.7f, 0.5f, 0.2f)
                val width = size.width
                val height = size.height
                
                path.moveTo(0f, height * (1 - points[0]))
                points.forEachIndexed { index, point ->
                    if (index > 0) {
                        path.lineTo(width * (index.toFloat() / (points.size - 1)), height * (1 - point))
                    }
                }
                
                drawPath(
                    path = path,
                    color = chartColor,
                    style = Stroke(width = 3.dp.toPx())
                )
                
                // Draw grid lines
                for (i in 0..4) {
                    val y = height * (i / 4f)
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                    Text(text = day, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }
}
