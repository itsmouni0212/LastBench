import io
import os
from fastapi import FastAPI, File, HTTPException, UploadFile
from fastapi.responses import JSONResponse
from google import genai
from google.genai import types
from PIL import Image

MODEL_NAME = os.getenv("GEMINI_OCR_MODEL", "gemini-3.5-flash-lite")
app = FastAPI(title="LastBench OCR")


@app.get("/health")
def health():
    return {"status": "ok", "service": "LastBench OCR"}


@app.post("/ocr")
async def ocr_board(image: UploadFile = File(...)):
    raw_bytes = await image.read()
    if not raw_bytes:
        raise HTTPException(status_code=400, detail="Empty image")

    try:
        Image.open(io.BytesIO(raw_bytes)).verify()
    except Exception:
        raise HTTPException(status_code=400, detail="Invalid image file")

    api_key = os.getenv("GEMINI_API_KEY")
    if not api_key:
        return JSONResponse(
            status_code=500,
            content={"success": False, "error": "GEMINI_API_KEY not set"},
        )

    try:
        client = genai.Client(api_key=api_key)
        response = client.models.generate_content(
            model=MODEL_NAME,
            contents=[
                types.Part.from_bytes(
                    data=raw_bytes,
                    mime_type=image.content_type or "image/png",
                ),
                "Transcribe all classroom board text accurately. Preserve line breaks and math. Do not invent missing words.",
            ],
        )
        return {
            "success": True,
            "transcription": (response.text or "").strip(),
            "model": MODEL_NAME,
        }
    except Exception as exc:
        return JSONResponse(
            status_code=502,
            content={"success": False, "error": str(exc)},
        )