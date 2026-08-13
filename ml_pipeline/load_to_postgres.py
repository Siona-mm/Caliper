import csv
import os
from pathlib import Path

import psycopg2

ML_ROOT = Path(__file__).resolve().parent

SCENARIO_SUMMARY_PATH = (
    ML_ROOT / "data" / "processed" / "scenario_summary.csv"
)

MACRO_SNAPSHOT_PATH = (
    ML_ROOT / "data" / "processed" / "latest_macro_snapshot.csv"
)

RISK_PREDICTIONS_PATH = (
    ML_ROOT / "data" / "exports" / "macro_adjusted_risk_predictions.csv"
)



EXPECTED_SCENARIO_COLUMNS = [
    "scenario",
    "avg_default_probability",
    "min_default_probability",
    "max_default_probability",
    "low_count",
    "medium_count",
    "high_count",
    "critical_count",
    "approve_count",
    "review_count",
    "reject_count",
]

EXPECTED_MACRO_SNAPSHOT_COLUMNS = [
    "snapshot_date",
    "unemployment_rate",
    "gdp_growth_yoy",
    "inflation_yoy",
    "fed_funds_rate",
    "yield_curve_10y2y",
    "macro_score",
    "macro_regime",
    "macro_multiplier",
]

EXPECTED_RISK_PREDICTION_COLUMNS = [
    "customer_id",
    "limit_bal",
    "sex",
    "education",
    "marriage",
    "age",
    "actual_default_next_month",
    "base_default_probability",
    "predicted_default",
    "risk_band",
    "decision_recommendation",
    "macro_snapshot_date",
    "macro_regime",
    "macro_score",
    "macro_multiplier",
    "macro_adjusted_default_probability",
    "macro_pd_change",
    "macro_adjusted_risk_band",
    "macro_adjusted_recommendation",
    "baseline_default_probability",
    "baseline_pd_change",
    "baseline_risk_band",
    "recovery_default_probability",
    "recovery_pd_change",
    "recovery_risk_band",
    "mild_stress_default_probability",
    "mild_stress_pd_change",
    "mild_stress_risk_band",
    "severe_stress_default_probability",
    "severe_stress_pd_change",
    "severe_stress_risk_band",
]

LOAD_SCENARIO_SQL = """
        copy analytics.fact_macro_scenario_summary (
            scenario,
            avg_default_probability,
            min_default_probability,
            max_default_probability,
            low_count,
            medium_count,
            high_count,
            critical_count,
            approve_count,
            review_count,
            reject_count
        )
        from stdin
        with (
            format csv,
            header true
        )
        """

LOAD_MACRO_SNAPSHOT_SQL = """
        copy analytics.fact_macro_snapshot (
            snapshot_date,
            unemployment_rate,
            gdp_growth_yoy,
            inflation_yoy,
            fed_funds_rate,
            yield_curve_10y2y,
            macro_score,
            macro_regime,
            macro_multiplier
        )
        from stdin
        with (
            format csv,
            header true
        )
        """

LOAD_CUSTOMER_RISK_PREDICTIONS_SQL = """
        copy analytics.fact_customer_risk_prediction (
            customer_id,
            limit_bal,
            sex,
            education,
            marriage,
            age,
            actual_default_next_month,
            base_default_probability,
            predicted_default,
            risk_band,
            decision_recommendation,
            macro_snapshot_date,
            macro_regime,
            macro_score,
            macro_multiplier,
            macro_adjusted_default_probability,
            macro_pd_change,
            macro_adjusted_risk_band,
            macro_adjusted_recommendation,
            baseline_default_probability,
            baseline_pd_change,
            baseline_risk_band,
            recovery_default_probability,
            recovery_pd_change,
            recovery_risk_band,
            mild_stress_default_probability,
            mild_stress_pd_change,
            mild_stress_risk_band,
            severe_stress_default_probability,
            severe_stress_pd_change,
            severe_stress_risk_band
        )
        from stdin
        with (
            format csv,
            header true
        )
        """

