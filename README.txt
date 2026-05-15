=====================================
NetGuard IDS — README
=====================================

PROJECT NAME:
  NetGuard IDS (Network Intrusion Detection System)

VERSION: 1.0.0

-------------------------------------
GROUP MEMBERS
-------------------------------------
1. Ziad Ali Mahmoud          - 241008647
2. Mahmoud Mohamed Hussein   - 241008566
3. Amaar Ahmed Mohamed       - 241009170
4. Yusuf Ayman Abdelsamea    - 241008809
5. Kenzy Adnan Salah         - 241009106
6. Sara Mostafa Abdallah     - 241009165

SUPERVISOR:
  Dr. Shady Zahran
  Dr. Mostafa Mohammed

COURSE: Advanced Programming Applications — 2026

-------------------------------------
BUSINESS DOMAIN
-------------------------------------
Network Intrusion Detection System (NIDS)
Classifies network traffic as Normal or Anomalous
using Machine Learning (Random Forest) trained on
the KDD Test dataset (22,544 samples, 98.67% accuracy).

-------------------------------------
TECH STACK
-------------------------------------
- Java 21 + JavaFX 21 (no FXML)
- Python 3.12 + FastAPI + scikit-learn
- PostgreSQL 16
- TCP Socket (port 9090) for ML inference
- HTTP REST (port 8000) for stats/charts
- Maven build system

-------------------------------------
DATABASE SETUP
-------------------------------------
1. Install PostgreSQL:
   sudo apt install postgresql postgresql-contrib -y

2. Create database and user:
   sudo -u postgres psql
   CREATE DATABASE netguard_db;
   CREATE USER netguard_user WITH PASSWORD '1234';
   GRANT ALL PRIVILEGES ON DATABASE netguard_db TO netguard_user;
   \q

3. Run schema:
   sudo -u postgres psql -d netguard_db -f database/init.sql

4. Import training data:
   cd python-ml
   source ds_env/bin/activate
   python prepare_data.py
   python import_data.py

-------------------------------------
STEPS TO RUN
-------------------------------------

STEP 1 — Start PostgreSQL:
   sudo systemctl start postgresql

STEP 2 — Start Python ML Server:
   cd python-ml
   source /home/<user>/ds_env/bin/activate
   uvicorn app:app --host 0.0.0.0 --port 8000

STEP 3 — Start Java Application:
   cd NetGuardIDS
   export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
   export PATH=$JAVA_HOME/bin:$PATH
   mvn javafx:run

OR use the start script:
   chmod +x start.sh
   ./start.sh

-------------------------------------
DEFAULT LOGIN
-------------------------------------
Username: admin
Password: admin123

-------------------------------------
SOCKET PORT
-------------------------------------
ML Inference Socket : 9090 (TCP)
FastAPI REST Server : 8000 (HTTP)

-------------------------------------
PROJECT STRUCTURE
-------------------------------------
NetGuard/
├── NetGuardIDS/          Java Maven Project (JavaFX)
│   ├── pom.xml
│   └── src/main/java/com/netguard/
│       ├── model/        Data classes
│       ├── db/           JDBC repositories
│       ├── core/         RuleEngine + FeatureBuilder
│       ├── socket/       ML Socket client
│       ├── ui/           JavaFX pages + components
│       └── util/         CSV/PDF exporters
│
├── python-ml/            Python ML microservice
│   ├── app.py            FastAPI server
│   ├── socket_server.py  TCP socket server
│   ├── train.py          Model training
│   ├── preprocessor.py   Feature preprocessing
│   └── artifacts/        Trained model + scalers
│
├── database/
│   └── init.sql          Database schema
│
├── start.sh              One-command startup script
└── README.txt            This file

-------------------------------------
NOTES
-------------------------------------
- Make sure PostgreSQL is running before starting the app
- Make sure Python ML server is running before using scan features
- Default admin account is created automatically on first run
- All scan results are saved to PostgreSQL database
- Export scan history as CSV from Scan History page
- Export reports as PDF from Reports page

=====================================
END OF README
=====================================
