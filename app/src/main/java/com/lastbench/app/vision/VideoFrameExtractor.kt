package com.lastbench.app.vision

import android.media.MediaMetadataRetriever
import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc

object VideoFrameExtractor {

    fun extractFrames(
        videoPath: String,
        numberOfFrames: Int = 12
    ): List<Mat> {

        require(numberOfFrames >= 3) {
            "At least 3 frames are required"
        }

        val retriever = MediaMetadataRetriever()
        val frames = mutableListOf<Mat>()

        try {
            retriever.setDataSource(videoPath)

            val durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L

            require(durationMs > 0) {
                "Unable to read video duration"
            }

            for (i in 0 until numberOfFrames) {
                val timestampUs =
                    ((i + 1).toLong() * durationMs * 1000L) /
                    (numberOfFrames + 1)

                val bitmap = retriever.getFrameAtTime(
                    timestampUs,
                    MediaMetadataRetriever.OPTION_CLOSEST
                ) ?: continue

                val mat = Mat()

                try {
                    Utils.bitmapToMat(bitmap, mat)
                    Imgproc.cvtColor(mat, mat, Imgproc.COLOR_RGBA2BGR)
                    frames.add(mat)
                } catch (error: Exception) {
                    mat.release()
                    throw error
                } finally {
                    bitmap.recycle()
                }
            }

            require(frames.size >= 3) {
                "Could not extract enough video frames"
            }

            return frames

        } catch (error: Exception) {
            frames.forEach { it.release() }
            throw error
        } finally {
            retriever.release()
        }
    }
}
