import pandas as pd
import numpy as np
from sklearn.preprocessing import StandardScaler
from sklearn.model_selection import train_test_split
import json
import pickle
import os

print("=" * 50)
print("NetGuard IDS — Data Preparation")
print("=" * 50)

# ── 1. Load original CSV ──────────────────────────

CSV_PATH = "../database/KDDTest_arff.csv"
df = pd.read_csv(CSV_PATH)
print(f"\n[1] Loaded: {df.shape[0]} rows x {df.shape[1]} cols")

# ── 2. Drop zero-variance features ───────────────
DROP = [
    'land', 'urgent', 'su_attempted',
    'num_outbound_cmds', 'is_host_login',
    'root_shell', 'num_shells',
    'num_file_creations', 'num_root'
]
df.drop(columns=DROP, inplace=True)
print(f"[2] Dropped {len(DROP)} zero-variance features")

# ── 3. Encode label ───────────────────────────────
df['label'] = (df['class'] == 'anomaly').astype(int)
df.drop(columns=['class'], inplace=True)
print(f"[3] Label encoded: normal=0, anomaly=1")

# ── 4. log1p transform ───────────────────────────
LOG_COLS = [
    'duration', 'src_bytes', 'dst_bytes',
    'count', 'srv_count', 'num_compromised',
    'hot', 'num_access_files', 'num_failed_logins',
    'wrong_fragment', 'dst_host_count', 'dst_host_srv_count'
]
for col in LOG_COLS:
    if col in df.columns:
        df[col] = np.log1p(df[col])
print(f"[4] log1p applied to {len(LOG_COLS)} features")

# ── 5. OneHot — protocol_type ─────────────────────
proto_dummies = pd.get_dummies(df['protocol_type'], prefix='proto').astype(int)
df = pd.concat([df.drop(columns=['protocol_type']), proto_dummies], axis=1)
print(f"[5] protocol_type → OneHot: {list(proto_dummies.columns)}")

# ── 6. OneHot — flag ──────────────────────────────
flag_dummies = pd.get_dummies(df['flag'], prefix='flag').astype(int)
df = pd.concat([df.drop(columns=['flag']), flag_dummies], axis=1)
print(f"[6] flag → OneHot: {len(flag_dummies.columns)} columns")

# ── 7. Target Encoding — service ──────────────────
service_map = df.groupby('service')['label'].mean().to_dict()
service_map['__default__'] = df['label'].mean()
df['service'] = df['service'].map(service_map)
print(f"[7] service → Target Encoding ({len(service_map)-1} services)")

# ── 8. StandardScaler ─────────────────────────────
y = df['label'].values
X = df.drop(columns=['label'])
feature_names = list(X.columns)

scaler = StandardScaler()
X_scaled = scaler.fit_transform(X)
X_df = pd.DataFrame(X_scaled, columns=feature_names)
print(f"[8] StandardScaler applied → {X_df.shape[1]} features")

# ── 9. Train/Test split ───────────────────────────
X_train, X_test, y_train, y_test = train_test_split(
    X_df, y, test_size=0.2, random_state=42, stratify=y
)
print(f"[9] Split → Train: {len(X_train)} | Test: {len(X_test)}")

# ── 10. Save CSV files ────────────────────────────
os.makedirs('artifacts', exist_ok=True)

train_df = X_train.copy()
train_df['label'] = y_train
train_df['split'] = 'train'

test_df = X_test.copy()
test_df['label'] = y_test
test_df['split'] = 'test'

train_df.to_csv('artifacts/train.csv', index=False)
test_df.to_csv('artifacts/test.csv',   index=False)

# ── 11. Save artifacts ────────────────────────────
with open('artifacts/service_map.json', 'w') as f:
    json.dump(service_map, f, indent=2)

with open('artifacts/scaler.pkl', 'wb') as f:
    pickle.dump(scaler, f)

with open('artifacts/feature_names.json', 'w') as f:
    json.dump(feature_names, f, indent=2)

print("\n[10] Saved:")
print("     artifacts/train.csv")
print("     artifacts/test.csv")
print("     artifacts/service_map.json")
print("     artifacts/scaler.pkl")
print("     artifacts/feature_names.json")
print("\n" + "=" * 50)
print(f"DONE — {len(feature_names)} features ready")
print("=" * 50)
