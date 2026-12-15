package com.example.caregiver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.caregiver.data.model.UserRole
import com.example.caregiver.navigation.Screen
import com.example.caregiver.ui.screens.*
import com.example.caregiver.ui.theme.CareGiverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareGiverTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavScreens = listOf(
        Screen.Home,
        Screen.Health,
        Screen.Doctors,
        Screen.Records,
        Screen.Profile
    )

    val showBottomBar = currentDestination?.route in bottomNavScreens.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavScreens.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(getIconForScreen(screen), contentDescription = null) },
                            label = { Text(screen.route.replaceFirstChar { it.uppercase() }) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) { 
                SplashScreen(onFinish = { 
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }) 
            }
            composable(Screen.Onboarding.route) { 
                OnboardingScreen(onFinish = { navController.navigate(Screen.Login.route) }) 
            }
            composable(Screen.Login.route) { 
                LoginScreen(
                    onLoginSuccess = { role ->
                        val destination = when(role) {
                            UserRole.USER -> Screen.Home.route
                            UserRole.DOCTOR -> Screen.DoctorDashboard.route
                            UserRole.ADMIN -> Screen.AdminDashboard.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }, 
                    onSignUpClick = { navController.navigate(Screen.SignUp.route) }
                ) 
            }
            composable(Screen.SignUp.route) {
                SignUpScreen(
                    onSignUpSuccess = { role ->
                        navController.navigate(Screen.OTP.route)
                    }, 
                    onLoginClick = { navController.popBackStack() }
                )
            }
            composable(Screen.OTP.route) {
                OTPScreen(navController) {
                    navController.navigate(Screen.CreateFamilyProfile.route)
                }
            }
            composable(Screen.CreateFamilyProfile.route) {
                CreateFamilyProfileScreen { navController.navigate(Screen.AddParentProfile.route) }
            }
            composable(Screen.AddParentProfile.route) { AddParentProfileScreen(navController) }
            composable(Screen.MedicalInfo.route) { MedicalInfoScreen(navController) }
            composable(Screen.TrustedDoctorSetup.route) {
                TrustedDoctorSetupScreen {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            }
            
            // Core App Tabs
            composable(Screen.Home.route) { HomeDashboard(navController) }
            composable(Screen.Health.route) { HealthDashboard(navController) }
            composable(Screen.Doctors.route) { DoctorsScreen(navController) }
            composable(Screen.Records.route) { HealthRecordsDashboardScreen(navController) }
            composable(Screen.Profile.route) { ProfileScreen(navController) }
            
            // Health Monitoring Sub-screens
            composable(Screen.HealthTrends.route) { HealthTrendsScreen(navController) }
            composable(Screen.HealthAlerts.route) { HealthAlertsScreen(navController) }
            composable(Screen.DetailedMetric.route) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("metricType") ?: ""
                DetailedMetricScreen(navController, type)
            }
            
            // Healthcare Sub-screens
            composable(Screen.FindHealthcare.route) { FindHealthcareScreen(navController) }
            composable(Screen.DoctorProfile.route) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("doctorId") ?: ""
                DoctorProfileScreen(navController, id)
            }
            composable(Screen.SelectDate.route) { SelectDateScreen(navController) }
            composable(Screen.SelectTimeSlot.route) { SelectTimeScreen(navController) }
            composable(Screen.cmdAppointmentBooking.route) { AppointmentBookingScreen(navController) }
            composable(Screen.BookingConfirmation.route) { BookingConfirmationScreen(navController) }
            composable(Screen.AppointmentDetails.route) { AppointmentDetailsScreen(navController) }
            composable(Screen.UpcomingAppointments.route) { UpcomingAppointmentsScreen(navController) }
            composable(Screen.ManageTrustedDoctor.route) { ManageTrustedDoctorScreen(navController) }
            
            // Records Sub-screens
            composable(Screen.MedicalReports.route) { MedicalReportsScreen(navController) }
            composable(Screen.ReportDetails.route) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("reportId") ?: ""
                ReportDetailsScreen(navController, id)
            }
            composable(Screen.UploadRecord.route) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("parentId") ?: ""
                UploadRecordScreen(navController, id)
            }
            
            // Emergency Sub-screens
            composable(Screen.Emergency.route) { EmergencyScreen(navController) }
            composable(Screen.SOSConfirmation.route) { SOSConfirmationScreen(navController) }
            composable(Screen.EmergencyStatus.route) { EmergencyStatusScreen(navController) }
            
            // Profile & Management Sub-screens
            composable(Screen.Notifications.route) { NotificationsScreen(navController) }
            composable(Screen.Settings.route) { SettingsScreen(navController) }
            composable(Screen.ParentManagement.route) { ParentManagementScreen(navController) }
            
            // Role specific Dashboards
            composable(Screen.DoctorDashboard.route) { DoctorDashboardScreen(navController) }
            composable(Screen.AdminDashboard.route) { AdminDashboardScreen(navController) }
        }
    }
}

fun getIconForScreen(screen: Screen): ImageVector {
    return when (screen) {
        Screen.Home -> Icons.Default.Home
        Screen.Health -> Icons.Default.Favorite
        Screen.Doctors -> Icons.Default.Search
        Screen.Records -> Icons.AutoMirrored.Filled.List
        Screen.Profile -> Icons.Default.Person
        else -> Icons.Default.Home
    }
}
