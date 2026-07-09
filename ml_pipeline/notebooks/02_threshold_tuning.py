from pathlib import Path

import numpy as np
import pandas as pd

from sklearn.ensemble import GradientBoostingClassifier
from sklearn.metrics import (
    accuracy_score,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import train_test_split

RANDOM_STATE = 42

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

print("Data path:", DATA_PATH)

df_raw = pd.read_csv(DATA_PATH)

print("Raw shape:", df_raw.shape)
print(df_raw.head())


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

target = "default_next_month"

print(df[target].value_counts())

pay_status_cols = ["pay_0", "pay_2", "pay_3", "pay_4", "pay_5", "pay_6"]
bill_cols = ["bill_amt1", "bill_amt2", "bill_amt3", "bill_amt4", "bill_amt5", "bill_amt6"]
payment_cols = ["pay_amt1", "pay_amt2", "pay_amt3", "pay_amt4", "pay_amt5", "pay_amt6"]

model_df = df.copy()

model_df["max_repayment_delay"] = model_df[pay_status_cols].max(axis=1)
model_df["months_with_delay"] = (model_df[pay_status_cols] > 0).sum(axis=1)
model_df["avg_bill_amount"] = model_df[bill_cols].mean(axis=1)
model_df["avg_payment_amount"] = model_df[payment_cols].mean(axis=1)
model_df["latest_utilization"] = model_df["bill_amt1"] / model_df["limit_bal"].replace(0, np.nan)

model_df = model_df.replace([np.inf, -np.inf], np.nan).fillna(0)

feature_cols = [column for column in model_df.columns if column != target]

X = model_df[feature_cols]
y = model_df[target].astype(int)

print("X shape:", X.shape)
print("y shape:", y.shape)

X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=RANDOM_STATE,
    stratify=y,
)

print("X train shape:", X_train.shape)
print("X test shape:", X_test.shape)

model = GradientBoostingClassifier(random_state=RANDOM_STATE)

model.fit(X_train, y_train)

default_probabilities = model.predict_proba(X_test)[:, 1]

print(default_probabilities[:10])
print("ROC-AUC:", roc_auc_score(y_test, default_probabilities))

thresholds = np.round(np.arange(0.10, 0.61, 0.05), 2)

rows = []

for threshold in thresholds:
    predictions = (default_probabilities >= threshold).astype(int)

    rows.append(
        {
            "threshold": threshold,
            "accuracy": accuracy_score(y_test, predictions),
            "precision": precision_score(y_test, predictions, zero_division=0),
            "recall": recall_score(y_test, predictions, zero_division=0),
            "f1": f1_score(y_test, predictions, zero_division=0),
        }
    )

threshold_results = pd.DataFrame(rows)

print(threshold_results)

good_thresholds = threshold_results[threshold_results["recall"] >= 0.60]

ranked_good_thresholds = good_thresholds.sort_values("precision", ascending=False)

print(ranked_good_thresholds)

if not ranked_good_thresholds.empty:
    chosen_threshold = ranked_good_thresholds.iloc[0]["threshold"]
else:
    chosen_threshold = 0.35

print("Chosen threshold:", chosen_threshold)

chosen_predictions = (default_probabilities >= chosen_threshold).astype(int)

matrix = confusion_matrix(y_test, chosen_predictions)

print(matrix)

output_path = ML_ROOT / "data" / "processed" / "threshold_tuning_results.csv"
output_path.parent.mkdir(parents=True, exist_ok=True)

threshold_results.to_csv(output_path, index=False)

print("Wrote:", output_path)
