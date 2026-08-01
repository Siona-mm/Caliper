# Caliper

Caliper is a macro-adjusted credit-risk intelligence platform. It trains a
customer default model, adjusts predicted default probabilities with current
macroeconomic conditions and scenarios, loads the resulting analytics into
PostgreSQL, and serves them through a Spring Boot API.

The project is also a hands-on environment for learning Python data
engineering, Docker, PostgreSQL, Airflow, MLflow, Spring Boot, and MLOps.

## Current Capabilities

- Downloads and prepares the UCI credit default dataset.
- Trains and evaluates a gradient boosting credit-risk model.
- Tracks parameters, metrics, reports, and model artifacts in MLflow.
- Uses cross-validation, overfitting checks, threshold analysis, and
  probability-calibration checks.
- Registers validated models as `caliper-credit-risk`.
- Uses MLflow aliases named `candidate` and `champion`.
- Downloads macroeconomic indicators from FRED.
- Produces current, baseline, recovery, mild-stress, and severe-stress
  scenarios.
- Bulk-loads analytics tables with PostgreSQL `COPY`.
- Runs database data-quality checks after loading.
- Orchestrates training and macro scoring with Airflow and Celery.
- Serves portfolio, customer, scenario, and macro snapshot data through a
  Spring Boot API.
- Tests the API against the Docker PostgreSQL database.

## Architecture

```text
UCI credit data ---> model training ---> MLflow tracking and registry
                           |
                           v
                 base customer risk scores
                           |
FRED macro data ---> macro adjustment and scenarios
                           |
                           v
               validation and PostgreSQL loading
                           |
                           v
                    Spring Boot API
```

Airflow orchestrates the Python pipeline. Redis is the Celery message broker.
Airflow, MLflow, and Caliper each use separate PostgreSQL databases.

## Repository Structure

```text
airflow/        Airflow image, DAGs, and local logs
backend/        Spring Boot API and integration tests
database/       PostgreSQL initialization migrations
frontend/       Frontend workspace; built after backend workflows
ml_pipeline/    Python ingestion, training, scoring, validation, and loading
mlflow/         MLflow tracking-server image
compose.yaml    Local development infrastructure
```

## Prerequisites

- Docker Desktop with Docker Compose
- Java 17
- Maven
- PowerShell for the commands below

Python dependencies run inside the project containers. A host Python
environment is optional.

## Start The Platform

Run all commands from the repository root.

Build the custom images:

```powershell
docker compose build
```

Initialize or upgrade the Airflow metadata database:

```powershell
docker compose run --rm airflow-init
```

Start the application infrastructure:

```powershell
docker compose up -d `
  database `
  airflow-database `
  redis `
  mlflow-database `
  mlflow-server `
  airflow-api-server `
  airflow-scheduler `
  airflow-dag-processor `
  airflow-worker
```

Check service health:

```powershell
docker compose ps
```

Local services:

| Service | Address |
|---|---|
| Airflow | http://127.0.0.1:8080 |
| MLflow | http://127.0.0.1:5000 |
| Caliper PostgreSQL | `127.0.0.1:55432` |
| Spring Boot API | http://127.0.0.1:8080 |

Airflow and Spring Boot both default to port `8080`, so stop the Airflow API
server or configure a different backend port before running both host-facing
services simultaneously.

## Run The Data Pipeline Manually

Build the ML image and start its dependencies:

```powershell
docker compose build ml-pipeline
docker compose up -d database mlflow-database mlflow-server
```

Download the customer dataset and train the model:

```powershell
docker compose run --rm ml-pipeline python download_datasets.py
docker compose run --rm ml-pipeline python train_and_export.py
```

Download macro data, apply macro adjustments, and load PostgreSQL:

```powershell
docker compose run --rm ml-pipeline python download_macro_data.py
docker compose run --rm ml-pipeline python macro_adjustment.py
docker compose run --rm ml-pipeline python load_to_postgres.py
```

The loader validates CSV schemas, truncates the destination tables, uses
PostgreSQL `COPY`, verifies row counts, runs data-quality checks, and commits
the transaction only when all checks pass. Reruns are idempotent.

Expected table counts:

| Table | Rows |
|---|---:|
| `analytics.fact_macro_scenario_summary` | 5 |
| `analytics.fact_macro_snapshot` | 1 |
| `analytics.fact_customer_risk_prediction` | 30,000 |

Verify them directly:

```powershell
docker compose exec -T database psql -U caliper -d caliper -c `
  "select count(*) from analytics.fact_macro_scenario_summary;"

docker compose exec -T database psql -U caliper -d caliper -c `
  "select count(*) from analytics.fact_macro_snapshot;"

