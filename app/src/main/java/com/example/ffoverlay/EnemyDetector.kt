package com.example.ffoverlay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.custom.CustomObjectDetectorOptions
import com.google.mlkit.vision.objects.custom.LocalModel
import java.util.concurrent.TimeUnit

class EnemyDetector(context: Context) {

    private val detector = ObjectDetection.getClient(
        CustomObjectDetectorOptions.Builder(
            LocalModel.Builder()
                .setAssetFilePath("lite-model_efficientdet_lite0_detection_metadata_1 (1).tflite")
                .build()
        )
            .setDetectorMode(CustomObjectDetectorOptions.STREAM_MODE)
            .enableMultipleObjects()
            .enableClassification()
            .setClassificationConfidenceThreshold(0.5f)
            .setMaxPerObjectLabelCount(1)
            .build()
    )

    fun detect(bitmap: Bitmap): List<RectF> {
        val image = InputImage.fromBitmap(bitmap, 0)
        val out = mutableListOf<RectF>()
        try {
            val objs = Tasks.await(detector.process(image), 60, TimeUnit.MILLISECONDS)
            for (o in objs) {
                val labels = o.labels
                if (labels.isEmpty()) {
                    out.add(RectF(o.boundingBox))
                } else {
                    for (l in labels) {
                        if (l.text.equals("person", ignoreCase = true)) {
                            out.add(RectF(o.boundingBox))
                            break
                        }
                    }
                }
            }
        } catch (_: Exception) {}
        return out
    }
}