TRUNCATE_SCENARIO_SQL = (
    "truncate table analytics.fact_macro_scenario_summary restart identity"
)

COUNT_SCENARIO_SQL = (
    "select count(*) from analytics.fact_macro_scenario_summary"
)

TRUNCATE_MACRO_SNAPSHOT_SQL = (
    "truncate table analytics.fact_macro_snapshot restart identity"
)

COUNT_MACRO_SNAPSHOT_SQL = (
    "select count(*) from analytics.fact_macro_snapshot"
)

TRUNCATE_CUSTOMER_RISK_PREDICTIONS_SQL = (
    "truncate table analytics.fact_customer_risk_prediction restart identity"
)

COUNT_CUSTOMER_RISK_PREDICTIONS_SQL = (
    "select count(*) from analytics.fact_customer_risk_prediction"
)

CREATE_PIPELINE_RUN_SQL = """
        insert into analytics.fact_pipeline_run (
            status,
            model_name,
            mlflow_run_id
        )
        values ('running', %s, %s)
        returning pipeline_run_id
        """

ARCHIVE_SCENARIO_SUMMARY_SQL = """
        insert into analytics.fact_macro_scenario_summary_history (
            pipeline_run_id,
            scenario,
            avg_default_probability,
            min_default_probability,
            max_default_probability,
            low_count,
            medium_count,
            high_count,
            critical_count,
            approve_count,
            review_count,
            reject_count
        )
        select
            %s,
            scenario,
            avg_default_probability,
            min_default_probability,
            max_default_probability,
            low_count,
            medium_count,
            high_count,
            critical_count,
            approve_count,
            review_count,
            reject_count
        from analytics.fact_macro_scenario_summary
        """

ARCHIVE_MACRO_SNAPSHOT_SQL = """
        insert into analytics.fact_macro_snapshot_history (
            pipeline_run_id,
            snapshot_date,
            unemployment_rate,
            gdp_growth_yoy,
            inflation_yoy,
            fed_funds_rate,
            yield_curve_10y2y,
            macro_score,
            macro_regime,
            macro_multiplier
        )
        select
            %s,
            snapshot_date,
            unemployment_rate,
            gdp_growth_yoy,
            inflation_yoy,
            fed_funds_rate,
            yield_curve_10y2y,
            macro_score,
            macro_regime,
            macro_multiplier
        from analytics.fact_macro_snapshot
        """

ARCHIVE_CUSTOMER_RISK_PREDICTIONS_SQL = """
        insert into analytics.fact_customer_risk_prediction_history (
            pipeline_run_id,
            customer_id,
            limit_bal,
            sex,
            education,
            marriage,
            age,
            actual_default_next_month,
            base_default_probability,
            predicted_default,
            risk_band,
            decision_recommendation,
            macro_snapshot_date,
            macro_regime,
            macro_score,
            macro_multiplier,
            macro_adjusted_default_probability,
            macro_pd_change,
            macro_adjusted_risk_band,
            macro_adjusted_recommendation,
            baseline_default_probability,
            baseline_pd_change,
            baseline_risk_band,
            recovery_default_probability,
            recovery_pd_change,
            recovery_risk_band,
            mild_stress_default_probability,
            mild_stress_pd_change,
            mild_stress_risk_band,
            severe_stress_default_probability,
            severe_stress_pd_change,
            severe_stress_risk_band
        )
        select
            %s,
            customer_id,
            limit_bal,
            sex,
            education,
            marriage,
            age,
            actual_default_next_month,
            base_default_probability,
            predicted_default,
            risk_band,
            decision_recommendation,
            macro_snapshot_date,
            macro_regime,
            macro_score,
            macro_multiplier,
            macro_adjusted_default_probability,
            macro_pd_change,
            macro_adjusted_risk_band,
            macro_adjusted_recommendation,
            baseline_default_probability,
            baseline_pd_change,
            baseline_risk_band,
            recovery_default_probability,
            recovery_pd_change,
            recovery_risk_band,
            mild_stress_default_probability,
            mild_stress_pd_change,
            mild_stress_risk_band,
            severe_stress_default_probability,
            severe_stress_pd_change,
            severe_stress_risk_band
        from analytics.fact_customer_risk_prediction
        """

