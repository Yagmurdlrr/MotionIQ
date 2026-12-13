
import csv
from pathlib import Path

import numpy as np

BURASI = Path(__file__).parent
KEYPOINT_KLASORU = BURASI / "keypoints"
SONUC_KLASORU = BURASI / "sonuclar"
SONUC_KLASORU.mkdir(exist_ok=True)

UST_ESIK = 160
ALT_ESIK = 110

def aci(a, b, c, en_boy):
    ba = np.stack([(a[:, 0] - b[:, 0]) * en_boy, a[:, 1] - b[:, 1]], axis=1)
    bc = np.stack([(c[:, 0] - b[:, 0]) * en_boy, c[:, 1] - b[:, 1]], axis=1)
    cos = (ba * bc).sum(1) / (np.linalg.norm(ba, axis=1) * np.linalg.norm(bc, axis=1) + 1e-9)
    return np.degrees(np.arccos(np.clip(cos, -1, 1)))

def diz_acisi(veri):
    k = veri["keypoints"]
    en_boy = float(veri["width"]) / float(veri["height"])
    sol = aci(k[:, 11], k[:, 13], k[:, 15], en_boy)
    sag = aci(k[:, 12], k[:, 14], k[:, 16], en_boy)
    return np.fmin(sol, sag)

def say_a(acilar):
    durum = "UP"
    tekrar = 0
    for a in acilar:
        if np.isnan(a):
            continue
        if durum == "UP" and a < ALT_ESIK:
            durum = "DOWN"
        elif durum == "DOWN" and a > UST_ESIK:
            durum = "UP"
            tekrar += 1
    return tekrar

if __name__ == "__main__":
    with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
        etiketler = list(csv.DictReader(f))

    satirlar = []
    print(f"{'Video':<22} {'Gerçek':>6} {'A':>4} {'Hata':>5}")
    print("-" * 40)
    for e in etiketler:
        npz = KEYPOINT_KLASORU / (Path(e["dosya"]).stem + ".npz")
        if not npz.exists():
            continue
        sayim = say_a(diz_acisi(np.load(npz)))
        gercek = int(e["gercek_tekrar"]) if e["gercek_tekrar"] else None
        hata = (sayim - gercek) if gercek is not None else None
        satirlar.append({"dosya": e["dosya"], "aci": e["aci"], "mesafe": e["mesafe"],
                         "gercek": gercek, "A": sayim, "hata": hata})
        print(f"{Path(e['dosya']).stem:<22} {gercek if gercek is not None else '?':>6} {sayim:>4} "
              f"{hata if hata is not None else '-':>5}")

    etiketli = [s for s in satirlar if s["gercek"] is not None]
    mae = np.mean([abs(s["hata"]) for s in etiketli])
    print("-" * 40)
    print(f"MAE (ortalama mutlak hata), {len(etiketli)} video: {mae:.2f} tekrar")

    with open(SONUC_KLASORU / "yontem_a.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(satirlar[0].keys()))
        w.writeheader()
        w.writerows(satirlar)
    print("Kaydedildi: research/sonuclar/yontem_a.csv")
