from contextlib import asynccontextmanager
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy import create_engine, text
import threading
import json
import os

from socket_server import start_socket_server

# ── App ───────────────────────────────────────────
app = FastAPI(title="NetGuard ML API", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

# ── DB ────────────────────────────────────────────
DB_URL = "postgresql://netguard_user:1234@localhost/netguard_db"
engine = create_engine(DB_URL)

# ── Start socket server in background thread ──────


@asynccontextmanager
async def lifespan(app: FastAPI):
    thread = threading.Thread(target=start_socket_server, daemon=True)
    thread.start()
    print("[API] Socket server started on port 9090")
    yield

app = FastAPI(title="NetGuard ML API", version="1.0.0", lifespan=lifespan)

# ── Health check ──────────────────────────────────


@app.get("/health")
def health():
    return {"status": "online", "socket_port": 9090}

# ── Stats: threat distribution ────────────────────


@app.get("/stats/threats")
def threat_distribution():
    with engine.connect() as conn:
        result = conn.execute(text("""
            SELECT threat_type, COUNT(*) as count
            FROM scan_sessions
            WHERE threat_type IS NOT NULL
            GROUP BY threat_type
        """))
        rows = result.fetchall()
    return [{"threat_type": r[0], "count": r[1]} for r in rows]

# ── Stats: scan trend over time ───────────────────


@app.get("/stats/trend")
def scan_trend(hours: int = 24):
    with engine.connect() as conn:
        result = conn.execute(text(f"""
            SELECT
                date_trunc('hour', timestamp) AS hour,
                COUNT(*) FILTER (WHERE ml_label='anomaly') AS threats,
                COUNT(*) FILTER (WHERE ml_label='normal')  AS normal
            FROM scan_sessions
            WHERE timestamp >= NOW() - INTERVAL '{hours} hours'
            GROUP BY hour
            ORDER BY hour
        """))
        rows = result.fetchall()
    return [
        {"hour": str(r[0]), "threats": r[1], "normal": r[2]}
        for r in rows
    ]

# ── Stats: attacks by protocol ────────────────────


@app.get("/stats/protocols")
def attacks_by_protocol():
    with engine.connect() as conn:
        result = conn.execute(text("""
            SELECT protocol_type, COUNT(*) as count
            FROM scan_sessions
            WHERE ml_label = 'anomaly'
            GROUP BY protocol_type
        """))
        rows = result.fetchall()
    return [{"protocol": r[0], "count": r[1]} for r in rows]

# ── Stats: top targeted services ──────────────────


@app.get("/stats/services")
def top_services():
    with engine.connect() as conn:
        result = conn.execute(text("""
            SELECT service, COUNT(*) as count
            FROM scan_sessions
            WHERE ml_label = 'anomaly'
            GROUP BY service
            ORDER BY count DESC
            LIMIT 10
        """))
        rows = result.fetchall()
    return [{"service": r[0], "count": r[1]} for r in rows]

# ── Stats: summary ────────────────────────────────


@app.get("/stats/summary")
def summary():
    with engine.connect() as conn:
        total = conn.execute(text(
            "SELECT COUNT(*) FROM scan_sessions"
        )).scalar()

        threats = conn.execute(text(
            "SELECT COUNT(*) FROM scan_sessions WHERE ml_label='anomaly'"
        )).scalar()

        normal = conn.execute(text(
            "SELECT COUNT(*) FROM scan_sessions WHERE ml_label='normal'"
        )).scalar()

    with open("artifacts/metrics.json") as f:
        metrics = json.load(f)

    return {
        "total_scans":      total,
        "threats_detected": threats,
        "normal_traffic":   normal,
        "normal_pct":       round(normal / total * 100, 1) if total > 0 else 0,
        "model_accuracy":   round(metrics["accuracy"] * 100, 1)
    }
