$apiBase = "http://localhost:8080/backend/api/transfer"

# List
Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "?page=0&size=5") -Method GET

# Missing transfer (expect 404 JSON)
try { Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "/999999999") -Method GET } catch { [int]$_.Exception.Response.StatusCode; $_.ErrorDetails.Message }

# Invalid approval (expect 400 JSON)
try { Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "?approval=INVALID&page=0&size=20") -Method GET } catch { [int]$_.Exception.Response.StatusCode; $_.ErrorDetails.Message }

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
  (base) PS D:\CreditCardFraudDetection\backend> cd D:\CreditCardFraudDetection
(base) PS D:\CreditCardFraudDetection> $env:JAVA_HOME
C:\Program Files\Java\jdk-17.0.18
(base) PS D:\CreditCardFraudDetection> $env:JBOSS_HOME
C:\wildfly-23.0.2.Final\wildfly-23.0.2.Final
(base) PS D:\CreditCardFraudDetection> java -version
java version "17.0.18" 2026-01-20 LTS
Java(TM) SE Runtime Environment (build 17.0.18+8-LTS-264)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.18+8-LTS-264, mixed mode, sharing)
(base) PS D:\CreditCardFraudDetection> mvn -version
Apache Maven 3.9.10 (5f519b97e944483d878815739f519b2eade0a91d)
Maven home: C:\Program Files\apache-maven-3.9.10
Java version: 17.0.18, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-17.0.18
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
(base) PS D:\CreditCardFraudDetection> netstat -ano | findstr ":8080"
  TCP    127.0.0.1:8080         0.0.0.0:0              LISTENING       45896
(base) PS D:\CreditCardFraudDetection> netstat -ano | findstr ":8443"
  TCP    127.0.0.1:8443         0.0.0.0:0              LISTENING       45896
(base) PS D:\CreditCardFraudDetection> netstat -ano | findstr ":9990"
  TCP    127.0.0.1:9990         0.0.0.0:0    
  (base) PS D:\CreditCardFraudDetection> Get-Process -Id 45896

Handles  NPM(K)    PM(K)      WS(K)     CPU(s)     Id  SI ProcessName
-------  ------    -----      -----     ------     --  -- -----------
   1691     106   722392     249876     242.23  45896   1 java


(base) PS D:\CreditCardFraudDetection> Get-CimInstance Win32_Process -Filter "ProcessId = 45896" | Select-Object ProcessId, Name, CommandLine

ProcessId Name     CommandLine
--------- ----     -----------
    45896 java.exe "C:\Program Files\Java\jdk-17.0.18\bin\java"  -Dprogram.name=standalone.bat -Xms64M -Xmx512M -XX:MetaspaceSize=96M ... 


(base) PS D:\CreditCardFraudDetection>   
base) PS D:\CreditCardFraudDetection> cd D:\CreditCardFraudDetection\backend
(base) PS D:\CreditCardFraudDetection\backend> mvn -DskipTests package
[INFO] Scanning for projects...
[INFO] 
[INFO] ------------------------< com.project:backend >-------------------------
[INFO] Building backend 1.0.0-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ war ]---------------------------------
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ backend ---
[INFO] Copying 1 resource from src\main\resources to target\classes
[INFO]
[INFO] --- compiler:3.13.0:compile (default-compile) @ backend ---
[INFO] Nothing to compile - all classes are up to date.
[INFO]
[INFO] --- resources:3.3.1:testResources (default-testResources) @ backend ---
[INFO] skip non existing resourceDirectory D:\CreditCardFraudDetection\backend\src\test\resources
[INFO]
[INFO] --- compiler:3.13.0:testCompile (default-testCompile) @ backend ---
[INFO] Nothing to compile - all classes are up to date.
[INFO]
[INFO] --- surefire:3.5.2:test (default-test) @ backend ---
[INFO] Tests are skipped.
[INFO]
[INFO] --- war:3.4.0:war (default-war) @ backend ---
[INFO] Packaging webapp
[INFO] Assembling webapp [backend] in [D:\CreditCardFraudDetection\backend\target\backend]
[INFO] Processing war project
[INFO] Copying webapp resources [D:\CreditCardFraudDetection\backend\src\main\webapp]
[INFO] Building war: D:\CreditCardFraudDetection\backend\target\backend.war
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  3.715 s
[INFO] Finished at: 2026-02-25T13:14:13+02:00
[INFO] ------------------------------------------------------------------------
(base) PS D:\CreditCardFraudDetection\backend> Copy-Item .\target\backend.war "$env:JBOSS_HOME\standalone\deployments\" -Force
(base) PS D:\CreditCardFraudDetection\backend> Get-ChildItem "$env:JBOSS_HOME\standalone\deployments" | Where-Object { $_.Name -like "backend.war*" }


    Directory: C:\wildfly-23.0.2.Final\wildfly-23.0.2.Final\standalone\deployments


