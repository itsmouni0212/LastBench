# LASTBENCH
### Less copying. More thinking.

<p align="center">
  <img src="https://img.shields.io/badge/ANDROID-KOTLIN-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android Kotlin" />
  <img src="https://img.shields.io/badge/COMPUTER_VISION-OPENCV-5C3EE8?style=for-the-badge&logo=opencv&logoColor=white" alt="OpenCV" />
  <img src="https://img.shields.io/badge/BACKEND-FASTAPI-009688?style=for-the-badge&logo=fastapi&logoColor=white" alt="FastAPI" />
  <img src="https://img.shields.io/badge/AI-GEMINI-4285F4?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Google Gemini" />
  <img src="https://img.shields.io/badge/LICENSE-MIT-yellow?style=for-the-badge" alt="MIT License" />
</p>

**What if students could focus on understanding a lecture instead of racing to copy everything written on the board?**

Every student knows the feeling.

The professor is explaining an important concept. An equation appears on the board. You start copying. Before you finish, the next explanation has already begun.

Look down to write, and you miss the explanation.

Look up to listen, and you miss what's written.

By the end of the lecture, you might have pages of notes without having fully absorbed the lesson.

**We think there's a better way.**

LastBench is an AI-powered classroom board-to-notes Android application that transforms classroom board captures into enhanced, editable digital study material using computer vision and AI-powered text recognition.

Our goal is simple:

> Give students more time to understand the lesson and less time struggling to copy it.

---

## The problem we're solving

Taking a photograph of a classroom board sounds like an easy solution. But a photograph doesn't automatically become useful study material.

Students still face:

- **Poor readability:** Writing on distant boards becomes too small to read comfortably.
- **Lighting challenges:** Glare, shadows, and uneven lighting affect image quality.
- **Handwriting difficulties:** A photograph preserves handwriting, but doesn't necessarily make it readable.
- **Time pressure:** Students spend additional time rewriting classroom content after lectures.
- **Scattered information:** Important material gets buried among gallery photographs and handwritten notebooks.

The real challenge isn't capturing classroom information.

**It's converting captured information into something students can actually study from.**

### Our problem statement

How might we help students preserve classroom board content as readable, editable, and reusable digital notes using the smartphone they already carry?

---

## Our solution: LastBench

Instead of treating a photograph as the final result, LastBench treats it as the beginning of a process.

| Step | What happens |
|---|---|
| 📸 Capture | Capture classroom board content using the Android camera. |
| 🔍 Enhance | Improve the captured image using OpenCV-based image processing. |
| 🧠 Recognize | Send the enhanced image to a FastAPI backend for Gemini-powered OCR. |
| ✏️ Refine | Review and edit the extracted transcription. |
| 📚 Revisit | Copy notes or reopen previous transcriptions. |

---

## How it works

The application connects mobile development, computer vision, and AI recognition in one workflow.

```mermaid
flowchart TD
    A["🏫 Classroom Board"] --> B["📸 Android Camera"]
    B --> C["OpenCV Image Enhancement"]
    C --> D["Enhanced Image"]
    D --> E["FastAPI Backend"]
    E --> F["Google Gemini OCR"]
    F --> G["Extracted Text"]
    G --> H["Editable Study Notes"]
    H --> I["Copy Notes"]
    H --> J["Local Scan History"]

    style A fill:#E8F1FF,stroke:#4285F4,color:#172554
    style C fill:#F3E8FF,stroke:#9333EA,color:#581C87
    style E fill:#E0F2F1,stroke:#009688,color:#134E4A
    style F fill:#E8F1FF,stroke:#4285F4,color:#172554
    style H fill:#FFF7ED,stroke:#F97316,color:#7C2D12
    style J fill:#F0FDF4,stroke:#16A34A,color:#14532D
```

### Behind the scenes

**1. Capture**

The Android application captures the classroom board using the device camera.

**2. Enhance**

OpenCV processes the captured image before OCR, preparing it for text recognition.

**3. Recognize**

The enhanced image is sent to a Python FastAPI backend. Google's Gemini API processes the image and generates a transcription of its visible content.

**4. Refine**

Extracted text appears in an editable interface. Students can review and correct recognition mistakes.

**5. Revisit**

Successful scans are stored locally using Android SharedPreferences. Previous transcriptions can be reopened, including after restarting the application.

---

## What makes LastBench different?

We aren't building another generic note-taking application.

Most note-taking tools focus on organizing information after someone has already written or captured it.

LastBench focuses on the transition between **physical classroom content and usable digital study material.**

| Conventional approach | LastBench |
|---|---|
| Photograph the board | Capture and enhance the image |
| Zoom into difficult handwriting | Prepare the image for OCR |
| Manually rewrite content | Generate editable transcription |
| Search through gallery photographs | Reopen recent scan history |
| Spend time reproducing information | Spend more time reviewing it |

Our innovation lies in connecting these stages into one mobile-first workflow.

---

## Technology stack

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| Android SDK | Camera workflow and mobile interface |
| OpenCV | Image enhancement and computer vision |
| Python | Backend development |
| FastAPI | Backend API and OCR orchestration |
| Google Gemini API | AI-powered text recognition |
| SharedPreferences | Local scan history |
| Gradle | Android build system |

## System architecture

LastBench follows a modular client-server architecture.