COMPLETE_PIPELINE_RUN_SQL = """
        update analytics.fact_pipeline_run
        set
            completed_at = current_timestamp,
            status = 'completed',
            macro_snapshot_date = (
                select snapshot_date
                from analytics.fact_macro_snapshot
            ),
            scenario_rows_loaded = %s,
            macro_snapshot_rows_loaded = %s,
            prediction_rows_loaded = %s
        where pipeline_run_id = %s
        """


def validate_csv(path: Path, expected_columns: list[str]) -> int:
    if not path.exists():
        raise FileNotFoundError(f"CSV file not found: {path}")

    with path.open("r", encoding="utf-8", newline="") as csv_file:
        reader = csv.DictReader(csv_file)

        actual_columns = reader.fieldnames or []

        if actual_columns != expected_columns:
            raise ValueError(
                f"Unexpected CSV columns.\n"
                f"Expected: {expected_columns}\n"
                f"Actual: {actual_columns}"
            )

        row_count = sum(1 for _ in reader)

    if row_count == 0:
        raise ValueError(f"CSV file contains no data rows: {path}")

    return row_count


def load_file(
    connection,
    path: Path,
    truncate_sql: str,
    copy_sql: str,
    count_sql: str,
) -> int:
    with connection.cursor() as cursor:
        cursor.execute(truncate_sql)

        with path.open("r", encoding="utf-8", newline="") as csv_file:
            cursor.copy_expert(copy_sql, csv_file)

        cursor.execute(count_sql)

        result = cursor.fetchone()
        return int(result[0])


def load_scenario_summary(connection, path: Path) -> int:
    return load_file(
        connection,
        path,
        TRUNCATE_SCENARIO_SQL,
        LOAD_SCENARIO_SQL,
        COUNT_SCENARIO_SQL,
    )


def load_macro_snapshot(connection, path: Path) -> int:
    return load_file(
        connection,
        path,
        TRUNCATE_MACRO_SNAPSHOT_SQL,
        LOAD_MACRO_SNAPSHOT_SQL,
        COUNT_MACRO_SNAPSHOT_SQL,
    )


def load_customer_risk_predictions(connection, path: Path) -> int:
    return load_file(
        connection,
        path,
        TRUNCATE_CUSTOMER_RISK_PREDICTIONS_SQL,
        LOAD_CUSTOMER_RISK_PREDICTIONS_SQL,
        COUNT_CUSTOMER_RISK_PREDICTIONS_SQL,
    )


def create_pipeline_run(connection) -> int:
    with connection.cursor() as cursor:
        cursor.execute(
            CREATE_PIPELINE_RUN_SQL,
            (
                os.getenv("CALIPER_MODEL_NAME", "credit-risk-model"),
                os.getenv("MLFLOW_RUN_ID"),
            ),
        )
        result = cursor.fetchone()
        return int(result[0])


def archive_loaded_data(connection, pipeline_run_id: int) -> tuple[int, int, int]:
    with connection.cursor() as cursor:
        cursor.execute(ARCHIVE_SCENARIO_SUMMARY_SQL, (pipeline_run_id,))
        scenario_rows = cursor.rowcount

        cursor.execute(ARCHIVE_MACRO_SNAPSHOT_SQL, (pipeline_run_id,))
        snapshot_rows = cursor.rowcount

        cursor.execute(
            ARCHIVE_CUSTOMER_RISK_PREDICTIONS_SQL,
            (pipeline_run_id,),
        )
        prediction_rows = cursor.rowcount

    return scenario_rows, snapshot_rows, prediction_rows


def complete_pipeline_run(
        connection,
        pipeline_run_id: int,
        scenario_rows: int,
        snapshot_rows: int,
        prediction_rows: int,
) -> None:
    with connection.cursor() as cursor:
        cursor.execute(
            COMPLETE_PIPELINE_RUN_SQL,
            (
                scenario_rows,
                snapshot_rows,
                prediction_rows,
                pipeline_run_id,
            ),
        )


