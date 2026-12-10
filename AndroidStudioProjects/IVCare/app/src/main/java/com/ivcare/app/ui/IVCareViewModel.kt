package com.ivcare.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivcare.app.data.model.AlertItem
import com.ivcare.app.data.model.DeviceTelemetry
import com.ivcare.app.data.model.NotificationFilterTab
import com.ivcare.app.data.model.Patient
import com.ivcare.app.data.model.User
import com.ivcare.app.data.model.UserRole
import com.ivcare.app.data.repository.IVCareRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterPatientFormState(
    val name: String = "",
    val patientId: String = "",
    val roomNumber: String = "",
    val bedNumber: String = "",
    val capacityMl: String = "500",
    val emptyWeightGrams: String = "25",
    val fluidDensity: String = "1.0",
    val deviceId: String = "",
    val familyContact: String = "",
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class IVCareViewModel(
    private val repository: IVCareRepository = IVCareRepository()
) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser
    val isDemoMode: StateFlow<Boolean> = repository.isDemoMode
    val patients: StateFlow<List<Patient>> = repository.patients
    val telemetryMap: StateFlow<Map<String, DeviceTelemetry>> = repository.telemetryMap
    val alerts: StateFlow<List<AlertItem>> = repository.alerts

    private val _selectedPatientId = MutableStateFlow<String?>("P101")
    val selectedPatientId: StateFlow<String?> = _selectedPatientId.asStateFlow()

    private val _registerForm = MutableStateFlow(RegisterPatientFormState())
    val registerForm: StateFlow<RegisterPatientFormState> = _registerForm.asStateFlow()

    private val _notificationTab = MutableStateFlow(NotificationFilterTab.ALL)
    val notificationTab: StateFlow<NotificationFilterTab> = _notificationTab.asStateFlow()

    private val _loginRole = MutableStateFlow(UserRole.NURSE)
    val loginRole: StateFlow<UserRole> = _loginRole.asStateFlow()

    fun setLoginRole(role: UserRole) {
        _loginRole.value = role
    }

    fun login(email: String, onComplete: () -> Unit = {}) {
        repository.login(email, _loginRole.value) { _, _ ->
            onComplete()
        }
    }

    fun logout() {
        repository.logout()
    }

    fun selectPatient(patientId: String) {
        _selectedPatientId.value = patientId
    }

    fun setNotificationTab(tab: NotificationFilterTab) {
        _notificationTab.value = tab
    }

    fun updateRegisterForm(
        name: String? = null,
        patientId: String? = null,
        roomNumber: String? = null,
        bedNumber: String? = null,
        capacityMl: String? = null,
        emptyWeight: String? = null,
        density: String? = null,
        deviceId: String? = null,
        familyContact: String? = null
    ) {
        val current = _registerForm.value
        _registerForm.value = current.copy(
            name = name ?: current.name,
            patientId = patientId ?: current.patientId,
            roomNumber = roomNumber ?: current.roomNumber,
            bedNumber = bedNumber ?: current.bedNumber,
            capacityMl = capacityMl ?: current.capacityMl,
            emptyWeightGrams = emptyWeight ?: current.emptyWeightGrams,
            fluidDensity = density ?: current.fluidDensity,
            deviceId = deviceId ?: current.deviceId,
            familyContact = familyContact ?: current.familyContact,
            errorMessage = null
        )
    }

    fun registerPatient(onSuccess: () -> Unit) {
        val form = _registerForm.value
        if (form.name.isBlank() || form.patientId.isBlank() || form.roomNumber.isBlank() ||
            form.bedNumber.isBlank() || form.deviceId.isBlank()
        ) {
            _registerForm.value = form.copy(errorMessage = "Please fill in all required fields.")
            return
        }

        val cap = form.capacityMl.toIntOrNull() ?: 500
        val weight = form.emptyWeightGrams.toFloatOrNull() ?: 25f
        val dens = form.fluidDensity.toFloatOrNull() ?: 1.0f

        val result = repository.registerPatient(
            name = form.name.trim(),
            patientId = form.patientId.trim(),
            roomNumber = form.roomNumber.trim(),
            bedNumber = form.bedNumber.trim(),
            capacityMl = cap,
            emptyWeight = weight,
            density = dens,
            deviceId = form.deviceId.trim(),
            familyContact = form.familyContact.trim()
        )

        if (result.first) {
            _registerForm.value = RegisterPatientFormState(isSuccess = true)
            _selectedPatientId.value = form.patientId.trim()
            onSuccess()
        } else {
            _registerForm.value = form.copy(errorMessage = result.second)
        }
    }

    fun toggleDemoMode(enabled: Boolean) {
        repository.toggleDemoMode(enabled)
    }

    fun resetDemoData() {
        repository.resetDemoData()
    }
}
