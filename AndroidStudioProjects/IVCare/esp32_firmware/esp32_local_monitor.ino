/*
 * IV Care - Smart IV Monitoring System (Standalone Local Mode)
 * Firmware for ESP32 DevKit V1 (ESP32-WROOM-32)
 *
 * Runs 100% locally without Wi-Fi or Firebase dependencies!
 *
 * Pin Assignments (ESP32 DevKit V1):
 * - HX711 DOUT : GPIO 4
 * - HX711 SCK  : GPIO 5
 * - OLED SDA   : GPIO 21
 * - OLED SCL   : GPIO 22
 * - SERVO PWM  : GPIO 18
 */

#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <ESP32Servo.h>
#include "HX711.h"

// Hardware Objects
#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 64
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, -1);

HX711 scale;
#define HX711_DOUT_PIN 4
#define HX711_SCK_PIN  5

Servo clampServo;
#define SERVO_PIN 18
#define CLAMP_OPEN_ANGLE 0
#define CLAMP_CLOSED_ANGLE 90

// Calibration Constants
float CALIBRATION_FACTOR = 420.0f; // Calibrated for HX711 load cell
float EMPTY_BAG_WEIGHT = 25.0f;    // Grams
int IV_CAPACITY_ML = 500;          // Standard IV bottle capacity

// Telemetry State
float currentWeightGrams = 0.0f;
int remainingMl = 0;
int remainingPercent = 100;
bool isClampClosed = false;

void setup() {
  Serial.begin(115200);
  delay(500);
  Serial.println("Starting IV Care Local Standalone Monitor...");

  // OLED Initialization (ESP32 DevKit V1 I2C pins: SDA=21, SCL=22)
  Wire.begin(21, 22);
  if(!display.begin(SSD1306_SWITCHCAPVCC, 0x3C)) {
    Serial.println("SSD1306 OLED allocation failed");
  } else {
    display.clearDisplay();
    display.setTextSize(1);
    display.setTextColor(WHITE);
    display.setCursor(0, 10);
    display.println("IV Care Local Mode");
    display.println("Ready for Sensors");
    display.display();
  }

  // HX711 Initialization
  scale.begin(HX711_DOUT_PIN, HX711_SCK_PIN);
  scale.set_scale(CALIBRATION_FACTOR);
  scale.tare(); // Zero the scale

  // Servo Initialization
  clampServo.attach(SERVO_PIN);
  clampServo.write(CLAMP_OPEN_ANGLE);
}

void loop() {
  // Read weight from HX711 load cell
  if (scale.is_ready()) {
    currentWeightGrams = scale.get_units(5); // Average 5 readings
    if (currentWeightGrams < 0) currentWeightGrams = 0;

    float netFluidWeight = max(0.0f, currentWeightGrams - EMPTY_BAG_WEIGHT);
    remainingMl = (int)netFluidWeight;
    remainingPercent = constrain((int)((netFluidWeight / IV_CAPACITY_ML) * 100), 0, 100);
  }

  // Local Servo Clamp Safeguard: Auto-close clamp if fluid reaches critical empty level (<5%)
  if (remainingPercent <= 5 && !isClampClosed) {
    clampServo.write(CLAMP_CLOSED_ANGLE);
    isClampClosed = true;
    Serial.println("SAFETY SAFEGUARD: IV bottle empty, clamp automatically closed!");
  } else if (remainingPercent > 10 && isClampClosed) {
    clampServo.write(CLAMP_OPEN_ANGLE);
    isClampClosed = false;
  }

  // Update OLED Display Locally
  updateOLEDDisplay();

  // Print to Serial Monitor for debugging
  Serial.print("Weight: ");
  Serial.print(currentWeightGrams);
  Serial.print("g | Fluid: ");
  Serial.print(remainingMl);
  Serial.print("mL (");
  Serial.print(remainingPercent);
  Serial.println("%)");

  delay(1000); // 1-second local update loop
}

void updateOLEDDisplay() {
  display.clearDisplay();
  display.setTextSize(1);
  display.setCursor(0, 0);
  display.println("IV CARE - LOCAL BENCH");
  display.drawLine(0, 10, 128, 10, WHITE);

  display.setTextSize(2);
  display.setCursor(0, 18);
  display.print(remainingMl);
  display.println(" mL");

  display.setTextSize(1);
  display.setCursor(0, 40);
  display.print("Level: ");
  display.print(remainingPercent);
  display.println("%");

  display.setCursor(0, 52);
  display.print("Clamp: ");
  display.println(isClampClosed ? "CLOSED (Safe)" : "OPEN");

  display.display();
}
