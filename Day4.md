# Day 04 - Rule Engine and Service Refactor

## Objective
Refactor fraud decision logic so it is explainable, testable, and clearly yours.

## Tasks
1. Refactor `RuleEngine` into explicit rule components/strategies (or an equivalent clearly modular design).
2. Keep rule catalogue logic centralized and readable.
3. Keep final triage decision logic centralized in `FraudDetectionService`.
4. Verify and document threshold behavior for RULES/ML/HYBRID modes.
5. Verify amount overrides (`>=5000`, `>=10000`) and blacklist/whitelist interactions.
6. Add unit tests for rule triggers and scoring.
7. Add unit tests for triage thresholds and amount overrides.
8. Update Appendix B draft rule catalogue source artifact (repo-side document or structured file).

## Evidence to Save
1. Rule catalogue artifact (versioned).
2. Unit test results for rule engine and service decisioning.
3. Example evaluations showing triggered rules and final decision.
4. RTM updates for FR-04 and maintainability claims.

## Pass Gate
1. Rule logic is modular and explainable.
2. Decision policy behavior is covered by tests.
3. You can explain each rule and where it is implemented.

## Report Back Format
1. Rule structure summary
2. Tests added and passing/failing
3. Behavior changes (if any)
4. Open questions before Day 05
D04-TEST-01 → root cause isolated
D04-SVC-01 → resolved (by correcting the test setup; no service change needed)
