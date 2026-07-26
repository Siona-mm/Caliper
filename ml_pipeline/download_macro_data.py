from io import StringIO
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import urlencode
from urllib.request import Request, urlopen

import pandas as pd


FRED_CSV_URL = "https://fred.stlouisfed.org/graph/fredgraph.csv"

FRED_SERIES = [
    "UNRATE",
    "GDPC1",
    "CPIAUCSL",
    "FEDFUNDS",
    "T10Y2Y",
]

MINIMUM_OBSERVATIONS = 13
MAXIMUM_RESPONSE_BYTES = 10 * 1024 * 1024


def fetch_fred_series(
    series_id: str,
) -> pd.DataFrame:
    query_parameters = urlencode(
        {
            "id": series_id,
        }
    )

    request = Request(
        f"{FRED_CSV_URL}?{query_parameters}",
        headers={"User-Agent": "Caliper/1.0"},
    )

    try:
        with urlopen(request, timeout=30) as response:
            content_length = response.headers.get("Content-Length")

            if (
                content_length is not None
                and int(content_length) > MAXIMUM_RESPONSE_BYTES
            ):
                raise ValueError(
                    f"FRED response for {series_id} is too large"
                )

            response_body = response.read(
                MAXIMUM_RESPONSE_BYTES + 1
            )
    except HTTPError as error:
        raise RuntimeError(
            f"FRED returned HTTP {error.code} for {series_id}"
        ) from error
    except URLError as error:
        raise RuntimeError(
            f"Could not connect to FRED for {series_id}"
        ) from error

    if len(response_body) > MAXIMUM_RESPONSE_BYTES:
        raise ValueError(
            f"FRED response for {series_id} is too large"
        )

    try:
        csv_text = response_body.decode("utf-8-sig")
        return pd.read_csv(StringIO(csv_text))
    except UnicodeDecodeError as error:
        raise ValueError(
            f"FRED response for {series_id} is not valid UTF-8"
        ) from error
    except (pd.errors.EmptyDataError, pd.errors.ParserError) as error:
        raise ValueError(
            f"FRED response for {series_id} is not valid CSV"
        ) from error


def validate_fred_series(
    series_id: str,
    dataframe: pd.DataFrame,
) -> pd.DataFrame:
    required_columns = {"observation_date", series_id}
    missing_columns = required_columns - set(dataframe.columns)

    if missing_columns:
        raise ValueError(
            f"{series_id} is missing columns: {sorted(missing_columns)}"
        )

    dataframe = dataframe[
        ["observation_date", series_id]
    ].copy()

    dataframe["observation_date"] = pd.to_datetime(
        dataframe["observation_date"],
        errors="coerce",
    )

    if dataframe["observation_date"].isna().any():
        raise ValueError(f"{series_id} contains invalid dates")

    raw_values = dataframe[series_id].replace(".", pd.NA)

    numeric_values = pd.to_numeric(
        raw_values,
        errors="coerce",
    )

    unexpected_values = raw_values.notna() & numeric_values.isna()

    if unexpected_values.any():
        raise ValueError(
            f"{series_id} contains unexpected non-numeric values"
        )

    dataframe[series_id] = numeric_values
    dataframe = dataframe.dropna(subset=[series_id])

    if dataframe["observation_date"].duplicated().any():
        raise ValueError(
            f"{series_id} contains duplicate observation dates"
        )

    if len(dataframe) < MINIMUM_OBSERVATIONS:
        raise ValueError(
            f"{series_id} contains only {len(dataframe)} valid rows"
        )

    dataframe = dataframe.sort_values("observation_date")

    return dataframe


def write_series(
    dataframe: pd.DataFrame,
    output_path: Path,
) -> None:
    temporary_path = output_path.with_name(
        f"{output_path.name}.tmp"
    )

    try:
        dataframe.to_csv(temporary_path, index=False)
        temporary_path.replace(output_path)
    finally:
        if temporary_path.exists():
            temporary_path.unlink()


def main() -> None:
    ml_root = Path(__file__).resolve().parent
    output_directory = ml_root / "data" / "raw" / "fred_macro"
    output_directory.mkdir(parents=True, exist_ok=True)

    validated_series: dict[str, pd.DataFrame] = {}

    # Download and validate everything before replacing existing files.
    for series_id in FRED_SERIES:
        downloaded_series = fetch_fred_series(series_id)

        validated_series[series_id] = validate_fred_series(
            series_id,
            downloaded_series,
        )

    for series_id, dataframe in validated_series.items():
        output_path = output_directory / f"{series_id}.csv"

        write_series(dataframe, output_path)

        latest_date = dataframe["observation_date"].iloc[-1].date()

        print(
            f"Wrote {output_path}: "
            f"{len(dataframe)} rows, latest date {latest_date}"
        )


if __name__ == "__main__":
    main()
