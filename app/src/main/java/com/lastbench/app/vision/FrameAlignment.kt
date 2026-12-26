package com.lastbench.app.vision

import org.opencv.core.Mat
import org.opencv.core.CvType
import org.opencv.core.Point
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc

data class FrameShift(
    val frameIndex: Int,
    val shiftX: Double,
    val shiftY: Double,
    val correlation: Double
)

object FrameAlignment {

    fun measureShifts(frames: List<Mat>): List<FrameShift> {

        require(frames.size >= 2) {
            "At least two frames are required"
        }

        val reference = frames.first()

        require(!reference.empty()) {
            "Reference frame is empty"
        }

        val width = reference.cols()
        val height = reference.rows()

        for (frame in frames) {
            require(!frame.empty()) {
                "One of the frames is empty"
            }
            require(frame.cols() == width && frame.rows() == height) {
                "All frames must have identical dimensions"
            }
            require(frame.channels() == 3) {
                "Expected 3-channel BGR images"
            }
        }

        val marginX = width / 5
        val marginY = height / 5

        val roi = Rect(
            marginX,
            marginY,
            width - 2 * marginX,
            height - 2 * marginY
        )

        val referenceGray = Mat()
        val referenceFloat = Mat()
        val referenceCrop = Mat()
        val results = mutableListOf<FrameShift>()

        try {
            Imgproc.cvtColor(
                reference,
                referenceGray,
                Imgproc.COLOR_BGR2GRAY
            )

            referenceGray.convertTo(
                referenceFloat,
                CvType.CV_32F
            )

            referenceCrop.create(
                roi.height,
                roi.width,
                CvType.CV_32F
            )

            referenceFloat.submat(roi).copyTo(referenceCrop)

            for (i in 1 until frames.size) {

                val gray = Mat()
                val floatFrame = Mat()
                val crop = Mat()
                val window = Mat()
                val response = DoubleArray(1)

                try {
                    Imgproc.cvtColor(
                        frames[i],
                        gray,
                        Imgproc.COLOR_BGR2GRAY
                    )

                    gray.convertTo(
                        floatFrame,
                        CvType.CV_32F
                    )

                    floatFrame.submat(roi).copyTo(crop)

                    val shift: Point = Imgproc.phaseCorrelate(
                        referenceCrop,
                        crop,
                        window,
                        response
                    )

                    results.add(
                        FrameShift(
                            frameIndex = i,
                            shiftX = shift.x,
                            shiftY = shift.y,
                            correlation = response[0]
                        )
                    )

                } finally {
                    gray.release()
                    floatFrame.release()
                    crop.release()
                    window.release()
                }
            }

            return results

        } finally {
            referenceGray.release()
            referenceFloat.release()
            referenceCrop.release()
        }
    }
}
