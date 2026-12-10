package com.ivcare.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ivcare.app.data.model.UserRole
import com.ivcare.app.ui.IVCareViewModel
import com.ivcare.app.ui.screens.FamilyDashboardScreen
import com.ivcare.app.ui.screens.LoginScreen
import com.ivcare.app.ui.screens.NotificationsScreen
import com.ivcare.app.ui.screens.NurseDashboardScreen
import com.ivcare.app.ui.screens.PatientMonitoringScreen
import com.ivcare.app.ui.screens.ProfileScreen
import com.ivcare.app.ui.screens.RegisterPatientScreen
import com.ivcare.app.ui.theme.HospitalBlue
import com.ivcare.app.ui.theme.TextSecondary

@Composable
fun IVCareNavigation(
    viewModel: IVCareViewModel
) {
    val navController = rememberNavController()

    val currentUser by viewModel.currentUser.collectAsState()
    val isDemoMode by viewModel.isDemoMode.collectAsState()
    val patients by viewModel.patients.collectAsState()
    val telemetryMap by viewModel.telemetryMap.collectAsState()
    val alerts by viewModel.alerts.collectAsState()
    val selectedPatientId by viewModel.selectedPatientId.collectAsState()
    val registerFormState by viewModel.registerForm.collectAsState()
    val notificationTab by viewModel.notificationTab.collectAsState()
    val loginRole by viewModel.loginRole.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isLoggedIn = currentUser != null

    val showBottomBar = isLoggedIn && currentRoute != Screen.Login.route && currentRoute != Screen.RegisterPatient.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    val isNurse = currentUser?.role == UserRole.NURSE

                    val items = if (isNurse) {
                        listOf(
                            Triple(Screen.NurseDashboard.route, "Home", Icons.Default.Home),
                            Triple(Screen.NurseDashboard.route, "Patients", Icons.Default.People),
                            Triple(Screen.Notifications.route, "Notifications", Icons.Default.Notifications),
                            Triple(Screen.Profile.route, "Profile", Icons.Default.Person)
                        )
                    } else {
                        listOf(
                            Triple(Screen.FamilyDashboard.route, "Home", Icons.Default.Home),
                            Triple(Screen.Notifications.route, "Notifications", Icons.Default.Notifications),
                            Triple(Screen.Profile.route, "Profile", Icons.Default.Person)
                        )
                    }

                    items.forEach { (route, label, icon) ->
                        val isSelected = currentRoute == route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = HospitalBlue,
                                selectedTextColor = HospitalBlue,
                                indicatorColor = Color(0xFFEBF3FE),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (isLoggedIn) {
                if (currentUser?.role == UserRole.NURSE) Screen.NurseDashboard.route else Screen.FamilyDashboard.route
            } else {
                Screen.Login.route
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    selectedRole = loginRole,
                    onRoleSelected = { viewModel.setLoginRole(it) },
                    onLoginSubmitted = { email ->
                        viewModel.login(email) {
                            val targetRoute = if (viewModel.currentUser.value?.role == UserRole.NURSE) {
                                Screen.NurseDashboard.route
                            } else {
                                Screen.FamilyDashboard.route
                            }
                            navController.navigate(targetRoute) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Screen.NurseDashboard.route) {
                NurseDashboardScreen(
                    user = currentUser,
                    patients = patients,
                    telemetryMap = telemetryMap,
                    isDemoMode = isDemoMode,
                    onRegisterPatientClick = { navController.navigate(Screen.RegisterPatient.route) },
                    onPatientClick = { patientId ->
                        viewModel.selectPatient(patientId)
                        navController.navigate(Screen.PatientMonitoring.route)
                    },
                    onNotificationClick = { navController.navigate(Screen.Notifications.route) }
                )
            }

            composable(Screen.RegisterPatient.route) {
                RegisterPatientScreen(
                    formState = registerFormState,
                    onFormChange = { name, patientId, room, bed, cap, weight, dens, devId, family ->
                        viewModel.updateRegisterForm(name, patientId, room, bed, cap, weight, dens, devId, family)
                    },
                    onSubmit = {
                        viewModel.registerPatient(
                            onSuccess = {
                                navController.navigate(Screen.PatientMonitoring.route) {
                                    popUpTo(Screen.RegisterPatient.route) { inclusive = true }
                                }
                            }
                        )
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.PatientMonitoring.route) {
                val currentPatient = patients.find { it.patientId == selectedPatientId } ?: patients.firstOrNull()
                val currentTelemetry = currentPatient?.let { telemetryMap[it.deviceId] }

                PatientMonitoringScreen(
                    patient = currentPatient,
                    telemetry = currentTelemetry,
                    isDemoMode = isDemoMode,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.FamilyDashboard.route) {
                val familyPatientId = currentUser?.assignedPatientId ?: "P101"
                val familyPatient = patients.find { it.patientId == familyPatientId } ?: patients.firstOrNull()
                val familyTelemetry = familyPatient?.let { telemetryMap[it.deviceId] }

                FamilyDashboardScreen(
                    user = currentUser,
                    patient = familyPatient,
                    telemetry = familyTelemetry,
                    isDemoMode = isDemoMode,
                    onNotificationClick = { navController.navigate(Screen.Notifications.route) }
                )
            }

            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    alerts = alerts,
                    selectedTab = notificationTab,
                    isDemoMode = isDemoMode,
                    onTabSelected = { viewModel.setNotificationTab(it) }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    user = currentUser,
                    isDemoMode = isDemoMode,
                    onToggleDemoMode = { viewModel.toggleDemoMode(it) },
                    onResetDemoData = { viewModel.resetDemoData() },
                    onLogoutClick = {
                        viewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
