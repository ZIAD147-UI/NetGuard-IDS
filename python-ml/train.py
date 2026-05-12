import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import (
    accuracy_score, f1_score,
    roc_auc_score, classification_report,
    confusion_matrix
)
from sqlalchemy import create_engine
import pickle
import json
import time
import os

print("=" * 50)
print("NetGuard IDS — Model Training")
print("=" * 50)

# ── 1. Load data from PostgreSQL ──────────────────
DB_URL = "postgresql://netguard_user:1234@localhost/netguard_db"
engine = create_engine(DB_URL)

print("\n[1] Loading data from PostgreSQL...")
train_df = pd.read_sql(
    "SELECT * FROM kdd_training_data WHERE split='train'", engine)
test_df = pd.read_sql(
    "SELECT * FROM kdd_training_data WHERE split='test'",  engine)

print(f"    Train: {len(train_df)} rows")
print(f"    Test:  {len(test_df)} rows")

# ── 2. Prepare X, y ───────────────────────────────
DROP_COLS = ['id', 'label', 'split']

X_train = train_df.drop(columns=DROP_COLS).values
y_train = train_df['label'].values
X_test = test_df.drop(columns=DROP_COLS).values
y_test = test_df['label'].values

feature_names = list(train_df.drop(columns=DROP_COLS).columns)
print(f"\n[2] Features: {len(feature_names)}")

# ── 3. Train Random Forest ────────────────────────
print("\n[3] Training Random Forest...")
print("    n_estimators=100, max_depth=15")

t0 = time.time()
model = RandomForestClassifier(
    n_estimators=100,
    max_depth=15,
    min_samples_leaf=2,
    n_jobs=-1,
    random_state=42
)
model.fit(X_train, y_train)
train_time = time.time() - t0
print(f"    Training time: {train_time:.2f}s")

# ── 4. Evaluate ───────────────────────────────────
print("\n[4] Evaluating on test set...")
y_pred = model.predict(X_test)
y_prob = model.predict_proba(X_test)[:, 1]

accuracy = accuracy_score(y_test, y_pred)
f1 = f1_score(y_test, y_pred)
auc = roc_auc_score(y_test, y_prob)
cm = confusion_matrix(y_test, y_pred)

print(f"\n    Accuracy : {accuracy*100:.2f}%")
print(f"    F1 Score : {f1*100:.2f}%")
print(f"    ROC-AUC  : {auc:.4f}")
print(f"\n    Confusion Matrix:")
print(f"    TN={cm[0, 0]}  FP={cm[0, 1]}")
print(f"    FN={cm[1, 0]}  TP={cm[1, 1]}")
print(f"\n    FP Rate: {cm[0, 1]/(cm[0, 0]+cm[0, 1])*100:.2f}%")
print(f"    FN Rate: {cm[1, 0]/(cm[1, 0]+cm[1, 1])*100:.2f}%")

print("\n" + classification_report(
    y_test, y_pred,
    target_names=['Normal', 'Anomaly']
))

# ── 5. Feature Importance ─────────────────────────
print("[5] Top 10 Feature Importances:")
importances = sorted(
    zip(feature_names, model.feature_importances_),
    key=lambda x: -x[1]
)
for name, imp in importances[:10]:
    bar = '█' * int(imp * 300)
    print(f"    {name:<38} {imp:.4f}  {bar}")

# ── 6. Save artifacts ─────────────────────────────
print("\n[6] Saving artifacts...")
os.makedirs('artifacts', exist_ok=True)

with open('artifacts/model.pkl', 'wb') as f:
    pickle.dump(model, f)

with open('artifacts/feature_names.json', 'w') as f:
    json.dump(feature_names, f, indent=2)

metrics = {
    "accuracy":   round(accuracy, 6),
    "f1_score":   round(f1, 6),
    "roc_auc":    round(auc, 6),
    "fp_rate":    round(cm[0, 1]/(cm[0, 0]+cm[0, 1]), 6),
    "fn_rate":    round(cm[1, 0]/(cm[1, 0]+cm[1, 1]), 6),
    "train_time": round(train_time, 2),
    "n_features": len(feature_names),
    "train_rows": len(X_train),
    "test_rows":  len(X_test)
}
with open('artifacts/metrics.json', 'w') as f:
    json.dump(metrics, f, indent=2)

print("    artifacts/model.pkl          ✅")
print("    artifacts/feature_names.json ✅")
print("    artifacts/metrics.json       ✅")

print("\n" + "=" * 50)
print("TRAINING COMPLETE")
print("=" * 50)
