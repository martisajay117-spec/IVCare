/*
 * IV Care - Smart IV Monitoring System (Master Integrated Firmware)
 * Firmware for ESP32 DevKit V1 (ESP32-WROOM-32)
 *
 * Combines local HX711 Load Cell, IR Drop Sensor, SSD1306 OLED Display,
 * MG995 Safety Clamp, and Wi-Fi / Firebase Cloud Telemetry.
 *
 * Pin Assignments (ESP32 DevKit V1):
 * - HX711 DT   : GPIO 3
 * - HX711 SCK  : GPIO 2
 * - IR Sensor  : GPIO 4
 * - OLED SDA   : GPIO 21
 * - OLED SCL   : GPIO 22
 * - SERVO PWM  : GPIO 18
 */

#include <WiFi.h>
#include <HTTPClient.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <ESP32Servo.h>
#include "HX711.h"

// Configuration Parameters (Connected to Nothing Phone Hotspot)
const char* WIFI_SSID = "Nothing Phone";
const char* WIFI_PASS = "ajay1234";
const char* DEVICE_ID = "ESP32-01";
const char* FIREBASE_TELEMETRY_URL = "https://iv-care-979e0-default-rtdb.asia-southeast1.firebasedatabase.app/telemetry/ESP32-01.json";

// Hardware Pins (Matching your custom setup)
#define DT 3
#define SCK 2
#define IR_SENSOR 4
#define SERVO_PIN 18

// OLED Settings
#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 64
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, -1);

HX711 scale;
Servo clampServo;

// Calibration & Capacity
float calibration_factor = 376.5;
float totalLiquid = 500.0;
float emptyBagWeight = 25.0;

// Telemetry State
float weight = 0.0f;
float liquid = 0.0f;
int remainingPercent = 100;
bool objectDetected = false;
bool isClampClosed = false;

unsigned long lastFirebaseUpload = 0;
const unsigned long uploadInterval = 3000; // Upload every 3 seconds

void setup() {
  Serial.begin(115200);
  delay(500);
  Serial.println("Starting IV Care Integrated Smart Monitor...");

  // Start Load Cell
  scale.begin(DT, SCK);
  scale.set_scale(calibration_factor);
  scale.tare();

  // Start IR Sensor
  pinMode(IR_SENSOR, INPUT);

  // Servo Initialization
  clampServo.attach(SERVO_PIN);
  clampServo.write(0); // Open clamp

  // Start OLED (ESP32 DevKit V1 I2C pins: SDA=21, SCL=22)
  Wire.begin(21, 22);
  if (!display.begin(SSD1306_SWITCHCAPVCC, 0x3C)) {
    Serial.println("OLED not found!");
    while (1);
  }

  display.clearDisplay();
  display.setTextColor(SSD1306_WHITE);
  display.setTextSize(1);
  display.setCursor(15, 10);
  display.println("SMART IV MONITOR");
  display.setCursor(20, 30);
  display.println("Connecting WiFi...");
  display.display();

  // Connect Wi-Fi
  connectWiFi();
}

void loop() {
  // Read Load Cell
  if (scale.is_ready()) {
    weight = scale.get_units(10);
    if (weight < 0) weight = 0;
    liquid = max(0.0f, weight - emptyBagWeight);
    liquid = constrain(liquid, 0, totalLiquid);
    remainingPercent = (int)((liquid / totalLiquid) * 100);
  }

  // Read IR Sensor (Typical LM393 module: LOW means object/drop detected)
  int irValue = digitalRead(IR_SENSOR);
  objectDetected = (irValue == LOW);

  // Local Servo Clamp Safeguard: Auto-close clamp if fluid reaches critical empty level (<5%)
  if (remainingPercent <= 5 && !isClampClosed) {
    clampServo.write(90); // Closed angle
    isClampClosed = true;
    Serial.println("SAFETY SAFEGUARD: IV empty, clamp closed!");
  } else if (remainingPercent > 10 && isClampClosed) {
    clampServo.write(0); // Open angle
    isClampClosed = false;
  }

  // Update OLED Display Locally
  updateOLEDDisplay();

  // Serial Monitor Debugging
  Serial.print("Weight: ");
  Serial.print(weight, 1);
  Serial.print("g | Liquid: ");
  Serial.print(liquid, 0);
  Serial.print("mL (");
  Serial.print(remainingPercent);
  printStatusAndIR();

  // Upload to Firebase every 3 seconds
  if (millis() - lastFirebaseUpload >= uploadInterval) {
    lastFirebaseUpload = millis();
    if (WiFi.status() == WL_CONNECTED) {
      sendTelemetryPayload();
    } else {
      connectWiFi();
    }
  }

  delay(200);
}

