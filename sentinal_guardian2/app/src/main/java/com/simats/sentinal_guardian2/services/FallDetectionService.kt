package com.simats.sentinal_guardian2.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.simats.sentinal_guardian2.R
import com.simats.sentinal_guardian2.ui.dashboard.DashboardActivity
import com.simats.sentinal_guardian2.ui.monitoring.FallAlertActivity
import kotlin.math.sqrt

class FallDetectionService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    // Thresholds for fall detection (simplified for demonstration)
    private val FALL_THRESHOLD = 25.0f // High acceleration (impact)
    private val FREE_FALL_THRESHOLD = 5.0f // Low acceleration (free fall)

    private var isFreeFallDetected = false

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notificationIntent = Intent(this, DashboardActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0, notificationIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "SentinelGuardianChannel")
            .setContentTitle("Sentinel Guardian")
            .setContentText("Monitoring for falls in the background...")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .build()

        startForeground(1, notification)

        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val acceleration = sqrt((x * x + y * y + z * z).toDouble()).toFloat()

            // Detect free fall (acceleration drops below normal gravity)
            if (acceleration < FREE_FALL_THRESHOLD) {
                isFreeFallDetected = true
                Log.d("FallDetection", "Free fall detected: $acceleration")
            }

            // Detect impact after free fall
            if (isFreeFallDetected && acceleration > FALL_THRESHOLD) {
                Log.d("FallDetection", "Impact detected: $acceleration. Fall Confirmed!")
                isFreeFallDetected = false
                triggerFallAlert()
            }
        }
    }

    private fun triggerFallAlert() {
        val alertIntent = Intent(this, FallAlertActivity::class.java)
        alertIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(alertIntent)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                "SentinelGuardianChannel",
                "Sentinel Guardian Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }
}
