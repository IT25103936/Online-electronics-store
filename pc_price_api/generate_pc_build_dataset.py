"""Generate a synthetic PC-build price dataset from the estimator's component catalog.

Each row is one build. Target column: total_price (LKR).
Run: python generate_pc_build_dataset.py  ->  pc_build_prices.csv
"""
import numpy as np
import pandas as pd

rng = np.random.default_rng(42)
N_ROWS = 6000

# (name, base_price, watts, perf_score, extra_features)
CATALOG = {
    "cpu": [("i5-13400F / Ryzen 5 7600", 57000, 65, 58), ("i7-14700K / Ryzen 7 7800X3D", 122000, 125, 88), ("i9-14900K / Ryzen 9 7950X3D", 175000, 253, 98)],
    "gpu": [("RTX 4060 / RX 7600", 125500, 115, 48), ("RTX 4070 Super / RX 7800 XT", 275000, 220, 78), ("RTX 4080 Super / RX 7900 XTX", 450000, 320, 92), ("RTX 4090", 900000, 450, 100)],
    "ram": [("16GB DDR5 5600", 85000, 10, 45), ("32GB DDR5 6000", 150000, 15, 80), ("64GB DDR5 6400", 349000, 20, 96)],
    "storage": [("1TB Gen4", 38000, 7, 65), ("2TB Gen4", 80000, 8, 88), ("4TB Gen5", 250000, 12, 99)],
    "motherboard": [("B650/B760", 60000, 30, 62), ("X670E/Z790", 130000, 45, 86), ("Flagship Z790/X670E", 215000, 60, 98)],
    "power": [("650W Bronze", 20000, 0, 50), ("850W Gold", 38000, 0, 82), ("1000W Titanium", 85000, 0, 96)],
    "cooling": [("Air + mid-tower", 35000, 15, 55), ("240mm AIO + glass", 55000, 25, 82), ("360mm LCD AIO + panoramic", 110000, 35, 98)],
}
EXTRA = {  # numeric spec columns that help a model generalize
    "ram": [16, 32, 64], "storage": [1, 2, 4], "power": [650, 850, 1000],
}

# Build tiers: users mostly pick parts near a tier, with some mixing
TIER_CENTER = {"budget": 0.0, "balanced": 0.5, "enthusiast": 1.0}

def pick(cat, center):
    n = len(CATALOG[cat])
    probs = np.exp(-((np.linspace(0, 1, n) - center) ** 2) / 0.12)
    return rng.choice(n, p=probs / probs.sum())

rows = []
for _ in range(N_ROWS):
    tier = rng.choice(list(TIER_CENTER))
    c = np.clip(TIER_CENTER[tier] + rng.normal(0, 0.15), 0, 1)
    month = int(rng.integers(0, 24))                      # months since start
    market = 1 + 0.004 * (month - 12) + 0.03 * np.sin(month / 12 * 2 * np.pi)  # trend + seasonality
    row = {"tier": tier, "month_index": month, "market_index": round(market, 4)}
    parts_total, watts = 0.0, 25
    perf = []
    for cat, opts in CATALOG.items():
        i = pick(cat, c)
        name, price, w, p = opts[i]
        retailer_noise = rng.normal(1.0, 0.07)            # shop-to-shop variation (wide in Sri Lanka)
        shortage = 1.15 if (cat == "gpu" and rng.random() < 0.08) else 1.0
        paid = price * market * retailer_noise * shortage
        row[f"{cat}_model"], row[f"{cat}_tier"] = name, i + 1
        row[f"{cat}_watts"], row[f"{cat}_perf"] = w, p
        if cat in EXTRA:
            row[f"{cat}_spec"] = EXTRA[cat][i]
        parts_total += paid
        watts += w
        perf.append(p)
    pro = int(rng.random() < 0.55)
    bundle_discount = 0.97 if rng.random() < 0.2 else 1.0
    total = parts_total * bundle_discount + (7500 if pro else 0)
    row.update(
        total_watts=watts, system_perf=round(float(np.mean(perf)), 1),
        resolution=rng.choice(["1080p", "1440p", "4k"], p=[0.3, 0.45, 0.25]),
        pro_assembly=pro, total_price=round(total, 2),
    )
    rows.append(row)

df = pd.DataFrame(rows)
df.to_csv("pc_build_prices.csv", index=False)
print(df.shape)
print(df[["total_price", "system_perf", "total_watts"]].describe().round(1))
