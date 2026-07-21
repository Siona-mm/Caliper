import os
from pathlib import Path

import psycopg2

ML_ROOT = Path(__file__).resolve().parent

SCENARIO_SUMMARY_PATH = (
    ML_ROOT / "data" / "processed" / "scenario_summary.csv"
)


def create_connection():
    return psycopg2.connect(
        host=os.getenv("CALIPER_DB_HOST", "localhost"),
        port=int(os.getenv("CALIPER_DB_PORT", "5432")),
        dbname=os.getenv("CALIPER_DB_NAME", "caliper"),
        user=os.getenv("CALIPER_DB_USER", "caliper"),
        password=os.getenv("CALIPER_DB_PASSWORD"),
    )


def main():

    print("ML root:", ML_ROOT)
    print("Scenario CSV:", SCENARIO_SUMMARY_PATH)
    print("CSV exists:", SCENARIO_SUMMARY_PATH.exists())

    connection = create_connection()

    try:
        with connection.cursor() as cursor:
            cursor.execute("select current_database(), current_user")
            result = cursor.fetchone()
            print("Connected:", result)
    finally:
        connection.close()


if __name__ == "__main__":
    main()