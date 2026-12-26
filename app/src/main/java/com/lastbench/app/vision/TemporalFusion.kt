package com.lastbench.app.vision

import org.opencv.core.CvType
import org.opencv.core.Mat

object TemporalFusion {

    fun fuseFrames(frames: List<Mat>): Mat {
        require(frames.size >= 3) {
            "At least 3 frames are required"
        }

        val first = frames.first()

        require(!first.empty()) {
            "Input frame is empty"
        }

        val rows = first.rows()
        val cols = first.cols()
        val channels = first.channels()
        val type = first.type()

        require(first.depth() == CvType.CV_8U) {
            "Only 8-bit images are supported"
        }

        require(frames.all {
            !it.empty() &&
            it.rows() == rows &&
            it.cols() == cols &&
            it.type() == type
        }) {
            "All frames must have identical dimensions and type"
        }

        val result = Mat(rows, cols, type)
        val rowSize = cols * channels

        val inputRows = Array(frames.size) {
            ByteArray(rowSize)
        }

        val outputRow = ByteArray(rowSize)
        val values = IntArray(frames.size)

        for (y in 0 until rows) {

            for (i in frames.indices) {
                frames[i].get(y, 0, inputRows[i])
            }

            for (pixel in 0 until rowSize) {

                for (i in frames.indices) {
                    values[i] = inputRows[i][pixel].toInt() and 0xFF
                }

                values.sort()

                val middle = values.size / 2

                val median = if (values.size % 2 == 1) {
                    values[middle]
                } else {
                    (values[middle - 1] + values[middle]) / 2
                }

                outputRow[pixel] = median.toByte()
            }

            result.put(y, 0, outputRow)
        }

        return result
    }
}
