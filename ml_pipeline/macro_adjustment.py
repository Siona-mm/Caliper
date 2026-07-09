from pathlib import Path

import numpy as np
import pandas as pd


BASE_PD_COL = "base_default_probability"


SCENARIOS = {
    "baseline": {
        "macro_multiplier": 1.00,
        "description": "Current expected environment",
    },
    "recovery": {
        "macro_multiplier": 0.90,
        "description": "Improving macro conditions",
    },
    "mild_stress": {
        "macro_multiplier": 1.20,
        "description": "Moderate economic stress",
    },
    "severe_stress": {
        "macro_multiplier": 1.50,
        "description": "Severe macroeconomic stress",
    },
}


def load_fred_series(path: Path, value_column: str) -> pd.DataFrame:
    df = pd.read_csv(path)
    df["observation_date"] = pd.to_datetime(df["observation_date"])
    df[value_column] = pd.to_numeric(df[value_column], errors="coerce")
    return df.dropna(subset=[value_column]).sort_values("observation_date")


def latest_value(df: pd.DataFrame, value_column: str) -> float:
    return float(df[value_column].iloc[-1])


def latest_date(df: pd.DataFrame) -> pd.Timestamp:
    return df["observation_date"].iloc[-1]


def build_macro_snapshot(raw_macro_dir: Path) -> pd.DataFrame:
    unemployment = load_fred_series(raw_macro_dir / "UNRATE.csv", "UNRATE")
    real_gdp = load_fred_series(raw_macro_dir / "GDPC1.csv", "GDPC1")
    cpi = load_fred_series(raw_macro_dir / "CPIAUCSL.csv", "CPIAUCSL")
    fed_funds = load_fred_series(raw_macro_dir / "FEDFUNDS.csv", "FEDFUNDS")
    yield_curve = load_fred_series(raw_macro_dir / "T10Y2Y.csv", "T10Y2Y")

    real_gdp["gdp_growth_yoy"] = real_gdp["GDPC1"].pct_change(4) * 100
    cpi["inflation_yoy"] = cpi["CPIAUCSL"].pct_change(12) * 100

    real_gdp = real_gdp.dropna(subset=["gdp_growth_yoy"])
    cpi = cpi.dropna(subset=["inflation_yoy"])

    snapshot = {
        "snapshot_date": max(
            latest_date(unemployment),
            latest_date(real_gdp),
            latest_date(cpi),
            latest_date(fed_funds),
            latest_date(yield_curve),
        ).date(),
        "unemployment_rate": latest_value(unemployment, "UNRATE"),
        "gdp_growth_yoy": latest_value(real_gdp, "gdp_growth_yoy"),
        "inflation_yoy": latest_value(cpi, "inflation_yoy"),
        "fed_funds_rate": latest_value(fed_funds, "FEDFUNDS"),
        "yield_curve_10y2y": latest_value(yield_curve, "T10Y2Y"),
    }

    snapshot["macro_score"] = calculate_macro_score(snapshot)
    snapshot["macro_regime"] = assign_macro_regime(snapshot["macro_score"])
    snapshot["macro_multiplier"] = assign_macro_multiplier(snapshot["macro_score"])

    return pd.DataFrame([snapshot])


def calculate_macro_score(snapshot: dict) -> float:
    score = 0.0

    unemployment_rate = snapshot["unemployment_rate"]
    gdp_growth_yoy = snapshot["gdp_growth_yoy"]
    inflation_yoy = snapshot["inflation_yoy"]
    fed_funds_rate = snapshot["fed_funds_rate"]
    yield_curve_10y2y = snapshot["yield_curve_10y2y"]

    if unemployment_rate >= 7.0:
        score += 1.2
    elif unemployment_rate >= 5.5:
        score += 0.8
    elif unemployment_rate >= 4.5:
        score += 0.4

    if gdp_growth_yoy <= 0.0:
        score += 1.2
    elif gdp_growth_yoy <= 1.0:
        score += 0.8
    elif gdp_growth_yoy <= 2.0:
        score += 0.3

    if inflation_yoy >= 6.0:
        score += 1.0
    elif inflation_yoy >= 4.0:
        score += 0.6
    elif inflation_yoy >= 3.0:
        score += 0.3

    if fed_funds_rate >= 6.0:
        score += 0.8
    elif fed_funds_rate >= 4.5:
        score += 0.4

    if yield_curve_10y2y <= 0.0:
        score += 0.7
    elif yield_curve_10y2y <= 0.5:
        score += 0.3

    return round(score, 2)


def assign_macro_regime(macro_score: float) -> str:
    if macro_score <= 1.0:
        return "Favorable"
    if macro_score <= 2.0:
        return "Stable"
    if macro_score <= 3.0:
        return "Elevated"
    if macro_score <= 4.0:
        return "Stress"
    return "Severe Stress"


def assign_macro_multiplier(macro_score: float) -> float:
    if macro_score <= 1.0:
        return 0.95
    if macro_score <= 2.0:
        return 1.00
    if macro_score <= 3.0:
        return 1.15
    if macro_score <= 4.0:
        return 1.35
    return 1.60


