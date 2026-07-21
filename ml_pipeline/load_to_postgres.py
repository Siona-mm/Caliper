import csv
import os
from pathlib import Path

import psycopg2

ML_ROOT = Path(__file__).resolve().parent

SCENARIO_SUMMARY_PATH = (
    ML_ROOT / "data" / "processed" / "scenario_summary.csv"
)

EXPECTED_SCENARIO_COLUMNS = [
    "scenario",
    "avg_default_probability",
    "min_default_probability",
    "max_default_probability",
    "low_count",
    "medium_count",
    "high_count",
    "critical_count",
    "approve_count",
    "review_count",
    "reject_count",
]

def validate_csv(path: Path, expected_columns: list[str]) -> int:
    if not path.exists():
        raise FileNotFoundError(f"CSV file not found: {path}")

    with path.open("r", encoding="utf-8", newline="") as csv_file:
        reader = csv.DictReader(csv_file)

        actual_columns = reader.fieldnames or []

        if actual_columns != expected_columns:
            raise ValueError(
                f"Unexpected CSV columns.\n"
                f"Expected: {expected_columns}\n"
                f"Actual: {actual_columns}"
            )

        row_count = sum(1 for _ in reader)

    if row_count == 0:
        raise ValueError(f"CSV file contains no data rows: {path}")

    return row_count


def create_connection():
    return psycopg2.connect(
        host=os.getenv("CALIPER_DB_HOST", "localhost"),
        port=int(os.getenv("CALIPER_DB_PORT", "5432")),
        dbname=os.getenv("CALIPER_DB_NAME", "caliper"),
        user=os.getenv("CALIPER_DB_USER", "caliper"),
        password=os.getenv("CALIPER_DB_PASSWORD"),
    )


def main():

    row_count = validate_csv(
        SCENARIO_SUMMARY_PATH,
        EXPECTED_SCENARIO_COLUMNS,
    )

    print("Scenario CSV validated")
    print("Rows:", row_count)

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