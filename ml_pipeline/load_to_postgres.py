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


def load_scenario_summary(connection, path: Path) -> int:
    copy_sql = """
        copy analytics.fact_macro_scenario_summary (
            scenario,
            avg_default_probability,
            min_default_probability,
            max_default_probability,
            low_count,
            medium_count,
            high_count,
            critical_count,
            approve_count,
            review_count,
            reject_count
        )
        from stdin
        with (
            format csv,
            header true
        )
    """

    with connection.cursor() as cursor:
        cursor.execute(
            "truncate table analytics.fact_macro_scenario_summary restart identity"
        )

        with path.open("r", encoding="utf-8", newline="") as csv_file:
            cursor.copy_expert(copy_sql, csv_file)

        cursor.execute(
            "select count(*) from analytics.fact_macro_scenario_summary"
        )

        result = cursor.fetchone()
        return int(result[0])

def create_connection():
    return psycopg2.connect(
        host=os.getenv("CALIPER_DB_HOST", "localhost"),
        port=int(os.getenv("CALIPER_DB_PORT", "5432")),
        dbname=os.getenv("CALIPER_DB_NAME", "caliper"),
        user=os.getenv("CALIPER_DB_USER", "caliper"),
        password=os.getenv("CALIPER_DB_PASSWORD"),
    )


def main():
    expected_rows = validate_csv(
        SCENARIO_SUMMARY_PATH,
        EXPECTED_SCENARIO_COLUMNS,
    )

    print("Scenario CSV validated")
    print("Expected rows:", expected_rows)

    connection = create_connection()

    try:
        loaded_rows = load_scenario_summary(
            connection,
            SCENARIO_SUMMARY_PATH,
        )

        if loaded_rows != expected_rows:
            raise RuntimeError(
                f"Row-count mismatch: expected {expected_rows}, loaded {loaded_rows}"
            )

        connection.commit()
        print("Scenario rows loaded:", loaded_rows)

    except Exception:
        connection.rollback()
        raise

    finally:
        connection.close()

if __name__ == "__main__":
    main()