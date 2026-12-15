"""
AI Destekli Siber Güvenlik Anomali Tespiti - Model Eğitim Scripti
Random Forest + XGBoost, CICIDS2017 (veya benzeri etiketli CSV) ile çalışır.

Kurulum:
    pip install pandas numpy scikit-learn xgboost matplotlib seaborn joblib

Kullanım:
    # 0) Önce pipeline'ı sentetik veriyle dene (veri indirmeden):
    python train_model.py --demo

    # 1) Gerçek veri (CICIDS2017 CSV klasörü veya tek CSV), Normal vs Saldırı:
    python train_model.py --data ./MachineLearningCVE --mode binary --max-rows 500000

    # 2) Saldırı türlerini ayırt eden model (DDoS, PortScan, ...):
    python train_model.py --data ./MachineLearningCVE --mode multi --max-rows 500000

    # 3) Sadece Scapy ile hesaplanabilecek basit özellikler (backend entegrasyonu için ÖNERİLİR):
    python train_model.py --data ./MachineLearningCVE --simple

    # 4) XGBoost hiperparametre aramasını da çalıştır:
    python train_model.py --data ./MachineLearningCVE --tune
"""
import argparse
import glob
import json
import os
import time

import joblib
import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import (accuracy_score, classification_report,
                             confusion_matrix, f1_score, precision_score,
                             recall_score)
from sklearn.model_selection import (RandomizedSearchCV, StratifiedKFold,
                                     train_test_split)
from sklearn.preprocessing import LabelEncoder
from xgboost import XGBClassifier

# Scapy ile akış (flow) bazında kolayca hesaplanabilen özellikler.
# CICIDS2017 sütun adlarıdır (baştaki boşluklar temizlendikten sonra).
SIMPLE_FEATURES = [
    "Destination Port", "Flow Duration",
    "Total Fwd Packets", "Total Backward Packets",
    "Total Length of Fwd Packets", "Total Length of Bwd Packets",
    "Fwd Packet Length Mean", "Bwd Packet Length Mean",
    "Packet Length Mean", "Average Packet Size",
    "Flow Bytes/s", "Flow Packets/s",
    "SYN Flag Count", "ACK Flag Count", "FIN Flag Count",
    "RST Flag Count", "PSH Flag Count",
]

OUT_DIR = "outputs"
os.makedirs(OUT_DIR, exist_ok=True)


# ----------------------------------------------------------------- VERİ
def make_demo_data(n=30000, seed=42):
    from sklearn.datasets import make_classification
    X, y = make_classification(n_samples=n, n_features=20, n_informative=10,
                               n_classes=3, n_clusters_per_class=2,
                               weights=[0.7, 0.2, 0.1], class_sep=1.2,
                               random_state=seed)
    df = pd.DataFrame(X, columns=[f"feat_{i}" for i in range(20)])
    df["Label"] = pd.Series(y).map({0: "BENIGN", 1: "DDoS", 2: "PortScan"})
    return df


def load_data(path):
    files = sorted(glob.glob(os.path.join(path, "*.csv"))) if os.path.isdir(path) else [path]
    if not files:
        raise FileNotFoundError(f"CSV bulunamadı: {path}")
    frames = []
    for f in files:
        print(f"  okunuyor: {os.path.basename(f)}")
        d = pd.read_csv(f, low_memory=False, encoding="latin-1")
        d.columns = d.columns.str.strip()
        frames.append(d)
    return pd.concat(frames, ignore_index=True)


