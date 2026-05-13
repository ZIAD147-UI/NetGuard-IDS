import numpy as np
import pickle
import json
import os

BASE = os.path.dirname(os.path.abspath(__file__))

with open(f"{BASE}/artifacts/scaler.pkl", "rb") as f:
    scaler = pickle.load(f)

with open(f"{BASE}/artifacts/service_map.json") as f:
    service_map = json.load(f)

with open(f"{BASE}/artifacts/feature_names.json") as f:
    feature_names = json.load(f)

PROTOCOLS = ["icmp", "tcp", "udp"]
FLAGS = ["OTH", "REJ", "RSTO", "RSTOS0",
         "RSTR", "S0", "S1", "S2", "S3", "SF", "SH"]

# ── Normal traffic defaults ───────────────────────
NORMAL_DEFAULTS = {
    "srv_count":                  2,
    "serror_rate":                0.0,
    "srv_serror_rate":            0.0,
    "rerror_rate":                0.0,
    "srv_rerror_rate":            0.0,
    "same_srv_rate":              1.0,
    "diff_srv_rate":              0.0,
    "srv_diff_host_rate":         0.0,
    "dst_host_count":             255,
    "dst_host_srv_count":         255,
    "dst_host_same_srv_rate":     1.0,
    "dst_host_diff_srv_rate":     0.0,
    "dst_host_same_src_port_rate": 0.0,
    "dst_host_srv_diff_host_rate": 0.0,
    "dst_host_serror_rate":       0.0,
    "dst_host_srv_serror_rate":   0.0,
    "dst_host_rerror_rate":       0.0,
    "dst_host_srv_rerror_rate":   0.0,
    "num_failed_logins":          0,
    "num_compromised":            0,
    "is_guest_login":             0,
    "hot":                        0,
    "wrong_fragment":             0,
    "num_access_files":           0,
}


def preprocess(raw: dict) -> list:

    # ── Apply normal defaults for missing/zero values ──
    for key, default_val in NORMAL_DEFAULTS.items():
        if key not in raw or raw[key] == 0:
            raw[key] = default_val

    # ── log1p features ────────────────────────────
    LOG_COLS = [
        "duration", "src_bytes", "dst_bytes", "count", "srv_count",
        "num_compromised", "hot", "num_access_files", "num_failed_logins",
        "wrong_fragment", "dst_host_count", "dst_host_srv_count"
    ]

    processed = {}
    for col in LOG_COLS:
        processed[col] = np.log1p(float(raw.get(col, 0)))

    # ── Rate features ─────────────────────────────
    RATE_COLS = [
        "logged_in", "is_guest_login",
        "serror_rate", "srv_serror_rate", "rerror_rate", "srv_rerror_rate",
        "same_srv_rate", "diff_srv_rate", "srv_diff_host_rate",
        "dst_host_same_srv_rate", "dst_host_diff_srv_rate",
        "dst_host_same_src_port_rate", "dst_host_srv_diff_host_rate",
        "dst_host_serror_rate", "dst_host_srv_serror_rate",
        "dst_host_rerror_rate", "dst_host_srv_rerror_rate",
    ]
    for col in RATE_COLS:
        if col not in processed:
            processed[col] = float(raw.get(col, 0))

    # ── Target encode service ─────────────────────
    service = str(raw.get("service", "http")).lower()
    processed["service"] = service_map.get(service, service_map["__default__"])

    # ── OneHot protocol_type ──────────────────────
    proto = str(raw.get("protocol_type", "tcp")).lower()
    for p in PROTOCOLS:
        processed[f"proto_{p}"] = 1.0 if proto == p else 0.0

    # ── OneHot flag ───────────────────────────────
    flag = str(raw.get("flag", "SF")).upper()
    for fl in FLAGS:
        processed[f"flag_{fl.lower()}"] = 1.0 if flag == fl else 0.0

    # ── Build vector in correct order ─────────────
    vector = [processed.get(f, 0.0) for f in feature_names]

    # ── Scale ─────────────────────────────────────
    scaled = scaler.transform([vector])[0]

    return scaled.tolist()


def get_feature_names() -> list:
    return feature_names
