# Day 03 - Backend API and DTO Stabilization

## Objective
Make API responses safe, consistent, and thesis-aligned (rule explanations included without entity leakage).

## Tasks
1. Refactor `TransferResponse` to expose rule explanations via DTOs only.
2. Use `ActivationRulesDto` in API responses.
3. Update `TransferMapper` to map entity rules to DTOs explicitly.
4. Ensure `getTransfer`, `search`, and latest-result paths return consistent fields.
5. Implement or restore duplicate `externalRef` conflict handling.
6. Verify error handling returns `ApiError` with correct status codes.
7. Add unit tests for mapper/DTO serialization behavior.
8. Add tests or checks for `400`, `404`, and `409` API behavior.

## Evidence to Save
1. Sample success response JSON with rule explanations.
2. Sample error JSON for `400`, `404`, `409`.
3. Test output summary.
4. Updated RTM rows for API/explanations/error handling.

## Pass Gate
1. No JPA entities are exposed in DTO responses.
2. Rule explanations are visible in API responses.
3. Duplicate `externalRef` behavior is deterministic and documented.
4. Error contract is stable.

## Report Back Format
1. Files changed
2. API response examples
3. Test results
4. Remaining API issues

Vite app loads successfully
Submit flow works end-to-end
Search flow works and shows created transaction
/backend/api integration confirmed
Rule explanations currently not visible in UI response/list (Activation Rules empty)
dependency tree finding (version mismatch)
surefire plugin typo found
pom.xml fix applied
mvn test result after fix
whether failure moved from tooling -> logic
The Mockito/ByteBuddy tooling error is gone
The old failure (MockMaker / NoSuchFieldError: JAVA_V21) is resolved
mvn test now runs real tests and reaches a logic assertion failure:
expected: <APPROVE> but was: <BLOCK>
Root cause: Byte Buddy version mismatch + surefire plugin artifact typo
Fix applied in pom.xml
mvn test now runs tests
Remaining failure is logic-level (FraudDetectionServiceTest.mlModelUsesModelProbability assertion mismatch)
Request URL used
HTTP status (404, 400)
Error body shape (message, details, timestamp)
Short note whether GlobalExceptionMapper behavior matches expectations
nvalid query params return 400 (good)
Nonexistent ID currently returns 500 instead of expected 404 (bug)
Error body shape was not captured yet (status only)
GET /transfer/999999999 expected 404, actual 500 (defect discovered)
GET /transfer?approval=INVALID... returns 400
GET /transfer?from=not-a-date... returns 400
Error body shape (if JSON appears)
Root cause excerpt from server log for the 500
400 error contract is working for invalid query enum/date
Error payload shape is consistent JSON (message, details, timestamp)
Missing transfer id currently returns 500 instead of 404 (defect)
Example 500 details include javax.ws.rs.NotFoundException: transfer was not found...
fix(api): map missing transfer requests to 404 instead of 500 (D03-API-01B)
mvn -DskipTests package succeeded
Missing ID returns 404 Not Found with Content-Type: application/json
Invalid approval still returns 400 Bad Request with Content-Type: application/json
This closes the 500/HTML vs JSON 404 API contract bug.
before: 500 / later 404 text/html
final: 404 JSON ApiError
note the fix touched FraudDetectionService.java and GlobalExceptionMapper.java
Before: activationRules missing from list payload
After: activationRules present with DTO objects / empty arrays
Note: transient 404/500 during redeploy due context replacement (UT015023), resolved after .deployed
API now returns activationRules
UI shows triggered rules (example: NIGHT_ACTIVITY (10))
First POST status/result summary.
Second POST 409 response body.
Files changed (FraudDetectionService.java, maybe TransferRepo.java).
Optional DB count result.
first POST 201
second POST 409
409 JSON body
file changed: FraudDetectionService.java (and TransferRepo.java if you changed it)
Request payload used (D03-EVID-001)
POST status + response snippet
GET /transfer/{id} status + response snippet
GET /transfer/{id}/status status + response snippet
GET /transfer?... status + response snippet
Note whether activationRules was populated or empty
POST /backend/api/transfer -> 201
GET /backend/api/transfer/{id} -> 200
GET /backend/api/transfer/{id}/status -> 200
GET /backend/api/transfer?cardToken=card_evid_001&page=0&size=20 -> 200
activationRules is present and populated (NIGHT_ACTIVITY, 10) in POST/detail/list responses
Test payload id/reference: D03-EVID-001
Created record id: 6196153
Status codes for POST/detail/status/list
Example activationRules snippet:
NIGHT_ACTIVITY (10)

## Top Gaps (Ranked after Day 3)

1. FraudDetectionService unit test logic failure remains (`APPROVE` vs `BLOCK`) (`backend/test`)
2. Rule engine / decision policy unit coverage is still limited (`backend/test`)
3. API error contract coverage is partial (400/404/409 evidenced, more invalid payload cases pending) (`api/test`)
4. Duplicate externalRef behavior lacks automated test coverage (`backend/test`)
5. RTM evidence files referenced in CSV are not yet materialized as repo files (`docs/evidence`)
6. Frontend smoke evidence is manual only (no repeatable test script) (`frontend/test`)
7. Code quality/ownership refactor notes not started (`docs/ownership`)
8. IEEE-CIS evaluation pipeline not started (`evaluation`)
9. Reproducibility config/scripts not started (`evaluation/config`, `evaluation/scripts`)
10. Appendix/API docs assembly not started (`docs/appendix`)