```mermaid
flowchart TB
    subgraph ANDROID["ANDROID APPLICATION"]
        A["Camera Capture"]
        B["Image Enhancer"]
        C["Editable Notes Interface"]
        D["Local Scan History"]
        A --> B
        C --> D
    end

    subgraph BACKEND["PYTHON BACKEND"]
        E["FastAPI Endpoint"]
        F["Image Validation"]
        G["Gemini API Integration"]
        E --> F
        F --> G
    end

    B -->|"Enhanced image upload"| E
    G -->|"OCR transcription"| C

    style ANDROID fill:#E8F5E9,stroke:#34A853,color:#14532D
    style BACKEND fill:#E8F1FF,stroke:#4285F4,color:#172554
```

### Engineering decisions

- **Enhancement before recognition:** Image quality is an important factor in OCR performance.
- **Editable instead of static:** Students can correct AI recognition errors.
- **Separated responsibilities:** Android handles capture and presentation; FastAPI handles OCR orchestration.
- **Persistent local history:** Previous transcriptions remain accessible without repeating the capture process.

---

## Features and implementation status

We believe in showing what works, not presenting future plans as completed features.

| Feature | Status |
|---|---|
| Android camera capture | ✅ Implemented |
| OpenCV image enhancement | ✅ Implemented |
| Gemini-powered OCR | ✅ Implemented |
| FastAPI integration | ✅ Implemented |
| Editable extracted notes | ✅ Implemented |
| Copy extracted notes | ✅ Implemented |
| Persistent local scan history | ✅ Implemented |
| Restore previous transcriptions | ✅ Implemented |
| Multi-frame reconstruction | 🧪 Experimental modules; not integrated into current workflow |

**Current limitations:** OCR quality depends on handwriting, image clarity, lighting, distance, and perspective. Extracted text should be reviewed before being used as study material. The current OCR workflow requires an internet connection to access the backend and Gemini API.

---

## The bigger vision

We started with one question:

*Why should students have to sacrifice understanding a lecture just to preserve what's written on the board?*

We see opportunities to take LastBench further:

- **Multi-frame board reconstruction:** Combine multiple captures when one image cannot cover the entire board.
- **Better perspective correction:** Improve handling of angled classroom photographs.
- **Glare and blur reduction:** Improve image quality in difficult classroom conditions.
- **Mathematical notation recognition:** Better support for equations, symbols, and technical subjects.
- **OCR evaluation:** Measure recognition quality across different classroom board images.
- **Secure backend deployment:** Make the application accessible beyond local development.

These are future development directions, not claims about the current release.

---

## Getting started

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Python 3.10+
- Google Gemini API key
- Android emulator or physical Android device

### 1. Clone the repository

```bash
git clone https://github.com/itsmouni0212/LastBench.git
cd LastBench
```

### 2. Install backend dependencies

```bash
pip install fastapi uvicorn python-multipart google-genai
```

### 3. Configure your Gemini API key

For Windows PowerShell:

```powershell
$env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
```

Never commit your actual API key or credentials to GitHub.

### 4. Start the backend

```bash
python -m uvicorn server:app --host 0.0.0.0 --port 8000
```

Check backend availability:

```text
http://127.0.0.1:8000/health
```

Expected response:

```json
{
  "status": "ok",
  "service": "LastBench OCR"
}
```

### 5. Connect the Android emulator

For a local emulator using the backend running on the same computer:

```bash
adb reverse tcp:8000 tcp:8000
```

Open the project in Android Studio, sync Gradle, and run the application.

**Note:** The local emulator configuration is intended for development. A physical device or remote user requires a reachable backend address. Public deployments should use HTTPS.

---

## Project structure

```text
LastBench/
│
├── app/
│   └── src/main/
│       ├── java/com/lastbench/app/
│       │   ├── MainActivity.kt
│       │   └── vision/
│       │       ├── ImageEnhancer.kt
│       │       ├── FrameAlignment.kt
│       │       ├── FrameQualityFilter.kt
│       │       ├── PerspectiveCorrector.kt
│       │       ├── ReconstructionPipeline.kt
│       │       ├── TemporalFusion.kt
│       │       └── VideoFrameExtractor.kt
│       │
│       └── AndroidManifest.xml
│
├── server.py
├── compare_ocr.py
├── test_backend.py
├── test_ocr.py
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

The `vision` package also contains experimental reconstruction components that are not currently integrated into the user-facing capture workflow.

---

## Meet the team

LastBench is a collaborative student project exploring how computer vision, mobile engineering, and AI can address a real classroom challenge.

### Mounika Avuluri — Android Development & Client Integration

- Android application and interface development.
- Camera capture workflow.
- OpenCV image-enhancement integration.
- Android-to-FastAPI integration.
- Editable notes and copy functionality.
- Local scan history and restoration.

[GitHub](https://github.com/itsmouni0212) · [LinkedIn](https://linkedin.com/in/mounika-avuluri)

### Charitha — Backend & AI Integration

- Python backend development.
- FastAPI and OCR workflow.
- Gemini-powered text extraction.

---

## Contributions

We welcome feedback, suggestions, and contributions that help make classroom information more accessible and useful.

If you have ideas for improving image quality, text recognition, or the student experience, we'd love to hear them.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

<div align="center">

### LASTBENCH

**Less copying. More thinking.**

*Because understanding the lesson should matter more than keeping up with the board.*

</div>
