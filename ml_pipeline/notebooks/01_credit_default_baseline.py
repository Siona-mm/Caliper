from pathlib import Path

import numpy as np
import pandas as pd
try:
    from IPython.display import display
except ImportError:
    def display(value):
        print(value)

from sklearn.ensemble import GradientBoostingClassifier, RandomForestClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    accuracy_score,
    average_precision_score,
    classification_report,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler

RANDOM_STATE = 42
pd.set_option("display.max_columns", 80)
pd.set_option("display.width", 140)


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

print("ML root:", ML_ROOT)
print("Data path:", DATA_PATH)
print("Data exists:", DATA_PATH.exists())

if not DATA_PATH.exists():
    raise FileNotFoundError(
        f"Missing dataset: {DATA_PATH}\n"
        "Save uci_credit_default.csv under ml_pipeline/data/raw first."
    )

df_raw = pd.read_csv(DATA_PATH)
df_raw.head()


# %%
print("Shape:", df_raw.shape)
display(df_raw.dtypes)
display(df_raw.isna().sum().sort_values(ascending=False).head(10))


# %%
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

if "default_next_month" not in df.columns:
    for candidate in ["Y", "default.payment.next.month", "default payment next month"]:
        if candidate in df.columns:
            df = df.rename(columns={candidate: "default_next_month"})
            break

df.head()


# %%
target = "default_next_month"
assert target in df.columns, f"Target column not found. Columns: {df.columns.tolist()}"

target_counts = df[target].value_counts().sort_index()
target_rate = df[target].mean()

display(target_counts.rename("count"))
display((target_counts / len(df) * 100).round(2).rename("percent"))
print(f"Default rate: {target_rate:.2%}")


# %%
numeric_summary = df.describe().T
numeric_summary[["mean", "std", "min", "25%", "50%", "75%", "max"]].round(2).head(25)


# %%
pay_status_cols = ["pay_0", "pay_2", "pay_3", "pay_4", "pay_5", "pay_6"]
bill_cols = ["bill_amt1", "bill_amt2", "bill_amt3", "bill_amt4", "bill_amt5", "bill_amt6"]
payment_cols = ["pay_amt1", "pay_amt2", "pay_amt3", "pay_amt4", "pay_amt5", "pay_amt6"]

display(df.groupby(target)[pay_status_cols + ["limit_bal", "age"]].mean().round(2))


# %%
model_df = df.copy()

model_df["max_repayment_delay"] = model_df[pay_status_cols].max(axis=1)
model_df["avg_repayment_status"] = model_df[pay_status_cols].mean(axis=1)
model_df["months_with_delay"] = (model_df[pay_status_cols] > 0).sum(axis=1)
model_df["avg_bill_amount"] = model_df[bill_cols].mean(axis=1)
model_df["std_bill_amount"] = model_df[bill_cols].std(axis=1)
model_df["avg_payment_amount"] = model_df[payment_cols].mean(axis=1)
model_df["total_payment_amount"] = model_df[payment_cols].sum(axis=1)
model_df["latest_utilization"] = model_df["bill_amt1"] / model_df["limit_bal"].replace(0, np.nan)
model_df["avg_utilization"] = model_df["avg_bill_amount"] / model_df["limit_bal"].replace(0, np.nan)
model_df["payment_to_bill_ratio"] = model_df["avg_payment_amount"] / model_df["avg_bill_amount"].replace(0, np.nan)

model_df = model_df.replace([np.inf, -np.inf], np.nan).fillna(0)

feature_cols = [column for column in model_df.columns if column != target]
X = model_df[feature_cols]
y = model_df[target].astype(int)

print("Feature count:", len(feature_cols))
display(model_df[[target, "max_repayment_delay", "months_with_delay", "latest_utilization", "payment_to_bill_ratio"]].head())


# %%
X_train, X_test, y_train, y_test = train_test_split(
    X,
    y,
    test_size=0.2,
    random_state=RANDOM_STATE,
    stratify=y,
)

print("Train:", X_train.shape, "Test:", X_test.shape)
print(f"Train default rate: {y_train.mean():.2%}")
print(f"Test default rate: {y_test.mean():.2%}")


