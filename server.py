import os
from fastapi import FastAPI, UploadFile, File, HTTPException
from google import genai
from google.genai import types

app = FastAPI(title="LastBench OCR API")

MODEL = "gemini-3.5-flash-lite"

PROMPT = """
You are the handwriting OCR engine for LastBench, a classroom board reader.

Transcribe all genuinely visible writing.

Rules:
- Preserve original wording, spelling, numbers and mathematical symbols.
- Preserve line order and paragraph structure.
- Do not solve or correct mathematical expressions.
- Do not invent missing words.
- Mark uncertain text as [unclear].
- Return only the transcription.
"""

@app.get("/health")
def health():
    return {"status": "ok", "service": "LastBench OCR"}

@app.post("/ocr")
async def extract_text(image: UploadFile = File(...)):
    if image.content_type not in ("image/png", "image/jpeg"):
        raise HTTPException(400, "Only PNG and JPEG images are supported")

    image_bytes = await image.read()

    if not image_bytes:
        raise HTTPException(400, "Empty image")

    if len(image_bytes) > 8 * 1024 * 1024:
        raise HTTPException(413, "Image must be smaller than 8 MB")

    api_key = os.environ.get("GEMINI_API_KEY")
    if not api_key:
        raise HTTPException(500, "Gemini API key is not configured")

    try:
        client = genai.Client(api_key=api_key)

        mime_type = image.content_type

        response = client.models.generate_content(
            model=MODEL,
            contents=[
                types.Part.from_bytes(
                    data=image_bytes,
                    mime_type=mime_type
                ),
                PROMPT
            ]
        )

        text = response.text or ""

        if not text.strip():
            raise HTTPException(502, "OCR returned no text")

        return {
            "success": True,
            "transcription": text,
            "model": MODEL
        }

    except HTTPException:
        raise
    except Exception as error:
        raise HTTPException(502, f"OCR service failed: {str(error)}")
