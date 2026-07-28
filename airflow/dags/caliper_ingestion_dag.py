from datetime import datetime, timedelta, timezone

from airflow.providers.standard.operators.bash import BashOperator
from airflow.sdk import DAG


ML_PIPELINE_PATH = "/opt/airflow/ml_pipeline"


with DAG(
    dag_id="caliper_ingestion",
    description="Run the complete Caliper data pipeline",
    start_date=datetime(2026, 7, 1, tzinfo=timezone.utc),
    schedule=None,
    catchup=False,
    max_active_runs=1,
    tags=["caliper", "ingestion"],
) as dag:
    download_data = BashOperator(
        task_id="download_data",
        bash_command=f"python {ML_PIPELINE_PATH}/download_datasets.py",
        retries=2,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=3),
    )

    train_and_export = BashOperator(
        task_id="train_and_export",
        bash_command=f"python {ML_PIPELINE_PATH}/train_and_export.py",
        retries=1,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=15),
    )

    download_macro_data = BashOperator(
        task_id="download_macro_data",
        bash_command=(
            f"python {ML_PIPELINE_PATH}/download_macro_data.py"
        ),
        retries=2,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=3),
    )

    macro_adjustment = BashOperator(
        task_id="macro_adjustment",
        bash_command=f"python {ML_PIPELINE_PATH}/macro_adjustment.py",
        retries=0,
        execution_timeout=timedelta(minutes=3),
    )

    load_postgres = BashOperator(
        task_id="load_postgres",
        bash_command=f"python {ML_PIPELINE_PATH}/load_to_postgres.py",
        retries=2,
        retry_delay=timedelta(minutes=1),
        execution_timeout=timedelta(minutes=3),
    )

    download_data >> train_and_export

    [train_and_export, download_macro_data] >> macro_adjustment

    macro_adjustment >> load_postgres
