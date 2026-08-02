from datetime import datetime, timedelta, timezone

from airflow.providers.standard.operators.bash import BashOperator
from airflow.sdk import DAG


ML_PIPELINE_PATH = "/opt/airflow/ml_pipeline"


with DAG(
    dag_id="caliper_macro_scoring",
    description="Download macro data, macro-adjust and load to postgres",
    start_date=datetime(2026, 7, 1, tzinfo=timezone.utc),
    schedule="0 6 * * 1",
    catchup=False,
    max_active_runs=1,
    tags=["caliper","macro"]
)as dag:
    download_macro_data = BashOperator(
        task_id="download_macro_data",
        bash_command=f"python {ML_PIPELINE_PATH}/download_macro_data.py",
        retries=2,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=3),
    )

    score_registered_model = BashOperator(
        task_id="score_registered_model",
        bash_command=f"python {ML_PIPELINE_PATH}/score_with_registered_model.py",
        retries=1,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=5),
    )

    macro_adjustment = BashOperator(
        task_id="macro_adjustment",
        bash_command=f"python {ML_PIPELINE_PATH}/macro_adjustment.py",
        retries=0,
        execution_timeout=timedelta(minutes=3),
    )

    validate_training_output = BashOperator(
        task_id="validate_output",
        bash_command=f"python {ML_PIPELINE_PATH}/validate_training_output.py",
        retries=0,
        execution_timeout=timedelta(minutes=1),
    )

    load_postgres = BashOperator(
        task_id="load_postgres",
        bash_command=f"python {ML_PIPELINE_PATH}/load_to_postgres.py",
        retries=2,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=3),
    )

    validate_macro_freshness = BashOperator(
        task_id="validate_macro_freshness",
        bash_command=f"python {ML_PIPELINE_PATH}/validate_macro_freshness.py",
        retries=0,
        execution_timeout=timedelta(minutes=3),
    )

    download_macro_data >> validate_macro_freshness
    score_registered_model >> validate_training_output

    [
        validate_macro_freshness,
        validate_training_output,
    ] >> macro_adjustment

    macro_adjustment >> load_postgres
