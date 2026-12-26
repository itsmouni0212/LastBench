import requests

with open("board_frames/board_01.png", "rb") as image:
    response = requests.post(
        "http://127.0.0.1:8000/ocr",
        files={"image": ("board_01.png", image, "image/png")},
        timeout=120
    )

print("HTTP Status:", response.status_code)
print(response.text)
