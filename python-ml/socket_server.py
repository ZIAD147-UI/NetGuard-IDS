import socket
import threading
import json
import pickle
import os
import numpy as np
from preprocessor import preprocess, get_feature_names

# ── Load model ────────────────────────────────────
BASE = os.path.dirname(os.path.abspath(__file__))
with open(f"{BASE}/artifacts/model.pkl", "rb") as f:
    model = pickle.load(f)

HOST = "localhost"
PORT = 9090


def handle_client(conn, addr):
    """Handle one Java client connection."""
    print(f"[Socket] Connected: {addr}")
    try:
        data = b""
        while True:
            chunk = conn.recv(4096)
            if not chunk:
                break
            data += chunk
            if data.endswith(b"\n"):
                break

        raw = json.loads(data.decode("utf-8").strip())
        print(f"[Socket] Received features from {addr}")

        # Preprocess + predict
        scaled_vector = preprocess(raw)
        prediction = model.predict([scaled_vector])[0]
        confidence = model.predict_proba([scaled_vector])[0][int(prediction)]

        # Feature importance
        feature_names = get_feature_names()
        importances = model.feature_importances_
        top_features = sorted(
            zip(feature_names, importances),
            key=lambda x: -x[1]
        )[:10]

        response = {
            "label":      "anomaly" if prediction == 1 else "normal",
            "confidence": round(float(confidence), 4),
            "feature_importance": [
                {"feature": name, "importance": round(float(imp), 4)}
                for name, imp in top_features
            ]
        }

        conn.sendall((json.dumps(response) + "\n").encode("utf-8"))
        print(f"[Socket] Sent response: {
              response['label']} ({response['confidence']})")

    except Exception as e:
        print(f"[Socket] Error: {e}")
        error_response = {"error": str(e)}
        conn.sendall((json.dumps(error_response) + "\n").encode("utf-8"))
    finally:
        conn.close()


def start_socket_server():
    """Start TCP socket server on port 9090."""
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    server.bind((HOST, PORT))
    server.listen(5)
    print(f"[Socket] Server listening on {HOST}:{PORT}")

    while True:
        conn, addr = server.accept()
        thread = threading.Thread(target=handle_client, args=(conn, addr))
        thread.daemon = True
        thread.start()


if __name__ == "__main__":
    start_socket_server()
