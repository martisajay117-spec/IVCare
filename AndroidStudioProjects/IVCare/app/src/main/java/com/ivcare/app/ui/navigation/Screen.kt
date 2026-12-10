package com.ivcare.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object NurseDashboard : Screen("nurse_dashboard")
    object RegisterPatient : Screen("register_patient")
    object PatientMonitoring : Screen("patient_monitoring")
    object FamilyDashboard : Screen("family_dashboard")
    object Notifications : Screen("notifications")
    object Profile : Screen("profile")
}
