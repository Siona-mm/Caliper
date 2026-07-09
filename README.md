# Caliper

Macro-adjusted credit risk intelligence platform.

## Structure

```text
backend/       Spring Boot API
frontend/      React dashboard UI
ml_pipeline/   Python data exploration and model training
database/      SQL migrations
docs/          Project notes and reports
scripts/       Utility scripts
```

## ML Setup

```bash
cd ml_pipeline
python3 -m venv ~/.venvs/caliper
source ~/.venvs/caliper/bin/activate
python -m pip install --upgrade pip
python -m pip install -r requirements.txt
```

Local datasets and generated model outputs are ignored by Git.

## Download The UCI Dataset

Run this from the repo root:

```bash
cd ml_pipeline
source ~/.venvs/caliper/bin/activate
python download_datasets.py
ls -lh data/raw/
```

Expected local output:

```text
data/raw/uci_credit_default.csv
```

The CSV is ignored by Git and should not be committed.

## Macro Data

Macroeconomic data comes from FRED, Federal Reserve Bank of St. Louis. Underlying sources include the U.S. Bureau of Labor Statistics, U.S. Bureau of Economic Analysis, Board of Governors of the Federal Reserve System, and U.S. Treasury market data.

This project is for educational and portfolio purposes. FRED and original data sources should be cited when using or displaying macroeconomic indicators. Raw downloaded macro CSV files are ignored by Git and should not be committed.

Current FRED series:

```text
UNRATE    unemployment rate
GDPC1     real gross domestic product
CPIAUCSL  consumer price index
FEDFUNDS  federal funds effective rate
T10Y2Y    10-year Treasury minus 2-year Treasury spread
```

Raw CSVs live locally at:

```text
ml_pipeline/data/raw/fred_macro/
```

## Run The ML Pipeline

Train and export the customer-level base default probabilities:

```bash
cd ml_pipeline
source ~/.venvs/caliper/bin/activate
python train_and_export.py
```

Then apply the macro adjustment layer:

```bash
python macro_adjustment.py
```

Expected generated outputs:

```text
data/processed/model_metrics.csv
data/processed/feature_importance.csv
data/processed/latest_macro_snapshot.csv
data/processed/scenario_summary.csv
data/exports/customer_risk_predictions.csv
data/exports/macro_adjusted_risk_predictions.csv
```
