package com.ivcare.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ivcare.app.data.model.DeviceTelemetry
import com.ivcare.app.data.model.IVStatus
import com.ivcare.app.data.model.Patient
import com.ivcare.app.data.model.User
import com.ivcare.app.ui.components.DemoDataBanner
import com.ivcare.app.ui.components.StatMetricCard
import com.ivcare.app.ui.components.StatusBadgeChip
import com.ivcare.app.ui.theme.HospitalBlue
import com.ivcare.app.ui.theme.HospitalBlueDark
import com.ivcare.app.ui.theme.SoftBlueBackground
import com.ivcare.app.ui.theme.SoftBlueContainer
import com.ivcare.app.ui.theme.StatusCriticalRed
import com.ivcare.app.ui.theme.StatusNormalGreen
import com.ivcare.app.ui.theme.TextPrimary
import com.ivcare.app.ui.theme.TextSecondary

@Composable
fun NurseDashboardScreen(
    user: User?,
    patients: List<Patient>,
    telemetryMap: Map<String, DeviceTelemetry>,
    isDemoMode: Boolean,
    onRegisterPatientClick: () -> Unit,
    onPatientClick: (patientId: String) -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMonitorsCount = patients.size
    val normalCount = patients.count { p ->
        val tel = telemetryMap[p.deviceId]
        tel?.status == IVStatus.NORMAL
    }
    val alertCount = patients.count { p ->
        val tel = telemetryMap[p.deviceId]
        tel?.status == IVStatus.LOW || tel?.status == IVStatus.CRITICAL
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SoftBlueBackground)
    ) {
        if (isDemoMode) {
            DemoDataBanner()
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))

                // Welcome Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Welcome, ${user?.name ?: "Nurse Sarah"} 👋",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user?.hospitalName ?: "Royal Care Hospital",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier.background(SoftBlueContainer, shape = RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = HospitalBlue
                        )
                    }
                }
            }

            // Stat Summary Cards Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMetricCard(
                        count = activeMonitorsCount.toString(),
                        label = "Active IV\nMonitors",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = HospitalBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    StatMetricCard(
                        count = normalCount.toString(),
                        label = "Normal",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = StatusNormalGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    StatMetricCard(
                        count = alertCount.toString(),
                        label = "Alerts",
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = StatusCriticalRed,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Patients Header & Register Patient Button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Patients",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = TextPrimary
                    )

                    Button(
                        onClick = onRegisterPatientClick,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HospitalBlue),
                        contentPadding = ButtonDefaults.ContentPadding
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Register Patient",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            // Patient Cards List
            items(patients, key = { it.patientId }) { patient ->
                val tel = telemetryMap[patient.deviceId]
                val status = tel?.status ?: IVStatus.NORMAL
                val remainingMl = tel?.remainingMl ?: 350

                PatientListItemCard(
                    patient = patient,
                    remainingMl = remainingMl,
                    status = status,
                    onClick = { onPatientClick(patient.patientId) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun PatientListItemCard(
    patient: Patient,
    remainingMl: Int,
    status: IVStatus,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = patient.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Room ${patient.roomNumber} | Bed ${patient.bedNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Opacity,
                    contentDescription = null,
                    tint = HospitalBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$remainingMl mL",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))

                StatusBadgeChip(status = status)

                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Details",
                    tint = TextSecondary
                )
            }
        }
    }
}
