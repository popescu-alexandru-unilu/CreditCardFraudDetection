# Master Execution Plan (Demo-First + Thesis Evidence)

## Goal
Build a working, explainable credit card fraud detection MVP and produce thesis-grade evidence proving the implementation and IEEE-CIS comparisons (hard-coded rules vs ML).

## Constraints (Locked)
1. Codex does not edit code/files; only guides and reviews.
2. Runtime target is Java EE 8 (`javax.*`) on WildFly 23.
3. Build/test runtime target is JDK 17.
4. Oracle is required for demo path.
5. IEEE-CIS is the only evaluation dataset.
6. Core thesis claims stay fixed.
7. DB indexing scope is minimal and targeted only.

## Core Outcomes
1. Working product demo (backend + Oracle + UI).
2. Defensible engineering ownership (refactors + tests + notes).
3. Reproducible thesis evidence (IEEE-CIS experiments + reports + appendices).

## Phase Summary
1. Environment baseline and truth-finding.
2. Traceability and evidence scaffolding.
3. Backend/API/DTO stabilization and safe rule explanations.
4. Rule engine and service refactor with tests.
5. Frontend demo integration + Oracle minimal hot-path indexing.
6. IEEE-CIS preprocessing and leakage-safe split.
7. Track A comparison (fair MVP features).
8. Track B comparison (extended IEEE-CIS benchmark).
9. Thresholding, cost evaluation, reproducibility reruns, reports.
10. Thesis evidence pack and appendix artifacts.

## Minimal Targeted Index Policy (Locked)
1. Add only `TRANSFERS (CARD_TOKEN, TRANSFER_TIME)` for velocity lookups.
2. Add only `CARD_COLLECTION (CARD_TOKEN, COLLECTION_TYPE, ACTIVE)` for blacklist/whitelist lookups.
3. No broad indexing campaign.

## IEEE-CIS Comparison Policy (Locked)
1. Track A: rules vs ML on MVP-compatible features.
2. Track B: rules vs ML on extended IEEE-CIS features.
3. Time-based split (70/15/15).
4. Tune on validation only.
5. Freeze thresholds before test.
6. Report PR-AUC, Precision, Recall, F1, confusion matrix, triage rates, expected cost.

## Definition of Done
1. Demo runs on WildFly 23 + Oracle.
2. Rule explanations are returned safely via DTOs.
3. RTM maps core thesis claims to code and evidence.
4. IEEE-CIS Track A and Track B results are reproducible.
5. Thesis appendices are backed by actual repo artifacts.
