# Rule Catalogue (Source for Appendix B)

## Purpose
This document lists the currently implemented fraud rules used by the backend rule engine, including scoring points, decision thresholds, and rationale. It is the source artifact for thesis Appendix B.

## Scoring and Decision Context
- The rule engine outputs a `riskScore` and triggered rules (`activationRules`).
- `FraudDetectionService` may override the final decision using amount thresholds after rule/ML scoring.
- Rule engine decision thresholds (`RuleEngine.decide`):
- `blacklisted = true` -> `BLOCK`
- `score >= 75` -> `BLOCK`
- `score >= 40` -> `REVIEW`
- otherwise -> `APPROVE`
- Amount override rules (`FraudDetectionService`):
- `amount >= 5000` -> minimum `REVIEW`, risk floor `50`
- `amount >= 10000` -> minimum `BLOCK`, risk floor `100`

## Rule Summary Table
| Rule Code | Signals Used | Condition | Points |
|---|---|---|---:|
| `BLACKLISTED_CARD` | `blacklisted` | Card is on blacklist | 100 |
| `AMOUNT_CRITICAL` | `blacklisted`, `amount` | Blacklisted card and `amount >= 10000` | 40 |
| `AMOUNT_HIGH` | `blacklisted`, `amount` | Blacklisted card and `amount >= 5000` and `< 10000` | 20 |
| `HIGH_RISK_COUNTRY` | `blacklisted`, `vendorCountry` | Blacklisted card and vendor country in `KP, IR, RU, NG, SY` | 30 |
| `NIGHT_ACTIVITY` | `transferTime` | Hour between `00:00` and `05:59` | 10 |
| `VELOCITY_CHECK` | `recentCount` | `recentCount >= 10` in 10-minute window | 35 |
| `UNCOMMON_CURRENCY` | `currency` | Currency not in `USD, EUR, GBP, RON` | 12 |
| `WHITELISTED_CARD` | `whitelisted` | Card is on whitelist | -23 |

## Rule Details

### BLACKLISTED_CARD
- Rule Code: `BLACKLISTED_CARD`
- Condition Summary: Card token is present in the blacklist.
- Points: `100`
- Rationale: Known risky/fraudulent cards should immediately receive maximum risk weighting.
- Signals Used: `blacklisted`
- Notes: Strong hard trigger. Rule engine decision logic also forces `BLOCK` when `blacklisted = true`.

### AMOUNT_CRITICAL
- Rule Code: `AMOUNT_CRITICAL`
- Condition Summary: Card is blacklisted and transaction amount is `>= 10000`.
- Points: `40`
- Rationale: Very high-value transactions on already suspicious cards increase expected loss severity.
- Signals Used: `blacklisted`, `transfer.amount`
- Notes: Evaluated only inside the blacklisted branch.

### AMOUNT_HIGH
- Rule Code: `AMOUNT_HIGH`
- Condition Summary: Card is blacklisted and transaction amount is `>= 5000` and `< 10000`.
- Points: `20`
- Rationale: High-value transactions on blacklisted cards increase risk severity.
- Signals Used: `blacklisted`, `transfer.amount`
- Notes: Evaluated only inside the blacklisted branch. Mutually exclusive with `AMOUNT_CRITICAL` due `else if`.

### HIGH_RISK_COUNTRY
- Rule Code: `HIGH_RISK_COUNTRY`
- Condition Summary: Card is blacklisted and vendor country is one of `KP`, `IR`, `RU`, `NG`, `SY`.
- Points: `30`
- Rationale: High-risk jurisdictions increase the fraud profile of already suspicious transactions.
- Signals Used: `blacklisted`, `transfer.vendorCountry`
- Notes: Evaluated only inside the blacklisted branch.

### NIGHT_ACTIVITY
- Rule Code: `NIGHT_ACTIVITY`
- Condition Summary: Transaction hour is between `0` and `5` inclusive.
- Points: `10`
- Rationale: Off-hours activity can indicate anomalous or fraudulent behavior.
- Signals Used: `transfer.transferTime`
- Notes: Verified in Day 3 API/UI evidence (`activationRules` showed `NIGHT_ACTIVITY`).

### VELOCITY_CHECK
- Rule Code: `VELOCITY_CHECK`
- Condition Summary: At least `10` transactions for the card token within the recent 10-minute window.
- Points: `35`
- Rationale: Rapid repeated attempts are a common fraud/card-testing signal.
- Signals Used: `recentCount`
- Notes: `recentCount` is provided by repository query in service layer.

### UNCOMMON_CURRENCY
- Rule Code: `UNCOMMON_CURRENCY`
- Condition Summary: Transaction currency is not `USD`, `EUR`, `GBP`, or `RON`.
- Points: `12`
- Rationale: Out-of-pattern currency usage can indicate cross-border or anomalous behavior.
- Signals Used: `transfer.currency`
- Notes: Baseline accepted currencies are hard-coded in `RuleEngine`.

### WHITELISTED_CARD
- Rule Code: `WHITELISTED_CARD`
- Condition Summary: Card token is present in the whitelist.
- Points: `-23`
- Rationale: Known-good cards reduce risk score to lower false positives.
- Signals Used: `whitelisted`
- Notes: Negative score contribution; total score is clamped to minimum `0` after aggregation.

## IEEE-CIS Track A Mapping Notes (for later)
- Rules requiring operational list signals (`blacklisted`, `whitelisted`) may be marked `not applicable` in Track A if equivalent signals are unavailable.
- Track A should keep only rules that can be expressed with MVP-compatible or dataset-derivable signals.
- `NIGHT_ACTIVITY`, `VELOCITY_CHECK`, and `UNCOMMON_CURRENCY` are likely easier to map than blacklist/whitelist rules.

## Evidence Links
- Day 3 API list/detail evidence with `activationRules`
- Day 3 UI screenshot showing `Latest Assessment -> Activation Rules`
- `backend/src/main/java/com/project/antifraud/service/RuleEngine.java`
- `backend/src/main/java/com/project/antifraud/service/FraudDetectionService.java`

## Top Gaps (Ranked after Day 4)

1. Duplicate externalRef behavior lacks automated test coverage (`backend/test`)
2. Rule engine trigger coverage is still limited (only service-level evidence and manual verification) (`backend/test`)
3. API error contract coverage is still partial beyond current 400/404/409 cases (`api/test`)
4. RTM evidence artifact files referenced in CSV are not yet materialized under `docs/evidence` (`docs/evidence`)
5. Ownership/refactor log not started (`docs/ownership`)
6. IEEE-CIS evaluation pipeline not started (`evaluation`)
7. Reproducibility configs/scripts not started (`evaluation/config`, `evaluation/scripts`)
8. Appendix/API docs assembly not started (`docs/appendix`)
9. Frontend smoke evidence remains manual-only (`frontend/test`)
10. Schema/index patch artifact for minimal hot-path indexes not created yet (`databaseOracle`)

