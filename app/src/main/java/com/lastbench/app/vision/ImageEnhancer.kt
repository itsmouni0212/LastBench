package com.lastbench.app.vision

import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.imgproc.CLAHE
import org.opencv.imgproc.Imgproc

object ImageEnhancer {

    fun enhance(image: Mat): Mat {
        require(!image.empty()) { "Input image is empty" }

        val lab = Mat()
        val enhancedL = Mat()
        val result = Mat()
        val channels = ArrayList<Mat>()
        val clahe: CLAHE = Imgproc.createCLAHE(2.0, org.opencv.core.Size(8.0, 8.0))

        try {
            Imgproc.cvtColor(image, lab, Imgproc.COLOR_BGR2Lab)
            Core.split(lab, channels)

            clahe.apply(channels[0], enhancedL)
            channels[0].release()
            channels[0] = enhancedL.clone()

            Core.merge(channels, lab)
            Imgproc.cvtColor(lab, result, Imgproc.COLOR_Lab2BGR)

            return result
        } catch (error: Exception) {
            result.release()
            throw error
        } finally {
            lab.release()
            enhancedL.release()
            channels.forEach { it.release() }
            clahe.collectGarbage()
        }
    }
}
