# Android Uygulaması

Kotlin ve Jetpack Compose (Material 3) ile yazılmış SentinelAI mobil arayüzü. Backend'i her saniye sorgulayarak ağın güvenlik durumunu, saldırı uyarılarını ve cihaz durumlarını canlı gösterir. Backend'e ulaşılamazsa örnek verilerle çalışmaya devam eder.

## Ekranlar

- **Dashboard:** Genel durum (Güvenli / Uyarı / Tehlike), akış sayıları, anomali oranı, ağ grafiği
- **Cihazlar:** Ağdaki IoT cihazları ve her birinin risk durumu
- **Uyarılar:** Tespit edilen saldırılar, önem derecesi ve AI güven skoru
- **Analiz:** Model doğruluğu, karışıklık matrisi, performans radarı, cihaz risk skorları ve AI önerileri
- **Ayarlar**

## Kurulum

1. Bu klasörü **Android Studio** ile açın (Gradle senkronizasyonu otomatik yapılır).
2. Backend adresini `app/src/main/java/com/cengizsutcu/sentinelai/network/SentinelApi.kt` içinde ayarlayın:
   - Emülatör: `http://10.0.2.2:8000` (varsayılan)
   - Gerçek telefon: `http://<bilgisayarın-IP'si>:8000`
3. Backend'i çalıştırın (bkz. [`../backend`](../backend/)) ve uygulamayı başlatın.

## Gereksinimler

- Android Studio (güncel sürüm), JDK 17+
- minSdk 24, targetSdk 36
