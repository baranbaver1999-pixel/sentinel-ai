"""
SentinelAI - Backend çekirdeği (FastAPI'den bağımsız, saf Python).
Model yükleme, tahmin, SQLite kayıt ve istatistik burada.
"""
import os
import sqlite3
import time
from datetime import datetime

import joblib
import numpy as np
import pandas as pd

HERE = os.path.dirname(os.path.abspath(__file__))
MODEL_PATH = os.environ.get("MODEL_PATH", os.path.join(HERE, "best_model.joblib"))
METRICS_PATH = os.path.join(HERE, "model_comparison.csv")
DB_PATH = os.environ.get("DB_PATH", os.path.join(HERE, "sentinel.db"))

if not os.path.exists(MODEL_PATH):
    raise FileNotFoundError(
        f"Model bulunamadı: {MODEL_PATH}\n"
        "train_model.py çıktısı olan 'best_model.joblib' dosyasını backend klasörüne kopyala."
    )

BUNDLE = joblib.load(MODEL_PATH)
MODEL = BUNDLE["model"]
FEATURES = list(BUNDLE["features"])   # modelin beklediği SÜTUN SIRASI
CLASSES = list(BUNDLE["classes"])     # tahmin indeksi -> etiket
MODEL_NAME = BUNDLE.get("model_name", "Model")
MODE = BUNDLE.get("mode", "binary")


# ---------------------------------------------------------------- VERİTABANI
def _db():
    con = sqlite3.connect(DB_PATH, timeout=10)
    con.row_factory = sqlite3.Row
    return con


def init_db():
    with _db() as con:
        con.execute("""
            CREATE TABLE IF NOT EXISTS flows (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                ts REAL NOT NULL,
                device TEXT, src_ip TEXT, dst_ip TEXT,
                label TEXT NOT NULL,
                confidence REAL NOT NULL,
                is_attack INTEGER NOT NULL
            )""")
        con.execute("CREATE INDEX IF NOT EXISTS idx_attack ON flows(is_attack, id)")


init_db()


def reset():
    with _db() as con:
        con.execute("DELETE FROM flows")


# ------------------------------------------------- ETİKET -> TÜRKÇE UYARI
def describe(label: str):
    """(başlık, önem derecesi, açıklama şablonu) döndürür."""
    l = label.lower()
    if "ddos" in l or l.startswith("dos"):
        return "DDoS / DoS Saldırısı", "KRİTİK", "Aşırı trafik (flood) davranışı tespit edildi."
    if "portscan" in l or "port scan" in l:
        return "Port Taraması Algılandı", "YÜKSEK", "Ardışık port tarama aktivitesi tespit edildi."
    if "patator" in l or "brute" in l:
        return "Yetkisiz Giriş Denemesi", "KRİTİK", "Tekrarlanan başarısız oturum açma (brute-force) denemeleri tespit edildi."
    if l == "bot":
        return "Botnet Davranışı Tespit Edildi", "KRİTİK", "Cihaz botnet benzeri şüpheli bağlantılar kuruyor."
    if "sql" in l or "xss" in l or "web attack" in l:
        return "Web Saldırısı Tespit Edildi", "YÜKSEK", "Web uygulamasına yönelik saldırı örüntüsü tespit edildi."
    if "infiltration" in l or "heartbleed" in l:
        return "Sızma Girişimi Tespit Edildi", "KRİTİK", "Ağa sızma girişimi örüntüsü tespit edildi."
    return "Şüpheli Trafik (Anomali)", "YÜKSEK", "Normal profilden sapan şüpheli ağ trafiği tespit edildi."


# --------------------------------------------------------------------- TAHMİN
def predict_flow(features: dict, device=None, src_ip=None, dst_ip=None):
    missing = [f for f in FEATURES if f not in features]
    if missing:
        raise ValueError(f"Eksik özellikler: {missing}")

    row = np.array([float(features[f]) for f in FEATURES], dtype=np.float64)
    row = np.nan_to_num(row, nan=0.0, posinf=0.0, neginf=0.0)
    X = pd.DataFrame([row], columns=FEATURES)

    proba = MODEL.predict_proba(X)[0]
    idx = int(np.argmax(proba))
    label = str(CLASSES[idx])
    conf = float(proba[idx])
    is_attack = label.upper() != "BENIGN"

    with _db() as con:
        cur = con.execute(
            "INSERT INTO flows (ts, device, src_ip, dst_ip, label, confidence, is_attack) "
            "VALUES (?,?,?,?,?,?,?)",
            (time.time(), device or "Bilinmeyen Cihaz", src_ip or "-", dst_ip or "-",
             label, conf, int(is_attack)))
        flow_id = cur.lastrowid
    return {"id": flow_id, "label": label, "confidence": conf, "is_attack": is_attack}


# ----------------------------------------------------------- UYGULAMA İÇİN VERİ
def get_events(limit=50):
    with _db() as con:
        rows = con.execute(
            "SELECT * FROM flows WHERE is_attack=1 ORDER BY id DESC LIMIT ?", (limit,)).fetchall()
    out = []
    for r in rows:
        title, severity, desc = describe(r["label"])
        out.append({
            "id": r["id"],
            "title": title,
            "device": r["device"],
            "time": datetime.fromtimestamp(r["ts"]).strftime("%H:%M:%S"),
            "severity": severity,
            "description": f"{desc} (AI güveni: %{r['confidence'] * 100:.0f})",
            "sourceIp": r["src_ip"],
            "attackType": r["label"],
            "confidence": round(r["confidence"], 4),
        })
    return out


def get_device_status(window=30):
    """Son `window` saniyedeki saldırı sayısına göre cihaz durumu."""
    since = time.time() - window
    with _db() as con:
        devs = [r[0] for r in con.execute("SELECT DISTINCT device FROM flows").fetchall()]
        rows = con.execute(
            "SELECT device, COUNT(*) AS c FROM flows WHERE is_attack=1 AND ts > ? GROUP BY device",
            (since,)).fetchall()
    cnt = {r["device"]: r["c"] for r in rows}
    out = {}
    for d in devs:
        c = cnt.get(d, 0)
        out[d] = "Tehlikeli" if c >= 3 else ("Uyarı" if c >= 1 else "Güvenli")
    return out


def _model_metrics():
    try:
        df = pd.read_csv(METRICS_PATH, index_col=0)
        if MODEL_NAME in df.index:
            r = df.loc[MODEL_NAME]
            return float(r["accuracy"]) * 100, float(r["f1_macro"]) * 100
    except Exception:
        pass
    return None, None


def get_stats():
    with _db() as con:
        total = con.execute("SELECT COUNT(*) FROM flows").fetchone()[0]
        attacks = con.execute("SELECT COUNT(*) FROM flows WHERE is_attack=1").fetchone()[0]
        recent = con.execute(
            "SELECT COUNT(*) FROM flows WHERE is_attack=1 AND ts > ?", (time.time() - 60,)
        ).fetchone()[0]
    acc, f1 = _model_metrics()
    status = "TEHLİKE" if recent >= 5 else ("UYARI" if recent >= 1 else "GÜVENLİ")
    return {
        "status": status,
        "total_flows": total,
        "attack_flows": attacks,
        "recent_attacks_60s": recent,
        "anomaly_rate": round(attacks / total * 100, 2) if total else 0.0,
        "model_name": MODEL_NAME,
        "mode": MODE,
        "accuracy": round(acc, 2) if acc is not None else None,
        "f1_macro": round(f1, 2) if f1 is not None else None,
        "feature_count": len(FEATURES),
    }
