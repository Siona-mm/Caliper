# Caliper

Macro-adjusted credit risk intelligence platform.

## Structure

```text
backend/       Spring Boot API for customers, macro indicators, scenarios, and model metrics
frontend/      React dashboard UI
ml_pipeline/   Python training, scoring, and export pipeline
database/      SQL migrations and database notes
docs/          Project documentation and reports
scripts/       Local utility scripts
```

## Local ML Setup

```bash
cd ml_pipeline
python3 -m venv env
source env/bin/activate
pip install -r requirements.txt
```

Local datasets and exported model artifacts are intentionally ignored by Git.
Keep placeholder `.gitkeep` files so the data folders remain visible.
