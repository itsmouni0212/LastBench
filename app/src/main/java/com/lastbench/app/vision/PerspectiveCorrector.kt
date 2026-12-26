package com.lastbench.app.vision

import org.opencv.core.Mat
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

object PerspectiveCorrector {

    fun correct(
        image: Mat,
        corners: MatOfPoint2f,
        outputWidth: Int,
        outputHeight: Int
    ): Mat {

        require(!image.empty()) { "Input image is empty" }
        require(outputWidth > 0 && outputHeight > 0) {
            "Output dimensions must be positive"
        }
        require(corners.total() == 4L) {
            "Exactly four board corners are required"
        }

        val destination = MatOfPoint2f(
            Point(0.0, 0.0),
            Point(outputWidth - 1.0, 0.0),
            Point(outputWidth - 1.0, outputHeight - 1.0),
            Point(0.0, outputHeight - 1.0)
        )

        val transform = Imgproc.getPerspectiveTransform(
            corners,
            destination
        )

        val result = Mat()

        try {
            Imgproc.warpPerspective(
                image,
                result,
                transform,
                Size(outputWidth.toDouble(), outputHeight.toDouble())
            )

            return result
        } catch (error: Exception) {
            result.release()
            throw error
        } finally {
            destination.release()
            transform.release()
        }
    }
}
