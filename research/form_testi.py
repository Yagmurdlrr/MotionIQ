import csv
from pathlib import Path

import numpy as np

from mmfit_oran_testi import ORAN_ESIK, derinlik
from mmfit_test import Sayac

BURASI = Path(__file__).parent
MMFIT = BURASI / "keypoints" / "mmfit"
KENDI = BURASI / "keypoints"
SONUC = BURASI / "sonuclar"
HEDEF_FPS = 10
MAKS_EGIM = {"squat": 45, "lunge": 25}


def govde_egimi(veri, min_guven=0.5):
    k, s = veri["keypoints"], veri["scores"]
    en_boy = float(veri["width"]) / float(veri["height"])
    taraflar = []
    for omuz, kalca in [(5, 11), (6, 12)]:
        guven = np.minimum(s[:, omuz], s[:, kalca])
        egim = np.degrees(np.arctan2(np.abs((k[:, omuz, 0] - k[:, kalca, 0]) * en_boy), np.abs(k[:, kalca, 1] - k[:, omuz, 1])))
        taraflar.append(np.where(guven >= min_guven, egim, np.nan))
    return np.fmin(taraflar[0], taraflar[1])


class FormKocu:
    def __init__(self, alt, ust, maks_egim, sig_sinir=82, min_deneme_ms=500, min_tekrar_ms=450):
        self.alt, self.ust, self.maks_egim = alt, ust, maks_egim
        self.sig_sinir, self.min_deneme_ms, self.min_tekrar_ms = sig_sinir, min_deneme_ms, min_tekrar_ms
        self.tekrarda = False
        self.bekliyor = False

    def guncelle(self, deger, egim, tekrar_bitti, guvenilir, t):
        if tekrar_bitti and self.tekrarda:
            self.tekrarda = self.bekliyor = False
            if self.en_egim > self.maks_egim:
                return "Gövdeni dik tut"
            if t - self.bas < self.min_tekrar_ms:
                return "Biraz daha yavaş"
            return None
        if not guvenilir or deger is None:
            self.tekrarda = self.bekliyor = False
            return None
        if not self.tekrarda or (self.bekliyor and deger < self.ust):
            if deger < self.ust:
                self.tekrarda, self.bekliyor = True, False
                self.bas, self.en_derin = t, deger
                self.en_egim = egim if egim == egim else 0
            else:
                self.tekrarda = False
            return None
        self.en_derin = min(self.en_derin, deger)
        if egim == egim:
            self.en_egim = max(self.en_egim, egim)
        if deger > self.ust:
            if self.en_derin >= self.alt:
                self.tekrarda = False
                if self.en_derin <= self.sig_sinir and t - self.bas >= self.min_deneme_ms:
                    return "Biraz daha aşağı in"
                return None
            self.bekliyor = True
        return None


def calistir(veri, egzersiz):
    fps = float(veri["fps"])
    adim = max(1, round(fps / HEDEF_FPS))
    deger, guven = derinlik(veri)
    egim = govde_egimi(veri)
    deger, guven, egim = deger[::adim], guven[::adim], egim[::adim]
    sayac = Sayac(*ORAN_ESIK)
    kocu = FormKocu(*ORAN_ESIK, MAKS_EGIM[egzersiz])
    pencere = []
    tekrar = 0
    uyarilar = {}
    for i in range(len(deger)):
        t = int(i * adim * 1000 / fps)
        bitti = sayac.guncelle(float(deger[i]), float(guven[i]), t)
        tekrar += bitti
        gecerli = guven[i] >= 0.5 and not np.isnan(deger[i])
        pencere = (pencere + [gecerli])[-30:]
        guvenilir = gecerli and np.mean(pencere) >= 0.7
        yumusak = float(np.median(sayac.son_acilar)) if sayac.son_acilar else None
        uyari = kocu.guncelle(yumusak, float(egim[i]), bitti, guvenilir, t)
        if uyari:
            uyarilar[uyari] = uyarilar.get(uyari, 0) + 1
    return tekrar, uyarilar


if __name__ == "__main__":
    setler = []
    with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            setler.append((KENDI / (Path(r["dosya"]).stem + ".npz"), r["egzersiz"], r["gercek_tekrar"], int(r["yarim_tekrar"] or 0)))
    with open(MMFIT / "setler.csv", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            if r["egzersiz"] in ("squats", "lunges"):
                setler.append((MMFIT / r["dosya"], r["egzersiz"][:-1], r["gercek_tekrar"], 0))

    satirlar = []
    print(f"{'Set':<22} {'Gerçek':>6} {'Yarım':>5} {'Sayılan':>7}  Uyarılar")
    for dosya, egz, gercek, yarim in setler:
        tekrar, uyarilar = calistir(np.load(dosya), egz)
        sig = uyarilar.get("Biraz daha aşağı in", 0)
        satirlar.append({"dosya": dosya.stem, "egzersiz": egz, "gercek": gercek, "yarim": yarim, "sayilan": tekrar,
                         "asagi_in": sig, "dik_tut": uyarilar.get("Gövdeni dik tut", 0),
                         "yavas": uyarilar.get("Biraz daha yavaş", 0)})
        print(f"{dosya.stem:<22} {gercek or '?':>6} {yarim:>5} {tekrar:>7}  {uyarilar or ''}")

    yakalanan = sum(min(s["asagi_in"], s["yarim"]) for s in satirlar)
    yanlis = sum(max(0, s["asagi_in"] - s["yarim"]) for s in satirlar)
    toplam_yarim = sum(s["yarim"] for s in satirlar)
    print(f"\n'Biraz daha aşağı in': {toplam_yarim} yarım tekrarın {yakalanan} tanesi yakalandı, {yanlis} yanlış uyarı")
    print(f"'Gövdeni dik tut': {sum(s['dik_tut'] for s in satirlar)} uyarı, 'Biraz daha yavaş': {sum(s['yavas'] for s in satirlar)} uyarı")
    with open(SONUC / "form_uyarilari.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(satirlar[0].keys()))
        w.writeheader()
        w.writerows(satirlar)
