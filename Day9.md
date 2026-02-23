# Day 09 - Thresholding, Cost Evaluation, Reports, Reproducibility

## Objective
Turn raw model scores into operational comparisons and thesis-ready outputs.

## Tasks
1. Implement validation-only threshold tuning for `t_review` and `t_block`.
2. Apply frozen thresholds to test for all required experiments.
3. Compute triage metrics (approve/review/block rates).
4. Compute expected cost under default cost matrix.
5. Run at least one cost sensitivity variant and compare ranking changes.
6. Generate summary tables and plots (PR curves, cost breakdown).
7. Re-run at least one experiment end-to-end to confirm reproducibility.
8. Document exact commands and configs used.

## Evidence to Save
1. Threshold tuning outputs (per experiment)
2. Cost evaluation outputs
3. Final comparison tables (`md` and `csv`)
4. Plot images
5. Reproducibility rerun notes and matching results summary

## Pass Gate
1. Thresholds are tuned on validation only.
2. Test results are frozen and reproducible.
3. Track A and Track B summaries are both present.
4. Cost-based interpretation is documented.

## Report Back Format
1. Threshold policy used
2. Cost matrix used and sensitivity variant
3. Final ranking per track
4. Reproducibility rerun result
