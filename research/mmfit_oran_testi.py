import csv
from pathlib import Path

import numpy as np

from mmfit_test import Sayac, eklem_acisi

BURASI = Path(__file__).parent
MMFIT = BURASI / "keypoints" / "mmfit"
KENDI = BURASI / "keypoints"
SONUC = BURASI / "sonuclar"
HEDEF_FPS = 10
DIZ_ESIK = (100, 160)
ORAN_ESIK = (60, 85)
ALT_ADAYLAR = [40, 50, 55, 60, 65, 70]
UST_ADAYLAR = [80, 85, 90]


def derinlik(veri, min_guven=0.5):
    k, s = veri["keypoints"], veri["scores"]
    degerler, guvenler = [], []
    for kalca, diz, bilek in [(11, 13, 15), (12, 14, 16)]:
        uyluk = k[:, diz, 1] - k[:, kalca, 1]
        baldir = np.maximum(k[:, bilek, 1] - k[:, diz, 1], 1e-3)
        degerler.append(uyluk / baldir * 100)
        guvenler.append(s[:, [kalca, diz, bilek]].min(1))
    sol, sag = degerler
    sol_g, sag_g = guvenler
    sol_iyi, sag_iyi = sol_g >= min_guven, sag_g >= min_guven
    deger = np.where(sol_iyi & sag_iyi, np.fmin(sol, sag),
                     np.where(sol_iyi, sol, np.where(sag_iyi, sag, np.where(sol_g >= sag_g, sol, sag))))
    guven = np.where(sol_iyi & sag_iyi, np.maximum(sol_g, sag_g),
                     np.where(sol_iyi, sol_g, np.where(sag_iyi, sag_g, np.maximum(sol_g, sag_g))))
    return deger, guven


def say(deger, guven, fps, alt, ust):
    adim = max(1, round(fps / HEDEF_FPS))
    deger, guven = deger[::adim], guven[::adim]
    sayac = Sayac(alt, ust)
    tekrar = 0
    for i in range(len(deger)):
        if sayac.guncelle(float(deger[i]), float(guven[i]), int(i * adim * 1000 / fps)):
            tekrar += 1
    return tekrar


def setleri_yukle():
    setler = []
    with open(MMFIT / "setler.csv", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            if r["egzersiz"] in ("squats", "lunges"):
                egz = "squat" if r["egzersiz"] == "squats" else "lunge"
                setler.append((MMFIT / r["dosya"], r["seans"], egz, int(r["gercek_tekrar"])))
    with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            if r["gercek_tekrar"]:
                dosya = KENDI / (Path(r["dosya"]).stem + ".npz")
                setler.append((dosya, r["kisi"], r["egzersiz"], int(r["gercek_tekrar"])))
    sonuc = []
    for dosya, kisi, egz, gercek in setler:
        veri = np.load(dosya)
        en_boy = float(veri["width"]) / float(veri["height"])
        aci, aci_g = eklem_acisi(veri["keypoints"], veri["scores"], "KNEE", en_boy)
        der, der_g = derinlik(veri)
        sonuc.append({"dosya": dosya.stem, "kisi": kisi, "egzersiz": egz, "gercek": gercek,
                      "fps": float(veri["fps"]), "aci": (aci, aci_g), "derinlik": (der, der_g)})
    return sonuc


def ozet(hatalar):
    hatalar = np.array(hatalar)
    return (float(np.mean(np.abs(hatalar))), int(np.sum(hatalar == 0)),
            int(np.sum(np.maximum(hatalar, 0))), int(np.sum(np.maximum(-hatalar, 0))))


if __name__ == "__main__":
    setler = setleri_yukle()
    n = len(setler)

    satirlar = []
    for s in setler:
        diz = say(*s["aci"], s["fps"], *DIZ_ESIK)
        oran = say(*s["derinlik"], s["fps"], *ORAN_ESIK)
        satirlar.append({"dosya": s["dosya"], "kisi": s["kisi"], "egzersiz": s["egzersiz"],
                         "gercek": s["gercek"], "diz_acisi": diz, "derinlik_orani": oran})
    with open(SONUC / "oran_vs_diz.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(satirlar[0].keys()))
        w.writeheader()
        w.writerows(satirlar)

    print(f"{n} set ({HEDEF_FPS} FPS)\n")
    print(f"{'Yöntem':<26} {'MAE':>5} {'Tam isabet':>11} {'Fazla':>6} {'Eksik':>6}")
    for ad, anahtar, esik in [("Diz açısı", "diz_acisi", DIZ_ESIK), ("Uyluk/baldır oranı", "derinlik_orani", ORAN_ESIK)]:
        mae, tam, fazla, eksik = ozet([r[anahtar] - r["gercek"] for r in satirlar])
        print(f"{ad + ' ' + str(esik):<26} {mae:>5.2f} {f'{tam}/{n}':>11} {fazla:>6} {eksik:>6}")

    sonuclar = {}
    for i, s in enumerate(setler):
        for alt in ALT_ADAYLAR:
            for ust in UST_ADAYLAR:
                sonuclar[(i, alt, ust)] = say(*s["derinlik"], s["fps"], alt, ust) - s["gercek"]

    tarama = []
    for alt in ALT_ADAYLAR:
        for ust in UST_ADAYLAR:
            mae, tam, fazla, eksik = ozet([sonuclar[(i, alt, ust)] for i in range(n)])
            tarama.append({"alt": alt, "ust": ust, "mae": round(mae, 3), "tam_isabet": tam, "fazla": fazla, "eksik": eksik})
    with open(SONUC / "oran_esik_tarama.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(tarama[0].keys()))
        w.writeheader()
        w.writerows(tarama)

    print("\nBir kişiyi dışarıda bırakma testi")
    lopo = []
    tum_hatalar = []
    for kisi in sorted({s["kisi"] for s in setler}):
        egitim = [i for i, s in enumerate(setler) if s["kisi"] != kisi]
        test = [i for i, s in enumerate(setler) if s["kisi"] == kisi]
        adaylar = [(a, u) for a in ALT_ADAYLAR for u in UST_ADAYLAR]
        alt, ust = min(adaylar, key=lambda e: (np.mean([abs(sonuclar[(i, *e)]) for i in egitim]), -e[0]))
        hatalar = [sonuclar[(i, alt, ust)] for i in test]
        tum_hatalar += hatalar
        lopo.append({"test_kisi": kisi, "secilen_alt": alt, "secilen_ust": ust, "set": len(test),
                     "hatalar": " ".join(str(h) for h in hatalar)})
        print(f"  {kisi:<4} eşik {alt}/{ust}  hatalar {hatalar}")
    mae, tam, fazla, eksik = ozet(tum_hatalar)
    print(f"  Toplam: MAE {mae:.2f}, tam isabet {tam}/{n}")
    with open(SONUC / "oran_lopo.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(lopo[0].keys()))
        w.writeheader()
        w.writerows(lopo)
    print("\nKaydedildi: sonuclar/oran_vs_diz.csv, oran_esik_tarama.csv, oran_lopo.csv")
