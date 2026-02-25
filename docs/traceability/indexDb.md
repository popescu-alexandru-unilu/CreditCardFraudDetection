# Indexing Decision (Day 5)

## Decision
Database indexing scope is intentionally minimal for the current demo-first phase.

## Approved Scope (Only Two Targeted Indexes)
The project allows only these hot-path indexes at this stage:

1. `TRANSFERS (CARD_TOKEN, TRANSFER_TIME)`
- Purpose: supports velocity lookup (`countRecentCardToken(...)`) used in transaction evaluation.

2. `CARD_COLLECTION (CARD_TOKEN, COLLECTION_TYPE, ACTIVE)`
- Purpose: supports blacklist/whitelist lookup checks.

## Deferred (Not in Scope Now)
- Broad indexing campaign
- General query tuning across all tables
- Indexes added without measured need
- Performance optimization beyond demo-scale interactive usage

## Rationale
- Current priority is reliable demo operation and thesis evidence capture.
- Over-indexing before measurement adds complexity without clear benefit.
- The two approved indexes target the most frequently used fraud-evaluation lookup paths.

## Performance Strategy (Current Phase)
- Validate functionality first
- Capture basic latency observations during demo usage
- Add broader tuning only if measured evidence shows a bottleneck

## Future Trigger for Expansion
Broader indexing work will be reconsidered only if:
- interactive API latency becomes unacceptable, or
- profiling/query evidence identifies a repeatable bottleneck.

## Related Code Paths
- `backend/src/main/java/com/project/antifraud/repo/TransferRepo.java`
- `backend/src/main/java/com/project/antifraud/repo/CardDetailsRepo.java`
- `backend/src/main/java/com/project/antifraud/service/FraudDetectionService.java`

## Thesis Alignment Note
This supports the thesis claim as:
- "minimal targeted indexes for hot-path queries; broader indexing deferred pending measured need."
