package com.ivcare.app.data.demo

import com.ivcare.app.data.model.AlertItem
import com.ivcare.app.data.model.AlertType
import com.ivcare.app.data.model.ClampStatus
import com.ivcare.app.data.model.DeviceTelemetry
import com.ivcare.app.data.model.IVStatus
import com.ivcare.app.data.model.Patient
import com.ivcare.app.data.model.TelemetryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DemoSimulator {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var simulationJob: Job? = null

    private val _demoPatients = MutableStateFlow<List<Patient>>(emptyList())
    val demoPatients: StateFlow<List<Patient>> = _demoPatients.asStateFlow()

    private val _demoTelemetry = MutableStateFlow<Map<String, DeviceTelemetry>>(emptyMap())
    val demoTelemetry: StateFlow<Map<String, DeviceTelemetry>> = _demoTelemetry.asStateFlow()

    private val _demoAlerts = MutableStateFlow<List<AlertItem>>(emptyList())
    val demoAlerts: StateFlow<List<AlertItem>> = _demoAlerts.asStateFlow()

    private var currentMlP101 = 350
    private var currentMlP102 = 80
    private var currentMlP103 = 250

    init {
        resetDemoData()
    }

    fun resetDemoData() {
        val patients = listOf(
            Patient(
                patientId = "P101",
                name = "John Doe",
                roomNumber = "201",
                bedNumber = "1",
                ivCapacityMl = 500,
                emptyBagWeightGrams = 25f,
                fluidDensity = 1.0f,
                deviceId = "ESP32-01",
                familyContact = "+1-555-0192",
                assignedNurseId = "NURSE-01"
            ),
            Patient(
                patientId = "P102",
                name = "Aisha Khan",
                roomNumber = "202",
                bedNumber = "2",
                ivCapacityMl = 500,
                emptyBagWeightGrams = 25f,
                fluidDensity = 1.0f,
                deviceId = "ESP32-02",
                familyContact = "+1-555-0144",
                assignedNurseId = "NURSE-01"
            ),
            Patient(
                patientId = "P103",
                name = "Rahul Mehta",
                roomNumber = "203",
                bedNumber = "1",
                ivCapacityMl = 500,
                emptyBagWeightGrams = 25f,
                fluidDensity = 1.0f,
                deviceId = "ESP32-03",
                familyContact = "+1-555-0188",
                assignedNurseId = "NURSE-01"
            )
        )
        _demoPatients.value = patients

        currentMlP101 = 350
        currentMlP102 = 80
        currentMlP103 = 250

        updateTelemetryState()

        _demoAlerts.value = listOf(
            AlertItem(
                id = "alt-1",
                title = "Low Liquid Alert",
                message = "Room 202 | Bed 2",
                roomBed = "Room 202 | Bed 2",
                timestamp = "12:40 PM",
                type = AlertType.ALERT,
                patientId = "P102",
                patientName = "Aisha Khan"
            ),
            AlertItem(
                id = "alt-2",
                title = "Monitoring Started",
                message = "Patient: Aisha Khan",
                roomBed = "Room 202 | Bed 2",
                timestamp = "12:20 PM",
                type = AlertType.INFO,
                patientId = "P102",
                patientName = "Aisha Khan"
            ),
            AlertItem(
                id = "alt-3",
                title = "Status Updated",
                message = "Room 201 | Bed 1",
                roomBed = "Room 201 | Bed 1",
                timestamp = "12:15 PM",
                type = AlertType.UPDATE,
                patientId = "P101",
                patientName = "John Doe"
            )
        )
    }

    fun startSimulation() {
        stopSimulation()
        simulationJob = scope.launch {
            while (true) {
                delay(3000)
                currentMlP101 = (currentMlP101 - 5).coerceAtLeast(0)
                currentMlP102 = (currentMlP102 - 5).coerceAtLeast(0)
                currentMlP103 = (currentMlP103 - 5).coerceAtLeast(0)

                updateTelemetryState()

                if (currentMlP101 <= 50 && currentMlP101 > 40) {
                    addAlert("Critical IV Level!", "John Doe (Room 201 | Bed 1)", "P101", "John Doe", AlertType.ALERT)
                }
            }
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
    }

    fun addPatient(patient: Patient) {
        val updated = _demoPatients.value.toMutableList()
        updated.add(patient)
        _demoPatients.value = updated

        val currentMap = _demoTelemetry.value.toMutableMap()
        currentMap[patient.deviceId] = DeviceTelemetry(
            deviceId = patient.deviceId,
            weightGrams = patient.emptyBagWeightGrams + patient.ivCapacityMl * patient.fluidDensity,
            remainingMl = patient.ivCapacityMl,
            remainingPercent = 100,
            status = IVStatus.NORMAL,
            clampStatus = ClampStatus.OPEN,
            sensorStatus = "OK",
            isOnline = true,
            lastUpdatedText = getCurrentTimeString(),
            historicalPoints = listOf(
                TelemetryPoint("12PM", 100f),
                TelemetryPoint("12:15PM", 100f),
                TelemetryPoint("12:30PM", 100f),
                TelemetryPoint("Now", 100f)
            ),
            isDemoData = true
        )
        _demoTelemetry.value = currentMap

        addAlert("Monitoring Started", "Patient: ${patient.name}", patient.patientId, patient.name, AlertType.INFO)
    }

    private fun updateTelemetryState() {
        val timeStr = getCurrentTimeString()
        val p101Pct = (currentMlP101 / 500f * 100).toInt()
        val p102Pct = (currentMlP102 / 500f * 100).toInt()
        val p103Pct = (currentMlP103 / 500f * 100).toInt()

        val p101Status = calculateStatus(p101Pct)
        val p102Status = calculateStatus(p102Pct)
        val p103Status = calculateStatus(p103Pct)

        val map = mapOf(
            "ESP32-01" to DeviceTelemetry(
                deviceId = "ESP32-01",
                weightGrams = 25f + currentMlP101,
                remainingMl = currentMlP101,
                remainingPercent = p101Pct,
                status = p101Status,
                clampStatus = if (p101Pct == 0) ClampStatus.CLOSED else ClampStatus.OPEN,
                sensorStatus = "HX711 OK",
                isOnline = true,
                lastUpdatedText = timeStr,
                historicalPoints = listOf(
                    TelemetryPoint("12PM", 100f),
                    TelemetryPoint("12:15PM", 85f),
                    TelemetryPoint("12:30PM", 75f),
                    TelemetryPoint("12:45PM", p101Pct.toFloat())
                ),
                isDemoData = true
            ),
            "ESP32-02" to DeviceTelemetry(
                deviceId = "ESP32-02",
                weightGrams = 25f + currentMlP102,
                remainingMl = currentMlP102,
                remainingPercent = p102Pct,
                status = p102Status,
                clampStatus = if (p102Pct < 15) ClampStatus.CLOSED else ClampStatus.OPEN,
                sensorStatus = "HX711 OK",
                isOnline = true,
                lastUpdatedText = timeStr,
                historicalPoints = listOf(
                    TelemetryPoint("12PM", 60f),
                    TelemetryPoint("12:15PM", 40f),
                    TelemetryPoint("12:30PM", 25f),
                    TelemetryPoint("12:45PM", p102Pct.toFloat())
                ),
                isDemoData = true
            ),
            "ESP32-03" to DeviceTelemetry(
                deviceId = "ESP32-03",
                weightGrams = 25f + currentMlP103,
                remainingMl = currentMlP103,
                remainingPercent = p103Pct,
                status = p103Status,
                clampStatus = ClampStatus.OPEN,
                sensorStatus = "HX711 OK",
                isOnline = true,
                lastUpdatedText = timeStr,
                historicalPoints = listOf(
                    TelemetryPoint("12PM", 90f),
                    TelemetryPoint("12:15PM", 75f),
                    TelemetryPoint("12:30PM", 60f),
                    TelemetryPoint("12:45PM", p103Pct.toFloat())
                ),
                isDemoData = true
            )
        )
        _demoTelemetry.value = map
    }

    private fun calculateStatus(pct: Int): IVStatus {
        return when {
            pct <= 10 -> IVStatus.CRITICAL
            pct <= 20 -> IVStatus.LOW
            else -> IVStatus.NORMAL
        }
    }

    private fun addAlert(title: String, message: String, patientId: String, patientName: String, type: AlertType) {
        val newAlert = AlertItem(
            id = "alt-${System.currentTimeMillis()}",
            title = title,
            message = message,
            roomBed = message,
            timestamp = getCurrentTimeString(),
            type = type,
            patientId = patientId,
            patientName = patientName
        )
        _demoAlerts.value = listOf(newAlert) + _demoAlerts.value
    }

    private fun getCurrentTimeString(): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(Date())
    }
}
