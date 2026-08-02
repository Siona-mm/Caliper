from pathlib import Path

import mlflow.sklearn
import numpy as np
import pandas as pd

from train_and_export import (
    CHOSEN_THRESHOLD,
    TARGET,
    add_features,
    assign_recommendation,
    assign_risk_band,
    load_data,
    rename_columns,
)


MODEL_NAME = "caliper-credit-risk"
MODEL_ALIAS = "champion"
EXPECTED_ROW_COUNT = 30000


def build_predictions(
    source_df: pd.DataFrame,
    model,
) -> pd.DataFrame:
    renamed_df = rename_columns(source_df)
    model_df = add_features(renamed_df)

    if TARGET not in model_df.columns:
        raise ValueError(f"Missing target column: {TARGET}")

    X = model_df.drop(columns=[TARGET])
    y = model_df[TARGET]

    probabilities = model.predict_proba(X)[:, 1]
    predicted_defaults = (probabilities >= CHOSEN_THRESHOLD).astype(int)

    predictions_df = renamed_df[
        [
            "limit_bal",
            "sex",
            "education",
            "marriage",
            "age",
        ]
    ].copy()

    predictions_df.insert(0, "customer_id", np.arange(1, len(predictions_df) + 1))
    predictions_df["actual_default_next_month"] = y.values
    predictions_df["base_default_probability"] = probabilities
    predictions_df["predicted_default"] = predicted_defaults
    predictions_df["risk_band"] = predictions_df["base_default_probability"].apply(
        assign_risk_band
    )
    predictions_df["decision_recommendation"] = predictions_df["risk_band"].apply(
        assign_recommendation
    )

    return predictions_df


def validate_predictions(predictions_df: pd.DataFrame) -> None:
    if len(predictions_df) != EXPECTED_ROW_COUNT:
        raise ValueError(
            f"Expected {EXPECTED_ROW_COUNT} prediction rows, "
            f"but found {len(predictions_df)}"
        )

    if predictions_df.isna().any().any():
        raise ValueError("Prediction output contains null values")

    probabilities = predictions_df["base_default_probability"]
    if not probabilities.between(0, 1).all():
        raise ValueError("Default probabilities must be between 0 and 1")

    expected_predictions = (
        probabilities >= CHOSEN_THRESHOLD
    ).astype(int)

    if not predictions_df["predicted_default"].equals(expected_predictions):
        raise ValueError("Predicted defaults do not match the chosen threshold")


def main() -> None:
    project_dir = Path(__file__).resolve().parent
    raw_path = project_dir / "data" / "raw" / "default of credit card clients.xls"
    output_path = project_dir / "data" / "exports" / "customer_risk_predictions.csv"

    model_uri = f"models:/{MODEL_NAME}@{MODEL_ALIAS}"
    model = mlflow.sklearn.load_model(model_uri)

    raw_df = load_data(raw_path)
    predictions_df = build_predictions(raw_df, model)
    validate_predictions(predictions_df)

    output_path.parent.mkdir(parents=True, exist_ok=True)
    predictions_df.to_csv(output_path, index=False)

    print(f"Loaded registered model: {model_uri}")
    print(f"Wrote predictions: {output_path}")
    print(f"Prediction rows: {len(predictions_df)}")


if __name__ == "__main__":
    main()
