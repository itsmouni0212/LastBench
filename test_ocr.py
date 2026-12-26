import os
from pathlib import Path
from google import genai
from google.genai import types

image_path = Path("board_frames/board_01.png")

if not image_path.exists():
    raise FileNotFoundError(f"Image not found: {image_path}")

client = genai.Client(api_key=os.environ["GEMINI_API_KEY"])

image_bytes = image_path.read_bytes()

prompt = """
You are performing strict handwriting OCR on a classroom whiteboard.

Transcribe ONLY text that is genuinely visible in the image.

Rules:
1. Preserve the original wording, spelling, numbers, symbols and line order.
2. Never invent or guess missing words.
3. If a word is partially readable, write [unclear].
4. If you cannot distinguish individual letters, say so.
5. Do not explain, summarise, correct or improve the writing.
6. Return only the transcription.
"""

response = client.models.generate_content(
    model="gemini-3.5-flash-lite",
    contents=[
        types.Part.from_bytes(
            data=image_bytes,
            mime_type="image/png"
        ),
        prompt
    ]
)

result = response.text or "[No text returned]"

Path("ocr_result.txt").write_text(result, encoding="utf-8")

print("\n========== OCR RESULT ==========\n")
print(result)
print("\nSaved to ocr_result.txt")