Mode                 LastWriteTime         Length Name
----                 -------------         ------ ----
-a----         2/25/2026   1:14 PM        8642939 backend.war
-a----         2/24/2026   6:51 PM             11 backend.war.deployed
(base) PS D:\CreditCardFraudDetection\backend> $apiBase = "http://localhost:8080/backend/api/transfer"
(base) PS D:\CreditCardFraudDetection\backend> Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "?page=0&size=5") -Method GET


StatusCode        : 200
StatusDescription : OK
Content           : [{"activationRules":[{"description":"Night transaction","points":10,"ruleCode":"NIGHT_ACTIVITY"}],"amount":131,"appro
                    val":"APPROVE","cardToken":"card_day5_001","createdAt":"2026-02-25T12:41:03","curre...
RawContent        : HTTP/1.1 200 OK
                    Access-Control-Allow-Headers: origin, content-type, accept, authorization
                    Connection: keep-alive
                    Access-Control-Allow-Origin: *
                    Vary: Origin
                    Access-Control-Allow-Credentials: true...
Forms             :
Headers           : {[Access-Control-Allow-Headers, origin, content-type, accept, authorization], [Connection, keep-alive],
                    [Access-Control-Allow-Origin, *], [Vary, Origin]...}
Images            : {}
InputFields       : {}
Links             : {}
ParsedHtml        :
RawContentLength  : 2182



(base) PS D:\CreditCardFraudDetection\backend> 
(base) PS D:\CreditCardFraudDetection\backend> try { Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "/999999999") -Method GET } catch { [int]$_.Exception.Response.StatusCode; $_.ErrorDetails.Message }
404
{"details":"transfer was not found999999999","message":"Not found","timestamp":"2026-02-25T13:15:03.6701491"}
(base) PS D:\CreditCardFraudDetection\backend> try { Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "?approval=INVALID&page=0&size=20") -Method GET } catch { [int]$_.Exception.Response.StatusCode; $_.ErrorDetails.Message }
400
{"details":"Invalid value. Use APPROVE or REVIEW or BLOCK","message":"Bad request","timestamp":"2026-02-25T13:15:07.3152155"}
(base) PS D:\CreditCardFraudDetection\backend> 
cd D:\CreditCardFraudDetection\frontend
npm run dev
(base) PS D:\CreditCardFraudDetection\frontend> npm run dev                              

> frontend@1.0.0 dev
> vite


  VITE v5.4.21  ready in 586 ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: use --host to expose
  ➜  press h + enter to show help
5:55:59 PM [vite] .env changed, restarting server...
5:55:59 PM [vite] server restarted.
ckend/api/transfer?page=0&size=20
AggregateError [ECONNREFUSED]:
# Local Demo Runbook (WildFly 23 + Oracle + Frontend)

## Purpose
This runbook documents the exact local commands used to build, deploy, run, and smoke-test the demo environment, plus common troubleshooting steps observed during development.

## Target Stack
- JDK 17 (`17.0.18`)
- WildFly `23.0.2.Final`
- Java EE 8 (`javax.*`)
- Oracle datasource `java:/jdbc/RiskDetection`
- Frontend dev server (Vite)

## Environment Setup (PowerShell)
```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-17.0.18"
$env:JBOSS_HOME="C:\wildfly-23.0.2.Final\wildfly-23.0.2.Final"
$env:Path = "$env:JAVA_HOME\bin;$env:JBOSS_HOME\bin;" + $env:Path

java -version
mvn -version


