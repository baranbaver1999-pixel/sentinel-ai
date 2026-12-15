"""
Kaydedilmiş modeli (best_model.joblib) EĞİTİMDE GÖRMEDİĞİ test verisi üzerinde tekrar değerlendirir.
train_model.py ile AYNI klasörde durmalı. Eğitimde kullandığın seçeneklerin AYNISINI ver
(--simple, --mode, --max-rows), yoksa test seti eğitimdekiyle aynı olmaz.

Örnek (saldırı türü modeli için):
    python test_model.py --model outputs_multi\\best_model.joblib --data MachineLearningCVE --simple --mode multi
Örnek (normal/saldırı modeli için):
    python test_model.py --model outputs_binary\\best_model.joblib --data MachineLearningCVE --simple --mode binary
"""
import argparse
import os

import joblib
import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
from sklearn.metrics import (accuracy_score, classification_report,
                             confusion_matrix, f1_score)
from sklearn.model_selection import train_test_split

import train_model as tm  # aynı temizleme / veri yükleme fonksiyonlarını kullanır

ap = argparse.ArgumentParser()
ap.add_argument("--model", default="outputs/best_model.joblib")
ap.add_argument("--data")
ap.add_argument("--demo", action="store_true")
ap.add_argument("--label-col", default="Label")
ap.add_argument("--mode", choices=["binary", "multi"], default="binary")
ap.add_argument("--simple", action="store_true")
ap.add_argument("--max-rows", type=int, default=500000)
ap.add_argument("--seed", type=int, default=42)
args = ap.parse_args()

bundle = joblib.load(args.model)
model, le, features = bundle["model"], bundle["label_encoder"], bundle["features"]
print(f"Model: {bundle['model_name']} | mod: {bundle['mode']} | özellik sayısı: {len(features)}")
if bundle["mode"] != args.mode:
    print(f"UYARI: modelin modu '{bundle['mode']}' ama --mode {args.mode} verdin. "
          f"--mode {bundle['mode']} kullan.")

df = tm.make_demo_data() if args.demo else tm.load_data(args.data)
X, y_raw = tm.clean(df, args.label_col, args.mode, args.simple, args.max_rows, args.seed)
X = X[features]                      # modelin beklediği sütun sırası
y = le.transform(y_raw)

# Eğitimdekiyle AYNI bölme (aynı seed) -> modelin hiç görmediği %20'lik test seti
_, X_te, _, y_te = train_test_split(X, y, test_size=0.2, stratify=y, random_state=args.seed)
print(f"Test seti: {len(X_te)} akış\n")

pred = model.predict(X_te)
acc = accuracy_score(y_te, pred)
f1m = f1_score(y_te, pred, average="macro", zero_division=0)
print(f"DOĞRULUK (accuracy): %{acc * 100:.2f}")
print(f"MACRO F1           : %{f1m * 100:.2f}\n")

labels = np.unique(np.concatenate([y_te, pred]))
names = [le.classes_[i] for i in labels]
print(classification_report(y_te, pred, labels=labels, target_names=names,
                            zero_division=0, digits=4))

# Hangi türler karışıyor?
cm = confusion_matrix(y_te, pred, labels=labels)
os.makedirs("test_results", exist_ok=True)
fig, ax = plt.subplots(figsize=(1.0 * len(names) + 4, 0.9 * len(names) + 3))
im = ax.imshow(cm, cmap="Blues")
ax.set_xticks(range(len(names)), names, rotation=45, ha="right")
ax.set_yticks(range(len(names)), names)
ax.set_xlabel("Tahmin"); ax.set_ylabel("Gerçek"); ax.set_title("Test Confusion Matrix")
for i in range(cm.shape[0]):
    for j in range(cm.shape[1]):
        ax.text(j, i, cm[i, j], ha="center", va="center",
                color="white" if cm[i, j] > cm.max() / 2 else "black", fontsize=8)
fig.colorbar(im); fig.tight_layout()
fig.savefig("test_results/test_confusion_matrix.png", dpi=150)
print("Kaydedildi: test_results/test_confusion_matrix.png")
