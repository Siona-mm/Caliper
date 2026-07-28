from datetime import datetime, timezone

from airflow.providers.standard.operators.bash import BashOperator
from airflow.sdk import DAG


ML_PIPELINE_PATH = "/opt/airflow/ml_pipeline"


with DAG(
    dag_id="caliper_ingestion",
    description="Run the complete Caliper data pipeline",
    start_date=datetime(2026, 7, 1, tzinfo=timezone.utc),
    schedule=None,
    catchup=False,
    tags=["caliper", "ingestion"],
) as dag:
    download_data = BashOperator(
        task_id="download_data",
        bash_command=f"python {ML_PIPELINE_PATH}/download_datasets.py",
    )

    train_and_export = BashOperator(
        task_id="train_and_export",
        bash_command=f"python {ML_PIPELINE_PATH}/train_and_export.py",
    )

    download_macro_data = BashOperator(
        task_id="download_macro_data",
        bash_command=(
            f"python {ML_PIPELINE_PATH}/download_macro_data.py"
        ),
    )

    macro_adjustment = BashOperator(
        task_id="macro_adjustment",
        bash_command=f"python {ML_PIPELINE_PATH}/macro_adjustment.py",
    )

    load_postgres = BashOperator(
        task_id="load_postgres",
        bash_command=f"python {ML_PIPELINE_PATH}/load_to_postgres.py",
    )

    download_data >> train_and_export

    [train_and_export, download_macro_data] >> macro_adjustment

    macro_adjustment >> load_postgres
