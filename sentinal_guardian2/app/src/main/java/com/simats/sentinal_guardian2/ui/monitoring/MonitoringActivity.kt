package com.simats.sentinal_guardian2.ui.monitoring

import android.Manifest
import android.content.Intent
import android.graphics.RectF
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.simats.sentinal_guardian2.databinding.ActivityMonitoringBinding
import com.simats.sentinal_guardian2.services.FallDetectionService
import com.simats.sentinal_guardian2.ui.dashboard.DashboardActivity
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MonitoringActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMonitoringBinding
    private lateinit var cameraExecutor: ExecutorService

    private val poseDetector by lazy {
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        PoseDetection.getClient(options)
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) {
            startCamera()
            stopFallDetectionService()
        } else {
            Toast.makeText(this, "Permissions not granted by the user.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMonitoringBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val permissions = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE
        )

        if (allPermissionsGranted(permissions)) {
            startCamera()
            stopFallDetectionService()
        } else {
            requestPermissionLauncher.launch(permissions)
        }

        binding.btnStop.setOnClickListener {
            stopFallDetectionService()
            finish()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    private fun allPermissionsGranted(permissions: Array<String>) = permissions.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        processImageProxy(imageProxy)
                    }
                }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalyzer
                )
            } catch (exc: Exception) {
                Log.e("MonitoringActivity", "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private var lastAlertTime: Long = 0

    private fun triggerFallAlert() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastAlertTime > 20000) { // 20 seconds debounce
            lastAlertTime = currentTime
            val alertIntent = Intent(this, FallAlertActivity::class.java)
            startActivity(alertIntent)
        }
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            poseDetector.process(image)
                .addOnSuccessListener { pose ->
                    val landmarks = pose.allPoseLandmarks
                    if (landmarks.isNotEmpty()) {
                        var minX = Float.MAX_VALUE
                        var minY = Float.MAX_VALUE
                        var maxX = Float.MIN_VALUE
                        var maxY = Float.MIN_VALUE
                        for (landmark in landmarks) {
                            val x = landmark.position.x
                            val y = landmark.position.y
                            if (x < minX) minX = x
                            if (y < minY) minY = y
                            if (x > maxX) maxX = x
                            if (y > maxY) maxY = y
                        }
                        
                        val box = RectF(minX, minY, maxX, maxY)
                        val isFall = box.width() > box.height()
                        
                        runOnUiThread {
                            binding.overlayView.updateBoundingBox(box, isFall, image.width, image.height)
                            if (isFall) {
                                triggerFallAlert()
                            }
                        }
                    } else {
                        runOnUiThread {
                            binding.overlayView.updateBoundingBox(null, false, image.width, image.height)
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("MonitoringActivity", "Pose detection failed", e)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    private fun startFallDetectionService() {
        val serviceIntent = Intent(this, FallDetectionService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
        binding.tvStatus.text = "Status: Monitoring Active"
    }

    private fun stopFallDetectionService() {
        val serviceIntent = Intent(this, FallDetectionService::class.java)
        stopService(serviceIntent)
        binding.tvStatus.text = "Status: Stopped"
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
