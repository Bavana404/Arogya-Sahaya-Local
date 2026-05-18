package com.mindmatrix.arogyasahaya

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.mindmatrix.arogyasahaya.data.AshaCamp
import com.mindmatrix.arogyasahaya.data.Medicine
import com.mindmatrix.arogyasahaya.data.PatientProfile
import com.mindmatrix.arogyasahaya.data.VitalLog
import com.mindmatrix.arogyasahaya.data.VitalType
import com.mindmatrix.arogyasahaya.ui.AppViewModel
import com.mindmatrix.arogyasahaya.ui.DoseSlot
import com.mindmatrix.arogyasahaya.ui.LocalPrescriptionAssistant
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArogyaSahayaApp() }
    }
}

private val Green = Color(0xFF0B6E4F)
private val Ink = Color(0xFF111111)
private val Paper = Color(0xFFFFFCF4)
private val AlertRed = Color(0xFFB00020)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArogyaSahayaApp(viewModel: AppViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(AppTab.Profile) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Paper
        ) {
            Scaffold(
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                label = { Text(tab.title, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .background(Paper)
                ) {
                    Header()
                    when (selectedTab) {
                        AppTab.Profile -> ProfileScreen(viewModel)
                        AppTab.Medicine -> MedicineScreen(viewModel)
                        AppTab.Camps -> CampsScreen(viewModel)
                        AppTab.Vitals -> VitalsScreen(viewModel)
                        AppTab.Sos -> SosScreen(viewModel)
                    }
                }
            }
        }
    }
}

private enum class AppTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Profile("Profile", Icons.Default.Person),
    Medicine("Pills", Icons.Default.Medication),
    Camps("ASHA", Icons.Default.CalendarMonth),
    Vitals("Vitals", Icons.Default.Favorite),
    Sos("SOS", Icons.Default.LocalHospital)
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text("Arogya-Sahaya Local", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Green)
        Text("Offline health companion", fontSize = 18.sp, color = Ink)
    }
}

