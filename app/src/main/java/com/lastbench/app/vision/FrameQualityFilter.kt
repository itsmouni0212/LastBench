package com.lastbench.app.vision

import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfDouble
import org.opencv.imgproc.Imgproc

data class FrameSharpness(
    val frameIndex: Int,
    val variance: Double
)

object FrameQualityFilter {

    fun calculateSharpness(frame: Mat): Double {
        require(!frame.empty()) { "Input frame is empty" }

        val gray = Mat()
        val laplacian = Mat()
        val mean = MatOfDouble()
        val stdDev = MatOfDouble()

        try {
            when (frame.channels()) {
                1 -> frame.copyTo(gray)
                3 -> Imgproc.cvtColor(frame, gray, Imgproc.COLOR_BGR2GRAY)
                4 -> Imgproc.cvtColor(frame, gray, Imgproc.COLOR_BGRA2GRAY)
                else -> throw IllegalArgumentException(
                    "Unsupported number of channels: ${frame.channels()}"
                )
            }

            Imgproc.Laplacian(gray, laplacian, CvType.CV_64F)
            Core.meanStdDev(laplacian, mean, stdDev)

            val standardDeviation = stdDev.toArray()[0]
            return standardDeviation * standardDeviation

        } finally {
            gray.release()
            laplacian.release()
            mean.release()
            stdDev.release()
        }
    }

    fun scoreFrames(frames: List<Mat>): List<FrameSharpness> {
        return frames.mapIndexedNotNull { index, frame ->
            if (frame.empty()) null
            else FrameSharpness(index, calculateSharpness(frame))
        }
    }

    fun selectSharpFrames(
        scores: List<FrameSharpness>,
        minimumVariance: Double
    ): List<Int> {
        return scores
            .filter { it.variance >= minimumVariance }
            .map { it.frameIndex }
    }
}
