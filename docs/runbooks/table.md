# Draft-to-Code Framework Alignment Audit (D06-TRC-02)

| Framework | Draft Claim | Code Path(s) | Evidence | Status | Next Code Action |
|---|---|---|---|---|---|
| Java EE 8 (`javax.*`) | Runtime backend uses Java EE APIs | `backend/src/main/java/...`, `backend/pom.xml` | Build + deploy evidence | aligned | none |
| JAX-RS | REST API endpoints + exception mapping | `backend/src/main/java/com/project/antifraud/api/TransferResources.java`, `backend/src/main/java/com/project/antifraud/exception/GlobalExceptionMapper.java` | API 200/400/404/409 evidence | aligned | none |
| EJB (`@Stateless`) | Service orchestration layer | `backend/src/main/java/com/project/antifraud/service/FraudDetectionService.java` | compile + tests + API flows | aligned | none |
| CDI (`@Inject`, scopes) | Component wiring | `FraudDetectionService.java`, `RuleEngine.java`, `TransferMapper.java` | compile/runtime behavior | aligned | none |
| JPA | Persistence entities + repo-backed queries | `backend/src/main/java/com/project/antifraud/entity/*`, `TransferRepo.java`, `persistence.xml` | Oracle deploy + list/search API | aligned | none |
| Bean Validation | Request validation and mapped errors | `TransferRequest.java`, `TransferResources.java`, `GlobalExceptionMapper.java` | 400 error evidence | partial | add more invalid payload test cases later |
| JSON-B / DTO serialization | Stable JSON API responses via DTOs | `TransferResponse.java`, `ActivationRulesDto.java`, `TransferMapper.java` | `activationRules` visible in API/UI | aligned | none |
| Oracle integration | Runtime datasource + persistence on Oracle | `backend/wildfly-start.cli`, `persistence.xml`, schema SQL | WildFly datasource + API smoke | aligned | optional minimal index SQL patch later |
| React + Vite | UI for submit/search/result display | `frontend/src/*` | UI screenshots + manual smoke | aligned | optional automated UI smoke later |
| Python + scikit-learn (offline) | IEEE-CIS evaluation pipeline | `evaluation/` | workspace/config stubs only | partial | implement prep/split + Track A scripts |
Top next code gaps :
evaluation prep script implementation
real split generation (dataset required)
offline rules baseline
Track A feature builder
metrics/report generation