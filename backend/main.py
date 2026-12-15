"""
SentinelAI Backend (FastAPI)
Çalıştır:  uvicorn main:app --host 0.0.0.0 --port 8000
Swagger:   http://127.0.0.1:8000/docs
"""
from typing import Dict, Optional

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

import core

app = FastAPI(title="SentinelAI Backend")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["*"], allow_headers=["*"])


class FlowIn(BaseModel):
    features: Dict[str, float]
    device: Optional[str] = None
    src_ip: Optional[str] = None
    dst_ip: Optional[str] = None


@app.get("/health")
def health():
    return {"status": "ok", "model": core.MODEL_NAME, "mode": core.MODE,
            "feature_count": len(core.FEATURES)}


@app.get("/features")
def features():
    """Paket yakalama kodunun üretmesi gereken özellikler (SIRA önemli)."""
    return {"features": core.FEATURES, "classes": core.CLASSES}


@app.post("/predict")
def predict(flow: FlowIn):
    try:
        return core.predict_flow(flow.features, flow.device, flow.src_ip, flow.dst_ip)
    except ValueError as e:
        raise HTTPException(status_code=422, detail=str(e))


@app.get("/events")
def events(limit: int = 50):
    return core.get_events(min(max(limit, 1), 200))


@app.get("/devices")
def devices():
    return core.get_device_status()


@app.get("/stats")
def stats():
    return core.get_stats()


@app.post("/reset")
def reset():
    core.reset()
    return {"ok": True}