def create_connection():
    return psycopg2.connect(
        host=os.getenv("CALIPER_DB_HOST", "localhost"),
        port=int(os.getenv("CALIPER_DB_PORT", "5432")),
        dbname=os.getenv("CALIPER_DB_NAME", "caliper"),
        user=os.getenv("CALIPER_DB_USER", "caliper"),
        password=os.getenv("CALIPER_DB_PASSWORD"),
    )


def verify_row_count(table_name: str, expected_rows: int, loaded_rows: int) -> None:
    if loaded_rows != expected_rows:
        raise RuntimeError(
            f"{table_name} row-count mismatch: expected {expected_rows}, loaded {loaded_rows}"
        )


def verify_expected_csv_rows(file_name: str, actual_rows: int, expected_rows: int) -> None:
    if actual_rows != expected_rows:
        raise RuntimeError(
            f"{file_name} CSV row-count mismatch: expected {expected_rows}, found {actual_rows}"
        )


#qikjo metode e riperdorshme qe mi bo different database level checks (me sql queries dmth)
def run_quality_check(connection, check_name: str, sql: str) -> None:
    with connection.cursor() as cursor:
        cursor.execute(sql)
        result = cursor.fetchone()
    
    failed_rows = int(result[0])

    if failed_rows > 0:
        raise RuntimeError(
            f"Data quality check failed: {check_name}. Failed rows {failed_rows}"
        )

    print("Data quality check passed:", check_name)

#qiky funksioni final ky i bojna krejt checkat e nevojshem\

