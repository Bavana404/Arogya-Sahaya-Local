package com.mindmatrix.arogyasahaya.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId

class HealthRepository(private val dao: HealthDao) {
    val profile: Flow<PatientProfile?> = dao.observeProfile()
    val medicines: Flow<List<Medicine>> = dao.observeMedicines()
    val vitals: Flow<List<VitalLog>> = dao.observeVitals()
    val camps: Flow<List<AshaCamp>> = dao.observeCamps()

    fun sevenDayVitals(type: VitalType): Flow<List<VitalLog>> = dao.observeSevenVitals(type)

    suspend fun saveProfile(profile: PatientProfile) = dao.saveProfile(profile)

    suspend fun addMedicine(
        name: String,
        dosage: String,
        timeLabel: String,
        hour: Int,
        minute: Int
    ): Long = dao.addMedicine(
        Medicine(
            name = name.trim(),
            dosage = dosage.trim(),
            timeLabel = timeLabel,
            hour = hour,
            minute = minute
        )
    )

    suspend fun updateMedicine(medicine: Medicine) = dao.updateMedicine(medicine)

    suspend fun deleteMedicine(medicine: Medicine) = dao.deleteMedicine(medicine)

    suspend fun activeMedicines(): List<Medicine> = dao.activeMedicines()

    suspend fun medicineById(id: Long): Medicine? = dao.medicineById(id)

    suspend fun addVital(type: VitalType, value: Float, note: String = "") {
        dao.addVital(VitalLog(type = type, value = value, unit = type.unit, note = note.trim()))
    }

    suspend fun deleteVital(id: Long) = dao.deleteVital(id)

    suspend fun seedAshaCampsIfNeeded() {
        if (dao.campCount() > 0) return

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val camps = listOf(
            AshaCamp(
                title = "BP and Sugar Screening",
                location = "Gram Panchayat Hall",
                dateMillis = today.plusDays(2).atStartOfDay(zone).toInstant().toEpochMilli(),
                service = "Blood pressure, glucose, medicine review"
            ),
            AshaCamp(
                title = "Senior Wellness Visit",
                location = "Primary Health Sub-centre",
                dateMillis = today.plusDays(9).atStartOfDay(zone).toInstant().toEpochMilli(),
                service = "Heart check, diet counselling, ASHA follow-up"
            ),
            AshaCamp(
                title = "Vaccination and Check-up Camp",
                location = "School Courtyard",
                dateMillis = today.plusDays(16).atStartOfDay(zone).toInstant().toEpochMilli(),
                service = "Vaccination, fever screening, doctor consultation"
            )
        )
        dao.addCamps(camps)
    }
}
