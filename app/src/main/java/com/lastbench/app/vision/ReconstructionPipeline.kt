package com.lastbench.app.vision

import org.opencv.core.Mat
import org.opencv.core.MatOfPoint2f

data class ReconstructionOutput(
    val image: Mat,
    val selectedFrameIndices: List<Int>,
    val frameScores: List<FrameSharpness>
)

object ReconstructionPipeline {

    fun reconstruct(
        frames: List<Mat>,
        corners: MatOfPoint2f,
        outputWidth: Int,
        outputHeight: Int,
        minimumSharpness: Double
    ): ReconstructionOutput {

        require(frames.size >= 3) {
            "At least 3 frames are required"
        }

        require(frames.all { !it.empty() && it.channels() == 3 }) {
            "All frames must be non-empty 3-channel BGR images"
        }

        val scores = FrameQualityFilter.scoreFrames(frames)

        val selectedIndices = FrameQualityFilter.selectSharpFrames(
            scores,
            minimumSharpness
        )

        require(selectedIndices.size >= 3) {
            "Not enough sharp frames. Lower the threshold or capture more frames."
        }

        val selectedFrames = selectedIndices.map { frames[it] }

        val fused = TemporalFusion.fuseFrames(selectedFrames)

        try {
            val corrected = PerspectiveCorrector.correct(
                fused,
                corners,
                outputWidth,
                outputHeight
            )

            try {
                val enhanced = ImageEnhancer.enhance(corrected)

                return ReconstructionOutput(
                    image = enhanced,
                    selectedFrameIndices = selectedIndices,
                    frameScores = scores
                )
            } finally {
                corrected.release()
            }
        } finally {
            fused.release()
        }
    }
}
