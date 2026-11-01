# Caliper

Caliper is a macro-adjusted credit-risk platform. It trains a customer default
model, adjusts the predicted probabilities using current macroeconomic
conditions and stress scenarios, loads the results into PostgreSQL, and serves
them through a Spring Boot API and a React dashboard.

## Some Pages
<img width="1900" height="868" alt="image" src="https://github.com/user-attachments/assets/ebfc2fb6-ff95-4215-8d1a-74ede4c3f053" />
<img width="1900" height="867" alt="image" src="https://github.com/user-attachments/assets/9aad4dd9-7923-4ced-84dc-afc0b6bc78ae" />
<img width="1917" height="868" alt="image" src="https://github.com/user-attachments/assets/a9c84b55-69f0-440f-8e3b-dfba6f86a418" />


## Why I built this

I built Caliper to learn data engineering, and Apache Airflow in particular.

Following tutorials teaches you the syntax of a tool, but not why the tool
exists. I wanted a project where orchestration, validation, and reliable loading
were actually needed. Credit risk gave me that:

- Two data sources on different cadences: a static customer dataset and
  macroeconomic indicators from the FRED API that change over time.
- Steps that depend on each other: download, train, score, validate, load.
- Output that has to be trustworthy, so bad or stale data must stop the
  pipeline instead of reaching the database.
- A real consumer at the end (an API and a dashboard), so correctness is visible.

The credit model is not the point. A reasonable gradient boosting model is
enough to produce data that the pipeline can move, check, and serve. Most of the
effort went into the pipeline around it.

## What I practiced

| Skill | Where it shows up |
|---|---|
| Workflow orchestration | Two Airflow DAGs running on the Celery executor with Redis as broker; one triggered manually, one scheduled weekly |
| Ingestion | UCI dataset download; FRED API ingestion for five macro series |
| Data validation | CSV schema checks, macro data freshness checks, output validation, post-load data-quality checks |
| Reliable loading | PostgreSQL `COPY` bulk loads, row-count verification, single transaction that commits only if every check passes, idempotent reruns |
| Data modelling | `analytics` schema with fact tables, SQL migrations in `database/` |
| Infrastructure | Multi-service Docker Compose setup with separate databases for Airflow, MLflow, and Caliper |
| MLOps | MLflow experiment tracking, model registry with `candidate` and `champion` aliases, a smoke test for the registered model |
| Serving and testing | Spring Boot API, integration tests running against the Docker PostgreSQL database |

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
              Spring Boot API ---> React dashboard
```

Airflow orchestrates the Python pipeline. Redis is the Celery message broker.
Airflow, MLflow, and Caliper each use their own PostgreSQL database.

## Design decisions

- **Training and macro scoring are separate DAGs.** Retraining a model and
  refreshing macro data happen at different cadences, so they do not share a
  schedule. Training is manual; macro scoring runs Mondays at 06:00 UTC.
- **Loads are all-or-nothing.** The loader validates schemas, truncates the
  destination tables, bulk-loads with `COPY`, verifies row counts, runs quality
  checks, and commits only when everything passes. Because of this, rerunning
  the pipeline is safe.
- **Freshness is checked, not assumed.** The scoring DAG validates that macro
  data is current before it adjusts any predictions.
- **The model registry decides what gets used.** Models are registered as
  `caliper-credit-risk`; the `champion` alias marks the approved one.


## Repository structure

```text
airflow/        Airflow image, DAGs, and local logs
backend/        Spring Boot API and integration tests
database/       PostgreSQL initialization migrations
frontend/       React dashboard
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

## Start the platform

Run all commands from the repository root.

```powershell
docker compose build
docker compose run --rm airflow-init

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

docker compose ps
```

| Service | Address |
|---|---|
| Airflow | http://127.0.0.1:8080 |
| MLflow | http://127.0.0.1:5000 |
| Caliper PostgreSQL | `127.0.0.1:15432` |
| Spring Boot API | http://127.0.0.1:8080 |

Airflow and Spring Boot both default to port `8080`, so stop the Airflow API
server or configure a different backend port before running both at once.

## Run the pipeline manually

```powershell
docker compose build ml-pipeline
docker compose up -d database mlflow-database mlflow-server

docker compose run --rm ml-pipeline python download_datasets.py
docker compose run --rm ml-pipeline python train_and_export.py

docker compose run --rm ml-pipeline python download_macro_data.py
docker compose run --rm ml-pipeline python macro_adjustment.py
docker compose run --rm ml-pipeline python load_to_postgres.py
```

Expected table counts after loading:

| Table | Rows |
|---|---:|
| `analytics.fact_macro_scenario_summary` | 5 |
| `analytics.fact_macro_snapshot` | 1 |
| `analytics.fact_customer_risk_prediction` | 30,000 |

Verify one directly:

```powershell
docker compose exec -T database psql -U caliper -d caliper -c `
  "select count(*) from analytics.fact_customer_risk_prediction;"
```

## Airflow workflows

- `caliper_model_training` downloads customer data and trains the model.
  Triggered manually.
- `caliper_macro_scoring` downloads macro data, validates freshness, applies
  macro adjustments, validates outputs, and loads PostgreSQL. Scheduled for
  Monday at 06:00 UTC.

Airflow workers read the Python source from `/opt/airflow/ml_pipeline`.

## MLflow and model registry

The experiment and registered model are both named `caliper-credit-risk`. Each
training run records parameters, evaluation metrics, feature importance,
threshold analysis, calibration reports, and the serialized model. The model is
also checked with cross-validation and overfitting checks.

- `candidate` marks a model being evaluated.
- `champion` marks the approved model used for inference.

Smoke-test the registered champion:

```powershell
docker compose exec airflow-worker `
  python /opt/airflow/ml_pipeline/smoke_test_registered_model.py
```

This verifies registry lookup, artifact download, feature compatibility, and
prediction execution.

## Run the Spring Boot API

Start and populate the Caliper database first, then from `backend/`:

```powershell
$env:CALIPER_DB_URL="jdbc:postgresql://localhost:15432/caliper"
$env:CALIPER_DB_USERNAME="caliper"
$env:CALIPER_DB_PASSWORD="admin"

mvn spring-boot:run
```

Run the database-backed integration tests with `mvn test`.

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

## Data sources

Customer credit data comes from the UCI Default of Credit Card Clients dataset.

Macroeconomic data comes from FRED, Federal Reserve Bank of St. Louis:

| Series | Description |
|---|---|
| `UNRATE` | Unemployment rate |
| `GDPC1` | Real gross domestic product |
| `CPIAUCSL` | Consumer price index |
| `FEDFUNDS` | Federal funds effective rate |
| `T10Y2Y` | 10-year Treasury minus 2-year Treasury spread |

Downloaded datasets and generated pipeline outputs are local artifacts and are
not committed.

## Local development notes

The credentials in `compose.yaml` are local-development defaults only
(database `caliper`, user `caliper`, password `admin`). Containers connect to
the database at `database:5432`; host tools connect at `localhost:15432`.

PostgreSQL, Airflow, Redis, and MLflow data live in named Docker volumes. SQL
initialization migrations run automatically only when the Caliper PostgreSQL
volume is first created.


## Disclaimer

Caliper is an educational and portfolio project, not a production credit
decisioning system. Cite FRED and the original data providers if you display or
redistribute the indicators.