def run_data_quality_checks(connection) -> None:
    run_quality_check(
        connection,
        "Scenario summary required fields are not null",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where scenario is null
           or avg_default_probability is null
           or min_default_probability is null
           or max_default_probability is null
           or low_count is null
           or medium_count is null
           or high_count is null
           or critical_count is null
           or approve_count is null
           or review_count is null
           or reject_count is null
        """,
    )

    run_quality_check(
        connection,
        "Macro snapshot required fields are not null",
        """
        select count(*)
        from analytics.fact_macro_snapshot
        where snapshot_date is null
           or unemployment_rate is null
           or gdp_growth_yoy is null
           or inflation_yoy is null
           or fed_funds_rate is null
           or yield_curve_10y2y is null
           or macro_score is null
           or macro_regime is null
           or macro_multiplier is null
        """,
    )

    run_quality_check(
        connection,
        "Customer risk predictions required fields are not null",
        """
        select count(*)
        from analytics.fact_customer_risk_prediction
        where customer_id is null
           or limit_bal is null
           or sex is null
           or education is null
           or marriage is null
           or age is null
           or actual_default_next_month is null
           or base_default_probability is null
           or predicted_default is null
           or risk_band is null
           or decision_recommendation is null
           or macro_snapshot_date is null
           or macro_regime is null
           or macro_score is null
           or macro_multiplier is null
           or macro_adjusted_default_probability is null
           or macro_pd_change is null
           or macro_adjusted_risk_band is null
           or macro_adjusted_recommendation is null
           or baseline_default_probability is null
           or baseline_pd_change is null
           or baseline_risk_band is null
           or recovery_default_probability is null
           or recovery_pd_change is null
           or recovery_risk_band is null
           or mild_stress_default_probability is null
           or mild_stress_pd_change is null
           or mild_stress_risk_band is null
           or severe_stress_default_probability is null
           or severe_stress_pd_change is null
           or severe_stress_risk_band is null
        """,
    )

    run_quality_check(
        connection,
        "Scenario summary probability fields are within range",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where avg_default_probability < 0
        or avg_default_probability > 1
        or min_default_probability < 0
        or min_default_probability > 1
        or max_default_probability < 0
        or max_default_probability > 1
        """,
    )

    run_quality_check(
        connection,
        "Macro snapshot numeric fields are within range",
        """
        select count(*)
        from analytics.fact_macro_snapshot
        where macro_score < 0
        or macro_score > 4.9
        or macro_multiplier <= 0
        """,
    )

    run_quality_check(
        connection,
        "Customer risk prediction probability fields are within range",
        """
        select count(*)
        from analytics.fact_customer_risk_prediction
        where base_default_probability < 0
        or base_default_probability > 1
        or macro_adjusted_default_probability < 0
        or macro_adjusted_default_probability > 1
        or baseline_default_probability < 0
        or baseline_default_probability > 1
        or recovery_default_probability < 0
        or recovery_default_probability > 1
        or mild_stress_default_probability < 0
        or mild_stress_default_probability > 1
        or severe_stress_default_probability < 0
        or severe_stress_default_probability > 1
        """,
    )

    run_quality_check(
        connection,
        "Scenario summary category check",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where scenario not in(
            'current_macro',
            'baseline',
            'recovery',
            'mild_stress',
            'severe_stress'
        )
        """
    )

    run_quality_check(
        connection,
        "Macro snapshot category check",
        """
        select count(*)
        from analytics.fact_macro_snapshot
        where macro_regime not in(
            'Favorable',
            'Stable',
            'Elevated',
            'Stress',
            'Severe Stress'
        )
        """
    )

    run_quality_check(
        connection,
        "Customer risk predictions contain valid category values",
        """
        select count(*)
        from analytics.fact_customer_risk_prediction
        where risk_band not in ('Low', 'Medium', 'High', 'Critical')
        or macro_adjusted_risk_band not in ('Low', 'Medium', 'High', 'Critical')
        or baseline_risk_band not in ('Low', 'Medium', 'High', 'Critical')
        or recovery_risk_band not in ('Low', 'Medium', 'High', 'Critical')
        or mild_stress_risk_band not in ('Low', 'Medium', 'High', 'Critical')
        or severe_stress_risk_band not in ('Low', 'Medium', 'High', 'Critical')
        or decision_recommendation not in ('Approve', 'Review', 'Reject')
        or macro_adjusted_recommendation not in ('Approve', 'Review', 'Reject')
        or macro_regime not in (
            'Favorable',
            'Stable',
            'Elevated',
            'Stress',
            'Severe Stress'
        )
        """,
    )

    run_quality_check(
        connection,
        "Scenario summary scenarios are unique",
        """
        select count(*)
        from (
            select scenario
            from analytics.fact_macro_scenario_summary
            group by scenario
            having count(*) > 1
        ) duplicate_scenarios
        """,
    )

    run_quality_check(
        connection,
        "Macro snapshot dates are unique",
        """
        select count(*)
        from (
            select snapshot_date
            from analytics.fact_macro_snapshot
            group by snapshot_date
            having count(*) > 1
        ) duplicate_snapshots
        """,
    )

    run_quality_check(
        connection,
        "Customer predictions are unique per customer and snapshot date",
        """
        select count(*)
        from (
            select customer_id, macro_snapshot_date
            from analytics.fact_customer_risk_prediction
            group by customer_id, macro_snapshot_date
            having count(*) > 1
        ) duplicate_predictions
        """,
    )

    run_quality_check(
        connection,
        "Check customer count",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where low_count + medium_count + high_count + critical_count <> 30000
        """
    )

    run_quality_check(
        connection,
        "Check recommendation count",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where approve_count + review_count + reject_count <> 30000;
        """
    )

    run_quality_check(
        connection,
        "Prediction macro snapshot dates exist in macro snapshot table",
        """
        select count(*)
        from analytics.fact_customer_risk_prediction predictions
        left join analytics.fact_macro_snapshot snapshots
            on predictions.macro_snapshot_date = snapshots.snapshot_date
        where snapshots.snapshot_date is null
        """,
    )

    run_quality_check(
        connection,
        "Low risk customers are not rejected",
        """
        select count(*)
        from analytics.fact_customer_risk_prediction
        where macro_adjusted_risk_band = 'Low'
          and macro_adjusted_recommendation = 'Reject'
        """,
    )

    run_quality_check(
        connection,
        "Critical risk customers are not approved",
        """
        select count(*)
        from analytics.fact_customer_risk_prediction
        where macro_adjusted_risk_band = 'Critical'
          and macro_adjusted_recommendation = 'Approve'
        """,
    )

    run_quality_check(
        connection,
        "Scenario summary risk counts are not negative",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where low_count < 0
           or medium_count < 0
           or high_count < 0
           or critical_count < 0
        """,
    )

    run_quality_check(
        connection,
        "Scenario summary recommendation counts are not negative",
        """
        select count(*)
        from analytics.fact_macro_scenario_summary
        where approve_count < 0
           or review_count < 0
           or reject_count < 0
        """,
    )


