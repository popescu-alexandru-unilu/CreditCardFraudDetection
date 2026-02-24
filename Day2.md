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
