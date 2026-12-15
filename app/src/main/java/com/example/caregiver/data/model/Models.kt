package com.example.caregiver.data.model

import com.google.firebase.Timestamp
import androidx.compose.ui.graphics.Color

enum class UserRole {
    USER, DOCTOR, ADMIN
}

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImageUrl: String? = null,
    val role: UserRole = UserRole.USER
)

data class ParentProfile(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val dob: String = "",
    val gender: String = "",
    val phone: String = "",
    val address: String = "",
    val city: String = "",
    val profileImageUrl: String? = null,
    val medicalInfo: MedicalInfo = MedicalInfo()
)

data class MedicalInfo(
    val conditions: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val medications: List<String> = emptyList(),
    val surgeries: List<String> = emptyList(),
    val emergencyContact: String = ""
)

data class HealthMetric(
    val type: String = "", // BP, Sugar, HeartRate, Weight
    val value: String = "",
    val unit: String = "",
    val timestamp: Timestamp = Timestamp.now()
)

data class Doctor(
    val id: String = "",
    val name: String = "",
    val specialization: String = "",
    val experience: String = "",
    val hospital: String = "",
    val distance: String = "",
    val fee: String = "",
    val availability: String = "",
    val address: String = "",
    val phone: String = "",
    val imageUrl: String? = null,
    val isTrusted: Boolean = false
)

data class Appointment(
    val id: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val patientId: String = "",
    val date: String = "",
    val time: String = "",
    val type: String = "", // In-person, Online
    val status: String = "Upcoming" // Upcoming, Completed, Cancelled
)

data class MedicalRecord(
    val id: String = "",
    val name: String = "",
    val type: String = "", // Prescription, Report, etc.
    val date: Timestamp = Timestamp.now(),
    val doctorName: String = "",
    val fileUrl: String = "",
    val description: String = ""
)

// UI Helper Models
data class HealthMetricItem(val label: String, val value: String, val unit: String, val bgColor: Color)
data class QuickAction(val title: String, val route: String)
