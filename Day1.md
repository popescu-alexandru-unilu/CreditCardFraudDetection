# Day 01 - Environment Baseline

## Objective
Establish the real current state on the target stack before changing code.

## Tasks
1. Confirm `java -version` and switch to JDK 17 if needed.
2. Confirm `mvn -version`.
3. Confirm WildFly version is 23.x.
4. Confirm Oracle datasource target name (`java:/jdbc/RiskDetection`).
5. Run Oracle schema setup (`databaseOracle/CreditCardFraudDetectionSchema.sql`) on a clean schema.
6. Build backend and record result.
7. Run backend tests on JDK 17 and record failures.
8. Start frontend and record current UI behavior (submit/search/list).
9. Record backend deployment/API behavior on WildFly 23.

## Evidence to Save
1. Versions snapshot (Java, Maven, WildFly).
2. DB schema creation output summary.
3. Backend build/test output summary.
4. Deployment outcome summary.
5. UI/API smoke observations.

## Pass Gate
1. You can state exactly what works and what fails.
2. Failures are categorized as environment, code bug, config bug, or data dependency.
3. No code changes made yet.

## Report Back Format
1. Versions
2. DB status
3. Backend build status
4. Backend test status
5. WildFly deploy status
6. Frontend status
7. Top 5 blockers



## My work:
# docs(plan): capture toolchain baseline and target stack (D01-ENV-01) 

    & "$env:JBOSS_HOME\bin\jboss-cli.bat" --version
    JBoss Admin Command-line Interface
    JBOSS_HOME: C:\wildfly-23.0.2.Final\wildfly-23.0.2.Final
    Release: <connect to the controller and re-run the version command to see the release info>
    JAVA_HOME: C:\Program Files\Java\jdk-17.0.18
    java.version: 17.0.18
    java.vm.vendor: Oracle Corporation
    java.vm.version: 17.0.18+8-LTS-264
    os.name: Windows 11
    os.version: 10.0
    mvn -version
    Apache Maven 3.9.10 (5f519b97e944483d878815739f519b2eade0a91d)
    Maven home: C:\Program Files\apache-maven-3.9.10
    Target stack = JDK 17 + WildFly 23.0.2.Final + Java EE 8 (javax.*) + Oracle

wildfly-start.cli:5:--driver-name=oracle \
wildfly-start.cli:6:--connection-url=jdbc:oracle:thin:@//localhost:1521/XEPDB1 \
wildfly-start.cli:7:--user-name=admin \    
Datasource JNDI confirmed in config: java:/jdbc/RiskDetection    
DB user/schema used for verification: ADMIN    
Table existence check: 5/5 present
Sequence existence check: 4/4 present
Schema script status:Ran cleanly
    USER
--------------------------------------------------------------------------------------------------------------------------------
ADMIN


TABLE_NAME
--------------------------------------------------------------------------------------------------------------------------------
ACTIVATION_RULES
CARD_COLLECTION
TRANSACTION_RECORDS
TRANSFERS
TRANSFER_LABELS


SEQUENCE_NAME
--------------------------------------------------------------------------------------------------------------------------------
SEQ_ACTIVATION_RULES
SEQ_CARD_COLLECTION
SEQ_TRANSACTION_RECORDS
TRANSACTIONS

Command used: mvn -DskipTests package
Result: BUILD SUCCESS
Build time (optional but useful): 5.309 s
Artifact exists: backend.war
[INFO] Total time:  5.309 s
[INFO] Finished at: 2026-02-24T10:56:45+02:00
----                 -------------         ------ ----
-a----         2/24/2026  10:56 AM        8641908 backend.war

mvn test executed in backend module on JDK 17
Result: BUILD FAILURE
Test summary: Tests run: 2, Failures: 0, Errors: 2, Skipped: 0
Failing test class: FraudDetectionServiceTest
Failure classification (important)
Classify this as:

environment/tooling (test dependency/runtime conflict)
Not application logic.
Why:

Failure happens before test logic executes (MockitoExtension.beforeEach)
Root issue is mock initialization (MockMaker) / Byte Buddy compatibility:
Could not initialize inline Byte Buddy mock maker
NoSuchFieldError: JAVA_V21

WildFly 23 starts (WFLYSRV0049: WildFly Full 23.0.2.Final)
Oracle datasource is configured and bound:
WFLYJCA0001: Bound data source [java:/jdbc/RiskDetection]
Deployment starts:
WFLYSRV0027: Starting deployment of "backend.war"
Deployment is rolled back because WildFly cannot bind ports:
8080 in use
8443 in use
9990 in use
Root blocker is environment port conflict, not app code:
127.0.0.1 (line 8080)
...8443
...9990

Top blocker for deployment baseline: WildFly boot failure due port conflicts (8080/8443/9990 already in use), causing deployment rollback.
Datasource and deployment initiation were confirmed before rollback.
Non-root-cause items (note but don’t over-focus)
server.log rotate failure (file in use) = warning/noise for baseline
ojdbc11 class-path warning = warning, not the boot blocker
Copy-Item failed because of wrong relative path, not app failure
backend.war can be copied to deployments (path issue resolved)
Ports 8080, 8443, 9990 are all occupied
All three are held by the same PID: 52612
This confirms the WildFly boot failure cause is a port conflict with another process (very likely another WildFly/Java server)
About the Get-Process error
You typed the placeholder literally (<PID>). In PowerShell, use the actual number:

Get-Process -Id 52612
That would be useful evidence but is optional now because you already proved the port conflict.
What you captured shows:

frontend is running
requests to /backend/api/transfer?page=0&size=20 are being attempted
backend is unreachable (ECONNREFUSED)
repeated errors are expected while auto-search/retries/manual clicks happen
D01-FE-01 can pass once you document it and add the blocker list.

What to add to Day1.md (frontend section)

Vite started successfully at http://localhost:5173/
UI renders
Initial search request is triggered on load
Search/submit requests fail with AggregateError [ECONNREFUSED]
Root cause links to Day 1 backend blocker (WildFly port conflict / backend unavailable)
Top 5 blockers 

WildFly port conflicts on 8080/8443/9990 prevent backend boot (env, critical, Day 2)
Frontend API calls fail with ECONNREFUSED because backend is unavailable (frontend/api, critical, Day 2/3)
Backend API smoke cannot be completed until port conflict is resolved (deploy/env, high, Day 2)
Backend tests fail due Mockito/ByteBuddy mock-maker issue (test/tooling, high, Day 3/4)
Frontend API base path/context must be re-verified after backend is reachable (frontend/api, medium, Day 5)