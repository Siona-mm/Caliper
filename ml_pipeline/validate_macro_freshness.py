from datetime import date, datetime, timezone
from pathlib import Path

import pandas as pd


ML_ROOT = Path(__file__).resolve().parent
FRED_DIRECTORY = ML_ROOT / "data" / "raw" / "fred_macro"

MAXIMUM_AGE_DAYS = {
    "T10Y2Y": 10,     # Daily, with room for weekends and holidays
    "UNRATE": 75,     # Monthly, including publication delay
    "CPIAUCSL": 75,   # Monthly
    "FEDFUNDS": 75,   # Monthly
    "GDPC1": 220,     # Quarterly; date represents the quarter's start
}


def validate_series_freshness(
    series_id: str,
    maximum_age_days: int,
    today: date,
) -> None:
    path = FRED_DIRECTORY / f"{series_id}.csv"

    if not path.is_file():
        raise FileNotFoundError(f"FRED file not found: {path}")

    dataframe = pd.read_csv(path)

    observation_dates = pd.to_datetime(
        dataframe["observation_date"],
        errors="coerce",
    ).dropna()

    if observation_dates.empty:
        raise ValueError(
            f"{series_id} has no valid observation dates"
        )

    latest_date = observation_dates.max().date()
    age_days = (today - latest_date).days

    if age_days < 0:
        raise ValueError(
            f"{series_id} contains a future date: {latest_date}"
        )

    if age_days > maximum_age_days:
        raise ValueError(
            f"{series_id} is stale. "
            f"Latest observation: {latest_date}. "
            f"Age: {age_days} days. "
            f"Maximum allowed: {maximum_age_days} days."
        )

    print(
        f"{series_id} freshness passed: "
        f"latest={latest_date}, age={age_days} days"
    )


def main() -> None:
    today = datetime.now(timezone.utc).date()

    for series_id, maximum_age_days in MAXIMUM_AGE_DAYS.items():
        validate_series_freshness(
            series_id,
            maximum_age_days,
            today,
        )


if __name__ == "__main__":
    main()