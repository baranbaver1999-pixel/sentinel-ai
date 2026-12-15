# 🛡️ SentinelAI: Yapay Zekâ Destekli Ağ Anomali ve Saldırı Tespiti

SentinelAI, ev ve küçük ofis ağlarındaki (akıllı TV, IP kamera, modem, akıllı kilit gibi IoT cihazları) şüpheli trafiği **makine öğrenmesi** ile gerçek zamanlı tespit eden ve sonuçları bir **Android uygulamasında** gösteren uçtan uca bir siber güvenlik projesidir.

Model, **CIC-IDS2017** veri setinde eğitilmiş **Random Forest** ve **XGBoost** sınıflandırıcılarına dayanır. Hem "normal / saldırı" ayrımını hem de saldırı türünü (DDoS, PortScan, Brute-Force, Botnet, Web saldırıları, Sızma) tahmin edebilir.

## Mimari

```
┌──────────────────┐   akış özellikleri   ┌───────────────────────┐   JSON (REST)   ┌──────────────────────┐
│  Trafik kaynağı  │ ───────────────────▶ │   Backend (FastAPI)   │ ◀────────────── │  Android Uygulaması  │
│  (simulator.py)  │      POST /predict   │  model + SQLite kayıt │  /stats /events │  (Kotlin + Compose)  │
└──────────────────┘                      └───────────────────────┘    /devices     └──────────────────────┘
                                                     ▲
                                                     │ best_model.joblib
                                          ┌───────────────────────┐
                                          │  ML Eğitimi (ml-model) │
                                          │  RandomForest/XGBoost  │
                                          └───────────────────────┘
```

## Klasörler

| Klasör | İçerik |
|---|---|
| [`ml-model/`](ml-model/) | Veri temizleme, model eğitimi, karşılaştırma ve test scriptleri, sonuç grafikleri |
| [`backend/`](backend/) | FastAPI sunucusu, tahmin servisi, SQLite olay kaydı ve trafik simülatörü |
| [`android-app/`](android-app/) | Gösterge paneli, cihazlar, uyarılar ve analiz ekranlarına sahip Android uygulaması |
| [`docs/`](docs/) | Literatür taraması ve proje çalışma planı (PDF) |

## Sonuçlar (CIC-IDS2017)

| Görev | Model | Doğruluk | F1 (macro) | F1 (weighted) |
|---|---|---|---|---|
| İkili (Normal / Saldırı) | Random Forest | %99,56 | %99,27 | %99,57 |
| İkili (Normal / Saldırı) | **XGBoost** | **%99,71** | **%99,51** | **%99,71** |
| Çok sınıflı (saldırı türü) | Random Forest | %99,23 | %76,01 | %99,40 |
| Çok sınıflı (saldırı türü) | **XGBoost** | **%99,71** | **%76,90** | **%99,67** |

Çok sınıflı görevde macro F1'in düşük olması, veri setindeki çok az örneğe sahip saldırı sınıflarından (ör. Heartbleed, Infiltration) kaynaklanır. Ayrıntılar için [`ml-model/`](ml-model/) klasörüne bakın.

<p align="center">
  <img src="ml-model/outputs_multi/confusion_matrix_XGBoost.png" width="48%" />
  <img src="ml-model/outputs_multi/feature_importance_XGBoost.png" width="48%" />
</p>

## Hızlı Başlangıç

```bash
# 1) Backend'i başlat
cd backend
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000      # Swagger: http://127.0.0.1:8000/docs

# 2) Başka bir terminalde trafik simülatörünü çalıştır (veri seti gerekli, aşağıya bakın)
python simulator.py --data ../ml-model/MachineLearningCVE

# 3) android-app klasörünü Android Studio ile aç ve emülatörde çalıştır
```

Windows'ta `backend/baslat.bat` dosyasına çift tıklayarak backend ve simülatörü birlikte başlatabilirsiniz.

## Veri Seti

Veri seti boyutu nedeniyle (~850 MB) repoya eklenmemiştir. **CIC-IDS2017** "MachineLearningCSV" dosyalarını [Canadian Institute for Cybersecurity](https://www.unb.ca/cic/datasets/ids-2017.html) sayfasından indirip `ml-model/MachineLearningCVE/` klasörüne koyun.

## Kullanılan Teknolojiler

- **Makine öğrenmesi:** Python, scikit-learn, XGBoost, pandas, NumPy, matplotlib, seaborn
- **Backend:** FastAPI, Uvicorn, SQLite, joblib
- **Mobil:** Kotlin, Jetpack Compose, Material 3

## Geliştirici

**Baran Alkan**: [@baranbaver1999-pixel](https://github.com/baranbaver1999-pixel)
