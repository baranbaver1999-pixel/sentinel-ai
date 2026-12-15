"""
SentinelAI - Trafik simülatörü (demo / saldırı testi için).
Gerçek paket yakalama yerine, CICIDS2017 akış satırlarını backend'e gerçek zamanlı gönderir.
Bu, planındaki "saldırı simülasyonu" adımına da denk gelir.

Kullanım:
    python simulator.py --data C:\\...\\MachineLearningCVE         # gerçek veri
    python simulator.py --demo                                    # train_model.py --demo ile eğitilen model için
Ek seçenekler:  --url http://127.0.0.1:8000  --interval 0.7  --attack-ratio 0.15
"""
import argparse
import glob
import os
import random
import time

import numpy as np
import pandas as pd
import requests

DEVICES = [
    ("Akıllı TV", "192.168.1.21"),
    ("IP Kamera 1", "192.168.1.31"),
    ("Modem/Router", "192.168.1.1"),
    ("Akıllı Kapı Kilidi", "192.168.1.41"),
    ("Akıllı Hoparlör", "192.168.1.51"),
]


def make_demo_data(n=30000, seed=42):
    from sklearn.datasets import make_classification
    X, y = make_classification(n_samples=n, n_features=20, n_informative=10,
                               n_classes=3, n_clusters_per_class=2,
                               weights=[0.7, 0.2, 0.1], class_sep=1.2, random_state=seed)
    df = pd.DataFrame(X, columns=[f"feat_{i}" for i in range(20)])
    df["Label"] = pd.Series(y).map({0: "BENIGN", 1: "DDoS", 2: "PortScan"})
    return df


def load_csvs(path, features, label_col="Label", per_file=20000):
    files = sorted(glob.glob(os.path.join(path, "*.csv"))) if os.path.isdir(path) else [path]
    frames = []
    for f in files:
        print("okunuyor:", os.path.basename(f))
        d = pd.read_csv(f, low_memory=False, encoding="latin-1")
        d.columns = d.columns.str.strip()
        miss = [c for c in features if c not in d.columns]
        if miss:
            raise SystemExit(f"CSV'de eksik sütunlar: {miss}")
        d = d[features + [label_col]]
        d = d.replace([np.inf, -np.inf], np.nan).dropna()
        frames.append(d.sample(min(len(d), per_file), random_state=1))
    return pd.concat(frames, ignore_index=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--data")
    ap.add_argument("--demo", action="store_true")
    ap.add_argument("--url", default="http://127.0.0.1:8000")
    ap.add_argument("--interval", type=float, default=0.7)
    ap.add_argument("--attack-ratio", type=float, default=0.15)
    ap.add_argument("--label-col", default="Label")
    args = ap.parse_args()

    features = requests.get(f"{args.url}/features", timeout=10).json()["features"]
    print(f"Backend'in beklediği özellik sayısı: {len(features)}")

    if args.demo:
        df = make_demo_data()
    elif args.data:
        df = load_csvs(args.data, features, args.label_col)
    else:
        raise SystemExit("--data veya --demo ver")

    df[args.label_col] = (df[args.label_col].astype(str)
                          .str.replace(r"[^\x20-\x7E]", "-", regex=True).str.strip())
    benign = df[df[args.label_col].str.upper() == "BENIGN"]
    attack = df[df[args.label_col].str.upper() != "BENIGN"]
    print(f"Havuz: {len(benign)} normal, {len(attack)} saldırı satırı. Ctrl+C ile durdur.\n")

    burst_left, victim = 0, random.choice(DEVICES)
    while True:
        if burst_left > 0:
            is_att = True
            burst_left -= 1
        elif random.random() < args.attack_ratio:
            is_att = True
            burst_left = random.randint(0, 6)
            victim = random.choice(DEVICES)
        else:
            is_att = False

        row = (attack if is_att else benign).sample(1).iloc[0]
        dev = victim if is_att else random.choice(DEVICES)
        payload = {
            "features": {c: float(row[c]) for c in features},
            "device": dev[0],
            "src_ip": f"185.220.101.{random.randint(2, 250)}" if is_att else dev[1],
            "dst_ip": dev[1] if is_att else "8.8.8.8",
        }
        try:
            r = requests.post(f"{args.url}/predict", json=payload, timeout=10).json()
            ok = (r["is_attack"] == is_att)
            print(f"{'SALDIRI' if is_att else 'normal '} | gerçek={row[args.label_col]:<12} "
                  f"tahmin={r['label']:<10} güven={r['confidence']:.2f} | {dev[0]} {'✓' if ok else '✗'}")
        except Exception as e:
            print("Hata:", e)
        time.sleep(args.interval)


if __name__ == "__main__":
    main()
