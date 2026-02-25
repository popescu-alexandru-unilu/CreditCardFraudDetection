# Day 05 - Frontend Demo Path + Oracle Hot-Path Support

## Objective
Complete the end-to-end demo path and apply minimal Oracle tuning only where justified.

## Tasks
1. Fix frontend API base URL default to match deployed backend context path.
2. Validate submit flow end-to-end from UI to backend to Oracle.
3. Validate search/list/status/detail flow in UI.
4. Confirm independent loading states for submit vs search actions.
5. Apply minimal Oracle hot-path indexes only:
6. `TRANSFERS (CARD_TOKEN, TRANSFER_TIME)`
7. `CARD_COLLECTION (CARD_TOKEN, COLLECTION_TYPE, ACTIVE)`
8. Capture a simple before/after latency check for submit/search.
9. Document that broader indexing is deferred by policy.

## Evidence to Save
1. UI screenshots (submit result, search list, errors if applicable).
2. API sample responses from live system.
3. Oracle index SQL patch and execution output summary.
4. Latency notes (method + results).
5. RTM updates for UI and DB claims.

## Pass Gate
1. Working demo path is stable on WildFly 23 + Oracle.
2. Only the two approved indexes were added.
3. Latency evidence is recorded.

## Report Back Format
1. Frontend changes
2. Demo flow status
3. Oracle index patch summary
4. Latency observations
5. Remaining demo blockers

# my work:

## D05-EVID-01 API Evidence Files

- `POST /backend/api/transfer` -> `201`, saved to `docs/evidence/api/post-transfer.json`
- `GET /backend/api/transfer/{id}` -> `200`, saved to `docs/evidence/api/get-transfer-detail.json`
- `GET /backend/api/transfer/{id}/status` -> `200`, saved to `docs/evidence/api/get-transfer-status.json`
- `GET /backend/api/transfer?cardToken=card_day5_001&page=0&size=20` -> `200`, saved to `docs/evidence/api/get-transfer-list.json`
- `GET /backend/api/transfer?approval=INVALID&page=0&size=20` -> `400`, saved to `docs/evidence/api/error-400-invalid-approval.json`
- `GET /backend/api/transfer/999999999` -> `404`, saved to `docs/evidence/api/error-404-missing-transfer.json`
- Duplicate `POST /backend/api/transfer` (`externalRef=D05-EVID-001`) -> `409`, saved to `docs/evidence/api/error-409-duplicate-externalref.json`
## D05-FE-01 Frontend Demo Screenshots

- `docs/evidence/ui/submit-form-filled.png`  
  Shows the manual test form with representative input values before assessment.

- `docs/evidence/ui/latest-assessment-rule-visible.png`  
  Shows `Latest Assessment` with approval, risk score, and visible `Activation Rules` (e.g., `NIGHT_ACTIVITY`).

- `docs/evidence/ui/search-results-list.png`  
  Shows the transfer list/search results after submission, confirming UI rendering of backend data.

![alt text](image.png)
![alt text](image-1.png)
![alt text](image-2.png)
# API Documentation (Appendix D Draft)

## Base URL
- `http://localhost:8080/backend/api`

## 1. Create Transfer
- Endpoint: `POST /transfer`
- Purpose: Submit a transfer for fraud assessment and persistence
- Expected Status: `201 Created`
- Evidence File: `docs/evidence/api/post-transfer.json`

### Example Request (JSON)
```json
{
  "externalRef": "D05-EVID-001",
  "cardToken": "card_day5_001",
  "amount": 131,
  "currency": "USD",
  "vendorId": "v-day5",
  "vendorCountry": "US",
  "customerId": "c-day5",
  "ipAddress": "203.0.113.88",
  "transferTime": "2026-02-24T01:15:00"
}

## D05-API-01 API Docs Draft

- Created `docs/traceability/api_docs.md` (Appendix D draft)
- Added examples for:
  - POST `/transfer`
  - GET `/transfer/{id}`
  - GET `/transfer/{id}/status`
  - GET `/transfer` list/search
  - `400`, `404`, `409` error responses
- All examples reference saved evidence under `docs/evidence/api/`

### 3. Update `Day5.md`
Add a short section:
```md
## D05-OPS-01 Demo Runbook

- Created `docs/runbooks/demo-runbook.md`
- Captured exact local startup commands for:
  - environment setup
  - WildFly start
  - backend build/deploy
  - frontend start
  - API smoke checks
- Added troubleshooting for:
  - port conflicts
  - wrong working directory (`mvn` no POM)
  - transient redeploy 404/500
  - PowerShell URL/JSON quoting issues
  ## D05-OPS-01 Demo Runbook

- Created `docs/traceability/run_book.md`
- Documented exact local demo commands for:
  - environment setup (`JAVA_HOME`, `JBOSS_HOME`)
  - WildFly start
  - backend build/deploy (`mvn -DskipTests package`, WAR copy)
  - deploy marker verification (`backend.war.deployed`)
  - API smoke checks (`200`, `404`, `400`)
  - frontend startup (`npm run dev`)
- Added troubleshooting for:
  - port conflicts on `8080` / `8443` / `9990`
  - wrong working directory (`mvn` no POM)
  - transient redeploy errors (`UT015023`, temporary `404/500`)
  - PowerShell URL/JSON quoting issues
  - frontend `AggregateError [ECONNREFUSED]`
- Observed local example:
  - ports `8080`, `8443`, `9990` were listening on PID `45896` (`java.exe`, WildFly)
  - backend package build succeeded on local setup
  ## D05-DB-01 Minimal Indexing Decision

- Created `docs/db/indexing-decision.md`
- Locked DB tuning scope to minimal targeted indexing only (no broad indexing campaign)
- Approved hot-path indexes:
  - `TRANSFERS (CARD_TOKEN, TRANSFER_TIME)`
  - `CARD_COLLECTION (CARD_TOKEN, COLLECTION_TYPE, ACTIVE)`
- Broader indexing deferred until measured need
## Top Gaps (Ranked after Day 5)

1. IEEE-CIS evaluation pipeline not started (`evaluation`)
2. Reproducibility configs/scripts not started (`evaluation/config`, `evaluation/scripts`)
3. Experiment tracking/report outputs not started (`evaluation/reports`, `evaluation/artifacts`)
4. RTM evidence artifact paths exist, but some referenced files are still docs-only (no generated evaluation outputs yet)
5. Appendix/API docs draft exists but not final appendix assembly (`docs/traceability/api_docs.md`)
6. Rule engine trigger automated tests remain limited (`backend/test`)
7. Duplicate externalRef automated test coverage is still deferred (`backend/test`)
8. Frontend smoke evidence is manual only (`docs/evidence/ui`, no automated UI checks)
9. Minimal index decision is documented, but SQL patch file is not created yet (`databaseOracle`)
10. Ownership/refactor log / AI-use log not started (`docs/ownership`, `docs/appendix`)



