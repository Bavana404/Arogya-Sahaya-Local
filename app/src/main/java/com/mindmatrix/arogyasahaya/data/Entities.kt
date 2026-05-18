package com.mindmatrix.arogyasahaya.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_profile")
data class PatientProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: String = "",
    val village: String = "",
    val chronicConditions: String = "",
    val emergencyContact: String = "",
    val healthWorkerPhone: String = ""
)

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val timeLabel: String,
    val hour: Int,
    val minute: Int,
    val active: Boolean = true
)

@Entity(tableName = "vital_logs")
data class VitalLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: VitalType,
    val value: Float,
    val unit: String,
    val note: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "asha_camps")
data class AshaCamp(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val location: String,
    val dateMillis: Long,
    val service: String
)

enum class VitalType(val label: String, val unit: String) {
    BloodPressure("Blood Pressure", "mmHg"),
    Glucose("Glucose", "mg/dL"),
    HeartRate("Heart Rate", "bpm")
}
