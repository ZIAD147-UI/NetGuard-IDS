import numpy as np
import pickle
import json
import os

# ── Load artifacts ────────────────────────────────
BASE = os.path.dirname(os.path.abspath(__file__))

with open(f"{BASE}/artifacts/scaler.pkl", "rb") as f:
    scaler = pickle.load(f)

with open(f"{BASE}/artifacts/service_map.json") as f:
    service_map = json.load(f)

with open(f"{BASE}/artifacts/feature_names.json") as f:
    feature_names = json.load(f)

# ── Protocol OneHot ───────────────────────────────
PROTOCOLS = ["icmp", "tcp", "udp"]
FLAGS = ["OTH", "REJ", "RSTO", "RSTOS0",
         "RSTR", "S0", "S1", "S2", "S3", "SF", "SH"]


def preprocess(raw: dict) -> list:
    """
    Converts raw user input to scaled feature vector.
    raw: dict with original feature names and values
    returns: list of 44 scaled floats
    """

    # 1. log1p features
    LOG_COLS = [
        "duration", "src_bytes", "dst_bytes", "count", "srv_count",
        "num_compromised", "hot", "num_access_files", "num_failed_logins",
        "wrong_fragment", "dst_host_count", "dst_host_srv_count"
    ]

    processed = {}

    # Copy numeric features with log1p
    for col in LOG_COLS:
        val = float(raw.get(col, 0))
        processed[col] = np.log1p(val)

    # Copy rate features as-is
    RATE_COLS = [
        "logged_in", "num_failed_logins", "is_guest_login",
        "serror_rate", "srv_serror_rate", "rerror_rate", "srv_rerror_rate",
        "same_srv_rate", "diff_srv_rate", "srv_diff_host_rate",
        "dst_host_same_srv_rate", "dst_host_diff_srv_rate",
        "dst_host_same_src_port_rate", "dst_host_srv_diff_host_rate",
        "dst_host_serror_rate", "dst_host_srv_serror_rate",
        "dst_host_rerror_rate", "dst_host_srv_rerror_rate",
        "num_access_files", "wrong_fragment", "hot", "num_compromised"
    ]
    for col in RATE_COLS:
        if col not in processed:
            processed[col] = float(raw.get(col, 0))

    # 2. Target encode service
    service = str(raw.get("service", "http")).lower()
    processed["service"] = service_map.get(service, service_map["__default__"])

    # 3. OneHot protocol_type
    proto = str(raw.get("protocol_type", "tcp")).lower()
    for p in PROTOCOLS:
        processed[f"proto_{p}"] = 1.0 if proto == p else 0.0

    # 4. OneHot flag
    flag = str(raw.get("flag", "SF")).upper()
    for fl in FLAGS:
        processed[f"flag_{fl.lower()}"] = 1.0 if flag == fl else 0.0

    # 5. Build vector in correct order
    vector = [processed.get(f, 0.0) for f in feature_names]

    # 6. Scale
    scaled = scaler.transform([vector])[0]

    return scaled.tolist()


def get_feature_names() -> list:
    return feature_names
