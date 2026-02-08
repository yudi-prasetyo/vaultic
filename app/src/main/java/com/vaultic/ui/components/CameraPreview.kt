package com.vaultic.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private const val TAG = "CameraPreview"

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onImageCaptured: (Bitmap) -> Unit,
    onError: (Exception) -> Unit,
    onControllerCreated: (CameraController) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var preview by remember { mutableStateOf<Preview?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    
    Log.d(TAG, "CameraPreview composable starting")
    
    LaunchedEffect(lifecycleOwner) {
        Log.d(TAG, "LaunchedEffect triggered - initializing camera")
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        try {
            val cameraProvider = cameraProviderFuture.get()
            Log.d(TAG, "CameraProvider obtained successfully")
            
            preview = Preview.Builder().build()
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            Log.d(TAG, "Preview and ImageCapture built")
            
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            
            cameraProvider.unbindAll()
            camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )
            Log.d(TAG, "Camera bound to lifecycle successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing camera: ${e.message}", e)
            onError(e)
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            Log.d(TAG, "Disposing CameraPreview - shutting down executor")
            cameraExecutor.shutdown()
        }
    }
    
    // Create the capture function
    val captureImage: () -> Unit = captureImage@{
        Log.d(TAG, "captureImage() called")
        val imageCapture = imageCapture
        if (imageCapture == null) {
            Log.e(TAG, "ImageCapture is null, cannot take picture")
            return@captureImage
        }

        Log.d(TAG, "Taking picture...")
        imageCapture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    Log.d(TAG, "Picture captured successfully")
                    try {
                        val bitmap = imageProxyToBitmap(imageProxy)
                        if (bitmap != null) {
                            Log.d(TAG, "Bitmap created successfully: ${bitmap.width}x${bitmap.height}")
                            onImageCaptured(bitmap)
                        } else {
                            Log.e(TAG, "Failed to convert ImageProxy to Bitmap")
                            onError(Exception("Failed to convert image"))
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing captured image: ${e.message}", e)
                        onError(e)
                    } finally {
                        imageProxy.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(TAG, "Image capture failed: ${exception.message}", exception)
                    onError(exception)
                }
            }
        )
    }
    
    // Create the controller and notify parent
    val controller = remember { CameraController(captureImage) }
    
    SideEffect {
        Log.d(TAG, "Notifying parent of controller creation")
        onControllerCreated(controller)
    }
    
    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                Log.d(TAG, "Creating PreviewView")
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { previewView ->
                Log.d(TAG, "Updating PreviewView surface provider")
                preview?.setSurfaceProvider(previewView.surfaceProvider)
            }
        )
    }
}

class CameraController(private val captureImage: () -> Unit) {
    fun capture() {
        Log.d(TAG, "CameraController.capture() called")
        captureImage()
    }
}

private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
    Log.d(TAG, "Converting ImageProxy to Bitmap, rotation: ${imageProxy.imageInfo.rotationDegrees}")
    val buffer = imageProxy.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    
    val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    if (bitmap == null) {
        Log.e(TAG, "BitmapFactory.decodeByteArray returned null")
        return null
    }
    
    val rotationDegrees = imageProxy.imageInfo.rotationDegrees
    return if (rotationDegrees != 0) {
        Log.d(TAG, "Rotating bitmap by $rotationDegrees degrees")
        val matrix = android.graphics.Matrix()
        matrix.postRotate(rotationDegrees.toFloat())
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } else {
        bitmap
    }
}
