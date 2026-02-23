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
