# IV Care – Smart IV Monitoring System 🏥💧

IV Care is a native Android application and IoT hardware monitoring system designed to track intravenous (IV) fluid levels in real time, generate timely alerts, and streamline patient monitoring for hospital nurses and family members.

---

## 🌟 Features

- **Professional Hospital Theme**: Navy blue and white design, rounded cards, custom iconography, and typography matching medical dashboard design standards.
- **Nurse Dashboard**:
  - Live patient counters for **Active IV Monitors**, **Normal**, and **Alerts**.
  - Patient cards showing room, bed, remaining fluid (mL), and status badges.
  - "+ Register Patient" form with duplicate device validation.
- **Live Patient Monitoring**:
  - Animated circular liquid level gauge with remaining percentage & mL volume.
  - ESP32 connection status indicator and last updated timestamp.
  - Liquid level trend line graph displaying historical flow rate over time.
  - Warning alert banner for Low (<20%) or Critical (<10%) fluid levels.
- **Family Dashboard**:
  - Secure read-only view restricted to assigned family members.
  - Clear real-time status update without hardware modification permissions.
- **Notifications Hub**:
  - Filter tabs for All, Alerts, and Updates.
  - Push notification integration via Firebase Cloud Messaging (FCM).
- **Interactive Demo Mode for Presentations**:
  - Integrated simulation engine that models fluid volume dropping from 500 mL to 0 mL.
  - Allows demonstrating Low Liquid Alerts, Critical Alerts, Clamp Closures, and Offline events live on stage without physical hardware connected.
  - Includes a quick toggle to switch between Live ESP32 Hardware and Demo Mode.

---

## 🛠️ Technology Stack

- **Android App**: Kotlin, Jetpack Compose, Material Design 3, MVVM Architecture, StateFlow.
- **Backend & Cloud**: Firebase Auth, Firebase Realtime Database, Firebase Cloud Messaging (FCM), Firebase Cloud Functions.
- **Hardware Integration**: ESP32-C3 Microcontroller, HX711 Load Cell Amplifier, SSD1306 OLED Display (0.96"), MG995 Servo Motor Safety Clamp.

---

## 📁 Repository & Project Structure

```
IVCare/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/ivcare/app/
│           ├── MainActivity.kt
│           ├── data/
│           │   ├── demo/DemoSimulator.kt
│           │   ├── model/Models.kt
│           │   └── repository/IVCareRepository.kt
│           ├── service/IVCareMessagingService.kt
│           ├── ui/
│           │   ├── IVCareViewModel.kt
│           │   ├── components/CommonComponents.kt
│           │   ├── navigation/
│           │   │   ├── IVCareNavigation.kt
│           │   │   └── Screen.kt
│           │   ├── screens/
│           │   │   ├── FamilyDashboardScreen.kt
│           │   │   ├── LoginScreen.kt
│           │   │   ├── NotificationsScreen.kt
│           │   │   ├── NurseDashboardScreen.kt
│           │   │   ├── PatientMonitoringScreen.kt
│           │   │   ├── ProfileScreen.kt
│           │   │   └── RegisterPatientScreen.kt
│           │   └── theme/
│           │       ├── Color.kt
│           │       ├── Theme.kt
│           │       └── Type.kt
├── database.rules.json
├── functions/
│   ├── index.js
│   └── package.json
├── esp32_firmware/
│   └── esp32_iv_monitor.ino
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🚀 How to Run the App in Android Studio

1. **Open Project**: Launch Android Studio and select **Open**, navigating to `~/AndroidStudioProjects/IVCare`.
2. **Gradle Sync**: Click **Sync Project with Gradle Files**.
3. **Run Application**: Connect an Android device or start an Android Virtual Device (AVD) running Android 8.0+ (API level 26+). Press `Shift + F10` or click **Run 'app'**.

---

## 🧪 Demo Mode (College Presentation Mode)

1. Launch the app and log in using **Nurse** role.
2. Navigate to **Profile / Settings**.
3. Enable **Demo Simulation Mode**.
4. The app will automatically simulate fluid levels dropping from 500 mL down to 0 mL:
   - At **350 mL (70%)**: Status shows **Normal** (Green chip).
   - At **80 mL (16%)**: Triggers **Low Liquid Alert** (Orange chip & notification).
   - At **40 mL (8%)**: Triggers **Critical Liquid Alert** (Red warning banner).
   - At **0 mL (0%)**: Clamp status changes to **CLOSED** as simulated safeguard.
5. All simulated readings display a `DEMO DATA` banner.

---

## ⚡ ESP32 Hardware Integration Setup

1. Open `esp32_firmware/esp32_iv_monitor.ino` in Arduino IDE.
2. Install required libraries via Library Manager:
   - `HX711 Arduino Library` by Bogde
   - `Adafruit SSD1306` & `Adafruit GFX Library`
   - `ESP32Servo`
3. Update `WIFI_SSID`, `WIFI_PASS`, and `FIREBASE_TELEMETRY_URL` with your credentials.
4. Upload to the ESP32-C3 microcontroller.

---

## ⚠️ Safety Disclaimer

This project is an **educational prototype** developed for presentation and research purposes. It is **not a clinically validated medical device**. The application does not support remote mechanical operation of the IV clamp over the internet; local hardware safeguards operate independently on the ESP32 device.
