package com.mindmatrix.arogyasahaya.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM patient_profile WHERE id = 1")
    fun observeProfile(): Flow<PatientProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: PatientProfile)

    @Query("SELECT * FROM medicines ORDER BY hour, minute, name")
    fun observeMedicines(): Flow<List<Medicine>>

    @Insert
    suspend fun addMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("SELECT * FROM medicines WHERE active = 1")
    suspend fun activeMedicines(): List<Medicine>

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun medicineById(id: Long): Medicine?

    @Query("SELECT * FROM vital_logs ORDER BY recordedAt DESC")
    fun observeVitals(): Flow<List<VitalLog>>

    @Query("SELECT * FROM vital_logs WHERE type = :type ORDER BY recordedAt ASC LIMIT 7")
    fun observeSevenVitals(type: VitalType): Flow<List<VitalLog>>

    @Insert
    suspend fun addVital(log: VitalLog)

    @Query("DELETE FROM vital_logs WHERE id = :id")
    suspend fun deleteVital(id: Long)

    @Query("SELECT * FROM asha_camps ORDER BY dateMillis")
    fun observeCamps(): Flow<List<AshaCamp>>

    @Query("SELECT COUNT(*) FROM asha_camps")
    suspend fun campCount(): Int

    @Insert
    suspend fun addCamps(camps: List<AshaCamp>)
}
