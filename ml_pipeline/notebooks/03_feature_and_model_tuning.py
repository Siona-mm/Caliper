# %%
from pathlib import Path

import numpy as np
import pandas as pd

from sklearn.ensemble import GradientBoostingClassifier, RandomForestClassifier
from sklearn.metrics import (
    accuracy_score,
    average_precision_score,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import train_test_split

try:
    from xgboost import XGBClassifier
except ImportError:
    XGBClassifier = None


RANDOM_STATE = 42
TARGET = "default_next_month"


# %%
def find_ml_pipeline_root(start: Path) -> Path:
    current = start.resolve()

    for candidate in [current, *current.parents]:
        if candidate.name == "ml_pipeline":
            return candidate
        if (candidate / "ml_pipeline").exists():
            return candidate / "ml_pipeline"
    raise FileNotFoundError("Could not find ml_pipeline folder.")


ML_ROOT = find_ml_pipeline_root(Path.cwd())
DATA_PATH = ML_ROOT / "data" / "raw" / "uci_credit_default.csv"
PROCESSED_DIR = ML_ROOT / "data" / "processed"

PROCESSED_DIR.mkdir(parents=True, exist_ok=True)

print("ML root:", ML_ROOT)
print("Data path:", DATA_PATH)


# %%
df_raw = pd.read_csv(DATA_PATH)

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

df = df_raw.rename(columns=column_map).copy()

if TARGET not in df.columns:
    for candidate in ["Y", "default.payment.next.month", "default payment next month"]:
        if candidate in df.columns:
            df = df.rename(columns={candidate: TARGET})
            break

if TARGET not in df.columns:
    raise ValueError(f"Target column not found. Columns: {df.columns.tolist()}")

print("Shape:", df.shape)
print(df[TARGET].value_counts(normalize=True).round(4))


# %%
pay_status_cols = ["pay_0", "pay_2", "pay_3", "pay_4", "pay_5", "pay_6"]
bill_cols = ["bill_amt1", "bill_amt2", "bill_amt3", "bill_amt4", "bill_amt5", "bill_amt6"]
payment_cols = ["pay_amt1", "pay_amt2", "pay_amt3", "pay_amt4", "pay_amt5", "pay_amt6"]


def add_features(source_df: pd.DataFrame) -> pd.DataFrame:
    model_df = source_df.copy()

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
    model_df["latest_utilization"] = model_df["bill_amt1"] / model_df["limit_bal"].replace(0, np.nan)
    model_df["avg_utilization"] = model_df["avg_bill_amount"] / model_df["limit_bal"].replace(0, np.nan)
    model_df["total_bill_to_limit"] = model_df["total_bill_amount"] / model_df["limit_bal"].replace(0, np.nan)

    model_df["avg_payment_amount"] = model_df[payment_cols].mean(axis=1)
    model_df["total_payment_amount"] = model_df[payment_cols].sum(axis=1)
    model_df["std_payment_amount"] = model_df[payment_cols].std(axis=1)
    model_df["payment_trend"] = model_df["pay_amt1"] - model_df["pay_amt6"]
    model_df["payment_to_bill_ratio"] = model_df["total_payment_amount"] / model_df["total_bill_amount"].replace(0, np.nan)
    model_df["recent_payment_coverage"] = model_df["pay_amt1"] / model_df["bill_amt1"].replace(0, np.nan)

    model_df["age_to_limit"] = model_df["age"] / model_df["limit_bal"].replace(0, np.nan)

    return model_df.replace([np.inf, -np.inf], np.nan).fillna(0)


model_df = add_features(df)

feature_cols = [column for column in model_df.columns if column != TARGET]

X = model_df[feature_cols]
y = model_df[TARGET].astype(int)

print("Feature count:", len(feature_cols))
print("X shape:", X.shape)
print("y shape:", y.shape)


# %%
X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=RANDOM_STATE,
    stratify=y,
)

print("Train shape:", X_train.shape)
print("Test shape:", X_test.shape)


# %%
models = {
    "gradient_boosting_default": GradientBoostingClassifier(random_state=RANDOM_STATE),
    "gradient_boosting_tuned": GradientBoostingClassifier(
        n_estimators=300,
        learning_rate=0.03,
        max_depth=3,
        min_samples_leaf=30,
        subsample=0.85,
        random_state=RANDOM_STATE,
    ),
    "random_forest_tuned": RandomForestClassifier(
        n_estimators=400,
        max_depth=10,
        min_samples_leaf=25,
        class_weight="balanced",
        random_state=RANDOM_STATE,
        n_jobs=-1,
    ),
}

if XGBClassifier is not None:
    models["xgboost_tuned"] = XGBClassifier(
        n_estimators=500,
        max_depth=3,
        learning_rate=0.03,
        subsample=0.85,
        colsample_bytree=0.85,
        eval_metric="logloss",
        random_state=RANDOM_STATE,
        n_jobs=-1,
    )


# %%
def evaluate_model(model_name: str, model, threshold: float = 0.35) -> dict:
    model.fit(X_train, y_train)

    probabilities = model.predict_proba(X_test)[:, 1]
    predictions = (probabilities >= threshold).astype(int)

    return {
        "model": model_name,
        "threshold": threshold,
        "roc_auc": roc_auc_score(y_test, probabilities),
        "avg_precision": average_precision_score(y_test, probabilities),
        "accuracy": accuracy_score(y_test, predictions),
        "precision": precision_score(y_test, predictions, zero_division=0),
        "recall": recall_score(y_test, predictions, zero_division=0),
        "f1": f1_score(y_test, predictions, zero_division=0),
    }


results = []

for model_name, model in models.items():
    print("Training:", model_name)
    results.append(evaluate_model(model_name, model))

results_df = pd.DataFrame(results).sort_values("roc_auc", ascending=False)

print(results_df)

results_path = PROCESSED_DIR / "model_tuning_results.csv"
results_df.to_csv(results_path, index=False)

print("Wrote:", results_path)


# %%
best_model_name = results_df.iloc[0]["model"]
best_model = models[best_model_name]

best_model.fit(X_train, y_train)
best_probabilities = best_model.predict_proba(X_test)[:, 1]

threshold_rows = []

for threshold in np.round(np.arange(0.10, 0.61, 0.05), 2):
    predictions = (best_probabilities >= threshold).astype(int)

    threshold_rows.append(
        {
            "model": best_model_name,
            "threshold": threshold,
            "accuracy": accuracy_score(y_test, predictions),
            "precision": precision_score(y_test, predictions, zero_division=0),
            "recall": recall_score(y_test, predictions, zero_division=0),
            "f1": f1_score(y_test, predictions, zero_division=0),
        }
    )

threshold_df = pd.DataFrame(threshold_rows)

print("Best model:", best_model_name)
print(threshold_df)

threshold_path = PROCESSED_DIR / "best_model_threshold_results.csv"
threshold_df.to_csv(threshold_path, index=False)

print("Wrote:", threshold_path)


# %%
if hasattr(best_model, "feature_importances_"):
    importance_df = (
        pd.DataFrame(
            {
                "feature": feature_cols,
                "importance": best_model.feature_importances_,
            }
        )
        .sort_values("importance", ascending=False)
        .reset_index(drop=True)
    )

    importance_path = PROCESSED_DIR / "model_tuning_feature_importance.csv"
    importance_df.to_csv(importance_path, index=False)

    print(importance_df.head(20))
    print("Wrote:", importance_path)
