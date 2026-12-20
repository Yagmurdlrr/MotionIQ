import csv
import sys
import time
from pathlib import Path

import numpy as np
import torch
import torch.nn as nn

from mmfit_oran_testi import ORAN_ESIK, DIZ_ESIK, derinlik, say
from mmfit_test import eklem_acisi
from sayim_a import diz_acisi, say_a

BURASI = Path(__file__).parent
MMFIT = BURASI / "keypoints" / "mmfit"
KENDI = BURASI / "keypoints"
SONUC = BURASI / "sonuclar"
HEDEF_FPS = 10
SOL = [1, 3, 5, 7, 9, 11, 13, 15]
SAG = [2, 4, 6, 8, 10, 12, 14, 16]
EPOK = 120
TOHUM = 0


def ozellikler(k, s):
    kalca = (k[:, 11] + k[:, 12]) / 2
    omuz = (k[:, 5] + k[:, 6]) / 2
    govde = np.linalg.norm(omuz - kalca, axis=1)
    govde = np.where(np.isfinite(govde) & (govde > 1e-3), govde, np.nan)
    olcek = np.nanmedian(govde) if np.any(np.isfinite(govde)) else 1.0
    konum = (k - kalca[:, None, :]) / olcek
    konum = np.nan_to_num(konum)
    konum = konum * (s[:, :, None] >= 0.3)
    hiz = np.diff(konum, axis=0, prepend=konum[:1])
    return np.concatenate([konum.reshape(len(k), -1), hiz.reshape(len(k), -1), s], axis=1).astype(np.float32)


def ayna(k, s):
    k = k.copy()
    s = s.copy()
    k[:, :, 0] = 1 - k[:, :, 0]
    k[:, SOL + SAG] = k[:, SAG + SOL]
    s[:, SOL + SAG] = s[:, SAG + SOL]
    return k, s


