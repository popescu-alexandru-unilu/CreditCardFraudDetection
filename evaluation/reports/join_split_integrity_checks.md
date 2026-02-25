# IEEE-CIS Join/Split Integrity Checks (Day 6 Spec)

## Purpose
Defines the validation checks that must be run after IEEE-CIS merge and split generation to confirm correctness and leakage safety.

## Current Status
- Dataset files are not available locally yet
- Split generation is deferred
- This file defines the exact checks to run once split artifacts are generated

## Required Checks

### 1. Transaction Row Preservation After LEFT JOIN
Objective:
- Confirm the merge preserves all rows from `train_transaction.csv`

Check:
- `merged_row_count == train_transaction_row_count`

Failure meaning:
- Join logic is wrong (not a left join or duplicate join expansion issue)

### 2. Split Assignment Schema
Objective:
- Confirm split assignments file has the expected columns

Expected columns:
- `TransactionID`
- `TransactionDT`
- `split`

Accepted split values:
- `train`
- `validation`
- `test`

## 3. Time Ordering (No Temporal Leakage)
Objective:
- Confirm contiguous time-based split order using `TransactionDT`

Checks:
- `max(TransactionDT in train) <= min(TransactionDT in validation)`
- `max(TransactionDT in validation) <= min(TransactionDT in test)`

## 4. No Overlap Across Splits
Objective:
- Confirm the same `TransactionID` is not assigned to multiple splits

Checks:
- No duplicate `TransactionID` across split groups
- Total unique `TransactionID` in assignments equals total assigned rows

## 5. Split Ratios (Approximate)
Objective:
- Confirm split sizes are approximately `70/15/15`

## 6. Label Prevalence by Split
Objective:
- Record fraud prevalence (`isFraud` rate) by split

## 7. Reuse Constraint
Objective:
- Use the same split assignments for Track A and Track B experiments
