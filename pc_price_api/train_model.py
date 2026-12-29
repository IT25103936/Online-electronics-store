"""Train a PC build price predictor (LKR) from pc_build_prices.csv.

Run:  python train_model.py
Outputs: pc_price_model.joblib, metrics.json, feature_importance.png
"""
import json
import joblib
import numpy as np
import pandas as pd
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from sklearn.compose import ColumnTransformer
from sklearn.ensemble import HistGradientBoostingRegressor, RandomForestRegressor
from sklearn.inspection import permutation_importance
from sklearn.linear_model import RidgeCV
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score
from sklearn.model_selection import KFold, cross_val_score, train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder, StandardScaler

df = pd.read_csv("pc_build_prices.csv")
TARGET = "total_price"

# Drop long text model names (their tier/watts/perf columns carry the same info)
drop_cols = [c for c in df.columns if c.endswith("_model")]
X = df.drop(columns=[TARGET] + drop_cols)
y = df[TARGET]

cat_cols = ["tier", "resolution"]
num_cols = [c for c in X.columns if c not in cat_cols]

def make(model, scale=False):
    num = StandardScaler() if scale else "passthrough"
    pre = ColumnTransformer([
        ("num", num, num_cols),
        ("cat", OneHotEncoder(handle_unknown="ignore"), cat_cols),
    ])
    return Pipeline([("pre", pre), ("model", model)])

models = {
    "Ridge (baseline)": make(RidgeCV(alphas=np.logspace(-3, 3, 13)), scale=True),
    "Random Forest": make(RandomForestRegressor(n_estimators=300, min_samples_leaf=2, n_jobs=-1, random_state=42)),
    "Gradient Boosting": make(HistGradientBoostingRegressor(max_iter=400, learning_rate=0.06, random_state=42)),
}

X_tr, X_te, y_tr, y_te = train_test_split(X, y, test_size=0.2, random_state=42)
kf = KFold(5, shuffle=True, random_state=42)

results, fitted = {}, {}
for name, pipe in models.items():
    cv_r2 = cross_val_score(pipe, X_tr, y_tr, cv=kf, scoring="r2").mean()
    pipe.fit(X_tr, y_tr)
    p = pipe.predict(X_te)
    results[name] = {
        "cv_r2": round(float(cv_r2), 4),
        "test_r2": round(float(r2_score(y_te, p)), 4),
        "test_mae_lkr": round(float(mean_absolute_error(y_te, p))),
        "test_rmse_lkr": round(float(np.sqrt(mean_squared_error(y_te, p)))),
        "test_mape_pct": round(float(np.mean(np.abs((y_te - p) / y_te)) * 100), 2),
    }
    fitted[name] = pipe
    print(name, results[name])

best = min(results, key=lambda k: results[k]["test_mae_lkr"])
print("\nBest model:", best)
joblib.dump({"model": fitted[best], "features": list(X.columns), "target": TARGET, "currency": "LKR"},
            "pc_price_model.joblib")
json.dump({"best_model": best, "results": results, "n_train": len(X_tr), "n_test": len(X_te)},
          open("metrics.json", "w"), indent=2)

# Feature importance (permutation, on held-out data)
imp = permutation_importance(fitted[best], X_te, y_te, n_repeats=5, random_state=42, n_jobs=-1)
order = np.argsort(imp.importances_mean)[-12:]
plt.figure(figsize=(7, 4.5))
plt.barh(np.array(X.columns)[order], imp.importances_mean[order], color="#0f766e")
plt.xlabel("Drop in R² when shuffled")
plt.title(f"What drives the price ({best})")
plt.tight_layout()
plt.savefig("feature_importance.png", dpi=150)

# Predicted vs actual
plt.figure(figsize=(5, 5))
p = fitted[best].predict(X_te)
plt.scatter(y_te, p, s=6, alpha=0.4, color="#0f766e")
lim = [y.min(), y.max()]
plt.plot(lim, lim, "k--", lw=1)
plt.xlabel("Actual price (LKR)"); plt.ylabel("Predicted price (LKR)")
plt.title("Predicted vs actual (test set)")
plt.tight_layout()
plt.savefig("predicted_vs_actual.png", dpi=150)
