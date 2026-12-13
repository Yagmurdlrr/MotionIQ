
import csv
import sys
import time
from pathlib import Path

import cv2
import numpy as np
from rtmlib import Body

BURASI = Path(__file__).parent
VIDEO_KLASORU = BURASI / "videolar"
CIKTI_KLASORU = BURASI / "keypoints"
CIKTI_KLASORU.mkdir(exist_ok=True)

body = Body(mode="lightweight", backend="onnxruntime", device="cpu")

def en_buyuk_kisi(keypoints, scores):
    if len(keypoints) == 0:
        return None, None
    alanlar = []
    for k in keypoints:
        genislik = k[:, 0].max() - k[:, 0].min()
        yukseklik = k[:, 1].max() - k[:, 1].min()
        alanlar.append(genislik * yukseklik)
    i = int(np.argmax(alanlar))
    return keypoints[i], scores[i]

def videoyu_isle(video_yolu: Path):
    video = cv2.VideoCapture(str(video_yolu))
    if not video.isOpened():
        print(f"  !! Açılamadı: {video_yolu.name}")
        return

    fps = video.get(cv2.CAP_PROP_FPS)
    toplam = int(video.get(cv2.CAP_PROP_FRAME_COUNT))

    adim = 2 if fps > 45 else 1

    tum_noktalar, tum_skorlar = [], []
    boyut = None
    bas = time.time()
    sayac = 0

    while True:
        ok, kare = video.read()
        if not ok:
            break
        sayac += 1
        if (sayac - 1) % adim != 0:
            continue

        h, w = kare.shape[:2]
        kisa = min(h, w)
        if kisa > 1080:
            oran = 1080 / kisa
            kare = cv2.resize(kare, (int(w * oran), int(h * oran)))
        boyut = kare.shape[:2]

        keypoints, scores = body(kare)
        k, s = en_buyuk_kisi(keypoints, scores)
        if k is None:
            k = np.full((17, 2), np.nan)
            s = np.zeros(17)
        tum_noktalar.append(k)
        tum_skorlar.append(s)

        if sayac % 60 == 0:
            gecen = time.time() - bas
            print(f"  {sayac}/{toplam} kare  ({len(tum_noktalar) / gecen:.1f} kare/sn)", end="\r")

    video.release()

    noktalar = np.array(tum_noktalar, dtype=np.float32)
    noktalar[:, :, 0] /= boyut[1]
    noktalar[:, :, 1] /= boyut[0]

    np.savez(
        CIKTI_KLASORU / (video_yolu.stem + ".npz"),
        keypoints=noktalar,
        scores=np.array(tum_skorlar, np.float32),
        fps=fps / adim,
        width=boyut[1],
        height=boyut[0],
    )
    print(f"  ✓ {video_yolu.name}: {len(noktalar)} kare, {time.time() - bas:.0f} sn sürdü        ")

if __name__ == "__main__":
    if len(sys.argv) > 1:
        videolar = sys.argv[1:]
    else:
        with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
            videolar = [satir["dosya"] for satir in csv.DictReader(f)]

    for ad in videolar:
        print(f"▶ {ad}")
        videoyu_isle(VIDEO_KLASORU / ad)
    print("Bitti! Sonuçlar: research/keypoints/")
