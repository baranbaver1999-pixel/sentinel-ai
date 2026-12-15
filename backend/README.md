# Backend: FastAPI Tahmin Servisi

Eğitilmiş modeli yükler, gelen ağ akışlarını sınıflandırır, sonuçları SQLite'a kaydeder ve Android uygulamasına istatistik, olay ve cihaz durumu sunar.

## Dosyalar

| Dosya | Açıklama |
|---|---|
| `main.py` | FastAPI uygulaması ve uç noktalar |
| `core.py` | Model yükleme, tahmin, SQLite kayıt, Türkçe uyarı metinleri, istatistikler |
| `simulator.py` | CIC-IDS2017 satırlarını gerçek zamanlı akış gibi backend'e gönderen trafik simülatörü |
| `best_model.joblib` | Çok sınıflı XGBoost modeli (`ml-model/outputs_multi` ile aynı) |
| `model_comparison.csv` | Uygulamada gösterilen doğruluk ve F1 değerleri |
| `baslat.bat` | Windows için backend + simülatörü tek tıkla başlatır |

## Çalıştırma

```bash
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000
```

Swagger arayüzü: <http://127.0.0.1:8000/docs>

Simülatör:

```bash
python simulator.py --data ../ml-model/MachineLearningCVE      # gerçek veri
python simulator.py --demo                                     # --demo ile eğitilmiş model için
# Ek seçenekler: --url http://127.0.0.1:8000 --interval 0.7 --attack-ratio 0.15
```

Ortam değişkenleri: `MODEL_PATH` (varsayılan `best_model.joblib`), `DB_PATH` (varsayılan `sentinel.db`).

## API

| Yöntem | Yol | Açıklama |
|---|---|---|
| GET | `/health` | Servis durumu, model adı, mod, özellik sayısı |
| GET | `/features` | Modelin beklediği özellikler (sıra önemli) ve sınıflar |
| POST | `/predict` | Bir akışı sınıflandırır ve kaydeder |
| GET | `/events?limit=50` | Son saldırı olayları (Türkçe başlık, önem derecesi, güven) |
| GET | `/devices` | Son 30 sn'ye göre cihaz durumu: Güvenli / Uyarı / Tehlikeli |
| GET | `/stats` | Genel durum, akış sayıları, anomali oranı, model metrikleri |
| POST | `/reset` | Kayıtları temizler |

Örnek istek:

```json
POST /predict
{
  "features": { "Destination Port": 80, "Flow Duration": 12000, "...": 0 },
  "device": "IP Kamera 1",
  "src_ip": "192.168.1.31",
  "dst_ip": "10.0.0.5"
}
```

Örnek yanıt:

```json
{ "id": 42, "label": "DDoS", "confidence": 0.998, "is_attack": true }
```