def assign_risk_band(probability: float) -> str:
    if probability < 0.10:
        return "Low"
    if probability < 0.25:
        return "Medium"
    if probability < 0.45:
        return "High"
    return "Critical"


def assign_recommendation(risk_band: str) -> str:
    if risk_band == "Low":
        return "Approve"
    if risk_band in ["Medium", "High"]:
        return "Review"
    return "Reject"


def build_macro_adjusted_predictions(
    customer_predictions: pd.DataFrame,
    macro_snapshot: pd.DataFrame,
) -> pd.DataFrame:
    snapshot = macro_snapshot.iloc[0]
    adjusted = customer_predictions.copy()

    adjusted["macro_snapshot_date"] = snapshot["snapshot_date"]
    adjusted["macro_regime"] = snapshot["macro_regime"]
    adjusted["macro_score"] = snapshot["macro_score"]
    adjusted["macro_multiplier"] = snapshot["macro_multiplier"]
    adjusted["macro_adjusted_default_probability"] = np.minimum(
        adjusted[BASE_PD_COL] * adjusted["macro_multiplier"],
        0.95,
    )
    adjusted["macro_pd_change"] = (
        adjusted["macro_adjusted_default_probability"] - adjusted[BASE_PD_COL]
    )
    adjusted["macro_adjusted_risk_band"] = adjusted[
        "macro_adjusted_default_probability"
    ].apply(assign_risk_band)
    adjusted["macro_adjusted_recommendation"] = adjusted[
        "macro_adjusted_risk_band"
    ].apply(assign_recommendation)

    return adjusted


def add_scenario_probabilities(predictions: pd.DataFrame) -> pd.DataFrame:
    scenario_df = predictions.copy()

    for scenario_name, scenario_config in SCENARIOS.items():
        multiplier = scenario_config["macro_multiplier"]

        probability_col = f"{scenario_name}_default_probability"
        change_col = f"{scenario_name}_pd_change"
        band_col = f"{scenario_name}_risk_band"

        scenario_df[probability_col] = np.minimum(
            scenario_df[BASE_PD_COL] * multiplier,
            0.95,
        )
        scenario_df[change_col] = scenario_df[probability_col] - scenario_df[BASE_PD_COL]
        scenario_df[band_col] = scenario_df[probability_col].apply(assign_risk_band)

    return scenario_df


def build_scenario_summary(predictions: pd.DataFrame) -> pd.DataFrame:
    rows = []

    scenario_columns = {
        "current_macro": "macro_adjusted_default_probability",
        "baseline": "baseline_default_probability",
        "recovery": "recovery_default_probability",
        "mild_stress": "mild_stress_default_probability",
        "severe_stress": "severe_stress_default_probability",
    }

    for scenario_name, probability_col in scenario_columns.items():
        bands = predictions[probability_col].apply(assign_risk_band)
        recommendations = bands.apply(assign_recommendation)

        rows.append(
            {
                "scenario": scenario_name,
                "avg_default_probability": predictions[probability_col].mean(),
                "min_default_probability": predictions[probability_col].min(),
                "max_default_probability": predictions[probability_col].max(),
                "low_count": int((bands == "Low").sum()),
                "medium_count": int((bands == "Medium").sum()),
                "high_count": int((bands == "High").sum()),
                "critical_count": int((bands == "Critical").sum()),
                "approve_count": int((recommendations == "Approve").sum()),
                "review_count": int((recommendations == "Review").sum()),
                "reject_count": int((recommendations == "Reject").sum()),
            }
        )

    return pd.DataFrame(rows)


def main() -> None:
    ml_root = Path(__file__).resolve().parent
    raw_macro_dir = ml_root / "data" / "raw" / "fred_macro"
    processed_dir = ml_root / "data" / "processed"
    exports_dir = ml_root / "data" / "exports"

    customer_predictions_path = exports_dir / "customer_risk_predictions.csv"
    macro_snapshot_path = processed_dir / "latest_macro_snapshot.csv"
    scenario_summary_path = processed_dir / "scenario_summary.csv"
    macro_predictions_path = exports_dir / "macro_adjusted_risk_predictions.csv"

    processed_dir.mkdir(parents=True, exist_ok=True)
    exports_dir.mkdir(parents=True, exist_ok=True)

    customer_predictions = pd.read_csv(customer_predictions_path)
    macro_snapshot = build_macro_snapshot(raw_macro_dir)
    macro_adjusted_predictions = build_macro_adjusted_predictions(
        customer_predictions,
        macro_snapshot,
    )
    macro_adjusted_predictions = add_scenario_probabilities(macro_adjusted_predictions)
    scenario_summary = build_scenario_summary(macro_adjusted_predictions)

    macro_snapshot.to_csv(macro_snapshot_path, index=False)
    scenario_summary.to_csv(scenario_summary_path, index=False)
    macro_adjusted_predictions.to_csv(macro_predictions_path, index=False)

    print("Macro adjustment complete.")
    print(macro_snapshot)
    print(scenario_summary)
    print("Wrote:", macro_snapshot_path)
    print("Wrote:", scenario_summary_path)
    print("Wrote:", macro_predictions_path)


if __name__ == "__main__":
    main()