def clean(df, label_col, mode, simple, max_rows, seed=42):
    print(f"Ham veri: {df.shape}")
    df.columns = df.columns.str.strip()
    if label_col not in df.columns:
        raise KeyError(f"'{label_col}' sütunu yok. Sütunlar: {list(df.columns)[-5:]} ...")

    # Etiket temizliği (Web Attack etiketlerindeki bozuk karakterler vb.)
    df[label_col] = (df[label_col].astype(str)
                     .str.replace(r"[^\x20-\x7E]", "-", regex=True).str.strip())

    # Sadece sayısal özellikleri tut
    y = df[label_col]
    X = df.drop(columns=[label_col]).select_dtypes(include=[np.number])
    if simple:
        keep = [c for c in SIMPLE_FEATURES if c in X.columns]
        if not keep:
            raise KeyError("SIMPLE_FEATURES sütunları bulunamadı, sütun adlarını kontrol et.")
        X = X[keep]

    X = X.replace([np.inf, -np.inf], np.nan)
    mask = X.notna().all(axis=1)
    X, y = X[mask], y[mask]

    # Tekrar eden satırları at (sızıntıyı azaltır)
    data = pd.concat([X, y], axis=1).drop_duplicates()
    X, y = data.drop(columns=[label_col]), data[label_col]

    if mode == "binary":
        y = y.apply(lambda v: "BENIGN" if v.upper() == "BENIGN" else "ATTACK")

    # Çok az örneği olan sınıfları at (stratify hatası olmasın)
    vc = y.value_counts()
    ok = vc[vc >= 20].index
    X, y = X[y.isin(ok)], y[y.isin(ok)]

    # Hız için örnekleme
    if max_rows and len(X) > max_rows:
        idx = X.sample(n=max_rows, random_state=seed).index
        X, y = X.loc[idx], y.loc[idx]

    print(f"Temiz veri: {X.shape}")
    print("Sınıf dağılımı:\n", y.value_counts(), "\n")
    return X.astype(np.float32), y


# ------------------------------------------------------------- DEĞERLENDİR
def evaluate(name, model, X_te, y_te, classes):
    t0 = time.time()
    pred = model.predict(X_te)
    ms_per_sample = (time.time() - t0) / len(X_te) * 1000
    res = {
        "model": name,
        "accuracy": accuracy_score(y_te, pred),
        "precision_macro": precision_score(y_te, pred, average="macro", zero_division=0),
        "recall_macro": recall_score(y_te, pred, average="macro", zero_division=0),
        "f1_macro": f1_score(y_te, pred, average="macro", zero_division=0),
        "f1_weighted": f1_score(y_te, pred, average="weighted", zero_division=0),
        "ms_per_sample": ms_per_sample,
    }
    print(f"\n===== {name} =====")
    print(classification_report(y_te, pred, target_names=classes, zero_division=0, digits=4))

    cm = confusion_matrix(y_te, pred)
    fig, ax = plt.subplots(figsize=(1.2 * len(classes) + 4, 1.0 * len(classes) + 3))
    im = ax.imshow(cm, cmap="Blues")
    ax.set_xticks(range(len(classes)), classes, rotation=45, ha="right")
    ax.set_yticks(range(len(classes)), classes)
    ax.set_xlabel("Tahmin"); ax.set_ylabel("Gerçek"); ax.set_title(f"Confusion Matrix - {name}")
    for i in range(cm.shape[0]):
        for j in range(cm.shape[1]):
            ax.text(j, i, cm[i, j], ha="center", va="center",
                    color="white" if cm[i, j] > cm.max() / 2 else "black")
    fig.colorbar(im); fig.tight_layout()
    fig.savefig(f"{OUT_DIR}/confusion_matrix_{name}.png", dpi=150); plt.close(fig)
    return res


def plot_importance(model, features, name, top=20):
    imp = pd.Series(model.feature_importances_, index=features).sort_values().tail(top)
    fig, ax = plt.subplots(figsize=(8, 0.35 * len(imp) + 2))
    imp.plot.barh(ax=ax); ax.set_title(f"Özellik Önemi - {name}")
    fig.tight_layout(); fig.savefig(f"{OUT_DIR}/feature_importance_{name}.png", dpi=150)
    plt.close(fig)
    imp.sort_values(ascending=False).to_csv(f"{OUT_DIR}/feature_importance_{name}.csv")


