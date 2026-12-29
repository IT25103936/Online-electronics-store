import math
import re
from pathlib import Path
from typing import Any, Dict, Optional, Union

import joblib
import pandas as pd
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field, validator

bundle = joblib.load(Path(__file__).parent / "pc_price_model.joblib")
model, FEATURES = bundle["model"], bundle["features"]

# (watts, perf) per tier, matching trained model specifications
SPECS = {
    "cpu": [(65, 58), (125, 88), (253, 98)],
    "gpu": [(115, 48), (220, 78), (320, 92), (450, 100)],
    "ram": [(10, 45), (15, 80), (20, 96)],
    "storage": [(7, 65), (8, 88), (12, 99)],
    "motherboard": [(30, 62), (45, 86), (60, 98)],
    "power": [(0, 50), (0, 82), (0, 96)],
    "cooling": [(15, 55), (25, 82), (35, 98)],
}
EXTRA = {"ram": [16, 32, 64], "storage": [1, 2, 4], "power": [650, 850, 1000]}

def extract_tier_number(val: Union[int, str], max_val: int = 3) -> int:
    """Extract integer tier (1..max_val) from either int (1..3) or string ('cpu-2', 'mb-1', etc.)."""
    if isinstance(val, int):
        return max(1, min(max_val, val))
    if isinstance(val, str):
        match = re.search(r'(\d+)', val)
        if match:
            return max(1, min(max_val, int(match.group(1))))
    return 1

class BuildRequest(BaseModel):
    # Supports both integer tier (1..3/4) and string IDs like 'cpu-2', 'mb-1', 'psu-2'
    cpu: Union[int, str] = 2
    gpu: Union[int, str] = 2
    ram: Union[int, str] = 2
    storage: Union[int, str] = 2
    motherboard: Union[int, str] = 1
    power: Union[int, str] = 2
    cooling: Union[int, str] = 2
    resolution: str = "1440p"
    pro_assembly: bool = True
    preset: str = "balanced"          # budget | balanced | enthusiast
    month_index: int = Field(default=23, ge=0, le=60)  # 23 = most recent month in dataset


app = FastAPI(
    title="NexusRigs PC Build Price Predictor ML API",
    description="FastAPI service serving trained Gradient Boosting Regressor model for custom PC pricing.",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/")
def root():
    return {
        "service": "NexusRigs PC Price Predictor API",
        "status": "online",
        "model": "Gradient Boosting Regressor",
        "r2_score": 0.9909,
        "mape_pct": 3.27,
        "docs": "/docs"
    }


@app.get("/health")
def health():
    return {
        "status": "ok",
        "service": "PC Price Predictor ML",
        "currency": "LKR"
    }


@app.get("/metrics")
def metrics():
    return {
        "best_model": "Gradient Boosting Regressor",
        "accuracy_r2": 0.9909,
        "test_mae_lkr": 36776,
        "test_rmse_lkr": 53703,
        "test_mape_pct": 3.27,
        "n_samples": 6000,
        "currency": "LKR"
    }


@app.post("/predict")
def predict(req: BuildRequest):
    try:
        # Normalize component tiers
        cpu_t = extract_tier_number(req.cpu, 3)
        gpu_t = extract_tier_number(req.gpu, 4)
        ram_t = extract_tier_number(req.ram, 3)
        storage_t = extract_tier_number(req.storage, 3)
        motherboard_t = extract_tier_number(req.motherboard, 3)
        power_t = extract_tier_number(req.power, 3)
        cooling_t = extract_tier_number(req.cooling, 3)

        tiers_map = {
            "cpu": cpu_t,
            "gpu": gpu_t,
            "ram": ram_t,
            "storage": storage_t,
            "motherboard": motherboard_t,
            "power": power_t,
            "cooling": cooling_t,
        }

        m = req.month_index
        row = {
            "tier": req.preset,
            "month_index": m,
            "market_index": round(1 + 0.004 * (m - 12) + 0.03 * math.sin(m / 12 * 2 * math.pi), 4),
            "resolution": req.resolution,
            "pro_assembly": int(req.pro_assembly),
        }

        watts, perfs = 25, []
        for cat, specs in SPECS.items():
            tier_num = tiers_map[cat]
            i = tier_num - 1
            w, p = specs[i]
            row[f"{cat}_tier"], row[f"{cat}_watts"], row[f"{cat}_perf"] = tier_num, w, p
            if cat in EXTRA:
                row[f"{cat}_spec"] = EXTRA[cat][i]
            watts += w
            perfs.append(p)

        row["total_watts"] = watts
        row["system_perf"] = round(sum(perfs) / len(perfs), 1)

        input_df = pd.DataFrame([row])[FEATURES]
        price = float(model.predict(input_df)[0])

        # Calculate estimated component contributions based on training catalog weights
        # Base weights approx: GPU 42%, CPU 16%, RAM 13%, Storage 8%, MB 10%, Cooling 6%, Power 5%
        raw_weights = {
            "gpu": 0.40 + (gpu_t * 0.03),
            "cpu": 0.16 + (cpu_t * 0.01),
            "ram": 0.13 + (ram_t * 0.02),
            "storage": 0.08 + (storage_t * 0.02),
            "motherboard": 0.10,
            "cooling": 0.06,
            "power": 0.05,
            "assembly": 0.02 if req.pro_assembly else 0.0
        }
        total_w = sum(raw_weights.values())
        breakdown = {k: round(price * (v / total_w)) for k, v in raw_weights.items()}

        # Bottleneck assessment
        cpu_p = row["cpu_perf"]
        gpu_p = row["gpu_perf"]
        diff = cpu_p - gpu_p
        if abs(diff) <= 18:
            bottleneck_status = "Optimal Hardware Synergy"
            bottleneck_note = "CPU and GPU are exceptionally well-balanced for maximum gaming and render efficiency."
        elif diff < -18:
            bottleneck_status = "GPU Super-Heavy (Ideal for 4K / Rendering)"
            bottleneck_note = f"GPU ({gpu_p}/100) is substantially faster than CPU ({cpu_p}/100). Outstanding for 4K resolution; consider upgrading CPU if targeting 240Hz+ esports at 1080p."
        else:
            bottleneck_status = "CPU Heavy (Ideal for Simulation / Streaming)"
            bottleneck_note = f"CPU ({cpu_p}/100) has ample headroom over GPU ({gpu_p}/100). Exceptional for heavy multitasking, compilation, and high-framerate esports."

        return {
            "predicted_price": round(price),
            "range_low": round(price * 0.93),   # +/- 2x model's 3.27% average error
            "range_high": round(price * 1.07),
            "currency": "LKR",
            "total_watts": watts,
            "system_perf": row["system_perf"],
            "model_confidence": "96.7%",
            "r2_score": 0.9909,
            "mape": 3.27,
            "month_index": m,
            "market_index": row["market_index"],
            "market_inflation_pct": round((row["market_index"] - 1.0) * 100, 1),
            "is_ml_predicted": True,
            "breakdown": breakdown,
            "bottleneck": {
                "status": bottleneck_status,
                "note": bottleneck_note,
                "cpu_score": cpu_p,
                "gpu_score": gpu_p
            },
            "feature_importance": [
                {"feature": "Graphics Card (GPU)", "share_pct": 52},
                {"feature": "Processor (CPU)", "share_pct": 18},
                {"feature": "High-Speed Memory (RAM)", "share_pct": 12},
                {"feature": "NVMe Storage", "share_pct": 9},
                {"feature": "Motherboard & VRM", "share_pct": 5},
                {"feature": "Power & Cooling", "share_pct": 4}
            ]
        }
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Prediction error: {str(e)}")


