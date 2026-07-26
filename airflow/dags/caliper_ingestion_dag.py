from datetime import datetime, timezone

from airflow.providers.standard.operators.bash import BashOperator
from airflow.sdk import DAG


with DAG(
    dag_id="caliper_ingestion",
    description="Load Caliper ML outputs into PostgreSQL",
    start_date=datetime(2026, 7, 1, tzinfo=timezone.utc),
    schedule=None,
    catchup=False,
    tags=["caliper", "ingestion"],
) as dag:
    load_postgres = BashOperator(
        task_id="load_postgres",
        bash_command=(
            "python "
            "/opt/airflow/ml_pipeline/load_to_postgres.py"
        ),
    )