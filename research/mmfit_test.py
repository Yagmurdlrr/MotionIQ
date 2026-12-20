import csv
import sys
from pathlib import Path

import numpy as np

BURASI = Path(__file__).parent
KLASOR = BURASI / "keypoints" / "mmfit"
SONUC_KLASORU = BURASI / "sonuclar"

EKLEMLER = {
    "KNEE": ((11, 13, 15), (12, 14, 16)),
    "HIP": ((5, 11, 13), (6, 12, 14)),
    "ELBOW": ((5, 7, 9), (6, 8, 10)),
    "SHOULDER": ((11, 5, 7), (12, 6, 8)),
}

AYARLAR = {
    "squats": ("KNEE", 100, 160, False),
    "lunges": ("KNEE", 100, 160, False),
}


def eklem_acisi(k, s, eklem, en_boy, min_guven=0.5):
    def taraf(u):
        a, b, c = k[:, u[0]], k[:, u[1]], k[:, u[2]]
        d1 = np.arctan2(a[:, 1] - b[:, 1], (a[:, 0] - b[:, 0]) * en_boy)
        d2 = np.arctan2(c[:, 1] - b[:, 1], (c[:, 0] - b[:, 0]) * en_boy)
        derece = np.abs(np.degrees(d1 - d2))
        derece = np.where(derece > 180, 360 - derece, derece)
        return derece, s[:, list(u)].min(1)

    sol, sol_g = taraf(EKLEMLER[eklem][0])
    sag, sag_g = taraf(EKLEMLER[eklem][1])
    sol_iyi, sag_iyi = sol_g >= min_guven, sag_g >= min_guven
    aci = np.where(sol_iyi & sag_iyi, np.fmin(sol, sag), np.where(sol_iyi, sol, np.where(sag_iyi, sag, np.where(sol_g >= sag_g, sol, sag))))
    guven = np.where(sol_iyi & sag_iyi, np.maximum(sol_g, sag_g), np.where(sol_iyi, sol_g, np.where(sag_iyi, sag_g, np.maximum(sol_g, sag_g))))
    return aci, guven


class Sayac:
    def __init__(self, alt, ust, min_guven=0.5, max_sicrama=40, sicrama_sn=1200, pencere=3, bas_ms=330, onay_ms=100):
        self.alt, self.ust = alt, ust
        self.min_guven, self.max_sicrama, self.sicrama_sn = min_guven, max_sicrama, sicrama_sn
        self.pencere, self.bas_ms, self.onay_ms = pencere, bas_ms, onay_ms
        self.durum = "BEKLE"
        self.seri = None
        self.son_kabul = 0
        self.red = 0
        self.son_acilar = []

    def gecerli_mi(self, aci, guven, t):
        if np.isnan(aci) or guven < self.min_guven:
            return False
        if len(self.son_acilar) >= 3:
            gecen = max(0, t - self.son_kabul)
            izin = max(self.max_sicrama, self.sicrama_sn * gecen / 1000)
            if abs(aci - np.median(self.son_acilar)) > izin:
                self.red += 1
                if self.red < 3:
                    return False
                self.son_acilar = []
        self.red = 0
        self.son_kabul = t
        return True

    def guncelle(self, aci, guven, t):
        if not self.gecerli_mi(aci, guven, t):
            self.seri = None
            return False
        self.son_acilar.append(aci)
        if len(self.son_acilar) > self.pencere:
            self.son_acilar.pop(0)
        yumusak = np.median(self.son_acilar)

        def tutuldu(kosul, gereken):
            if not kosul:
                self.seri = None
                return False
            if self.seri is None:
                self.seri = t
            return t - self.seri >= gereken

        if self.durum == "BEKLE":
            if tutuldu(yumusak > self.ust, self.bas_ms):
                self.durum, self.seri = "UP", None
        elif self.durum == "UP":
            if tutuldu(yumusak < self.alt, self.onay_ms):
                self.durum, self.seri = "DOWN", None
        elif self.durum == "DOWN":
            if tutuldu(yumusak > self.ust, self.onay_ms):
                self.durum, self.seri = "UP", None
                return True
        return False


def say(veri, eklem, alt, ust, ters, hedef_fps):
    fps = float(veri["fps"])
    adim = max(1, round(fps / hedef_fps))
    k, s = veri["keypoints"][::adim], veri["scores"][::adim]
    en_boy = float(veri["width"]) / float(veri["height"])
    aci, guven = eklem_acisi(k, s, eklem, en_boy)
    if ters:
        aci = 180 - aci
    sayac = Sayac(alt, ust)
    tekrar = 0
    for i in range(len(aci)):
        t = int(i * adim * 1000 / fps)
        if sayac.guncelle(float(aci[i]), float(guven[i]), t):
            tekrar += 1
    return tekrar


if __name__ == "__main__":
    hedef_fps = float(sys.argv[1]) if len(sys.argv) > 1 else 10
    with open(KLASOR / "setler.csv", encoding="utf-8") as f:
        setler = [r for r in csv.DictReader(f) if r["egzersiz"] in AYARLAR]

    satirlar = []
    print(f"Uygulamadaki sayaç, {hedef_fps:.0f} FPS\n")
    print(f"{'Set':<24} {'Gerçek':>6} {'Sayılan':>7}")
    for r in setler:
        veri = np.load(KLASOR / r["dosya"])
        eklem, alt, ust, ters = AYARLAR[r["egzersiz"]]
        sayilan = say(veri, eklem, alt, ust, ters, hedef_fps)
        gercek = int(r["gercek_tekrar"])
        satirlar.append({"dosya": r["dosya"], "egzersiz": r["egzersiz"], "gercek": gercek, "sayilan": sayilan, "fps": hedef_fps})
        print(f"{Path(r['dosya']).stem:<24} {gercek:>6} {sayilan:>7}")

    print()
    for egz in AYARLAR:
        grup = [s for s in satirlar if s["egzersiz"] == egz]
        if not grup:
            continue
        hata = [s["sayilan"] - s["gercek"] for s in grup]
        print(f"{egz:<10} set={len(grup)}  MAE={np.mean(np.abs(hata)):.2f}  fazla={sum(max(0, h) for h in hata)}  eksik={sum(max(0, -h) for h in hata)}  tam isabet={sum(h == 0 for h in hata)}/{len(grup)}")

    with open(SONUC_KLASORU / f"mmfit_sayim_{hedef_fps:.0f}fps.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(satirlar[0].keys()))
        w.writeheader()
        w.writerows(satirlar)