# -------------------------------------------------------------------- MAIN
def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--data", help="CSV dosyası veya CSV klasörü")
    ap.add_argument("--demo", action="store_true", help="Sentetik veriyle pipeline testi")
    ap.add_argument("--label-col", default="Label")
    ap.add_argument("--mode", choices=["binary", "multi"], default="binary")
    ap.add_argument("--simple", action="store_true", help="Sadece basit/kolay hesaplanan özellikler")
    ap.add_argument("--max-rows", type=int, default=500000)
    ap.add_argument("--tune", action="store_true", help="XGBoost RandomizedSearchCV")
    ap.add_argument("--seed", type=int, default=42)
    args = ap.parse_args()

    if args.demo:
        df = make_demo_data()
    elif args.data:
        print("Veri yükleniyor...")
        df = load_data(args.data)
    else:
        ap.error("--data veya --demo ver")

    X, y_raw = clean(df, args.label_col, args.mode, args.simple, args.max_rows, args.seed)

    le = LabelEncoder()
    y = le.fit_transform(y_raw)
    classes = list(le.classes_)

    X_tr, X_te, y_tr, y_te = train_test_split(
        X, y, test_size=0.2, stratify=y, random_state=args.seed)
    print(f"Eğitim: {X_tr.shape}  Test: {X_te.shape}")

    results, models = [], {}

    # 1) Random Forest
    print("\nRandom Forest eğitiliyor...")
    t0 = time.time()
    rf = RandomForestClassifier(n_estimators=150, max_depth=None, n_jobs=-1,
                                class_weight="balanced", random_state=args.seed)
    rf.fit(X_tr, y_tr)
    r = evaluate("RandomForest", rf, X_te, y_te, classes)
    r["train_sec"] = time.time() - t0
    results.append(r); models["RandomForest"] = rf
    plot_importance(rf, X.columns, "RandomForest")

    # 2) XGBoost
    print("\nXGBoost eğitiliyor...")
    t0 = time.time()
    xgb_params = dict(n_estimators=300, max_depth=8, learning_rate=0.1,
                      subsample=0.8, colsample_bytree=0.8,
                      tree_method="hist", n_jobs=-1, random_state=args.seed)
    if args.tune:
        print("Hiperparametre araması (alt örneklem üzerinde)...")
        n_sub = min(100000, len(X_tr))
        sub = np.random.RandomState(args.seed).choice(len(X_tr), n_sub, replace=False)
        grid = {
            "n_estimators": [100, 200, 300, 500],
            "max_depth": [4, 6, 8, 10],
            "learning_rate": [0.03, 0.05, 0.1, 0.2],
            "subsample": [0.7, 0.8, 1.0],
            "colsample_bytree": [0.6, 0.8, 1.0],
        }
        search = RandomizedSearchCV(
            XGBClassifier(tree_method="hist", n_jobs=-1, random_state=args.seed),
            grid, n_iter=10, scoring="f1_macro",
            cv=StratifiedKFold(3, shuffle=True, random_state=args.seed),
            random_state=args.seed, verbose=1)
        search.fit(X_tr.iloc[sub], y_tr[sub])
        print("En iyi parametreler:", search.best_params_)
        xgb_params.update(search.best_params_)
        with open(f"{OUT_DIR}/xgb_best_params.json", "w") as f:
            json.dump({k: (v.item() if hasattr(v, "item") else v)
                       for k, v in search.best_params_.items()}, f, indent=2)

    xgb = XGBClassifier(**xgb_params)
    xgb.fit(X_tr, y_tr)
    r = evaluate("XGBoost", xgb, X_te, y_te, classes)
    r["train_sec"] = time.time() - t0
    results.append(r); models["XGBoost"] = xgb
    plot_importance(xgb, X.columns, "XGBoost")

    # Karşılaştırma tablosu (rapor/tez için)
    res_df = pd.DataFrame(results).set_index("model").round(5)
    res_df.to_csv(f"{OUT_DIR}/model_comparison.csv")
    print("\n===== KARŞILAŞTIRMA =====")
    print(res_df.to_string())

    # En iyi modeli kaydet (backend bunu yükleyecek)
    best_name = res_df["f1_macro"].idxmax()
    print(f"\nEn iyi model: {best_name}")
    joblib.dump({
        "model": models[best_name],
        "model_name": best_name,
        "features": list(X.columns),        # backend aynı SIRAYLA vermeli!
        "classes": classes,                 # tahmin indeksi -> etiket
        "label_encoder": le,
        "mode": args.mode,
    }, f"{OUT_DIR}/best_model.joblib")
    print(f"Kaydedildi: {OUT_DIR}/best_model.joblib")

    # Test: kaydedilen modeli yükleyip tek akış tahmini (backend'in yapacağı şey)
    bundle = joblib.load(f"{OUT_DIR}/best_model.joblib")
    sample = X_te.iloc[[0]][bundle["features"]]
    p = bundle["model"].predict(sample)[0]
    print("Örnek tahmin:", bundle["classes"][p], "| gerçek:", classes[y_te[0]])


if __name__ == "__main__":
    main()
