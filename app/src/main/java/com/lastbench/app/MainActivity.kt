package com.lastbench.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import org.json.JSONObject
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.opencv.android.OpenCVLoader
import org.opencv.core.Mat
import org.opencv.imgcodecs.Imgcodecs
import com.lastbench.app.vision.ImageEnhancer
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private val executor = Executors.newSingleThreadExecutor()

    private val forest = 0xFF17231F.toInt()
    private val moss = 0xFF283B32.toInt()
    private val ivory = 0xFFEDE6D7.toInt()
    private val muted = 0xFFB7C6B9.toInt()
    private val clay = 0xFFD98B68.toInt()
    private val lime = 0xFFC8D96B.toInt()

    private lateinit var status: TextView
    private lateinit var notesInput: EditText
    private lateinit var originalImageView: ImageView
    private lateinit var enhancedImageView: ImageView
    private lateinit var captureButton: Button
    private lateinit var testButton: Button
    private lateinit var copyButton: Button
    private lateinit var historyContainer: LinearLayout

    private var capturedFile: File? = null

    private val backendUrl = "https://lastbench-f4ev.onrender.com/ocr"

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val file = capturedFile

            if (success && file != null && file.exists() && file.length() > 0) {
                processBoard(file)
            } else {
                status.text = "Capture cancelled. Try again."
                setButtonsEnabled(true)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()

        if (!OpenCVLoader.initLocal()) {
            status.text = "OpenCV initialization failed."
            setButtonsEnabled(false)
            return
        }

        status.text = "Ready when you are."
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun sectionLabel(value: String): TextView {
        return makeText(value, 11f, muted, true).apply {
            letterSpacing = 0.12f
            setPadding(0, dp(22), 0, dp(10))
        }
    }

    private fun makeButton(
        value: String,
        backgroundColor: Int,
        textColor: Int
    ): Button {
        return Button(this).apply {
            text = value
            textSize = 13f
            setTextColor(textColor)
            isAllCaps = false
            letterSpacing = 0.04f
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(backgroundColor, 14)
            backgroundTintList = null
            stateListAnimator = null
            minHeight = dp(54)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(30))
            setBackgroundColor(forest)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
            setBackgroundColor(forest)
        }

        // Brand header
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brand = makeText("lastbench.", 28f, ivory, true).apply { letterSpacing = -0.045f }

        val issue = makeText("STUDY CLUB  ·  VOL. 01", 9f, lime, true).apply {
            gravity = Gravity.END
            letterSpacing = 0.08f
        }

        brandRow.addView(
            brand,
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )
        brandRow.addView(issue)

        // Editorial introduction
        val eyebrow = makeText(
            "LESS COPYING. MORE THINKING.",
            10f, lime, true
        ).apply {
            letterSpacing = 0.08f
            setPadding(0, dp(34), 0, dp(12))
        }

        val headline = makeText(
            "Your lecture.\nYour notes.",
            42f, ivory, true
        ).apply {
            setLineSpacing(dp(2).toFloat(), 1f)
        }

        val intro = makeText(
            "The board has the information. Now make it yours.",
            15f, muted
        ).apply {
            setPadding(0, dp(12), 0, dp(22))
        }

        // Capture panel
        val capturePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(moss, 20)
        }

        val captureTop = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val captureTitle = makeText("01 / BOARD CAPTURE", 11f, lime, true)
        val liveLabel = makeText("? READY", 10f, ivory, true)

        captureTop.addView(
            captureTitle,
            LinearLayout.LayoutParams(0, dp(28), 1f)
        )
        captureTop.addView(liveLabel)

        val captureDescription = makeText(
            "ONE FRAME. THE WHOLE LESSON.\nCapture the board. Keep the knowledge.",
            14f, ivory
        ).apply {
            setPadding(0, dp(12), 0, dp(18))
            setLineSpacing(dp(3).toFloat(), 1f)
        }

        captureButton = makeButton(
            "CAPTURE THE BOARD",
            clay,
            forest
        ).apply {
            setOnClickListener { captureBoard() }
        }

        testButton = makeButton(
            "Try with a sample image",
            0xFF354A3E.toInt(),
            ivory
        ).apply {
            setOnClickListener {
                val directory = getExternalFilesDir(null)
                val source = directory?.let { File(it, "board_01.png") }

                if (source != null && source.exists()) {
                    processBoard(source)
                } else {
                    status.text = "Sample image not found."
                }
            }
        }

        capturePanel.addView(captureTop)
        capturePanel.addView(captureDescription)
        capturePanel.addView(captureButton)

        capturePanel.addView(
            testButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(8)
            }
        )

        // Processing status
        status = makeText("Initializing...", 13f, muted).apply {
            setPadding(dp(4), dp(16), dp(4), dp(8))
        }

        // Image comparison
        val previewHeading = sectionLabel("01 / IMAGE PROCESSING")

        originalImageView = createImageView()
        enhancedImageView = createImageView()

        val imageRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val originalColumn = createImageColumn(
            "RAW CAPTURE", originalImageView
        )
        val enhancedColumn = createImageColumn(
            "ENHANCED", enhancedImageView
        )

        imageRow.addView(
            originalColumn,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        imageRow.addView(
            enhancedColumn,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )

        // Notes workspace
        val notesHeading = sectionLabel("02 / YOUR STUDY NOTES")

        val notesDescription = makeText(
            "EDIT, REFINE AND KEEP WHAT MATTERS.",
            13f, muted
        ).apply {
            setPadding(0, 0, 0, dp(12))
        }

        notesInput = EditText(this).apply {
            hint = "Your extracted notes will appear here..."
            textSize = 15f
            setTextColor(ivory)
            setHintTextColor(0xFF91A196.toInt())
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(moss, 16)
            gravity = Gravity.TOP
            minLines = 8
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        copyButton = makeButton(
            "COPY MY NOTES",
            lime,
            forest
        ).apply {
            isEnabled = false
            setOnClickListener { copyNotes() }
        }

        root.addView(brandRow)
        root.addView(eyebrow)
        root.addView(headline)
        root.addView(intro)
        root.addView(capturePanel)

        root.addView(status)
        root.addView(previewHeading)
        root.addView(imageRow)
        root.addView(notesHeading)
        root.addView(notesDescription)
        root.addView(notesInput)

        root.addView(
            copyButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(12)
            }
        )

        val footer = makeText(
            "MADE FOR THE BACK ROW. BUILT FOR BIG IDEAS.",
            9f, muted, true
        ).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.08f
            setPadding(0, dp(30), 0, dp(8))
        }

        val historyHeading = makeText(
            "03 / RECENT SCANS",
            11f, lime, true
        ).apply {
            letterSpacing = 0.12f
            setPadding(0, dp(28), 0, dp(12))
        }

        historyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(historyHeading)
        root.addView(historyContainer)

        root.addView(footer)

        setContentView(scroll)
        refreshHistory()
    }

    private fun createImageView(): ImageView {
        return ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            adjustViewBounds = true
            background = rounded(0xFF354A3E.toInt(), 12)
            minimumHeight = dp(145)
        }
    }

    private fun createImageColumn(
        label: String,
        image: ImageView
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(3), 0, dp(3), 0)

            addView(
                makeText(label, 10f, muted, true).apply {
                    gravity = Gravity.CENTER
                    letterSpacing = 0.1f
                    setPadding(0, dp(8), 0, dp(8))
                }
            )

            addView(
                image,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(155)
                )
            )
        }
    }

    private fun captureBoard() {
        try {
            val directory = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                ?: throw Exception("Picture storage unavailable")

            if (!directory.exists()) directory.mkdirs()

            val file = File(
                directory,
                "lastbench_${System.currentTimeMillis()}.jpg"
            )

            capturedFile = file

            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                file
            )

            setButtonsEnabled(false)
            status.text = "Opening camera..."

            cameraLauncher.launch(uri)

        } catch (error: Exception) {
            status.text = "Camera error: ${error.message}"
            setButtonsEnabled(true)
        }
    }

    private fun processBoard(source: File) {
        setButtonsEnabled(false)
        status.text = "Preparing your classroom image..."
        notesInput.setText("Working on your notes...")

        executor.execute {
            var original: Mat? = null
            var enhanced: Mat? = null

            try {
                original = Imgcodecs.imread(source.absolutePath)

                if (original.empty()) {
                    throw Exception("Could not read classroom image.")
                }

                val originalBitmap = BitmapFactory.decodeFile(source.absolutePath)
                    ?: throw Exception("Could not display original image.")

                enhanced = ImageEnhancer.enhance(original)

                val directory = getExternalFilesDir(null)
                    ?: throw Exception("App storage unavailable")

                val output = File(directory, "lastbench_enhanced.png")

                if (!Imgcodecs.imwrite(output.absolutePath, enhanced)) {
                    throw Exception("Could not save enhanced image.")
                }

                val enhancedBitmap = BitmapFactory.decodeFile(output.absolutePath)
                    ?: throw Exception("Could not display enhanced image.")

                runOnUiThread {
                    originalImageView.setImageBitmap(originalBitmap)
                    enhancedImageView.setImageBitmap(enhancedBitmap)
                    status.text = "Image refined. Reading your notes..."
                }

                val result = uploadImage(output)

                runOnUiThread {
                    status.text = "?   Your notes are ready. Give them a look."
                    notesInput.setText(result)
                    saveScanToHistory(result)
                    setButtonsEnabled(true)
                }

            } catch (error: Exception) {
                runOnUiThread {
                    status.text = "Something went wrong: ${error.message}"
                    notesInput.setText("We couldn't extract the notes. Please try again.")
                    setButtonsEnabled(true)
                }
            } finally {
                original?.release()
                enhanced?.release()
            }
        }
    }

    private fun uploadImage(file: File): String {
        val boundary = "LastBenchBoundary${System.currentTimeMillis()}"

        val connection = URL(backendUrl).openConnection()
            as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 120000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=$boundary"
            )

            connection.outputStream.use { output ->
                val header = (
                    "--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"image\"; filename=\"lastbench.png\"\r\n" +
                    "Content-Type: image/png\r\n\r\n"
                ).toByteArray(Charsets.UTF_8)

                output.write(header)

                file.inputStream().use { input ->
                    input.copyTo(output)
                }

                output.write("\r\n--$boundary--\r\n".toByteArray())
            }

            val responseCode = connection.responseCode

            val response = if (responseCode in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader()?.use { it.readText() }
                    ?: "HTTP $responseCode"
            }

            if (responseCode !in 200..299) {
                throw Exception("OCR server error: $response")
            }

            val json = JSONObject(response)

            if (!json.optBoolean("success", false)) {
                throw Exception("OCR failed.")
            }

            return json.optString(
                "transcription",
                "No transcription returned."
            )

        } finally {
            connection.disconnect()
        }
    }

    private fun saveScanToHistory(scanText: String) {
        val prefs = getSharedPreferences("lastbench_history", MODE_PRIVATE)
        val history = try {
            JSONArray(prefs.getString("scans", "[]"))
        } catch (e: Exception) {
            JSONArray()
        }

        val item = JSONObject().apply {
            put("title", "Classroom scan ${System.currentTimeMillis()}")
            put("timestamp", System.currentTimeMillis())
            put("text", scanText)
        }

        history.put(item)
        prefs.edit().putString("scans", history.toString()).apply()
        refreshHistory()
    }

    private fun refreshHistory() {
        if (!::historyContainer.isInitialized) return

        historyContainer.removeAllViews()

        val prefs = getSharedPreferences("lastbench_history", MODE_PRIVATE)
        val history = try {
            JSONArray(prefs.getString("scans", "[]"))
        } catch (e: Exception) {
            JSONArray()
        }

        if (history.length() == 0) {
            historyContainer.addView(
                makeText("No saved scans yet. Your notes will appear here.",
                    12f, muted, false)
            )
            return
        }

        for (i in history.length() - 1 downTo 0) {
            val item = history.optJSONObject(i) ?: continue
            val title = item.optString("title", "Classroom scan")
            val timestamp = item.optLong("timestamp", 0L)
            val savedText = item.optString("text", "")
            val date = SimpleDateFormat(
                "dd MMM yyyy · hh:mm a",
                Locale.getDefault()
            ).format(Date(timestamp))

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
                background = rounded(moss, 14)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    notesInput.setText(savedText)
                    copyButton.isEnabled = savedText.isNotBlank()
                    status.text = "Saved scan opened."
                    notesInput.requestFocus()
                }
            }

            card.addView(makeText(title, 13f, ivory, true))
            card.addView(makeText(date, 10f, muted, false))

            val preview = if (savedText.length > 100) {
                savedText.take(100) + "..."
            } else {
                savedText
            }
            card.addView(makeText(preview, 11f, muted, false))

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
            historyContainer.addView(card, params)
        }
    }
    private fun copyNotes() {
        val text = notesInput.text.toString().trim()

        if (text.isEmpty() ||
            text == "Working on your notes..." ||
            text.startsWith("We couldn't extract")
        ) {
            status.text = "There are no notes to copy yet."
            return
        }

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE)
            as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText("LastBench Notes", text)
        )

        status.text = "?   Notes copied. Go make them yours."
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        captureButton.isEnabled = enabled
        testButton.isEnabled = enabled

        copyButton.isEnabled = enabled &&
            notesInput.text.isNotBlank() &&
            notesInput.text.toString() != "Working on your notes..." &&
            !notesInput.text.toString().startsWith("We couldn't extract")
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}