@Composable
private fun ProfileScreen(viewModel: AppViewModel) {
    val profile by viewModel.profile.collectAsState()
    var name by remember(profile) { mutableStateOf(profile?.name.orEmpty()) }
    var age by remember(profile) { mutableStateOf(profile?.age.orEmpty()) }
    var village by remember(profile) { mutableStateOf(profile?.village.orEmpty()) }
    var conditions by remember(profile) { mutableStateOf(profile?.chronicConditions.orEmpty()) }
    var contact by remember(profile) { mutableStateOf(profile?.emergencyContact.orEmpty()) }
    var workerPhone by remember(profile) { mutableStateOf(profile?.healthWorkerPhone.orEmpty()) }

    LazyColumn(contentPadding = screenPadding(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionTitle("Medical Profile") }
        item { LargeField("Name", name) { name = it } }
        item { LargeField("Age", age, KeyboardType.Number) { age = it } }
        item { LargeField("Village", village) { village = it } }
        item { LargeField("Chronic conditions", conditions) { conditions = it } }
        item { LargeField("Emergency phone", contact, KeyboardType.Phone) { contact = it } }
        item { LargeField("ASHA / health worker phone", workerPhone, KeyboardType.Phone) { workerPhone = it } }
        item {
            Button(
                onClick = {
                    viewModel.saveProfile(
                        PatientProfile(
                            name = name,
                            age = age,
                            village = village,
                            chronicConditions = conditions,
                            emergencyContact = contact,
                            healthWorkerPhone = workerPhone
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.size(10.dp))
                Text("Save Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MedicineScreen(viewModel: AppViewModel) {
    val medicines by viewModel.medicines.collectAsState()
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var slot by remember { mutableStateOf(DoseSlot.Morning) }
    var prescription by remember { mutableStateOf("") }

    LazyColumn(contentPadding = screenPadding(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionTitle("Pill Reminder") }
        item { LargeField("Prescription text", prescription) { prescription = it } }
        item {
            Button(
                onClick = {
                    LocalPrescriptionAssistant.parse(prescription)?.let {
                        name = it.medicineName
                        dosage = it.dosage
                        slot = it.slot
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Parse Prescription", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        item { LargeField("Medicine name", name) { name = it } }
        item { LargeField("Dosage", dosage) { dosage = it } }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DoseSlot.entries.forEach {
                    FilterChip(
                        selected = slot == it,
                        onClick = { slot = it },
                        label = { Text(it.label, fontSize = 16.sp) }
                    )
                }
            }
        }
        item {
            Button(
                onClick = {
                    viewModel.addMedicine(name, dosage, slot)
                    name = ""
                    dosage = ""
                    prescription = ""
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Medication, contentDescription = null)
                Spacer(Modifier.size(10.dp))
                Text("Add Reminder", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        items(medicines, key = { it.id }) { medicine ->
            MedicineCard(
                medicine = medicine,
                onToggle = { viewModel.toggleMedicine(medicine) },
                onDelete = { viewModel.deleteMedicine(medicine) }
            )
        }
    }
}

@Composable
private fun MedicineCard(medicine: Medicine, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(colors = cardColors(), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(medicine.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("${medicine.dosage} • ${medicine.timeLabel} ${"%02d:%02d".format(medicine.hour, medicine.minute)}", fontSize = 17.sp)
            }
            Switch(checked = medicine.active, onCheckedChange = { onToggle() })
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete medicine", tint = AlertRed)
            }
        }
    }
}

@Composable
private fun CampsScreen(viewModel: AppViewModel) {
    val camps by viewModel.camps.collectAsState()
    LazyColumn(contentPadding = screenPadding(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionTitle("ASHA Connect") }
        items(camps, key = { it.id }) { camp -> CampCard(camp) }
    }
}

@Composable
private fun CampCard(camp: AshaCamp) {
    val date = remember(camp.dateMillis) {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date(camp.dateMillis))
    }
    Card(colors = cardColors(), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(date, fontSize = 18.sp, color = Green, fontWeight = FontWeight.Bold)
            Text(camp.title, fontSize = 23.sp, color = Ink, fontWeight = FontWeight.Black)
            Text(camp.location, fontSize = 18.sp, color = Ink)
            Text(camp.service, fontSize = 17.sp, color = Ink)
        }
    }
}

@Composable
private fun VitalsScreen(viewModel: AppViewModel) {
    val vitals by viewModel.vitals.collectAsState()
    var type by remember { mutableStateOf(VitalType.BloodPressure) }
    var value by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val selectedVitals = vitals.filter { it.type == type }.sortedBy { it.recordedAt }.takeLast(7)

    LazyColumn(contentPadding = screenPadding(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionTitle("Vital Log") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                VitalType.entries.forEach {
                    FilterChip(
                        selected = type == it,
                        onClick = { type = it },
                        label = { Text(it.label, fontSize = 15.sp) }
                    )
                }
            }
        }
        item { LargeField("Value (${type.unit})", value, KeyboardType.Decimal) { value = it } }
        item { LargeField("Note", note) { note = it } }
        item {
            Button(
                onClick = {
                    viewModel.addVital(type, value, note)
                    value = ""
                    note = ""
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null)
                Spacer(Modifier.size(10.dp))
                Text("Save Vital", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        item { VitalsChart(selectedVitals, type) }
        items(vitals.take(20), key = { it.id }) { log ->
            VitalRow(log) { viewModel.deleteVital(log.id) }
        }
    }
}

@Composable
private fun VitalsChart(logs: List<VitalLog>, type: VitalType) {
    Card(colors = cardColors(), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("7-entry trend: ${type.label}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(240.dp),
                factory = { context -> LineChart(context) },
                update = { chart ->
                    val entries = logs.mapIndexed { index, log -> Entry(index.toFloat(), log.value) }
                    val dataSet = LineDataSet(entries, type.unit).apply {
                        color = Green.toArgb()
                        valueTextColor = Ink.toArgb()
                        lineWidth = 3f
                        setCircleColor(AlertRed.toArgb())
                        circleRadius = 6f
                        valueTextSize = 14f
                    }
                    chart.data = LineData(dataSet)
                    chart.description = Description().apply { text = "" }
                    chart.axisLeft.textSize = 13f
                    chart.axisRight.isEnabled = false
                    chart.xAxis.textSize = 13f
                    chart.legend.textSize = 14f
                    chart.invalidate()
                }
            )
        }
    }
}

@Composable
private fun VitalRow(log: VitalLog, onDelete: () -> Unit) {
    val date = remember(log.recordedAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(log.recordedAt))
    }
    Card(colors = cardColors(), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${log.type.label}: ${log.value} ${log.unit}", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(date, fontSize = 15.sp)
                if (log.note.isNotBlank()) Text(log.note, fontSize = 16.sp)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete vital", tint = AlertRed)
            }
        }
    }
}

@Composable
private fun SosScreen(viewModel: AppViewModel) {
    val profile by viewModel.profile.collectAsState()
    val context = LocalContext.current
    LazyColumn(contentPadding = screenPadding(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item { SectionTitle("Emergency Mode") }
        item {
            Card(colors = cardColors(), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Patient", fontSize = 18.sp, color = Green, fontWeight = FontWeight.Bold)
                    Text(profile?.name?.ifBlank { "Not added" } ?: "Not added", fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text("Emergency contact: ${profile?.emergencyContact?.ifBlank { "Not added" } ?: "Not added"}", fontSize = 18.sp)
                    Text("Health worker: ${profile?.healthWorkerPhone?.ifBlank { "Not added" } ?: "Not added"}", fontSize = 18.sp)
                }
            }
        }
        item {
            Button(
                onClick = {
                    val phone = profile?.emergencyContact?.filter { it.isDigit() || it == '+' }.orEmpty()
                    val intent = if (phone.isNotBlank()) {
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    } else {
                        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
                            .putExtra("sms_body", "SOS: I need medical help. Please contact my health worker.")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(110.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(34.dp))
                Spacer(Modifier.size(14.dp))
                Text("SOS", fontSize = 36.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun LargeField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 16.sp) },
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp, color = Ink),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        singleLine = label != "Chronic conditions" && label != "Note"
    )
}

@Composable
private fun SectionTitle(text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text, fontSize = 25.sp, fontWeight = FontWeight.Black, color = Ink)
        Divider(color = Green, thickness = 3.dp)
    }
}

private fun screenPadding() = androidx.compose.foundation.layout.PaddingValues(20.dp)

@Composable
private fun cardColors() = CardDefaults.cardColors(containerColor = Color.White)
