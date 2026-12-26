import os
from pathlib import Path
from google import genai
from google.genai import types

client = genai.Client(api_key=os.environ["GEMINI_API_KEY"])

files = [
    ("ORIGINAL", "enhancement_tests/test_original.png"),
    ("CONTRAST", "enhancement_tests/test_contrast.png"),
    ("SHARPENED", "enhancement_tests/test_sharpened.png"),
]

parts = []

for label, filename in files:
    path = Path(filename)
    if not path.exists():
        raise FileNotFoundError(filename)

    parts.append(types.Part.from_text(text=f"IMAGE: {label}"))
    parts.append(types.Part.from_bytes(
        data=path.read_bytes(),
        mime_type="image/png"
    ))

parts.append(types.Part.from_text(text="""
Compare these three versions of the same classroom board.

For EACH image:
1. Transcribe only genuinely visible writing.
2. Preserve mathematical symbols, numbers and line order.
3. Mark uncertain words as [unclear].
4. Do not use information from one image to guess missing text in another.

At the end, identify which image has the most reliably readable text.
Do not claim certainty where the writing is ambiguous.
"""))

response = client.models.generate_content(
    model="gemini-3.5-flash-lite",
    contents=parts
)

result = response.text or "[No response]"
Path("ocr_comparison.txt").write_text(result, encoding="utf-8")

print(result)
print("\nSaved to ocr_comparison.txt")
