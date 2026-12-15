package com.example.caregiver.data

import com.example.caregiver.data.model.*
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*

class MockDataService {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun seedMockData() {
        seedDoctors()
        seedSystemStats()
        seedActivityLogs()
        // Seed a demo user and parent for immediate presentation testing
        seedParentData("demo_user", "parent_1")
    }

    private suspend fun seedDoctors() {
        val doctors = listOf(
            Doctor(
                id = "doc1",
                name = "Dr. Sameer Mehta",
                specialization = "Cardiologist",
                experience = "15 years",
                hospital = "Apollo Hospital",
                distance = "2.5 km",
                fee = "₹800",
                availability = "Available Today",
                address = "Vasant Kunj, New Delhi",
                phone = "+91 9876543210"
            ),
            Doctor(
                id = "doc2",
                name = "Dr. Anjali Rao",
                specialization = "Neurologist",
                experience = "10 years",
                hospital = "Max Healthcare",
                distance = "4.2 km",
                fee = "₹1000",
                availability = "Tomorrow",
                address = "Saket, New Delhi",
                phone = "+91 9876543211"
            ),
            Doctor(
                id = "doc3",
                name = "Dr. Vikram Singh",
                specialization = "Orthopedic",
                experience = "12 years",
                hospital = "Fortis Hospital",
                distance = "3.8 km",
                fee = "₹700",
                availability = "Available Today",
                address = "Gurugram, Haryana",
                phone = "+91 9876543212"
            )
        )

        val batch = firestore.batch()
        doctors.forEach { doctor ->
            val docRef = firestore.collection("doctors").document(doctor.id)
            batch.set(docRef, doctor)
        }
        batch.commit().await()
    }

    private suspend fun seedSystemStats() {
        val stats = mapOf(
            "total_users" to 1240,
            "total_hospitals" to 18,
            "last_updated" to Timestamp.now()
        )
        firestore.collection("system").document("stats").set(stats).await()
    }

    private suspend fun seedActivityLogs() {
        val activities = listOf(
            mapOf("text" to "New doctor 'Dr. Vikram Singh' registered.", "timestamp" to Timestamp.now()),
            mapOf("text" to "Emergency SOS triggered in Vasant Kunj area.", "timestamp" to Timestamp.now()),
            mapOf("text" to "System backup completed successfully.", "timestamp" to Timestamp.now()),
            mapOf("text" to "Monthly health reports generated for 850 users.", "timestamp" to Timestamp.now()),
            mapOf("text" to "Ambulance dispatched to Saket coordinates.", "timestamp" to Timestamp.now())
        )
        val batch = firestore.batch()
        activities.forEach { activity ->
            val ref = firestore.collection("system").document("activities").collection("logs").document()
            batch.set(ref, activity)
        }
        batch.commit().await()
    }

    suspend fun seedParentData(userId: String, parentId: String) {
        // Seed Parent Profile if not exists
        val parent = ParentProfile(
            id = parentId,
            name = "V.K. Sharma",
            age = 72,
            city = "New Delhi",
            address = "A-12, Vasant Vihar",
            phone = "+91 9988776655"
        )
        firestore.collection("users").document(userId).collection("parents").document(parentId).set(parent).await()

        // Seed Health Metrics
        val metrics = listOf(
            HealthMetric("BP", "120/80", "mmHg", Timestamp.now()),
            HealthMetric("Sugar", "110", "mg/dL", Timestamp.now()),
            HealthMetric("HeartRate", "72", "bpm", Timestamp.now()),
            HealthMetric("Weight", "68", "kg", Timestamp.now())
        )

        metrics.forEach { metric ->
            firestore.collection("users").document(userId)
                .collection("parents").document(parentId)
                .collection("metrics").add(metric).await()
        }

        // Seed Medical Records
        val records = listOf(
            MedicalRecord(id = "rec1", name = "Cardiology Clearance", type = "Report", doctorName = "Dr. Sameer Mehta", description = "Annual heart checkup result: Normal"),
            MedicalRecord(id = "rec2", name = "Diabetes Prescription", type = "Prescription", doctorName = "City Health Clinic", description = "Metformin 500mg daily")
        )
        records.forEach { record ->
            firestore.collection("users").document(userId)
                .collection("parents").document(parentId)
                .collection("records").document(record.id).set(record).await()
        }

        // Seed Appointments
        val appointment = Appointment(
            id = "appt_demo",
            doctorId = "doc1",
            doctorName = "Dr. Sameer Mehta",
            patientId = parentId,
            date = "Oct 24, 2023",
            time = "10:30 AM",
            type = "In-person",
            status = "Upcoming"
        )
        
        firestore.collection("users").document(userId)
            .collection("appointments").document(appointment.id).set(appointment).await()
            
        // Link to doctor's calendar
        firestore.collection("doctors").document("doc1").collection("appointments").document(appointment.id).set(appointment).await()
    }
}