docker compose exec -T database psql -U caliper -d caliper -c `
  "select count(*) from analytics.fact_customer_risk_prediction;"
```

## Airflow Workflows

The Airflow UI exposes two DAGs:

- `caliper_model_training` downloads customer data and trains the model. It is
  triggered manually.
- `caliper_macro_scoring` downloads macro data, validates freshness, applies
  macro adjustments, validates outputs, and loads PostgreSQL. It is scheduled
  for Monday at 06:00 UTC.

Airflow workers access the Python source at `/opt/airflow/ml_pipeline`.

## MLflow And Model Registry

The MLflow experiment is named `caliper-credit-risk`. Training runs record
model parameters, evaluation metrics, feature importance, threshold analysis,
calibration reports, and the serialized model.

The registered model is:

```text
caliper-credit-risk
```

Registry aliases:

- `candidate` identifies a model being evaluated.
- `champion` identifies the approved model used for inference.

Smoke-test the registered champion from the Airflow worker:

```powershell
docker compose exec airflow-worker `
  python /opt/airflow/ml_pipeline/smoke_test_registered_model.py
```

This verifies registry lookup, artifact download, feature compatibility, and
prediction execution.

## Run The Spring Boot API

Start and populate the Caliper database first. Then open PowerShell in the
backend directory:

```powershell
cd backend

$env:CALIPER_DB_URL="jdbc:postgresql://localhost:55432/caliper"
$env:CALIPER_DB_USERNAME="caliper"
$env:CALIPER_DB_PASSWORD="admin"

mvn spring-boot:run
```

Confirm that Maven is using Java 17:

```powershell
java -version
mvn -version
```

Run the database-backed integration tests:

```powershell
mvn test
```

Useful endpoints:

```text
GET /api/health
GET /api/dashboard/overview
GET /api/risk/overview
GET /api/risk/distribution
GET /api/risk/recommendation-distribution
GET /api/risk/customers/{customerId}
GET /api/risk/customers/high-risk?limit=10
GET /api/risk/customers/by-risk-band
GET /api/risk/macro/snapshot
GET /api/risk/macro/scenarios
```

## Generated Data

Important generated outputs include:

```text
ml_pipeline/data/processed/model_metrics.csv
ml_pipeline/data/processed/feature_importance.csv
ml_pipeline/data/processed/threshold_evaluation.csv
ml_pipeline/data/processed/calibration_report.csv
ml_pipeline/data/processed/latest_macro_snapshot.csv
ml_pipeline/data/processed/scenario_summary.csv
ml_pipeline/data/exports/customer_risk_predictions.csv
ml_pipeline/data/exports/macro_adjusted_risk_predictions.csv
```

Downloaded datasets and generated pipeline outputs are local artifacts and
should not be committed unless a project decision explicitly changes that
policy.

## Data Sources

Customer credit data comes from the UCI Default of Credit Card Clients
dataset.

Macroeconomic data comes from FRED, Federal Reserve Bank of St. Louis:

| Series | Description |
|---|---|
| `UNRATE` | Unemployment rate |
| `GDPC1` | Real gross domestic product |
| `CPIAUCSL` | Consumer price index |
| `FEDFUNDS` | Federal funds effective rate |
| `T10Y2Y` | 10-year Treasury minus 2-year Treasury spread |

Caliper is an educational and portfolio project. FRED and the original data
providers should be cited when indicators are displayed or redistributed.

## Local Development Notes

The credentials in `compose.yaml` are local-development defaults:

```text
Database: caliper
Username: caliper
Password: admin
```

Containers connect to the Caliper database at `database:5432`. Windows host
tools connect at `localhost:55432`.

PostgreSQL, Airflow, Redis, and MLflow data are stored in named Docker volumes.
SQL initialization migrations run automatically only when the Caliper
PostgreSQL volume is first created.

## Next Milestone

The next MLOps feature separates model training from batch inference. Training
will produce registry candidates, while the scoring pipeline will load
`caliper-credit-risk@champion` to generate customer predictions without
retraining the model.
