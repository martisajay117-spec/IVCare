package com.ivcare.app.data.model

enum class UserRole {
    NURSE,
    FAMILY
}

enum class IVStatus {
    NORMAL,
    LOW,
    CRITICAL,
    SENSOR_ERROR,
    OFFLINE
}

enum class ClampStatus {
    OPEN,
    CLOSED
}

enum class AlertType {
    ALERT,
    INFO,
    UPDATE
}

data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val role: UserRole = UserRole.NURSE,
    val assignedPatientId: String? = null,
    val hospitalName: String = "Royal Care Hospital"
)

data class Patient(
    val patientId: String = "",
    val name: String = "",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val ivCapacityMl: Int = 500,
    val emptyBagWeightGrams: Float = 25f,
    val fluidDensity: Float = 1.0f,
    val deviceId: String = "",
    val familyContact: String = "",
    val assignedNurseId: String = ""
)

data class TelemetryPoint(
    val label: String,
    val percent: Float
)

data class DeviceTelemetry(
    val deviceId: String = "",
    val weightGrams: Float = 0f,
    val remainingMl: Int = 0,
    val remainingPercent: Int = 0,
    val status: IVStatus = IVStatus.NORMAL,
    val clampStatus: ClampStatus = ClampStatus.OPEN,
    val sensorStatus: String = "OK",
    val isOnline: Boolean = true,
    val lastUpdatedText: String = "Just now",
    val lastUpdatedTimestamp: Long = System.currentTimeMillis(),
    val historicalPoints: List<TelemetryPoint> = emptyList(),
    val isDemoData: Boolean = false
)

data class AlertItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val roomBed: String = "",
    val timestamp: String = "",
    val type: AlertType = AlertType.ALERT,
    val patientId: String = "",
    val patientName: String = ""
)

enum class NotificationFilterTab {
    ALL,
    ALERTS,
    UPDATES
}
