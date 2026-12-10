const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

/**
 * Validates telemetry received from ESP32 device, evaluates liquid level thresholds,
 * updates patient record, and triggers FCM alerts for Nurse & Family users.
 */
exports.processTelemetryUpdate = functions.database.ref('/telemetry/{deviceId}')
  .onWrite(async (change, context) => {
    const deviceId = context.params.deviceId;
    const telemetry = change.after.val();

    if (!telemetry) return null;

    const db = admin.database();

    // Fetch patient assigned to this deviceId
    const patientsSnapshot = await db.ref('/patients')
      .orderByChild('deviceId')
      .equalTo(deviceId)
      .once('value');

    if (!patientsSnapshot.exists()) {
      console.log(`No active patient registered for device ${deviceId}`);
      return null;
    }

    let patientId = null;
    let patientData = null;
    patientsSnapshot.forEach(child => {
      patientId = child.key;
      patientData = child.val();
    });

    const weightGrams = telemetry.weightGrams || 0;
    const emptyWeightGrams = patientData.emptyBagWeightGrams || 25;
    const fluidCapacityMl = patientData.ivCapacityMl || 500;
    const fluidDensity = patientData.fluidDensity || 1.0;

    // Fluid volume calculation
    const netFluidWeightGrams = Math.max(0, weightGrams - emptyWeightGrams);
    const calculatedMl = Math.round(netFluidWeightGrams / fluidDensity);
    const calculatedPercent = Math.min(100, Math.round((calculatedMl / fluidCapacityMl) * 100));

    // Determine Status
    let status = 'NORMAL';
    if (calculatedPercent <= 10) {
      status = 'CRITICAL';
    } else if (calculatedPercent <= 20) {
      status = 'LOW';
    }

    // Update patient live telemetry snapshot
    await db.ref(`/patients/${patientId}/currentVolumeMl`).set(calculatedMl);
    await db.ref(`/patients/${patientId}/currentPercent`).set(calculatedPercent);
    await db.ref(`/patients/${patientId}/status`).set(status);

    // Alert Processing & Deduplication
    if (status === 'LOW' || status === 'CRITICAL') {
      const alertId = `alert_${patientId}_${status}`;
      const lastAlertRef = db.ref(`/alerts/${alertId}`);
      const lastAlertSnap = await lastAlertRef.once('value');
      const now = Date.now();

      // Deduplicate: send push notification at most once every 5 minutes per status
      if (!lastAlertSnap.exists() || (now - lastAlertSnap.val().timestamp > 5 * 60 * 1000)) {
        const title = status === 'CRITICAL' ? '⚠️ CRITICAL IV FLUID ALERT!' : '⚠️ Low IV Fluid Warning';
        const body = `Patient ${patientData.name} (Room ${patientData.roomNumber} | Bed ${patientData.bedNumber}) has ${calculatedMl} mL (${calculatedPercent}%) remaining.`;

        await lastAlertRef.set({
          id: alertId,
          title: title,
          message: body,
          roomBed: `Room ${patientData.roomNumber} | Bed ${patientData.bedNumber}`,
          timestamp: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
          type: 'ALERT',
          patientId: patientId,
          patientName: patientData.name,
          createdAt: now
        });

        // Send Push Notification via FCM
        const topic = `patient_${patientId}`;
        const messagePayload = {
          notification: {
            title: title,
            body: body
          },
          data: {
            patientId: patientId,
            status: status,
            remainingMl: String(calculatedMl)
          },
          topic: topic
        };

        await admin.messaging().send(messagePayload);
        console.log(`Sent FCM alert for patient ${patientData.name} (${status})`);
      }
    }

    return null;
  });
