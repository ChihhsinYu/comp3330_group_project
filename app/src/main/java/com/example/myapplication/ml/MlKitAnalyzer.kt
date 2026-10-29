package com.example.myapplication.ml

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class MlResult(
    val objectLabels: List<String>,
    val texts: List<String>
)

@Singleton
class MlKitAnalyzer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val objectDetector by lazy {
        ObjectDetection.getClient(
            ObjectDetectorOptions.Builder()
                .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                .enableMultipleObjects()
                .enableClassification()
                .build()
        )
    }

    private val textRecognizer by lazy {
        // Chinese model also covers Latin characters used in HK signage
        TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
    }

    /**
     * Runs ObjectDetector + TextRecognizer in parallel and returns raw outputs.
     * Both ML Kit calls are on-device; nothing leaves the phone.
     */
    suspend fun analyze(uri: Uri): MlResult {
        val image = InputImage.fromFilePath(context, uri)
        // Parallel execution – halves analysis latency.
        val objectsDeferred = objectDetector.process(image)
        val textDeferred = textRecognizer.process(image)

        val objects = objectsDeferred.await()
        val text = textDeferred.await()

        val labels = objects.flatMap { obj -> obj.labels.map { it.text } }
        val texts = text.textBlocks.map { it.text }
        return MlResult(labels, texts)
    }
}
