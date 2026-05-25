package com.project.antifraud.service;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import javax.ejb.Stateless;
import javax.inject.Inject;
 import javax.json.Json;
import javax.json.JsonNumber;
import javax.json.JsonObject;
import javax.json.JsonObjectBuilder;
import javax.ws.rs.ServiceUnavailableException;

import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.dto.TransferStatusResponse;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.ScoringResult;
import com.project.antifraud.entity.TransactionSubmission;
import com.project.antifraud.exception.ResourceNotFoundException;
import com.project.antifraud.mapper.MappingObjects;
import com.project.antifraud.repo.ScoringResultRepo;
import com.project.antifraud.repo.TransactionSubmissionRepo;


@Stateless //if any save fails, everything should roll back (@Stateless service helps here)
public  class FraudDetectionService{


   
 @Inject
 private TransactionSubmissionRepo transactionRepo;
 @Inject
private ScoringResultRepo scoringRepo;

 @Inject
private MappingObjects mapper;

 static final String PRIMARY_MODEL_NAME = "Raw_XGBoost_SelectedFeatures_Optuna";
  static final String FALLBACK_MODEL_NAME = "MILP_Rules_Final";
    static final String PRIMARY_SCORING_PATH = "ML_PRIMARY";
   static final String FALLBACK_SCORING_PATH = "MILP_FALLBACK";
     static final String PRIMARY_SCORING_URL = System.getProperty("fraud.ml.primary.url", "http://127.0.0.1:8000/score-transaction");
     static final String FALLBACK_SCORING_URL = System.getProperty("fraud.ml.fallback.url", "http://127.0.0.1:8000/score-transaction-fallback");


private final HttpClient httpClient= HttpClient.newBuilder()
    .version(HttpClient.Version.HTTP_1_1)
    .connectTimeout(Duration.ofSeconds(5))
    .build();
// Log Entry: Save the transaction in the book.

// Inspect: See which rules were broken.





// Final Report: Save the final decision and show the user.
public TransferResponse submitTransfer(TransferRequest request){
    String sourceMode;
    if(request.getSourceMode()==null||request.getSourceMode().isBlank()){
        sourceMode="WEB_FORM";
    }else{
        sourceMode=request.getSourceMode();
    }
    
   
    TransactionSubmission submission=mapper.toTransactionSubmission(request,sourceMode);// converts API DTO to persistence entity in one place 
    submission=transactionRepo.save(submission);
 //we try the main service
   ScoringPayLoad payload=requestPrimaryScore(request);
   //if main failed returned nothing we  try backup
   if(payload==null){
    payload=requestFallbackScore(request);
   }
   //if both failed, we stop everything and throw an erro
   if(payload ==null){
    throw new ServiceUnavailableException(" Our service crashed, please wait we are working on it");
   }
//eval part
  ScoringResult res =mapper.toScoringResult(submission,payload.getDecision(), payload.getThreshold(),payload.getScoringPath(), payload.getScoringVersion(),payload.getModelUsed(), payload.getRiskScore()); //run rule evaluation and produce evidence rows
    
    scoringRepo.save(res);
    return mapper.toTransferResponse( res,submission);  
   
   
}


private ScoringPayLoad requestScore(TransferRequest request, String endpoint, String expectPath,String defualModelName){
 String payload = null;
 try {
        payload = buildPayLoadForML(request);
        HttpRequest httpRequest= HttpRequest.newBuilder()
        .uri(URI.create(endpoint))
        .timeout(Duration.ofSeconds(5))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(payload))
        .build();//this is the request
        HttpResponse<String> res= httpClient.send(httpRequest,HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200){
           
            return null;
        }
        ScoringPayLoad parsed = parseScore(res.body(),expectPath,defualModelName); // here we extract the decision from the JSon String;
       
          
        
        return parsed;

    }catch (Exception e){
        
        return null;
    }
}
ScoringPayLoad requestPrimaryScore(TransferRequest request){
    return requestScore(request,PRIMARY_SCORING_URL, PRIMARY_SCORING_PATH, PRIMARY_MODEL_NAME);
}
ScoringPayLoad requestFallbackScore(TransferRequest request){
    return requestScore(request, FALLBACK_SCORING_URL,FALLBACK_SCORING_PATH, FALLBACK_MODEL_NAME);
}
public TransferStatusResponse getTransferStatus(Long id){
    ScoringResult res =scoringRepo.findById(id)
    .orElseThrow(()-> new ResourceNotFoundException("No score found :" + id ));
    return mapper.toTransferStatusResponse(res);
    
}


