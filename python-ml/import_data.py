import pandas as pd
import psycopg2
from psycopg2.extras import execute_values

DB_CONFIG = {
    "host":     "localhost",
    "database": "netguard_db",
    "user":     "netguard_user",
    "password": "1234"
}

print("Loading CSV files...")
train_df = pd.read_csv('artifacts/train.csv')
test_df = pd.read_csv('artifacts/test.csv')

df = pd.concat([train_df, test_df], ignore_index=True)
print(f"Total rows: {len(df)}")

print("Connecting to PostgreSQL...")
conn = psycopg2.connect(**DB_CONFIG)
cur = conn.cursor()

cols = list(df.columns)
values = [tuple(row) for row in df.itertuples(index=False)]

query = f"INSERT INTO kdd_training_data ({', '.join(cols)}) VALUES %s"

print("Inserting... (may take a moment)")
execute_values(cur, query, values, page_size=1000)
conn.commit()

cur.execute("SELECT COUNT(*) FROM kdd_training_data")
print(f"\n✅ Done! Total rows in DB: {cur.fetchone()[0]}")

cur.execute("SELECT COUNT(*) FROM kdd_training_data WHERE split='train'")
print(f"   Train: {cur.fetchone()[0]}")

cur.execute("SELECT COUNT(*) FROM kdd_training_data WHERE split='test'")
print(f"   Test:  {cur.fetchone()[0]}")

cur.close()
conn.close()