void updateOLEDDisplay() {
  display.clearDisplay();

  display.setTextSize(1);
  display.setCursor(15, 0);
  display.println("SMART IV MONITOR");
  display.drawLine(0, 12, 128, 12, SSD1306_WHITE);

  // Display Weight
  display.setCursor(0, 16);
  display.print("Wt: ");
  display.print(weight, 1);
  display.println(" g");

  // Display Liquid
  display.setCursor(0, 27);
  display.print("Vol: ");
  display.print(liquid, 0);
  display.println(" mL");

  // Display IR Status
  display.setCursor(0, 38);
  display.print("IR: ");
  display.println(objectDetected ? "DROP DETECTED" : "NO DROP");

  // Display Liquid Status
  display.setCursor(0, 50);
  if (remainingPercent <= 10) {
    display.println("Status: CRITICAL!");
  } else if (remainingPercent <= 20) {
    display.println("Status: LOW LIQUID!");
  } else {
    display.println("Status: NORMAL");
  }

  display.display();
}

void printStatusAndIR() {
  Serial.print(") | IR: ");
  if (objectDetected) {
    Serial.print("OBJECT ");
  } else {
    Serial.print("NONE ");
  }
  Serial.print("| Clamp: ");
  Serial.println(isClampClosed ? "CLOSED" : "OPEN");
}

void sendTelemetryPayload() {
  HTTPClient http;
  http.begin(FIREBASE_TELEMETRY_URL);
  http.addHeader("Content-Type", "application/json");

  String statusStr = "NORMAL";
  if (remainingPercent <= 10) statusStr = "CRITICAL";
  else if (remainingPercent <= 20) statusStr = "LOW";

  String jsonPayload = "{";
  jsonPayload += "\"deviceId\":\"ESP32-01\",";
  jsonPayload += "\"weightGrams\":" + String(weight, 1) + ",";
  jsonPayload += "\"remainingMl\":" + String((int)liquid) + ",";
  jsonPayload += "\"remainingPercent\":" + String(remainingPercent) + ",";
  jsonPayload += "\"status\":\"" + statusStr + "\",";
  jsonPayload += "\"clampStatus\":\"" + String(isClampClosed ? "CLOSED" : "OPEN") + "\",";
  jsonPayload += "\"irDetected\":" + String(objectDetected ? "true" : "false") + ",";
  jsonPayload += "\"sensorStatus\":\"HX711_IR_OK\",";
  jsonPayload += "\"lastUpdatedTimestamp\":" + String(millis());
  jsonPayload += "}";

  int httpResponseCode = http.PUT(jsonPayload);
  if (httpResponseCode > 0) {
    Serial.print("Firebase Telemetry Sent, Code: ");
    Serial.println(httpResponseCode);
  } else {
    Serial.print("Firebase HTTP PUT Failed, Error: ");
    Serial.println(httpResponseCode);
  }
  http.end();
}

void connectWiFi() {
  if (WiFi.status() == WL_CONNECTED) return;
  Serial.print("Connecting to WiFi: ");
  Serial.println(WIFI_SSID);
  WiFi.begin(WIFI_SSID, WIFI_PASS);
  int attempts = 0;
  while (WiFi.status() != WL_CONNECTED && attempts < 25) {
    delay(500);
    Serial.print(".");
    attempts++;
  }
  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("\nWiFi Connected! IP: " + WiFi.localIP().toString());
  } else {
    Serial.println("\nWiFi Connection Failed! Running offline mode.");
  }
}
