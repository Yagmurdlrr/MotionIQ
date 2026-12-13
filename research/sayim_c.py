
import csv
from pathlib import Path

import numpy as np

from sayim_a import aci, diz_acisi as diz_acisi_a, say_a

BURASI = Path(__file__).parent
KEYPOINT_KLASORU = BURASI / "keypoints"
SONUC_KLASORU = BURASI / "sonuclar"

GUVEN_ESIGI = 0.5
SICRAMA_ESIGI = 40.0
MEDYAN_PENCERE = 5
BASLANGIC_KARE = 10
ONAY_KARE = 3

def guvenli_aci(veri):
    k, s = veri["keypoints"], veri["scores"]
    en_boy = float(veri["width"]) / float(veri["height"])
    sol = aci(k[:, 11], k[:, 13], k[:, 15], en_boy)
    sag = aci(k[:, 12], k[:, 14], k[:, 16], en_boy)
    sol_g = s[:, [11, 13, 15]].min(1)
    sag_g = s[:, [12, 14, 16]].min(1)

    sol = np.where(sol_g >= GUVEN_ESIGI, sol, np.nan)
    sag = np.where(sag_g >= GUVEN_ESIGI, sag, np.nan)
    acilar = np.fmin(sol, sag)
    kare_guven = np.maximum(sol_g, sag_g)
    return acilar, kare_guven

def sicrama_filtresi(acilar):
    temiz = acilar.copy()
    gecmis = []
    for i, a in enumerate(acilar):
        if np.isnan(a):
            continue
        if len(gecmis) >= 3 and abs(a - np.median(gecmis[-5:])) > SICRAMA_ESIGI:
            temiz[i] = np.nan
            continue
        gecmis.append(a)
    return temiz

def medyan_yumusat(acilar, pencere=MEDYAN_PENCERE):
    yarim = pencere // 2
    sonuc = np.full_like(acilar, np.nan)
    for i in range(len(acilar)):
        if np.isnan(acilar[i]):
            continue
        parca = acilar[max(0, i - yarim): i + yarim + 1]
        sonuc[i] = np.nanmedian(parca)
    return sonuc

def say_c(acilar, alt_esik=110, ust_esik=160):
    durum = "BEKLE"
    sayac = 0
    tekrar = 0
    for a in acilar:
        if np.isnan(a):
            sayac = 0
            continue
        if durum == "BEKLE":
            sayac = sayac + 1 if a > ust_esik else 0
            if sayac >= BASLANGIC_KARE:
                durum, sayac = "UP", 0
        elif durum == "UP":
            sayac = sayac + 1 if a < alt_esik else 0
            if sayac >= ONAY_KARE:
                durum, sayac = "DOWN", 0
        elif durum == "DOWN":
            sayac = sayac + 1 if a > ust_esik else 0
            if sayac >= ONAY_KARE:
                durum, sayac = "UP", 0
                tekrar += 1
    return tekrar

def isle(veri):
    acilar, kare_guven = guvenli_aci(veri)
    acilar = medyan_yumusat(sicrama_filtresi(acilar))
    gecerli_oran = float(np.mean(~np.isnan(acilar)))
    return acilar, gecerli_oran, float(np.mean(kare_guven))

if __name__ == "__main__":
    with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
        etiketler = list(csv.DictReader(f))

    satirlar = []
    print(f"{'Video':<22} {'Gerçek':>6} {'A':>4} {'C1':>4} {'C2':>4}  {'Geçerli kare':>12}")
    print("-" * 62)
    for e in etiketler:
        npz = KEYPOINT_KLASORU / (Path(e["dosya"]).stem + ".npz")
        if not npz.exists():
            continue
        veri = np.load(npz)
        a = say_a(diz_acisi_a(veri))
        acilar, gecerli, ort_guven = isle(veri)
        c1 = say_c(acilar, alt_esik=110)
        c2 = say_c(acilar, alt_esik=100)
        gercek = int(e["gercek_tekrar"]) if e["gercek_tekrar"] else None
        satirlar.append({"dosya": e["dosya"], "aci": e["aci"], "mesafe": e["mesafe"],
                         "gercek": gercek, "yarim": e.get("yarim_tekrar", ""),
                         "A": a, "C1": c1, "C2": c2,
                         "gecerli_kare_orani": round(gecerli, 3),
                         "ortalama_guven": round(ort_guven, 3)})
        g = gercek if gercek is not None else "?"
        print(f"{Path(e['dosya']).stem:<22} {g:>6} {a:>4} {c1:>4} {c2:>4}  {gecerli:>11.0%}")

    print("-" * 62)
    etiketli = [s for s in satirlar if s["gercek"] is not None]
    for y in ["A", "C1", "C2"]:
        hatalar = [s[y] - s["gercek"] for s in etiketli]
        mae = np.mean(np.abs(hatalar))
        fazla = sum(max(0, h) for h in hatalar)
        eksik = sum(max(0, -h) for h in hatalar)
        print(f"{y:<3} MAE = {mae:.2f}   fazla sayım (yanlış alarm) = {fazla}   eksik sayım = {eksik}")

    with open(SONUC_KLASORU / "yontem_c.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(satirlar[0].keys()))
        w.writeheader()
        w.writerows(satirlar)
    print("Kaydedildi: research/sonuclar/yontem_c.csv")
