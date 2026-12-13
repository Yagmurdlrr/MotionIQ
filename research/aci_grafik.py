
import csv
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

BURASI = Path(__file__).parent
KEYPOINT_KLASORU = BURASI / "keypoints"
GRAFIK_KLASORU = BURASI / "grafikler"
GRAFIK_KLASORU.mkdir(exist_ok=True)

SOL = {"kalca": 11, "diz": 13, "bilek": 15}
SAG = {"kalca": 12, "diz": 14, "bilek": 16}

UST_ESIK = 160
ALT_ESIK = 110

def aci(a, b, c, en_boy):
    ba = np.stack([(a[:, 0] - b[:, 0]) * en_boy, a[:, 1] - b[:, 1]], axis=1)
    bc = np.stack([(c[:, 0] - b[:, 0]) * en_boy, c[:, 1] - b[:, 1]], axis=1)
    cos = (ba * bc).sum(1) / (np.linalg.norm(ba, axis=1) * np.linalg.norm(bc, axis=1) + 1e-9)
    return np.degrees(np.arccos(np.clip(cos, -1, 1)))

def diz_acilari(veri):
    k, s = veri["keypoints"], veri["scores"]
    en_boy = float(veri["width"]) / float(veri["height"])
    sol = aci(k[:, SOL["kalca"]], k[:, SOL["diz"]], k[:, SOL["bilek"]], en_boy)
    sag = aci(k[:, SAG["kalca"]], k[:, SAG["diz"]], k[:, SAG["bilek"]], en_boy)
    sol_guven = s[:, [11, 13, 15]].min(1)
    sag_guven = s[:, [12, 14, 16]].min(1)
    return sol, sag, sol_guven, sag_guven

with open(BURASI / "etiketler.csv", encoding="utf-8") as f:
    etiketler = {r["dosya"]: r for r in csv.DictReader(f)}

for npz in sorted(KEYPOINT_KLASORU.glob("*.npz")):
    veri = np.load(npz)
    sol, sag, sol_g, sag_g = diz_acilari(veri)
    t = np.arange(len(sol)) / float(veri["fps"])
    etiket = etiketler.get(npz.stem + ".mov", {})

    fig, (ust, alt) = plt.subplots(2, 1, figsize=(12, 6), sharex=True,
                                   gridspec_kw={"height_ratios": [3, 1]})
    ust.plot(t, sol, label="Sol diz", lw=1.2)
    ust.plot(t, sag, label="Sağ diz", lw=1.2, alpha=0.8)
    ust.axhline(UST_ESIK, color="green", ls="--", lw=1, label=f"Üst eşik {UST_ESIK}°")
    ust.axhline(ALT_ESIK, color="red", ls="--", lw=1, label=f"Alt eşik {ALT_ESIK}°")
    ust.set_ylabel("Diz açısı (°)")
    ust.set_ylim(40, 190)
    baslik = f"{npz.stem}  —  gerçek tekrar: {etiket.get('gercek_tekrar', '?')}"
    if etiket.get("yarim_tekrar", "0") not in ("", "0"):
        baslik += f" (+{etiket['yarim_tekrar']} yarım)"
    ust.set_title(baslik)
    ust.legend(loc="lower right", fontsize=8)
    ust.grid(alpha=0.3)

    alt.plot(t, sol_g, label="Sol bacak güveni", lw=1)
    alt.plot(t, sag_g, label="Sağ bacak güveni", lw=1, alpha=0.8)
    alt.set_ylabel("Güven")
    alt.set_xlabel("Zaman (sn)")
    alt.set_ylim(0, 1.05)
    alt.legend(loc="lower right", fontsize=8)
    alt.grid(alpha=0.3)

    fig.tight_layout()
    fig.savefig(GRAFIK_KLASORU / (npz.stem + ".png"), dpi=110)
    plt.close(fig)
    print(f"✓ {npz.stem}.png")

print("Bitti! Grafikler: research/grafikler/")
