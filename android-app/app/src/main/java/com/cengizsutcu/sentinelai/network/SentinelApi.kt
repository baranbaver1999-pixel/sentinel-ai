package com.cengizsutcu.sentinelai.network

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Backend'den gelen saldırı/olay kaydı
data class ApiEvent(
    val id: Int,
    val title: String,
    val device: String,
    val time: String,
    val severity: String,     // "KRİTİK", "YÜKSEK", "ORTA"
    val description: String,
    val sourceIp: String,
    val attackType: String
)

// Backend'den gelen genel istatistikler
data class ApiStats(
    val status: String,       // "GÜVENLİ", "UYARI", "TEHLİKE"
    val totalFlows: Int,
    val attackFlows: Int,
    val anomalyRate: Double,
    val accuracy: Double?,    // model_comparison.csv yoksa null
    val featureCount: Int
)

object SentinelApi {
    // !!! BURAYI KENDİ DURUMUNA GÖRE DEĞİŞTİR !!!
    //  - Android Studio EMÜLATÖR kullanıyorsan:  "http://10.0.2.2:8000"  (10.0.2.2 = bilgisayarın kendisi)
    //  - GERÇEK TELEFON kullanıyorsan:           "http://<bilgisayarın-IP'si>:8000"  (örn. http://192.168.1.25:8000)
    const val BASE_URL = "http://10.0.2.2:8000"

    // Ekranların backend'i kaç ms'de bir yenileyeceği (1000 = 1 saniye)
    const val POLL_MS = 1000L

    // Son gelen veriler: sekme değiştirince ekran boş/sahte veriyle açılmasın diye saklanır
    @Volatile var lastEvents: List<ApiEvent>? = null
    @Volatile var lastStats: ApiStats? = null

    // Basit HTTP GET. Bağlanamazsa null döner (uygulama sahte verilerle çalışmaya devam eder).
    private fun get(path: String): String? {
        return try {
            val conn = URL(BASE_URL + path).openConnection() as HttpURLConnection
            conn.connectTimeout = 3000
            conn.readTimeout = 3000
            conn.requestMethod = "GET"
            if (conn.responseCode == 200) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // NOT: Bu fonksiyonlar ağ işlemi yapar; arka plan thread'inde (Dispatchers.IO) çağrılmalı.
    fun fetchEvents(limit: Int = 50): List<ApiEvent>? {
        val body = get("/events?limit=$limit") ?: return null
        return try {
            val arr = JSONArray(body)
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ApiEvent(
                    id = o.getInt("id"),
                    title = o.getString("title"),
                    device = o.getString("device"),
                    time = o.getString("time"),
                    severity = o.getString("severity"),
                    description = o.getString("description"),
                    sourceIp = o.getString("sourceIp"),
                    attackType = o.getString("attackType")
                )
            }
            if (limit >= 50) lastEvents = list
            list
        } catch (e: Exception) {
            null
        }
    }

    // Cihaz adı -> "Güvenli" / "Uyarı" / "Tehlikeli"
    fun fetchDeviceStatus(): Map<String, String>? {
        val body = get("/devices") ?: return null
        return try {
            val o = JSONObject(body)
            val map = mutableMapOf<String, String>()
            val keys = o.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = o.getString(k)
            }
            map
        } catch (e: Exception) {
            null
        }
    }

    fun fetchStats(): ApiStats? {
        val body = get("/stats") ?: return null
        return try {
            val o = JSONObject(body)
            val st = ApiStats(
                status = o.getString("status"),
                totalFlows = o.getInt("total_flows"),
                attackFlows = o.getInt("attack_flows"),
                anomalyRate = o.getDouble("anomaly_rate"),
                accuracy = if (o.isNull("accuracy")) null else o.getDouble("accuracy"),
                featureCount = o.getInt("feature_count")
            )
            lastStats = st
            st
        } catch (e: Exception) {
            null
        }
    }
}
