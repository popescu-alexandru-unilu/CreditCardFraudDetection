# Day 07 - Track A (Fair MVP Comparison)

## Objective
Run the fairness-first comparison: hard-coded rules vs ML using MVP-compatible features.

## Tasks
1. Implement Track A feature builder (MVP-compatible features).
2. Add causal velocity feature (`recent_count_10m`) from prior rows only.
3. Implement `A_RULE_MVP` offline rules baseline aligned to deployed rule logic.
4. Disable blacklist/whitelist rules for IEEE-CIS and document as not applicable.
5. Train/evaluate `A_LR_MVP`.
6. Train/evaluate `A_RF_MVP`.
7. Save validation and test predictions for each experiment.
8. Compute and save metrics for each experiment.
9. Produce Track A comparison table.

## Evidence to Save
1. Track A feature manifest
2. `A_RULE_MVP` rule catalogue
3. Prediction files (`val` and `test`)
4. Metrics JSONs
5. `track_a_comparison.csv`

## Pass Gate
1. Track A includes rules + LR + RF on the same split and same feature set.
2. Metrics are computed consistently across methods.
3. No test tuning occurred.

## Report Back Format
1. Track A experiments completed
2. Metrics summary (PR-AUC, Precision, Recall, F1, cost if available)
3. Failures/debug issues
4. Day 08 readiness
