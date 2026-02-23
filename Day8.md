# Day 08 - Track B (Extended IEEE-CIS Benchmark)

## Objective
Run the richer-feature benchmark comparison and keep it explicitly separate from MVP deployment claims.

## Tasks
1. Implement Track B feature builder with locked feature policy.
2. Select `V*` subset on train only (cap 50, lowest missingness).
3. Implement train-only fitted preprocessing (imputation, encoding, scaling if used).
4. Implement `B_RULE_IEEE_LITE` rule baseline (max 12 rules).
5. Train/evaluate `B_LR_EXT`.
6. Train/evaluate `B_RF_EXT`.
7. Save validation and test predictions.
8. Compute and save metrics.
9. Produce Track B comparison table.
10. Document feature-set differences between Track A and Track B.

## Evidence to Save
1. Track B feature manifest
2. `B_RULE_IEEE_LITE` rule catalogue
3. Prediction files (`val` and `test`)
4. Metrics JSONs
5. `track_b_comparison.csv`

## Pass Gate
1. Track B experiments are reproducible and use the same split as Track A.
2. Track B is labeled as benchmark comparison, not deployed MVP equivalent.
3. Feature selection and preprocessing are train-only.

## Report Back Format
1. Track B experiments completed
2. Metrics summary
3. Feature policy summary
4. Differences vs Track A
