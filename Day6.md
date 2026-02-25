# Day 06 - IEEE-CIS Data Prep and Leakage-Safe Split

## Objective
Build the reproducible dataset foundation for all comparisons.

## Tasks
1. Create `evaluation/` folder structure and configs.
2. Add dataset manifest logic (paths, hashes, row counts).
3. Load `train_transaction.csv` and `train_identity.csv`.
4. Perform left join on `TransactionID`.
5. Build merged labeled dataset (`isFraud` from train_transaction).
6. Sort by `TransactionDT` ascending.
7. Create fixed time-based split (70/15/15).
8. Save split assignments and split manifest.
9. Report class prevalence in train/validation/test.
10. Add tests/checks for join integrity and split ordering.
11. Document leakage controls in `evaluation/README.md`.

## Evidence to Save
1. `dataset_manifest.json`
2. `split_manifest_v1.json`
3. `split_assignments.csv`
4. Split prevalence summary
5. Integrity test/check outputs

## Pass Gate
1. All future experiments can reuse the same split.
2. Split is strictly time-ordered.
3. No preprocessing fitted on validation/test.

## Report Back Format
1. Row counts (transaction, identity, merged)
2. Split sizes and fraud rates
3. Manifest files created
4. Leakage controls implemented

## D06-EVAL-01 Evaluation Workspace Skeleton

- Created `evaluation/` workspace structure
- Added config stubs:
  - `evaluation/config/experiment.yaml`
  - `evaluation/config/cost_matrix.yaml`
- Added placeholder tracked directories for:
  - `evaluation/scripts/`
  - `evaluation/artifacts/manifests/`
  - `evaluation/artifacts/splits/`
  - `evaluation/reports/`
- No dataset processing or model training performed in this issue

## D06-EVAL-02 IEEE-CIS Dataset Manifest (Deferred - Dataset Not Present Locally)

- Created placeholder manifest: `evaluation/artifacts/manifests/dataset_manifest.json`
- Kaggle dataset files were not present locally at the attempted paths:
  - `train_transaction.csv`
  - `train_identity.csv`
- Added manifest schema with `pending_local_dataset` status and next steps
- Deferred hash/size/row-count recording until dataset is available locally
## D06-EVAL-03 IEEE-CIS Prep Script Stub + Merge/Split Spec

- Created `evaluation/scripts/prepare_ieee_cis.py` stub with planned CLI interface
- Defined merge/split workflow in `evaluation/README.md`:
  - left join on `TransactionID`
  - sort by `TransactionDT`
  - fixed time-based split `70/15/15`
- Documented leakage controls (train-only fit for future transforms)
- No dataset processing executed in this issue
(base) PS D:\CreditCardFraudDetection> Get-ChildItem .\evaluation | Select-Object Name

Name
----
artifacts
config
reports
scripts
README   
README.md
@'

## D06-EVAL-03 IEEE-CIS Prep Script Stub + Merge/Split Spec

- Created `evaluation/scripts/prepare_ieee_cis.py` stub with planned CLI interface
- Defined merge/split workflow in `evaluation/README.md`:
  - `LEFT JOIN` on `TransactionID`
  - sort by `TransactionDT`
  - fixed time-based split `70/15/15`
- Documented leakage controls (train-only fit for future transforms)
- No dataset processing executed in this issue
'@ | Add-Content .\Day6.md

## D06-EVAL-04 Split Artifact Schema (Deferred Generation)

- Created placeholder split manifest: `evaluation/artifacts/manifests/split_manifest_v1.json`
- Created header-only split assignments schema file: `evaluation/artifacts/splits/split_assignments.csv`
- Split generation deferred because IEEE-CIS dataset files are not yet present locally
- Locked split artifact expectations:
  - columns: `TransactionID`, `TransactionDT`, `split`
  - contiguous time-based split using `TransactionDT`
## D06-EVAL-04 Split Artifact Schema (Deferred Generation)

- Created placeholder split manifest: `evaluation/artifacts/manifests/split_manifest_v1.json`
- Created header-only split assignments schema file: `evaluation/artifacts/splits/split_assignments.csv`
- Split generation deferred because IEEE-CIS dataset files are not yet present locally
- Locked split artifact expectations:
  - columns: `TransactionID`, `TransactionDT`, `split`
  - contiguous time-based split using `TransactionDT`




## D06-EVAL-05 Join/Split Integrity Checks Spec

- Created `evaluation/reports/join_split_integrity_checks.md`
- Defined required validation checks for future IEEE-CIS merge/split execution:
  - left join row preservation
  - split schema validation
  - time ordering (`TransactionDT`)
  - no overlap across splits
  - approximate `70/15/15` ratio checks
  - fraud prevalence by split
  - split reuse across Track A / Track B
- Dataset not available locally yet, so checks are specified but not executed

@'

## D06-EVAL-05 Join/Split Integrity Checks Spec

- Created `evaluation/reports/join_split_integrity_checks.md`
- Defined required validation checks for future IEEE-CIS merge/split execution:
  - left join row preservation
  - split schema validation
  - time ordering (`TransactionDT`)
  - no overlap across splits
  - approximate `70/15/15` ratio checks
  - fraud prevalence by split
  - split reuse across Track A / Track B
- Dataset not available locally yet, so checks are specified but not executed
'@ | Add-Content .\Day6.md


## D06-EVAL-05 Join/Split Integrity Checks Spec

- Created `evaluation/reports/join_split_integrity_checks.md`
- Defined required validation checks for future IEEE-CIS merge/split execution
- Dataset not available locally yet, so checks are specified but not executed
