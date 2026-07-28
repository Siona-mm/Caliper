FROM python:3.13-slim

ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends libgomp1 \
    && rm -rf /var/lib/apt/lists/*
    
COPY requirements.txt .

RUN pip install --no-cache-dir -r requirements.txt

COPY train_and_export.py .
COPY macro_adjustment.py .
COPY download_datasets.py .
COPY load_to_postgres.py .
COPY download_macro_data.py .
COPY src ./src

RUN mkdir -p data/raw data/processed data/exports

CMD ["python", "train_and_export.py"]