def setleri_yukle():
    setler = []
    with open(MMFIT / "setler.csv", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            egz = {"squats": "squat", "lunges": "lunge"}.get(r["egzersiz"], r["egzersiz"])
            setler.append((MMFIT / r["dosya"], r["seans"], egz, int(r["gercek_tekrar"])))
    with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            if r["gercek_tekrar"]:
                setler.append((KENDI / (Path(r["dosya"]).stem + ".npz"), r["kisi"], r["egzersiz"], int(r["gercek_tekrar"])))
    sonuc = []
    for dosya, kisi, egz, gercek in setler:
        veri = np.load(dosya)
        fps = float(veri["fps"])
        adim = max(1, round(fps / HEDEF_FPS))
        k = veri["keypoints"][::adim].astype(np.float32)
        s = veri["scores"][::adim].astype(np.float32)
        sonuc.append({"dosya": dosya.stem, "kisi": kisi, "egzersiz": egz, "gercek": gercek,
                      "k": k, "s": s, "veri": veri})
    return sonuc


class GRUSayac(nn.Module):
    def __init__(self, girdi, gizli=64):
        super().__init__()
        self.gru = nn.GRU(girdi, gizli, num_layers=2, batch_first=True, dropout=0.2)
        self.cikis = nn.Linear(gizli, 1)

    def forward(self, x):
        h, _ = self.gru(x)
        return nn.functional.softplus(self.cikis(h)).squeeze(-1)


def hiz_degistir(x, oran):
    n = len(x)
    yeni = max(8, int(round(n / oran)))
    idx = np.linspace(0, n - 1, yeni)
    alt = np.floor(idx).astype(int)
    ust = np.minimum(alt + 1, n - 1)
    w = (idx - alt)[:, None]
    return (x[alt] * (1 - w) + x[ust] * w).astype(np.float32)


def egit(egitim, rng):
    torch.manual_seed(TOHUM)
    ornekler = []
    for s in egitim:
        ornekler.append((ozellikler(s["k"], s["s"]), s["gercek"]))
        ornekler.append((ozellikler(*ayna(s["k"], s["s"])), s["gercek"]))
    girdi = ornekler[0][0].shape[1]
    ort = np.concatenate([o[0] for o in ornekler]).mean(0)
    std = np.concatenate([o[0] for o in ornekler]).std(0) + 1e-6
    model = GRUSayac(girdi)
    opt = torch.optim.Adam(model.parameters(), lr=2e-3)
    for epok in range(EPOK):
        sira = rng.permutation(len(ornekler))
        for bas in range(0, len(sira), 16):
            grup = [ornekler[i] for i in sira[bas:bas + 16]]
            xs = [hiz_degistir((x - ort) / std, rng.uniform(0.8, 1.25)) for x, _ in grup]
            uzun = max(len(x) for x in xs)
            X = np.zeros((len(xs), uzun, girdi), np.float32)
            M = np.zeros((len(xs), uzun), np.float32)
            for i, x in enumerate(xs):
                X[i, :len(x)] = x
                M[i, :len(x)] = 1
            y = torch.tensor([float(c) for _, c in grup])
            yogunluk = model(torch.from_numpy(X)) * torch.from_numpy(M)
            kayip = ((yogunluk.sum(1) - y) ** 2).mean()
            opt.zero_grad()
            kayip.backward()
            nn.utils.clip_grad_norm_(model.parameters(), 1.0)
            opt.step()
    model.eval()
    return model, ort, std


def tahmin(model, ort, std, s):
    x = (ozellikler(s["k"], s["s"]) - ort) / std
    with torch.no_grad():
        return float(model(torch.from_numpy(x)[None]).sum())


if __name__ == "__main__":
    sadece_sl = "--sadece-squat-lunge" in sys.argv
    torch.set_num_threads(2)
    setler = setleri_yukle()
    hedef = [i for i, s in enumerate(setler) if s["egzersiz"] in ("squat", "lunge")]
    kisiler = sorted({setler[i]["kisi"] for i in hedef})
    satirlar = []
    bas_zaman = time.time()
    for kisi in kisiler:
        egitim = [s for s in setler if s["kisi"] != kisi and (not sadece_sl or s["egzersiz"] in ("squat", "lunge"))]
        model, ort, std = egit(egitim, np.random.default_rng(TOHUM))
        for i in hedef:
            s = setler[i]
            if s["kisi"] != kisi:
                continue
            v = s["veri"]
            fps = float(v["fps"])
            en_boy = float(v["width"]) / float(v["height"])
            a = say_a(diz_acisi(v))
            c_diz = say(*eklem_acisi(v["keypoints"], v["scores"], "KNEE", en_boy), fps, *DIZ_ESIK)
            c_oran = say(*derinlik(v), fps, *ORAN_ESIK)
            b_ham = tahmin(model, ort, std, s)
            satirlar.append({"dosya": s["dosya"], "kisi": kisi, "egzersiz": s["egzersiz"], "gercek": s["gercek"],
                             "A_sabit_aci": a, "B_gru": int(round(b_ham)), "B_gru_ham": round(b_ham, 2),
                             "C_diz": c_diz, "C_oran": c_oran})
        print(f"  {kisi:<4} bitti ({len(egitim)} eğitim seti, {time.time() - bas_zaman:.0f} sn)", flush=True)

    ek = "_sl" if sadece_sl else ""
    with open(SONUC / f"abc_karsilastirma{ek}.csv", "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(satirlar[0].keys()))
        w.writeheader()
        w.writerows(satirlar)

    n = len(satirlar)
    print(f"\n{n} squat/lunge seti, bir kişiyi dışarıda bırakma\n")
    print(f"{'Yöntem':<34} {'MAE':>5} {'Tam isabet':>11} {'Fazla':>6} {'Eksik':>6}")
    for ad, anahtar in [("A  sabit diz açısı (110/160)", "A_sabit_aci"),
                        ("B  GRU zamansal model", "B_gru"),
                        ("C  güvenilirlik + diz açısı", "C_diz"),
                        ("C+ güvenilirlik + derinlik oranı", "C_oran")]:
        h = np.array([r[anahtar] - r["gercek"] for r in satirlar])
        print(f"{ad:<34} {np.mean(np.abs(h)):>5.2f} {f'{int(np.sum(h == 0))}/{n}':>11} "
              f"{int(np.maximum(h, 0).sum()):>6} {int(np.maximum(-h, 0).sum()):>6}")
