import os
from pathlib import Path

import mlflow
import numpy as np

from train_and_export import (
    TARGET,
    add_features,
    load_data,
    rename_columns,
)

MODEL_NAME = "caliper-credit-risk"
MODEL_ALIAS = "candidate"


def main() -> None:
    tracking_uri = os.getenv(
        "MLFLOW_TRACKING_URI",
        "http://127.0.0.1:5000",
    )
    mlflow.set_tracking_uri(tracking_uri)

    model_uri = f"models:/{MODEL_NAME}@{MODEL_ALIAS}"
    print(f"Loading model: {model_uri}")

    registered_model = mlflow.pyfunc.load_model(model_uri)

    ml_root = Path(__file__).resolve().parent
    raw_path = (
        ml_root
        / "data"
        / "raw"
        / "uci_credit_default.csv"
    )

    raw_df = load_data(raw_path)
    renamed_df = rename_columns(raw_df)
    model_df = add_features(renamed_df)

    feature_columns = [
        column
        for column in model_df.columns
        if column != TARGET
    ]
    sample_features = model_df[feature_columns].head(5)

    predictions = registered_model.predict(sample_features)
    predictions = np.asarray(predictions)

    if len(predictions) != len(sample_features):
        raise ValueError(
            "Prediction count does not match input row count"
        )

    if not np.isfinite(predictions).all():
        raise ValueError("Model returned invalid predictions")

    print("Model loaded successfully.")
    print("Input rows:", len(sample_features))
    print("Predictions:", predictions.tolist())


if __name__ == "__main__":
    main()
