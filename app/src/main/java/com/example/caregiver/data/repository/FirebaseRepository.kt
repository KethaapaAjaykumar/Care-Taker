package com.example.caregiver.data.repository

import android.net.Uri
import com.example.caregiver.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.*

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Auth
    fun getCurrentUser() = auth.currentUser

    // User Profile
    suspend fun saveUserProfile(profile: UserProfile) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid).set(profile).await()
    }

    suspend fun getUserProfile(): UserProfile? {
        val uid = auth.currentUser?.uid ?: return null
        return firestore.collection("users").document(uid).get().await().toObject(UserProfile::class.java)
    }

    // Parent Profile
    suspend fun addParentProfile(parent: ParentProfile, imageUri: Uri?): String {
        val uid = auth.currentUser?.uid ?: return ""
        val docRef = firestore.collection("users").document(uid).collection("parents").document()
        
        var imageUrl = parent.profileImageUrl
        if (imageUri != null) {
            imageUrl = uploadImage(imageUri, "parents/${docRef.id}")
        }
        
        val finalParent = parent.copy(id = docRef.id, profileImageUrl = imageUrl)
        docRef.set(finalParent).await()
        return docRef.id
    }

    suspend fun getParents(): List<ParentProfile> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return firestore.collection("users").document(uid).collection("parents")
            .get().await().toObjects(ParentProfile::class.java)
    }

    // Storage
    private suspend fun uploadImage(uri: Uri, path: String): String {
        val ref = storage.reference.child(path)
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    // Medical Records
    suspend fun uploadMedicalRecord(parentId: String, record: MedicalRecord, fileUri: Uri) {
        val uid = auth.currentUser?.uid ?: return
        val docRef = firestore.collection("users").document(uid)
            .collection("parents").document(parentId)
            .collection("records").document()
        
        val fileUrl = uploadImage(fileUri, "records/${docRef.id}")
        val finalRecord = record.copy(id = docRef.id, fileUrl = fileUrl)
        docRef.set(finalRecord).await()
    }

    suspend fun getMedicalRecords(parentId: String): List<MedicalRecord> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return firestore.collection("users").document(uid)
            .collection("parents").document(parentId)
            .collection("records")
            .orderBy("date", Query.Direction.DESCENDING)
            .get().await().toObjects(MedicalRecord::class.java)
    }

    // Health Metrics
    suspend fun addHealthMetric(parentId: String, metric: HealthMetric) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("parents").document(parentId)
            .collection("metrics").add(metric).await()
    }

    suspend fun getLatestHealthMetrics(parentId: String): List<HealthMetric> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        val metrics = mutableListOf<HealthMetric>()
        val types = listOf("BP", "Sugar", "HeartRate", "Weight")
        
        for (type in types) {
            val result = firestore.collection("users").document(uid)
                .collection("parents").document(parentId)
                .collection("metrics")
                .whereEqualTo("type", type)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .get().await()
            
            if (!result.isEmpty) {
                result.toObjects(HealthMetric::class.java).firstOrNull()?.let { metrics.add(it) }
            }
        }
        return metrics
    }

    // Doctors
    suspend fun getDoctors(): List<Doctor> {
        return firestore.collection("doctors").get().await().toObjects(Doctor::class.java)
    }

    suspend fun getDoctorById(doctorId: String): Doctor? {
        return firestore.collection("doctors").document(doctorId).get().await().toObject(Doctor::class.java)
    }

    suspend fun getDoctorAppointments(doctorId: String): List<Appointment> {
        return firestore.collection("doctors").document(doctorId).collection("appointments")
            .get().await().toObjects(Appointment::class.java)
    }

    // System Stats for Admin
    suspend fun getSystemStats(): Map<String, Any> {
        return firestore.collection("system").document("stats").get().await().data ?: emptyMap()
    }

    suspend fun getActivityLogs(): List<String> {
        val result = firestore.collection("system").document("activities").collection("logs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await()
        return result.documents.mapNotNull { it.getString("text") }
    }
}