# %%
models = {
    "logistic_regression": Pipeline(
        steps=[
            ("scale", StandardScaler()),
            ("model", LogisticRegression(max_iter=2000, class_weight="balanced", random_state=RANDOM_STATE)),
        ]
    ),
    "random_forest": RandomForestClassifier(
        n_estimators=250,
        max_depth=10,
        min_samples_leaf=20,
        class_weight="balanced",
        random_state=RANDOM_STATE,
        n_jobs=-1,
    ),
    "gradient_boosting": GradientBoostingClassifier(random_state=RANDOM_STATE),
}

try:
    from xgboost import XGBClassifier

    models["xgboost"] = XGBClassifier(
        n_estimators=300,
        max_depth=3,
        learning_rate=0.05,
        subsample=0.9,
        colsample_bytree=0.9,
        eval_metric="logloss",
        random_state=RANDOM_STATE,
        n_jobs=-1,
    )
except Exception as exc:
    print("Skipping XGBoost:", exc)

fitted_models = {}
for name, model in models.items():
    print(f"Training {name}...")
    model.fit(X_train, y_train)
    fitted_models[name] = model

print("Done.")


# %%
def score_model(name, model, threshold=0.5):
    proba = model.predict_proba(X_test)[:, 1]
    pred = (proba >= threshold).astype(int)
    return {
        "model": name,
        "threshold": threshold,
        "roc_auc": roc_auc_score(y_test, proba),
        "avg_precision": average_precision_score(y_test, proba),
        "accuracy": accuracy_score(y_test, pred),
        "precision": precision_score(y_test, pred, zero_division=0),
        "recall": recall_score(y_test, pred, zero_division=0),
        "f1": f1_score(y_test, pred, zero_division=0),
    }


metrics = []
for model_name, model in fitted_models.items():
    metrics.append(score_model(model_name, model, threshold=0.50))
    metrics.append(score_model(model_name, model, threshold=0.35))

metrics_df = pd.DataFrame(metrics).sort_values(["roc_auc", "recall"], ascending=False)
display(metrics_df.round(4))


# %%
best_model_name = (
    metrics_df.drop_duplicates("model")
    .sort_values("roc_auc", ascending=False)
    .iloc[0]["model"]
)
best_model = fitted_models[best_model_name]
best_proba = best_model.predict_proba(X_test)[:, 1]
best_pred = (best_proba >= 0.50).astype(int)

print("Best model by ROC-AUC:", best_model_name)
print("Confusion matrix at threshold 0.50:")
display(pd.DataFrame(confusion_matrix(y_test, best_pred), index=["actual_0", "actual_1"], columns=["pred_0", "pred_1"]))
print(classification_report(y_test, best_pred, digits=4))


# %%
def feature_importance_table(model_name, model):
    if hasattr(model, "feature_importances_"):
        values = model.feature_importances_
    elif isinstance(model, Pipeline):
        values = np.abs(model.named_steps["model"].coef_[0])
    else:
        return pd.DataFrame()

    return (
        pd.DataFrame({"feature": feature_cols, "importance": values})
        .sort_values("importance", ascending=False)
        .head(20)
        .reset_index(drop=True)
    )


importance_df = feature_importance_table(best_model_name, best_model)
display(importance_df)


# %%
processed_dir = ML_ROOT / "data" / "processed"
exports_dir = ML_ROOT / "data" / "exports"
processed_dir.mkdir(parents=True, exist_ok=True)
exports_dir.mkdir(parents=True, exist_ok=True)

metrics_df.to_csv(processed_dir / "notebook_baseline_metrics.csv", index=False)
importance_df.to_csv(processed_dir / "notebook_feature_importance.csv", index=False)

all_scores = df[["limit_bal", "sex", "education", "marriage", "age"]].copy()
all_scores.insert(0, "customer_id", np.arange(1, len(all_scores) + 1))
all_scores["actual_default_next_month"] = y.values
all_scores["base_default_probability"] = best_model.predict_proba(X)[:, 1]
all_scores["risk_band"] = pd.cut(
    all_scores["base_default_probability"],
    bins=[-0.01, 0.10, 0.25, 0.45, 1.0],
    labels=["Low", "Medium", "High", "Critical"],
)

all_scores.to_csv(exports_dir / "notebook_customer_scores_preview.csv", index=False)

print("Wrote:")
print(processed_dir / "notebook_baseline_metrics.csv")
print(processed_dir / "notebook_feature_importance.csv")
print(exports_dir / "notebook_customer_scores_preview.csv")
