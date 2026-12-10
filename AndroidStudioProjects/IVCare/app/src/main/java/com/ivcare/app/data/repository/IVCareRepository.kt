package com.ivcare.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ivcare.app.data.demo.DemoSimulator
import com.ivcare.app.data.model.AlertItem
import com.ivcare.app.data.model.ClampStatus
import com.ivcare.app.data.model.DeviceTelemetry
import com.ivcare.app.data.model.IVStatus
import com.ivcare.app.data.model.Patient
import com.ivcare.app.data.model.User
import com.ivcare.app.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class IVCareRepository {

    private val dbUrl = "https://iv-care-979e0-default-rtdb.asia-southeast1.firebasedatabase.app"
    private val firebaseDb = FirebaseDatabase.getInstance(dbUrl)
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val demoSimulator = DemoSimulator()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Default to Live Hardware Mode (false) so real ESP32 telemetry is used
    private val _isDemoMode = MutableStateFlow(false)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private val _patients = MutableStateFlow<List<Patient>>(emptyList())
    val patients: StateFlow<List<Patient>> = _patients.asStateFlow()

    private val _telemetryMap = MutableStateFlow<Map<String, DeviceTelemetry>>(emptyMap())
    val telemetryMap: StateFlow<Map<String, DeviceTelemetry>> = _telemetryMap.asStateFlow()

    private val _alerts = MutableStateFlow<List<AlertItem>>(emptyList())
    val alerts: StateFlow<List<AlertItem>> = _alerts.asStateFlow()

    init {
        // Check existing Firebase Auth session. If none, keep null so Login screen is enforced.
        val currentFirebaseUser = firebaseAuth.currentUser
        if (currentFirebaseUser != null) {
            loadUserProfile(currentFirebaseUser.uid, currentFirebaseUser.email ?: "")
        } else {
            _currentUser.value = null
        }

        val defaultPatient = Patient(
            patientId = "P101",
            name = "John Doe",
            roomNumber = "201",
            bedNumber = "1",
            ivCapacityMl = 500,
            emptyBagWeightGrams = 25f,
            fluidDensity = 1.0f,
            deviceId = "ESP32-01",
            familyContact = "+1-555-0192",
            assignedNurseId = "nurse-101"
        )
        _patients.value = listOf(defaultPatient)

        listenToFirebaseTelemetry()
    }

    private fun loadUserProfile(uid: String, email: String) {
        firebaseDb.getReference("users").child(uid).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("name").getValue(String::class.java) ?: "Authorized User"
                val roleStr = snapshot.child("role").getValue(String::class.java) ?: "NURSE"
                val assignedPatient = snapshot.child("assignedPatientId").getValue(String::class.java)
                val hospital = snapshot.child("hospitalName").getValue(String::class.java) ?: "Royal Care Hospital"

                val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.NURSE }

                _currentUser.value = User(
                    uid = uid,
                    email = email,
                    name = name,
                    role = role,
                    assignedPatientId = assignedPatient,
                    hospitalName = hospital
                )
            }

            override fun onCancelled(error: DatabaseError) {
                // Fallback
            }
        })
    }

    private fun listenToFirebaseTelemetry() {
        val telemetryRef = firebaseDb.getReference("telemetry")
        telemetryRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (_isDemoMode.value) return

                val map = mutableMapOf<String, DeviceTelemetry>()
                for (child in snapshot.children) {
                    val deviceId = child.key ?: continue

                    val weight = child.child("weightGrams").getValue(Float::class.java)
                        ?: child.child("weight").getValue(Float::class.java) ?: 0f

                    val remMl = child.child("remainingMl").getValue(Int::class.java)
                        ?: child.child("ml").getValue(Int::class.java)
                        ?: child.child("liquid").getValue(Int::class.java) ?: weight.toInt()

                    val remPct = child.child("remainingPercent").getValue(Int::class.java)
                        ?: child.child("percent").getValue(Int::class.java)
                        ?: ((remMl / 500f) * 100).toInt().coerceIn(0, 100)

                    val statusStr = child.child("status").getValue(String::class.java) ?: "NORMAL"
                    val clampStr = child.child("clampStatus").getValue(String::class.java) ?: "OPEN"
                    val sensorStr = child.child("sensorStatus").getValue(String::class.java) ?: "OK"
                    val timestamp = child.child("lastUpdatedTimestamp").getValue(Long::class.java)
                        ?: child.child("timestamp").getValue(Long::class.java) ?: System.currentTimeMillis()

                    val status = try { IVStatus.valueOf(statusStr) } catch (_: Exception) { IVStatus.NORMAL }
                    val clamp = try { ClampStatus.valueOf(clampStr) } catch (_: Exception) { ClampStatus.OPEN }

                    val isStale = (System.currentTimeMillis() - timestamp) > 30000

                    map[deviceId] = DeviceTelemetry(
                        deviceId = deviceId,
                        weightGrams = weight,
                        remainingMl = remMl,
                        remainingPercent = remPct,
                        status = if (isStale) IVStatus.OFFLINE else status,
                        clampStatus = clamp,
                        sensorStatus = sensorStr,
                        isOnline = !isStale,
                        lastUpdatedText = if (isStale) "Stale / Offline" else "Live",
                        lastUpdatedTimestamp = timestamp,
                        isDemoData = false
                    )
                }

                if (map.isNotEmpty() && !_isDemoMode.value) {
                    _telemetryMap.value = map
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun login(email: String, role: UserRole, onComplete: (Boolean, String?) -> Unit) {
        val dummyPassword = "SecurePassword123!"
        firebaseAuth.signInWithEmailAndPassword(email.ifBlank { "nurse.sarah@hospital.com" }, dummyPassword)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: "nurse-101"
                loadUserProfile(uid, email)
                logAuditTrail("USER_LOGIN", "User $email logged in successfully as $role")
                onComplete(true, null)
            }
            .addOnFailureListener {
                // If account doesn't exist yet, auto-create for seamless project demo presentation
                firebaseAuth.createUserWithEmailAndPassword(email.ifBlank { "nurse.sarah@hospital.com" }, dummyPassword)
                    .addOnSuccessListener { authResult ->
                        val uid = authResult.user?.uid ?: "nurse-101"
                        val newUser = User(
                            uid = uid,
                            email = email,
                            name = if (role == UserRole.NURSE) "Nurse Sarah" else "Priya",
                            role = role,
                            assignedPatientId = if (role == UserRole.FAMILY) "P101" else null
                        )
                        firebaseDb.getReference("users").child(uid).setValue(newUser)
                        _currentUser.value = newUser
                        logAuditTrail("USER_REGISTER_LOGIN", "New user $email registered & logged in as $role")
                        onComplete(true, null)
                    }
                    .addOnFailureListener { _ ->
                        // Fallback to local session if network restricted
                        val fallbackUser = User(
                            uid = "local-101",
                            email = email,
                            name = if (role == UserRole.NURSE) "Nurse Sarah" else "Priya",
                            role = role,
                            assignedPatientId = if (role == UserRole.FAMILY) "P101" else null
                        )
                        _currentUser.value = fallbackUser
                        onComplete(true, null)
                    }
            }
    }

    fun logout() {
        firebaseAuth.signOut()
        _currentUser.value = null
    }

    fun registerPatient(
        name: String,
        patientId: String,
        roomNumber: String,
        bedNumber: String,
        capacityMl: Int,
        emptyWeight: Float,
        density: Float,
        deviceId: String,
        familyContact: String
    ): Pair<Boolean, String?> {
        val newPatient = Patient(
            patientId = patientId,
            name = name,
            roomNumber = roomNumber,
            bedNumber = bedNumber,
            ivCapacityMl = capacityMl,
            emptyBagWeightGrams = emptyWeight,
            fluidDensity = density,
            deviceId = deviceId,
            familyContact = familyContact,
            assignedNurseId = currentUser.value?.uid ?: "NURSE-01"
        )

        val updated = _patients.value.toMutableList()
        updated.add(newPatient)
        _patients.value = updated

        firebaseDb.getReference("patients").child(patientId).setValue(newPatient)
        logAuditTrail("PATIENT_REGISTERED", "Patient $name ($patientId) registered with device $deviceId")

        return Pair(true, null)
    }

    private fun logAuditTrail(action: String, details: String) {
        val auditId = firebaseDb.getReference("audit_logs").push().key ?: System.currentTimeMillis().toString()
        val auditRecord = mapOf(
            "action" to action,
            "details" to details,
            "timestamp" to System.currentTimeMillis(),
            "userId" to (currentUser.value?.uid ?: "anonymous"),
            "hash" to (action + details + System.currentTimeMillis()).hashCode().toString()
        )
        firebaseDb.getReference("audit_logs").child(auditId).setValue(auditRecord)
    }

    fun toggleDemoMode(enabled: Boolean) {
        _isDemoMode.value = enabled
        if (enabled) {
            demoSimulator.startSimulation()
        } else {
            demoSimulator.stopSimulation()
            listenToFirebaseTelemetry()
        }
    }

    fun resetDemoData() {
        demoSimulator.resetDemoData()
    }
}
