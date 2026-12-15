package com.example.caregiver.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object OTP : Screen("otp")
    
    object CreateFamilyProfile : Screen("create_family")
    object AddParentProfile : Screen("add_parent")
    object MedicalInfo : Screen("medical_info")
    object TrustedDoctorSetup : Screen("doctor_setup")
    
    object Home : Screen("home")
    object Health : Screen("health")
    object HealthTrends : Screen("health_trends")
    object HealthAlerts : Screen("health_alerts")
    object DetailedMetric : Screen("detailed_metric/{metricType}") {
        fun createRoute(metricType: String) = "detailed_metric/$metricType"
    }
    
    object Doctors : Screen("doctors")
    object FindHealthcare : Screen("find_healthcare")
    object DoctorProfile : Screen("doctor_profile/{doctorId}") {
        fun createRoute(doctorId: String) = "doctor_profile/$doctorId"
    }
    object ManageTrustedDoctor : Screen("manage_trusted_doctor")
    
    object SelectDate : Screen("select_date")
    object SelectTimeSlot : Screen("select_time")
    object AppointmentDetails : Screen("appointment_details")
    object BookingConfirmation : Screen("booking_confirmation")
    object UpcomingAppointments : Screen("upcoming_appointments")
    
    object Records : Screen("records")
    object MedicalReports : Screen("medical_reports")
    object UploadRecord : Screen("upload_record/{parentId}") {
        fun createRoute(parentId: String) = "upload_record/$parentId"
    }
    object ReportDetails : Screen("report_details/{reportId}") {
        fun createRoute(reportId: String) = "report_details/$reportId"
    }
    
    object Emergency : Screen("emergency")
    object SOSConfirmation : Screen("sos_confirmation")
    object EmergencyStatus : Screen("emergency_status")
    
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object ParentManagement : Screen("parent_management")

    object DoctorDashboard : Screen("doctor_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
}