def main():
    expected_scenario_rows = validate_csv(
        SCENARIO_SUMMARY_PATH,
        EXPECTED_SCENARIO_COLUMNS,
    )

    expected_snapshot_rows = validate_csv(
        MACRO_SNAPSHOT_PATH,
        EXPECTED_MACRO_SNAPSHOT_COLUMNS,
    )

    expected_prediction_rows = validate_csv(
        RISK_PREDICTIONS_PATH,
        EXPECTED_RISK_PREDICTION_COLUMNS,
    )

    verify_expected_csv_rows(
        "scenario_summary.csv",
        expected_scenario_rows,
        5,
    )

    verify_expected_csv_rows(
        "latest_macro_snapshot.csv",
        expected_snapshot_rows,
        1,
    )

    verify_expected_csv_rows(
        "macro_adjusted_risk_predictions.csv",
        expected_prediction_rows,
        30000,
    )

    print("Scenario CSV validated")
    print("Expected scenario rows:", expected_scenario_rows)

    print("Macro snapshot CSV validated")
    print("Expected macro snapshot rows:", expected_snapshot_rows)

    print("Risk predictions CSV validated")
    print("Expected risk prediction rows:", expected_prediction_rows)

    connection = create_connection()

    try:
        pipeline_run_id = create_pipeline_run(connection)

        loaded_scenario_rows = load_scenario_summary(
            connection,
            SCENARIO_SUMMARY_PATH,
        )

        loaded_snapshot_rows = load_macro_snapshot(
            connection,
            MACRO_SNAPSHOT_PATH,
        )

        loaded_prediction_rows = load_customer_risk_predictions(
            connection,
            RISK_PREDICTIONS_PATH,
        )

        verify_row_count(
            "analytics.fact_macro_scenario_summary",
            expected_scenario_rows,
            loaded_scenario_rows,
        )

        verify_row_count(
            "analytics.fact_macro_snapshot",
            expected_snapshot_rows,
            loaded_snapshot_rows,
        )

        verify_row_count(
            "analytics.fact_customer_risk_prediction",
            expected_prediction_rows,
            loaded_prediction_rows,
        )

        run_data_quality_checks(connection)

        (
            archived_scenario_rows,
            archived_snapshot_rows,
            archived_prediction_rows,
        ) = archive_loaded_data(connection, pipeline_run_id)

        verify_row_count(
            "analytics.fact_macro_scenario_summary_history",
            loaded_scenario_rows,
            archived_scenario_rows,
        )
        verify_row_count(
            "analytics.fact_macro_snapshot_history",
            loaded_snapshot_rows,
            archived_snapshot_rows,
        )
        verify_row_count(
            "analytics.fact_customer_risk_prediction_history",
            loaded_prediction_rows,
            archived_prediction_rows,
        )

        complete_pipeline_run(
            connection,
            pipeline_run_id,
            loaded_scenario_rows,
            loaded_snapshot_rows,
            loaded_prediction_rows,
        )

        connection.commit()

        print("Scenario rows loaded:", loaded_scenario_rows)
        print("Macro snapshot rows loaded:", loaded_snapshot_rows)
        print("Risk prediction rows loaded:", loaded_prediction_rows)
        print("Pipeline run completed:", pipeline_run_id)

    except Exception:
        connection.rollback()
        raise

    finally:
        connection.close()



if __name__ == "__main__":
    main()
