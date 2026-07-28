import csv
from pathlib import Path


ML_ROOT = Path(__file__).resolve().parent
TRAINING_OUTPUT_PATH = (
    ML_ROOT / "data" / "exports" / "customer_risk_predictions.csv"
)
EXPECTED_ROW_COUNT = 30_000
EXPECTED_COLUMNS = [
    "customer_id",
    "limit_bal",
    "sex",
    "education",
    "marriage",
    "age",
    "actual_default_next_month",
    "base_default_probability",
    "predicted_default",
    "risk_band",
    "decision_recommendation",
]


def validate_training_output(path: Path) -> int:
    if not path.is_file():
        raise FileNotFoundError(f"Training output CSV not found: {path}")

    with path.open("r", encoding="utf-8", newline="") as csv_file:
        reader = csv.DictReader(csv_file)
        actual_columns = reader.fieldnames or []

        if actual_columns != EXPECTED_COLUMNS:
            raise ValueError(
                "Training output has unexpected columns.\n"
                f"Expected: {EXPECTED_COLUMNS}\n"
                f"Actual: {actual_columns}"
            )

        row_count = sum(1 for _ in reader)

    if row_count != EXPECTED_ROW_COUNT:
        raise ValueError(
            "Training output has an unexpected row count. "
            f"Expected {EXPECTED_ROW_COUNT}, found {row_count}."
        )

    return row_count


def main() -> None:
    row_count = validate_training_output(TRAINING_OUTPUT_PATH)
    print(
        "Training output validation passed: "
        f"{row_count} rows in {TRAINING_OUTPUT_PATH}"
    )


if __name__ == "__main__":
    main()
