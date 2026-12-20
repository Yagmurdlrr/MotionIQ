import csv
import sys
import time
from pathlib import Path

import cv2
import numpy as np
from rtmlib import Body

BURASI = Path(__file__).parent
MMFIT = Path.home() / "Downloads" / "mm-fit"
VIDEO_KLASORU = Path.home() / "Downloads"
CIKTI_KLASORU = BURASI / "keypoints" / "mmfit"
CIKTI_KLASORU.mkdir(parents=True, exist_ok=True)
PAY = 45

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


def etiketleri_oku(seans):
    setler = []
    with open(MMFIT / seans / f"{seans}_labels.csv") as f:
        for satir in csv.reader(f):
            bas, bit, tekrar, egzersiz = int(satir[0]), int(satir[1]), int(satir[2]), satir[3]
            setler.append((bas, bit, tekrar, egzersiz))
    return setler


def seansi_isle(seans):
    video = cv2.VideoCapture(str(VIDEO_KLASORU / f"{seans}_rgb.mp4"))
    if not video.isOpened():
        print(f"  !! Video açılamadı: {seans}_rgb.mp4")
        return []
    fps = video.get(cv2.CAP_PROP_FPS)
    toplam = int(video.get(cv2.CAP_PROP_FRAME_COUNT))
    setler = etiketleri_oku(seans)
    ozet = []
    kare_no = 0
    bas_zaman = time.time()

    for sira, (bas, bit, tekrar, egzersiz) in enumerate(setler, start=1):
        ilk = max(0, bas - PAY)
        son = min(toplam - 1, bit + PAY)
        while kare_no < ilk:
            if not video.grab():
                break
            kare_no += 1

        noktalar, skorlar = [], []
        boyut = None
        while kare_no <= son:
            ok, kare = video.read()
            if not ok:
                break
            kare_no += 1
            boyut = kare.shape[:2]
            keypoints, scores = body(kare)
            k, s = en_buyuk_kisi(keypoints, scores)
            if k is None:
                k = np.full((17, 2), np.nan)
                s = np.zeros(17)
            noktalar.append(k)
            skorlar.append(s)

        if boyut is None:
            continue
        noktalar = np.array(noktalar, dtype=np.float32)
        noktalar[:, :, 0] /= boyut[1]
        noktalar[:, :, 1] /= boyut[0]
        ad = f"{seans}_{sira:02d}_{egzersiz}"
        np.savez(
            CIKTI_KLASORU / f"{ad}.npz",
            keypoints=noktalar,
            scores=np.array(skorlar, np.float32),
            fps=fps,
            width=boyut[1],
            height=boyut[0],
            ilk_kare=ilk,
            set_bas=bas,
            set_bit=bit,
            tekrar=tekrar,
            egzersiz=egzersiz,
        )
        ozet.append({"dosya": f"{ad}.npz", "seans": seans, "egzersiz": egzersiz, "gercek_tekrar": tekrar,
                     "kare_sayisi": len(noktalar), "ort_skor": round(float(np.mean(skorlar)), 3)})
        gecen = time.time() - bas_zaman
        print(f"  ✓ {sira}/{len(setler)} {egzersiz:<26} {tekrar:>2} tekrar  {len(noktalar)} kare  (toplam {gecen / 60:.1f} dk)")

    video.release()
    return ozet


if __name__ == "__main__":
    seanslar = sys.argv[1:] if len(sys.argv) > 1 else ["w16", "w17", "w19", "w20"]
    ozet_yolu = CIKTI_KLASORU / "setler.csv"
    eski = []
    if ozet_yolu.exists():
        with open(ozet_yolu, encoding="utf-8") as f:
            eski = [r for r in csv.DictReader(f) if r["seans"] not in seanslar]
    yeni = []
    for seans in seanslar:
        print(f"▶ {seans}")
        yeni += seansi_isle(seans)
    with open(ozet_yolu, "w", newline="", encoding="utf-8") as f:
        yazici = csv.DictWriter(f, fieldnames=["dosya", "seans", "egzersiz", "gercek_tekrar", "kare_sayisi", "ort_skor"])
        yazici.writeheader()
        yazici.writerows(eski + yeni)
    print(f"Bitti! Sonuçlar: research/keypoints/mmfit/")
