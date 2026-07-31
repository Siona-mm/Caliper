import os
from pathlib import Path

import mlflow
import mlflow.sklearn
import numpy as np
import pandas as pd
from sklearn.ensemble import GradientBoostingClassifier
from sklearn.metrics import (
    accuracy_score,
    average_precision_score,
    brier_score_loss,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import (
    StratifiedKFold,
    cross_val_predict,
    cross_validate,
    train_test_split,
)

RANDOM_STATE = 42
TARGET = "default_next_month"
CHOSEN_THRESHOLD = 0.25
THRESHOLDS_TO_EVALUATE = [0.15, 0.20, 0.25, 0.30, 0.35]
CALIBRATION_BIN_COUNT = 10
TEST_SIZE = 0.20
MLFLOW_EXPERIMENT_NAME = "caliper-credit-risk"


def load_data(path: Path) -> pd.DataFrame:
    return pd.read_csv(path)


def rename_columns(df: pd.DataFrame) -> pd.DataFrame:
    column_map = {
        "X1": "limit_bal",
        "X2": "sex",
        "X3": "education",
        "X4": "marriage",
        "X5": "age",
        "X6": "pay_0",
        "X7": "pay_2",
        "X8": "pay_3",
        "X9": "pay_4",
        "X10": "pay_5",
        "X11": "pay_6",
        "X12": "bill_amt1",
        "X13": "bill_amt2",
        "X14": "bill_amt3",
        "X15": "bill_amt4",
        "X16": "bill_amt5",
        "X17": "bill_amt6",
        "X18": "pay_amt1",
        "X19": "pay_amt2",
        "X20": "pay_amt3",
        "X21": "pay_amt4",
        "X22": "pay_amt5",
        "X23": "pay_amt6",
    }

    df = df.rename(columns=column_map).copy()

    if TARGET not in df.columns:
        for candidate in ["Y", "default.payment.next.month", "default payment next month"]:
            if candidate in df.columns:
                df = df.rename(columns={candidate: TARGET})
                break

    return df


def add_features(df: pd.DataFrame) -> pd.DataFrame:
    pay_status_cols = ["pay_0", "pay_2", "pay_3", "pay_4", "pay_5", "pay_6"]
    bill_cols = ["bill_amt1", "bill_amt2", "bill_amt3", "bill_amt4", "bill_amt5", "bill_amt6"]
    payment_cols = ["pay_amt1", "pay_amt2", "pay_amt3", "pay_amt4", "pay_amt5", "pay_amt6"]

    model_df = df.copy()

    model_df["max_repayment_delay"] = model_df[pay_status_cols].max(axis=1)
    model_df["months_with_delay"] = (model_df[pay_status_cols] > 0).sum(axis=1)
    model_df["months_with_severe_delay"] = (model_df[pay_status_cols] >= 2).sum(axis=1)
    model_df["has_any_delay"] = (model_df[pay_status_cols] > 0).any(axis=1).astype(int)
    model_df["has_severe_delay"] = (model_df[pay_status_cols] >= 2).any(axis=1).astype(int)
    model_df["avg_repayment_status"] = model_df[pay_status_cols].mean(axis=1)
    model_df["recent_repayment_status"] = model_df[["pay_0", "pay_2", "pay_3"]].mean(axis=1)

    model_df["avg_bill_amount"] = model_df[bill_cols].mean(axis=1)
    model_df["total_bill_amount"] = model_df[bill_cols].sum(axis=1)
    model_df["std_bill_amount"] = model_df[bill_cols].std(axis=1)
    model_df["bill_trend"] = model_df["bill_amt1"] - model_df["bill_amt6"]

    model_df["avg_payment_amount"] = model_df[payment_cols].mean(axis=1)
    model_df["total_payment_amount"] = model_df[payment_cols].sum(axis=1)
    model_df["std_payment_amount"] = model_df[payment_cols].std(axis=1)
    model_df["payment_trend"] = model_df["pay_amt1"] - model_df["pay_amt6"]

    model_df["latest_utilization"] = (
        model_df["bill_amt1"] / model_df["limit_bal"].replace(0, np.nan)
    )
    model_df["avg_utilization"] = (
        model_df["avg_bill_amount"] / model_df["limit_bal"].replace(0, np.nan)
    )
    model_df["payment_to_bill_ratio"] = (
        model_df["total_payment_amount"] / model_df["total_bill_amount"].replace(0, np.nan)
    )
    model_df["total_bill_to_limit"] = (
        model_df["total_bill_amount"] / model_df["limit_bal"].replace(0, np.nan)
    )
    model_df["recent_payment_coverage"] = (
        model_df["pay_amt1"] / model_df["bill_amt1"].replace(0, np.nan)
    )
    model_df["age_to_limit"] = model_df["age"] / model_df["limit_bal"].replace(0, np.nan)

    model_df = model_df.replace([np.inf, -np.inf], np.nan).fillna(0)

    return model_df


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


def evaluate_thresholds(
    y_true: pd.Series,
    probabilities: np.ndarray,
    thresholds: list[float],
) -> pd.DataFrame:
    results = []

    for threshold in thresholds:
        predictions = (probabilities >= threshold).astype(int)
        true_negatives, false_positives, false_negatives, true_positives = (
            confusion_matrix(
                y_true,
                predictions,
                labels=[0, 1],
            ).ravel()
        )

        results.append(
            {
                "threshold": threshold,
                "accuracy": accuracy_score(y_true, predictions),
                "precision": precision_score(
                    y_true,
                    predictions,
                    zero_division=0,
                ),
                "recall": recall_score(
                    y_true,
                    predictions,
                    zero_division=0,
                ),
                "f1": f1_score(
                    y_true,
                    predictions,
                    zero_division=0,
                ),
                "predicted_default_count": int(predictions.sum()),
                "true_positive_count": int(true_positives),
                "false_positive_count": int(false_positives),
                "false_negative_count": int(false_negatives),
                "true_negative_count": int(true_negatives),
            }
        )

    return pd.DataFrame(results)


def build_calibration_report(
    y_true: pd.Series,
    probabilities: np.ndarray,
    bin_count: int,
) -> pd.DataFrame:
    calibration_data = pd.DataFrame(
        {
            "predicted_probability": probabilities,
            "actual_default": y_true.to_numpy(),
        }
    )

    calibration_data["bin_index"] = np.floor(
        calibration_data["predicted_probability"] * bin_count
    ).astype(int)
    calibration_data["bin_index"] = calibration_data["bin_index"].clip(
        lower=0,
        upper=bin_count - 1,
    )

    report = (
        calibration_data.groupby("bin_index", as_index=False)
        .agg(
            sample_count=("actual_default", "size"),
            mean_predicted_probability=(
                "predicted_probability",
                "mean",
            ),
            actual_default_rate=("actual_default", "mean"),
        )
        .sort_values("bin_index")
        .reset_index(drop=True)
    )

    report["bin_lower_bound"] = report["bin_index"] / bin_count
    report["bin_upper_bound"] = (
        report["bin_index"] + 1
    ) / bin_count
    report["calibration_gap"] = (
        report["actual_default_rate"]
        - report["mean_predicted_probability"]
    )
    report["absolute_calibration_gap"] = report[
        "calibration_gap"
    ].abs()

    return report[
        [
            "bin_index",
            "bin_lower_bound",
            "bin_upper_bound",
            "sample_count",
            "mean_predicted_probability",
            "actual_default_rate",
            "calibration_gap",
            "absolute_calibration_gap",
        ]
    ]


def log_mlflow_run(
    model: GradientBoostingClassifier,
    metrics: dict[str, str | float],
    training_features: pd.DataFrame,
    processed_dir: Path,
) -> None:
    tracking_uri = os.getenv(
        "MLFLOW_TRACKING_URI",
        "http://127.0.0.1:5000",
    )

    mlflow.set_tracking_uri(tracking_uri)
    mlflow.set_experiment(MLFLOW_EXPERIMENT_NAME)

    parameters = {
        "model_type": type(model).__name__,
        "n_estimators": model.n_estimators,
        "learning_rate": model.learning_rate,
        "max_depth": model.max_depth,
        "min_samples_leaf": model.min_samples_leaf,
        "subsample": model.subsample,
        "test_size": TEST_SIZE,
        "random_state": RANDOM_STATE,
        "decision_threshold": CHOSEN_THRESHOLD,
        "calibration_bin_count": CALIBRATION_BIN_COUNT,
    }

    evaluation_metrics = {
        "cv_train_roc_auc_mean": float(
            metrics["cv_train_roc_auc_mean"]
        ),
        "cv_roc_auc_mean": float(metrics["cv_roc_auc_mean"]),
        "cv_roc_auc_std": float(metrics["cv_roc_auc_std"]),
        "cv_roc_auc_gap": float(metrics["cv_roc_auc_gap"]),
        "cv_train_average_precision_mean": float(
            metrics["cv_train_average_precision_mean"]
        ),
        "cv_average_precision_mean": float(
            metrics["cv_average_precision_mean"]
        ),
        "cv_average_precision_std": float(
            metrics["cv_average_precision_std"]
        ),
        "cv_average_precision_gap": float(
            metrics["cv_average_precision_gap"]
        ),
        "cv_brier_score": float(metrics["cv_brier_score"]),
        "cv_baseline_brier_score": float(
            metrics["cv_baseline_brier_score"]
        ),
        "cv_brier_skill_score": float(
            metrics["cv_brier_skill_score"]
        ),
        "cv_expected_calibration_error": float(
            metrics["cv_expected_calibration_error"]
        ),
        "roc_auc": float(metrics["roc_auc"]),
        "average_precision": float(metrics["avg_precision"]),
        "accuracy": float(metrics["accuracy"]),
        "precision": float(metrics["precision"]),
        "recall": float(metrics["recall"]),
        "f1": float(metrics["f1"]),
    }

    with mlflow.start_run(run_name="gradient-boosting"):
        mlflow.log_params(parameters)
        mlflow.log_metrics(evaluation_metrics)

        mlflow.set_tags(
            {
                "dataset": "uci_credit_default",
                "target": TARGET,
                "pipeline": "caliper_model_training",
            }
        )

        mlflow.log_artifact(
            str(processed_dir / "model_metrics.csv"),
            artifact_path="reports",
        )
        mlflow.log_artifact(
            str(processed_dir / "feature_importance.csv"),
            artifact_path="reports",
        )
        mlflow.log_artifact(
            str(processed_dir / "threshold_evaluation.csv"),
            artifact_path="reports",
        )
        mlflow.log_artifact(
            str(processed_dir / "calibration_report.csv"),
            artifact_path="reports",
        )

        mlflow.sklearn.log_model(
            sk_model=model,
            name="credit-risk-model",
            input_example=training_features.head(5),
        )


def main() -> None:
    ml_root = Path(__file__).resolve().parent

    raw_path = ml_root / "data" / "raw" / "uci_credit_default.csv"
    processed_dir = ml_root / "data" / "processed"
    exports_dir = ml_root / "data" / "exports"

    processed_dir.mkdir(parents=True, exist_ok=True)
    exports_dir.mkdir(parents=True, exist_ok=True)

    df_raw = load_data(raw_path)
    df = rename_columns(df_raw)

    if TARGET not in df.columns:
        raise ValueError(f"Missing target column: {TARGET}")

    model_df = add_features(df)

    feature_cols = [column for column in model_df.columns if column != TARGET]

    X = model_df[feature_cols]
    y = model_df[TARGET].astype(int)

    X_development, X_test, y_development, y_test = train_test_split(
        X,
        y,
        test_size=TEST_SIZE,
        random_state=RANDOM_STATE,
        stratify=y,
    )

    model = GradientBoostingClassifier(
        n_estimators=300,
        learning_rate=0.03,
        max_depth=3,
        min_samples_leaf=60,
        subsample=0.85,
        random_state=RANDOM_STATE,
    )

    cross_validation = StratifiedKFold(
        n_splits=5,
        shuffle=True,
        random_state=RANDOM_STATE,
    )

    cv_results = cross_validate(
        model,
        X_development,
        y_development,
        cv=cross_validation,
        scoring={
            "roc_auc": "roc_auc",
            "average_precision": "average_precision",
        },
        return_train_score=True,
    )

    cv_probabilities = cross_val_predict(
        model,
        X_development,
        y_development,
        cv=cross_validation,
        method="predict_proba",
    )[:, 1]

    threshold_evaluation_df = evaluate_thresholds(
        y_development,
        cv_probabilities,
        THRESHOLDS_TO_EVALUATE,
    )
    threshold_evaluation_df.to_csv(
        processed_dir / "threshold_evaluation.csv",
        index=False,
    )

    calibration_report_df = build_calibration_report(
        y_development,
        cv_probabilities,
        CALIBRATION_BIN_COUNT,
    )
    calibration_report_df.to_csv(
        processed_dir / "calibration_report.csv",
        index=False,
    )

    cv_brier_score = brier_score_loss(
        y_development,
        cv_probabilities,
    )
    baseline_probabilities = np.full(
        len(y_development),
        y_development.mean(),
    )
    cv_baseline_brier_score = brier_score_loss(
        y_development,
        baseline_probabilities,
    )
    cv_brier_skill_score = (
        1 - cv_brier_score / cv_baseline_brier_score
    )
    cv_expected_calibration_error = np.average(
        calibration_report_df["absolute_calibration_gap"],
        weights=calibration_report_df["sample_count"],
    )

    print(f"CV Brier score: {cv_brier_score:.4f}")
    print(
        "CV baseline Brier score: "
        f"{cv_baseline_brier_score:.4f}"
    )
    print(
        "CV Brier skill score: "
        f"{cv_brier_skill_score:.4f}"
    )
    print(
        "CV expected calibration error: "
        f"{cv_expected_calibration_error:.4f}"
    )

    cv_train_roc_auc_mean = cv_results["train_roc_auc"].mean()
    cv_roc_auc_mean = cv_results["test_roc_auc"].mean()
    cv_roc_auc_std = cv_results["test_roc_auc"].std()
    cv_roc_auc_gap = cv_train_roc_auc_mean - cv_roc_auc_mean

    cv_train_average_precision_mean = cv_results[
        "train_average_precision"
    ].mean()
    cv_average_precision_mean = cv_results[
        "test_average_precision"
    ].mean()
    cv_average_precision_std = cv_results[
        "test_average_precision"
    ].std()
    cv_average_precision_gap = (
        cv_train_average_precision_mean
        - cv_average_precision_mean
    )

    print(
        f"CV training ROC AUC: {cv_train_roc_auc_mean:.4f}"
    )
    print(
        f"CV validation ROC AUC: {cv_roc_auc_mean:.4f} "
        f"+/- {cv_roc_auc_std:.4f}"
    )
    print(
        f"CV ROC AUC gap: {cv_roc_auc_gap:.4f}"
    )
    print(
        "CV training average precision: "
        f"{cv_train_average_precision_mean:.4f}"
    )
    print(
        "CV validation average precision: "
        f"{cv_average_precision_mean:.4f} "
        f"+/- {cv_average_precision_std:.4f}"
    )
    print(
        "CV average precision gap: "
        f"{cv_average_precision_gap:.4f}"
    )

    model.fit(X_development, y_development)

    test_probabilities = model.predict_proba(X_test)[:, 1]
    test_predictions = (test_probabilities >= CHOSEN_THRESHOLD).astype(int)

    metrics = {
        "model": "gradient_boosting_tuned",
        "threshold": CHOSEN_THRESHOLD,
        "cv_train_roc_auc_mean": cv_train_roc_auc_mean,
        "cv_roc_auc_mean": cv_roc_auc_mean,
        "cv_roc_auc_std": cv_roc_auc_std,
        "cv_roc_auc_gap": cv_roc_auc_gap,
        "cv_train_average_precision_mean": (
            cv_train_average_precision_mean
        ),
        "cv_average_precision_mean": cv_average_precision_mean,
        "cv_average_precision_std": cv_average_precision_std,
        "cv_average_precision_gap": cv_average_precision_gap,
        "cv_brier_score": cv_brier_score,
        "cv_baseline_brier_score": cv_baseline_brier_score,
        "cv_brier_skill_score": cv_brier_skill_score,
        "cv_expected_calibration_error": (
            cv_expected_calibration_error
        ),
        "roc_auc": roc_auc_score(y_test, test_probabilities),
        "avg_precision": average_precision_score(y_test, test_probabilities),
        "accuracy": accuracy_score(y_test, test_predictions),
        "precision": precision_score(y_test, test_predictions, zero_division=0),
        "recall": recall_score(y_test, test_predictions, zero_division=0),
        "f1": f1_score(y_test, test_predictions, zero_division=0),
    }

    metrics_df = pd.DataFrame([metrics])
    metrics_df.to_csv(processed_dir / "model_metrics.csv", index=False)

    feature_importance_df = (
        pd.DataFrame(
            {
                "feature": feature_cols,
                "importance": model.feature_importances_,
            }
        )
        .sort_values("importance", ascending=False)
        .reset_index(drop=True)
    )

    feature_importance_df.to_csv(
        processed_dir / "feature_importance.csv",
        index=False,
    )

    all_probabilities = model.predict_proba(X)[:, 1]
    all_predictions = (all_probabilities >= CHOSEN_THRESHOLD).astype(int)

    predictions_df = df[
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
    predictions_df["base_default_probability"] = all_probabilities
    predictions_df["predicted_default"] = all_predictions

    predictions_df["risk_band"] = predictions_df["base_default_probability"].apply(
        assign_risk_band
    )
    predictions_df["decision_recommendation"] = predictions_df["risk_band"].apply(
        assign_recommendation
    )

    predictions_df.to_csv(
        exports_dir / "customer_risk_predictions.csv",
        index=False,
    )

    log_mlflow_run(
        model,
        metrics,
        X_development,
        processed_dir,
    )

    print("Training complete.")
    print("Wrote:", processed_dir / "model_metrics.csv")
    print("Wrote:", processed_dir / "feature_importance.csv")
    print("Wrote:", processed_dir / "threshold_evaluation.csv")
    print("Wrote:", processed_dir / "calibration_report.csv")
    print("Wrote:", exports_dir / "customer_risk_predictions.csv")


if __name__ == "__main__":
    main()
