#!/usr/bin/env python3
"""
IEEE-CIS preparation script (stub).

Planned behavior:
- Load train_transaction.csv and train_identity.csv
- Left join on TransactionID
- Sort by TransactionDT ascending
- Create fixed time-based split (70/15/15)
- Write split assignments and split manifest
"""

import argparse
from pathlib import Path


def parse_args():
    parser = argparse.ArgumentParser(description="Prepare IEEE-CIS data and generate time-based split artifacts.")
    parser.add_argument("--train-transaction", required=True, help="Path to train_transaction.csv")
    parser.add_argument("--train-identity", required=True, help="Path to train_identity.csv")
    parser.add_argument("--output-dir", default="evaluation/artifacts", help="Base output directory for artifacts")
    parser.add_argument("--split-manifest", default="evaluation/artifacts/manifests/split_manifest_v1.json", help="Output split manifest path")
    parser.add_argument("--split-assignments", default="evaluation/artifacts/splits/split_assignments.csv", help="Output split assignments CSV path")
    parser.add_argument("--train-ratio", type=float, default=0.70)
    parser.add_argument("--val-ratio", type=float, default=0.15)
    parser.add_argument("--test-ratio", type=float, default=0.15)
    return parser.parse_args()


def main():
    args = parse_args()

    total = args.train_ratio + args.val_ratio + args.test_ratio
    if abs(total - 1.0) > 1e-9:
        raise SystemExit(f"Split ratios must sum to 1.0 (got {total})")

    # Stub only (Day 6): define interface and workflow before implementation.
    print("prepare_ieee_cis.py stub")
    print(f"train_transaction: {args.train_transaction}")
    print(f"train_identity:    {args.train_identity}")
    print(f"output_dir:        {args.output_dir}")
    print("Workflow (planned): left join on TransactionID -> sort by TransactionDT -> fixed 70/15/15 split")
    print("No data processing implemented yet in this stub.")


if __name__ == "__main__":
    main()
