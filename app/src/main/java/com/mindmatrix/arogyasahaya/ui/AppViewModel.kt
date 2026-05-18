package com.mindmatrix.arogyasahaya.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.arogyasahaya.ArogyaApp
import com.mindmatrix.arogyasahaya.data.Medicine
import com.mindmatrix.arogyasahaya.data.PatientProfile
import com.mindmatrix.arogyasahaya.data.VitalLog
import com.mindmatrix.arogyasahaya.data.VitalType
import com.mindmatrix.arogyasahaya.reminders.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ArogyaApp
    private val repository = app.repository
    private val scheduler = ReminderScheduler(application)

    val profile: StateFlow<PatientProfile?> = repository.profile.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        null
    )
    val medicines: StateFlow<List<Medicine>> = repository.medicines.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )
    val vitals: StateFlow<List<VitalLog>> = repository.vitals.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )
    val camps = repository.camps.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    init {
        viewModelScope.launch { repository.seedAshaCampsIfNeeded() }
    }

    fun saveProfile(profile: PatientProfile) {
        viewModelScope.launch { repository.saveProfile(profile) }
    }

    fun addMedicine(name: String, dosage: String, slot: DoseSlot) {
        if (name.isBlank() || dosage.isBlank()) return
        viewModelScope.launch {
            val id = repository.addMedicine(
                name = name,
                dosage = dosage,
                timeLabel = slot.label,
                hour = slot.hour,
                minute = slot.minute
            )
            repository.medicineById(id)?.let { scheduler.schedule(it) }
        }
    }

    fun toggleMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val updated = medicine.copy(active = !medicine.active)
            repository.updateMedicine(updated)
            scheduler.schedule(updated)
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            scheduler.cancel(medicine.id)
            repository.deleteMedicine(medicine)
        }
    }

    fun addVital(type: VitalType, value: String, note: String) {
        val parsed = value.toFloatOrNull() ?: return
        viewModelScope.launch { repository.addVital(type, parsed, note) }
    }

    fun deleteVital(id: Long) {
        viewModelScope.launch { repository.deleteVital(id) }
    }
}

enum class DoseSlot(val label: String, val hour: Int, val minute: Int) {
    Morning("Morning", 8, 0),
    Afternoon("Afternoon", 13, 0),
    Night("Night", 20, 0)
}
