
## IEEE-CIS Preparation Workflow (Day 6 Spec)

### Inputs (local only, not committed)
- `train_transaction.csv`
- `train_identity.csv`

### Merge Rule
- Use a `LEFT JOIN` from `train_transaction` to `train_identity` on `TransactionID`
- Preserve all rows from `train_transaction`
- Missing identity rows are expected and must not be treated as errors

### Ordering and Split Policy (Locked)
- Sort merged labeled rows by `TransactionDT` ascending
- Create a contiguous time-based split:
  - Train: first `70%`
  - Validation: next `15%`
  - Test: final `15%`

### Leakage Controls (Locked)
- No random split
- No tuning on test split
- Any future preprocessing/encoding/statistics must be fit on train only
- Validation/test must use train-fitted transforms only

### Planned Artifacts
- `evaluation/artifacts/manifests/split_manifest_v1.json`
- `evaluation/artifacts/splits/split_assignments.csv`

### Current Status (Day 6)
- Script interface stub created (`evaluation/scripts/prepare_ieee_cis.py`)
- Dataset files not yet available locally, so split generation is deferred
