from pathlib import Path

import pandas as pd
from ucimlrepo import fetch_ucirepo


def main() -> None:
    ml_root = Path(__file__).resolve().parent
    raw_dir = ml_root / "data" / "raw"
    raw_dir.mkdir(parents=True, exist_ok=True)

    dataset = fetch_ucirepo(id=350)
    features = dataset.data.features
    target = dataset.data.targets

    df = features.copy()
    df["default_next_month"] = target.iloc[:, 0]

    output_path = raw_dir / "uci_credit_default.csv"
    df.to_csv(output_path, index=False)

    print(f"Wrote {output_path}")
    print(f"Rows: {len(df):,}")
    print(f"Columns: {len(df.columns):,}")
    print("Target distribution:")
    print(df["default_next_month"].value_counts().sort_index())


if __name__ == "__main__":
    main()
