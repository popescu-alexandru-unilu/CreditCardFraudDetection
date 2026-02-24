# Day 02 - Traceability and Baseline Evidence

## Objective
Create the control system for the thesis: requirements-to-code-to-evidence traceability.

## Tasks
1. Create `docs/traceability/rtm.csv`.
2. Add initial rows for core thesis claims and FR/NFR items.
3. Map each row to existing code paths.
4. Add verification method for each row.
5. Add evidence artifact target for each row.
6. Mark each row status as `present`, `broken`, `missing`, or `unverified`.
7. Create `docs/baseline/baseline-checklist.md` from Day 01 results.
8. Create a prioritized gap list (demo blockers first).

## Evidence to Save
1. `docs/traceability/rtm.csv` (initial version).
2. `docs/baseline/baseline-checklist.md`.
3. Gap list with priorities and owner notes.

## Pass Gate
1. Every core thesis claim has an RTM row.
2. Every RTM row has a code path or explicit gap.
3. Demo blockers are clearly ranked.

## Report Back Format
1. RTM row count
2. Core claims mapped
3. Top 10 gaps
4. Day 03 recommended targets

# My work :
8080, 8443, and 9990 are all owned by the same PID: 52612
PID 52612 is a java process
This confirms the blocker is a Java server already running (very likely an old WildFly instance)
PID 52612 confirmed as standalone.bat Java process
Stopped PID 52612 to free WildFly port
You stopped PID 52612 (the stale standalone.bat Java process).
8080, 8443, and 9990 are now free (no netstat output).
WildFly can now be started normally without port conflict.
About the port-offset failure
Not a blocker anymore.
You do not need port offset since the ports are free.
 ever need it later in PowerShell, use stop-parsing:& "$env:JBOSS_HOME\bin\standalone.bat" --% -Djboss.socket.binding.port-offset=100
WildFly clean boot success line (WFLYSRV0025)
Datasource runtime summary (enabled, jndi-name, connection-url, user-name, password redacted)
Backend deployment success (WFLYSRV0010)
Web context /backend
REST app deployment line (optional but good evidence)

Deploy marker is correct: backend.war.deployed
Backend API is reachable on the real path: http://localhost:8080/backend/api/transfer?page=0&size=20
Real HTTP smoke result is 200 OK
Response body contains actual transfer records (not a placeholder/error), so JAX-RS + DB + serialization are functioning at baseline
RTM file now exists at repo root path: rtm.csv
Header is correct
present = implemented and already evidenced
unverified = appears implemented but evidence not yet collected
broken = implemented but failing or inconsistent
missing = not implemented yet

## Top 10 Gaps (Ranked after Day 2)

1. Backend tests blocked by Mockito/ByteBuddy mock-maker issue (`test/tooling`)
2. API error contract (`400/404/409`) not verified yet (`api`)
3. Rule explanations in API response not explicitly verified (`api/dto`)
4. Duplicate `externalRef` conflict handling not verified (`backend`)
5. Frontend re-smoke against now-running backend not done (`frontend/api`)
6. Frontend API base path/context confirmation not documented after backend recovery (`frontend`)
7. Rule-engine unit test coverage inadequate/unverified (`backend/test`)
8. RTM evidence artifact folders/files not created yet (`docs/evidence`)
9. IEEE-CIS evaluation pipeline not started (`evaluation`)
10. Reproducibility pack/experiment configs not started (`evaluation/docs`)
