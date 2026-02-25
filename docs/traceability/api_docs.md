(base) PS D:\CreditCardFraudDetection> # Base URL
(base) PS D:\CreditCardFraudDetection> $apiBase = "http://localhost:8080/backend/api/transfer"
(base) PS D:\CreditCardFraudDetection> 
(base) PS D:\CreditCardFraudDetection> # Create a unique request body (so POST won't collide with old externalRef values)
(base) PS D:\CreditCardFraudDetection> $externalRef = "D05-DOCS-" + (Get-Date -Format "yyyyMMddHHmmss")
(base) PS D:\CreditCardFraudDetection> $bodyObj = @{
>>   externalRef   = $externalRef
>>   cardToken     = "card_day5_docs"
>>   amount        = 131
>>   currency      = "USD"
>>   vendorId      = "v-docs"
>>   vendorCountry = "US"
>>   customerId    = "c-docs"
>>   ipAddress     = "203.0.113.99"                                                                                                       >>   transferTime  = "2026-02-24T01:15:00"                                                                                                >> }                                                                                                                                      (base) PS D:\CreditCardFraudDetection> $body = $bodyObj | ConvertTo-Json -Compress                                                        
(base) PS D:\CreditCardFraudDetection> $postResp = Invoke-WebRequest -UseBasicParsing -Uri $apiBase -Method POST -ContentType "application/json" -Body $body
(base) PS D:\CreditCardFraudDetection> $postResp.StatusCode
201
(base) PS D:\CreditCardFraudDetection> $postResp.Content
{"activationRules":[{"description":"Night transaction","points":10,"ruleCode":"NIGHT_ACTIVITY"}],"amount":131,"approval":"APPROVE","cardToken":"card_day5_docs","createdAt":"2026-02-25T12:59:20.4944504","currency":"USD","customerId":"c-docs","externalRef":"D05-DOCS-20260225125913","id":6196155,"ipAddress":"203.0.113.99","processedAt":"2026-02-25T12:59:21.2318639","riskScore":10,"transferTime":"2026-02-24T01:15:00","vendorCountry":"US","vendorId":"v-docs"}                                                                                              (base) PS D:\CreditCardFraudDetection> $postJson = $postResp.Content | ConvertFrom-Json                                                   (base) PS D:\CreditCardFraudDetection> $id = $postJson.id                                                                                 (base) PS D:\CreditCardFraudDetection> $id                                                                                                
6196155
(base) PS D:\CreditCardFraudDetection> $detailResp = Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "/" + $id) -Method GET
(base) PS D:\CreditCardFraudDetection> $detailResp.StatusCode
200
(base) PS D:\CreditCardFraudDetection> $detailResp.Content
{"activationRules":[{"description":"Night transaction","points":10,"ruleCode":"NIGHT_ACTIVITY"}],"amount":131,"approval":"APPROVE","cardToken":"card_day5_docs","createdAt":"2026-02-25T12:59:20","currency":"USD","customerId":"c-docs","externalRef":"D05-DOCS-20260225125913","id":6196155,"ipAddress":"203.0.113.99","processedAt":"2026-02-25T12:59:21","riskScore":10,"transferTime":"2026-02-24T01:15:00","vendorCountry":"US","vendorId":"v-docs"}                                                                                                              
(base) PS D:\CreditCardFraudDetection> $statusResp = Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "/" + $id + "/status") -Method GET
(base) PS D:\CreditCardFraudDetection> $statusResp.StatusCode                                                                             200                                                                                                                                       (base) PS D:\CreditCardFraudDetection> $statusResp.Content                                                                                {"approval":"APPROVE","externalRef":"D05-DOCS-20260225125913","id":6196155,"processedAt":"2026-02-25T12:59:21","riskScore":10}            
(base) PS D:\CreditCardFraudDetection> $listUrl = $apiBase + "?cardToken=card_day5_docs&page=0&size=20"
(base) PS D:\CreditCardFraudDetection> $listResp = Invoke-WebRequest -UseBasicParsing -Uri $listUrl -Method GET
(base) PS D:\CreditCardFraudDetection> $listResp.StatusCode
200
(base) PS D:\CreditCardFraudDetection> $listResp.Content
[{"activationRules":[{"description":"Night transaction","points":10,"ruleCode":"NIGHT_ACTIVITY"}],"amount":131,"approval":"APPROVE","cardToken":"card_day5_docs","createdAt":"2026-02-25T12:59:20","currency":"USD","customerId":"c-docs","externalRef":"D05-DOCS-20260225125913","id":6196155,"ipAddress":"203.0.113.99","processedAt":"2026-02-25T12:59:21","riskScore":10,"transferTime":"2026-02-24T01:15:00","vendorCountry":"US","vendorId":"v-docs"}]
(base) PS D:\CreditCardFraudDetection> $badApprovalUrl = $apiBase + "?approval=INVALID&page=0&size=20"
(base) PS D:\CreditCardFraudDetection> try {
>>   Invoke-WebRequest -UseBasicParsing -Uri $badApprovalUrl -Method GET
>> } catch {
>>   [int]$_.Exception.Response.StatusCode
>>   $_.ErrorDetails.Message
>> }
400
{"details":"Invalid value. Use APPROVE or REVIEW or BLOCK","message":"Bad request","timestamp":"2026-02-25T12:59:37.14764"}
(base) PS D:\CreditCardFraudDetection> try {
>>   Invoke-WebRequest -UseBasicParsing -Uri ($apiBase + "/999999999") -Method GET
>> } catch {
>>   [int]$_.Exception.Response.StatusCode
>>   $_.ErrorDetails.Message
>> }
404
{"details":"transfer was not found999999999","message":"Not found","timestamp":"2026-02-25T12:59:41.14066"}
(base) PS D:\CreditCardFraudDetection> try {
>>   Invoke-WebRequest -UseBasicParsing -Uri $apiBase -Method POST -ContentType "application/json" -Body $body
>> } catch {
>>   [int]$_.Exception.Response.StatusCode
>>   $_.ErrorDetails.Message
>> }
409
{"details":"Transfer already exists with reference: D05-DOCS-20260225125913","message":"Conflict","timestamp":"2026-02-25T12:59:46.1244087"}
(base) PS D:\CreditCardFraudDetection> 

D05-API-01 completed
7 endpoints/examples verified with status codes
activationRules visible in POST/detail/list