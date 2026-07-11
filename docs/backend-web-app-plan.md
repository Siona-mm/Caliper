# Backend And Web App Plan

## Product Goal

Caliper is a macro-adjusted credit risk intelligence dashboard. The app should help a banking risk analyst understand portfolio risk, customer-level default risk, macroeconomic stress impact, and model behavior.

## Backend Role

The Spring Boot backend will expose the ML pipeline outputs through clean REST endpoints. The first version can read generated CSV files. A later version can import those CSV files into PostgreSQL.

## Backend MVC Structure

```text
backend/src/main/java/com/caliper/risk/
  config/        Spring configuration, CORS, CSV paths, application properties
  controller/    REST endpoints
  dto/           API data shapes
    request/     Request bodies and filter objects
    response/    Response objects returned to the frontend
  exception/     Custom exceptions and global error handling
  mapper/        Conversion between models and DTOs
  model/         Domain models used inside the backend
  repository/    Data access layer, first CSV-backed, later database-backed
  service/       Business logic interfaces
    impl/        Business logic implementations
  util/          Shared parsing, formatting, and validation helpers
```

## Backend Learning Map

For someone who knows Java but not Spring Boot:

```text
Controller = receives HTTP requests
Service = contains business rules
Repository = gets data from CSV/database
Model = internal Java object
DTO = object sent to or from the frontend
Mapper = converts Model <-> DTO
Config = app setup
Exception = consistent API errors
```

## First Backend Endpoints

```text
GET /api/health
GET /api/risk/overview
GET /api/risk/customers
GET /api/risk/customers/{customerId}
GET /api/risk/macro/snapshot
GET /api/risk/macro/scenarios
GET /api/risk/model/metrics
GET /api/risk/model/features
```

## Data Files Used By Backend

```text
ml_pipeline/data/exports/macro_adjusted_risk_predictions.csv
ml_pipeline/data/processed/latest_macro_snapshot.csv
ml_pipeline/data/processed/scenario_summary.csv
ml_pipeline/data/processed/model_metrics.csv
ml_pipeline/data/processed/feature_importance.csv
```

## Domain Models

```text
CustomerRiskPrediction
MacroSnapshot
ScenarioSummary
ModelMetric
FeatureImportance
RiskBand
DecisionRecommendation
```

## Response DTOs

```text
OverviewResponse
CustomerRiskResponse
CustomerRiskDetailResponse
MacroSnapshotResponse
ScenarioSummaryResponse
ModelMetricResponse
FeatureImportanceResponse
```

## Frontend App Pages

```text
Overview
Customers
Customer Detail
Macro Scenarios
Model Performance
Feature Importance
```

## Overview Page

Purpose: show the health of the credit portfolio at a glance.

Key content:

```text
Total customers
Average base PD
Average macro-adjusted PD
Current macro regime
Critical customer count
Stress scenario impact
Risk band distribution
Top model drivers
```

## Customers Page

Purpose: let analysts scan and filter obligors/customers.

Key content:

```text
Customer table
Risk band filters
Scenario filter
Sort by default probability
Search by customer ID
Decision recommendation
```

## Customer Detail Page

Purpose: explain one customer's risk.

Key content:

```text
Base PD
Macro-adjusted PD
Scenario PDs
Risk band
Recommendation
Customer profile
Macro sensitivity
```

## Macro Scenarios Page

Purpose: show how portfolio risk changes under economic scenarios.

Key content:

```text
Current macro snapshot
Scenario summary table
Average PD by scenario
Critical customers by scenario
Risk migration by scenario
```

## Model Performance Page

Purpose: show whether the model is useful and trustworthy.

Key content:

```text
ROC-AUC
Average precision
Accuracy
Precision
Recall
F1
Chosen threshold
```

## Feature Importance Page

Purpose: explain what drives risk predictions.

Key content:

```text
Top feature importance chart
Repayment history drivers
Utilization drivers
Payment behavior drivers
```

## Build Order

```text
1. Spring Boot skeleton
2. Health endpoint
3. CSV repositories
4. Risk overview endpoint
5. Customer risk endpoints
6. Macro endpoints
7. Model metrics endpoints
8. React dashboard pages
9. Database import layer
10. PostgreSQL-backed repositories
```
