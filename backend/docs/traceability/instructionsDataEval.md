Define the business objective first: what error is more expensive (FP vs FN) and what KPI you optimize.
Set a data contract: required columns, types, allowed ranges, null rules, and fail-fast checks.
Run data quality profiling: missingness, duplicates, outliers, label consistency, class balance.
Check for leakage explicitly: remove features that contain future info or direct proxies of the label.
Split correctly for the problem: for fraud/time data, use time-based train/validation/test (not random shuffle).
Keep a baseline model (simple rules/logistic) to prove any complex model adds value.
Evaluate with imbalanced-safe metrics: PR-AUC, recall/precision at operating thresholds, confusion matrix.
Tune thresholds on validation using business cost (not only default 0.5 probability cutoff).
Do slice-based evaluation: by country, amount band, channel, device type, new vs returning users.
Perform stability checks: backtesting across multiple time windows and sensitivity to data shifts.
Track experiment lineage: dataset version, feature version, code commit, hyperparameters, random seed.
Hold out a final untouched test set for one-time report numbers only.
Add production monitoring: data drift, concept drift, metric decay, calibration drift, alert thresholds.
Define retraining and rollback policy before deployment (when to retrain, when to revert).