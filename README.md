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
