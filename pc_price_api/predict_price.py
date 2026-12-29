"""Predict a build price with the trained model.  Run: python predict_price.py"""
import joblib
import pandas as pd

bundle = joblib.load("pc_price_model.joblib")
model, features = bundle["model"], bundle["features"]

# Use a row from the dataset as a template, then override what you want to test
template = pd.read_csv("pc_build_prices.csv").drop(columns=["total_price"]).iloc[[0]]
build = template.copy()
build["tier"] = "balanced"
build["resolution"] = "1440p"
build["pro_assembly"] = 1
build["month_index"] = 23
build["market_index"] = 1.05
# Mid-range parts: cpu/gpu/ram/storage/motherboard/power/cooling use tier 1-3 (gpu 1-4)
for part, (tier, watts, perf) in {
    "cpu": (2, 125, 88), "gpu": (2, 220, 78), "ram": (2, 15, 80), "storage": (2, 8, 88),
    "motherboard": (1, 30, 62), "power": (2, 0, 82), "cooling": (2, 25, 82),
}.items():
    build[f"{part}_tier"], build[f"{part}_watts"], build[f"{part}_perf"] = tier, watts, perf
build["ram_spec"], build["storage_spec"], build["power_spec"] = 32, 2, 850
build["total_watts"] = 25 + 125 + 220 + 15 + 8 + 30 + 0 + 25
build["system_perf"] = round((88 + 78 + 80 + 88 + 62 + 82 + 82) / 7, 1)

price = model.predict(build[features])[0]
print(f"Predicted build price: Rs {price:,.0f}")
