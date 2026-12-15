# ML Modeli: Saldırı Tespiti Eğitimi

CIC-IDS2017 akış (flow) verileriyle **Random Forest** ve **XGBoost** modellerini eğitir, karşılaştırır ve en iyi modeli `best_model.joblib` olarak kaydeder. Kaydedilen dosya model, özellik sırası, sınıf etiketleri ve mod bilgisini birlikte içerir; backend bu dosyayı doğrudan yükler.

## Dosyalar

| Dosya / Klasör | Açıklama |
|---|---|
| `train_model.py` | Veri yükleme, temizleme (inf/NaN), dengeleme, eğitim, değerlendirme, grafik üretimi |
| `test_model.py` | Kaydedilmiş modeli ayrı bir test kümesinde değerlendirir |
| `outputs_binary/` | Normal / Saldırı modelinin çıktıları |
| `outputs_multi/` | Saldırı türü (çok sınıflı) modelinin çıktıları (backend'de kullanılan model) |
| `test_results/` | Test scriptinin karışıklık matrisi |

## Kurulum

```bash
pip install -r requirements.txt
```

## Kullanım

```bash
# Veri indirmeden pipeline'ı sentetik veriyle dene
python train_model.py --demo

# İkili sınıflandırma (Normal / Saldırı)
python train_model.py --data ./MachineLearningCVE --mode binary --max-rows 500000

# Çok sınıflı (DDoS, PortScan, ...)
python train_model.py --data ./MachineLearningCVE --mode multi --max-rows 500000

# Sadece Scapy ile kolay hesaplanabilen 17 temel özellik
python train_model.py --data ./MachineLearningCVE --simple

# XGBoost hiperparametre araması
python train_model.py --data ./MachineLearningCVE --tune

# Kaydedilen modeli test et
python test_model.py --model outputs/best_model.joblib --data ./MachineLearningCVE --mode multi
```

Çıktılar `outputs/` klasörüne yazılır. Veri seti için ana [README](../README.md#veri-seti) dosyasına bakın.

## Sonuçlar

| Görev | Model | Doğruluk | Precision (macro) | Recall (macro) | F1 (macro) | Eğitim süresi |
|---|---|---|---|---|---|---|
| İkili | Random Forest | 0.9956 | 0.9912 | 0.9943 | 0.9927 | 10.4 sn |
| İkili | XGBoost | **0.9971** | 0.9960 | 0.9941 | **0.9951** | 3.6 sn |
| Çok sınıflı | Random Forest | 0.9923 | 0.7356 | 0.8312 | 0.7601 | 6.5 sn |
| Çok sınıflı | XGBoost | **0.9971** | 0.8413 | 0.7518 | **0.7690** | 41.4 sn |

En etkili özellikler (XGBoost, çok sınıflı): `Bwd Packet Length Mean`, `Average Packet Size`, `Total Length of Bwd Packets`, `Packet Length Mean`, `Total Length of Fwd Packets`.

### Grafikler

| İkili | Çok sınıflı |
|---|---|
| ![](outputs_binary/confusion_matrix_XGBoost.png) | ![](outputs_multi/confusion_matrix_XGBoost.png) |
| ![](outputs_binary/feature_importance_XGBoost.png) | ![](outputs_multi/feature_importance_XGBoost.png) |