private ScoringPayLoad parseScore (String jsBody, String expectPath, String defualModelName){
    // we open JSon text so we can read it
    try (StringReader bodyReader=new StringReader(jsBody)){
       //parsethe raw text in JSON 
    JsonObject obj = Json.createReader(bodyReader).readObject();
    // we read each field we need if missing empty string as default used
    String decisionVal=obj.getString("decision","").trim();
    String scoringPath=obj.getString("scoring_path","").trim();
    String modelUsed=obj.getString("model_used", defualModelName).trim();
    JsonNumber riskScoreNum= obj.getJsonNumber("risk_score");
     JsonNumber thresholdNum=obj.getJsonNumber("threshold");
      // we validate if anything importatn is missing
      if(decisionVal.isEmpty()||scoringPath.isEmpty()||riskScoreNum==null||thresholdNum==null||!expectPath.equals(scoringPath)){
       return null;
      }
      if (modelUsed.isEmpty()){
        modelUsed=defualModelName;
      }
      Assessment decision= Assessment.valueOf(decisionVal.toUpperCase());//turn plain text to proper enum type
        BigDecimal riskScore=riskScoreNum.bigDecimalValue();
        BigDecimal threshold= thresholdNum.bigDecimalValue();
        //check if scoring_version exists in JSON, if yes we grab it if not null
        String scoringVersion=obj.containsKey("scoring_version") ? obj.getString("scoring_version"):null;
        //we pack everything in one object
        return new ScoringPayLoad(riskScore,decision,modelUsed,threshold,scoringPath,scoringVersion);
    }catch (Exception e){
       
    return null;
    }
}

private void addString(JsonObjectBuilder builder,String key, String value){
    if (value != null && !value.isBlank()){
        builder.add(key,value);
    }
}
private String needText(String field, String value){
    if (value == null || value.isBlank()){
        throw new IllegalArgumentException(field+"we need for Ml");
    }
    return value;
}

private BigDecimal needNumber(String field, BigDecimal value){
    if (value == null){
      throw new IllegalArgumentException(field+"we need it for Ml format");

    }
    return value;
}
private Long addLong(String field, Long value){
    if (value == null){
        throw new IllegalArgumentException(field);
    }
    return value;
}
private String buildPayLoadForML( TransferRequest request ){
    JsonObjectBuilder feats = Json.createObjectBuilder();
    feats.add( "transDateTransTime", addLong("transDateTransTime",request.getTransDateTransTime()));
    feats.add("merchant",needText( "merchant",request.getMerchant()));
    feats.add("category", needText("category",request.getCategory()));
    feats.add( "amount", needNumber("amount",request.getAmount()));

    feats.add( "gender", needText("gender",request.getGender()));
    feats.add("job", needText("job",request.getJob()));
    addString(feats,"street", request.getStreet());
    feats.add("city",needText("city", request.getCity()));
    feats.add("state",needText("state",request.getState()));
     feats.add("zip", needText("zip",request.getZip()));
     addString(feats,"firstName", request.getFirstName());
     addString(feats,"lastName", request.getLastName());
     addString(feats, "creditCardNum", request.getCreditCardNum());
    if(request.getDob()==null){
        throw new IllegalArgumentException("you forgot to add dob");
    }
    feats.add("dob", request.getDob().toString());//dob=date Of birth
     feats.add("transNum", needText("transNum",request.getTransNum()));
    feats.add( "unixTime",addLong("unixTime", request.getUnixTime()));

    feats.add("merchLat",needNumber("merchLat", request.getMerchLat()));
    feats.add("merchLong", needNumber("merchLong",request.getMerchLong()));

    feats.add( "cityPop",addLong("cityPop", request.getCityPop()));
    feats.add( "longitude",needNumber("longitude", request.getLongitude()));
    feats.add("lat", needNumber("lat",request.getLat()));//lat=latitude
    // addNumber(feats, "transDateTransTime", request.getTransDateTransTime());
    // addString(feats,"merchant", request.getMerchant());
    // addString(feats,"category", request.getCategory());
    // addNumber(feats, "amount", request.getAmount());
    // addString(feats, "gender", request.getGender());
    // addString(feats,"job", request.getJob());
    // addString(feats,"street", request.getStreet());
    // addString(feats,"city", request.getCity());
    // addString(feats,"state",request.getState());
    // addString(feats,"zip", request.getZip());
    // addString(feats,"firstName", request.getFirstName());
    // addString(feats,"lastName", request.getLastName());
    // addString(feats, "creditCardNum", request.getCreditCardNum());
    // addString(feats,"dob",request.getDob()!=null?request.getDob().toString():null);//dob=date Of birth
    // addString(feats,"transNum", request.getTransNum());
    // addNumber(feats, "unixTime", request.getUnixTime());
    // addNumber(feats,"merchLat", request.getMerchLat());
    // addNumber(feats, "merchLong",request.getMerchLong());
    // addNumber(feats, "cityPop", request.getCityPop());
    // addNumber(feats, "longitude", request.getLongitude());
    // addNumber(feats,"lat", request.getLat());//lat=latitude
  
  
    
    return feats.build().toString();
}
   static class ScoringPayLoad{
    private final   BigDecimal riskScore;
    private final  Assessment decision;
     private final  String modelUsed;
     private final BigDecimal threshold;
     private final String scoringPath;
    private final String scoringVersion;
    public ScoringPayLoad( BigDecimal riskScore,Assessment decision,String modelUsed, BigDecimal threshold,String scoringPath,String scoringVersion){
        this.decision=decision;
        this.modelUsed=modelUsed;
        this.riskScore=riskScore;
        this.scoringPath=scoringPath;
        this.scoringVersion=scoringVersion;
        this.threshold=threshold;
    }
    public Assessment getDecision(){return decision; }
    public BigDecimal getRiskScore(){return riskScore; }
    public BigDecimal getThreshold(){return threshold; }
    public String getModelUsed(){return modelUsed; }
    public String getScoringPath(){return scoringPath; }
    public String getScoringVersion(){return scoringVersion; }

   }
  
   
   
    


}
