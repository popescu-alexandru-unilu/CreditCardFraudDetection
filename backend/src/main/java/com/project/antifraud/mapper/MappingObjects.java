package com.project.antifraud.mapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.enterprise.context.Dependent;

import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.dto.TransferStatusResponse;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.ScoringResult;
import com.project.antifraud.entity.TransactionSubmission;

@Dependent
public class MappingObjects{
//TransferRequest -> TransactionSubmission Why: we persist the raw business-form request into TRANSACTION_RECORDS
public TransactionSubmission toTransactionSubmission(  TransferRequest request,String sourceMode){

TransactionSubmission submission =new TransactionSubmission();// here we instantiate the target entity

submission.setCreatedAt(LocalDateTime.now());
submission.setSourceMode(sourceMode);//from  configuration

    submission.setDob(request.getDob());
    submission.setTransDateTransTime(request.getTransDateTransTime());

    
// above is service-provided metadata
// we map now fields directly from the request
submission.setCityPop(request.getCityPop());
submission.setCity(request.getCity());
submission.setGender(request.getGender());
submission.setAmount(request.getAmount());
submission.setFirstName(request.getFirstName());
submission.setJob(request.getJob());
submission.setLastName(request.getLastName());
submission.setLat(request.getLat());
submission.setCreditCardNum(request.getCreditCardNum());
submission.setLongitude(request.getLongitude());
submission.setMerchant(request.getMerchant());
submission.setMerchLat(request.getMerchLat());
submission.setMerchLong(request.getMerchLong());
submission.setState(request.getState());
submission.setStreet(request.getStreet());
submission.setTransNum(request.getTransNum());
submission.setUnixTime(request.getUnixTime());
submission.setZip(request.getZip());
submission.setCategory(request.getCategory());


 return submission;
 // TransferRequest stays as a simple "dumb" DTO (Data Transfer Object). It doesn't need to know how the database stores data


    }
    public TransferResponse toTransferResponse(ScoringResult scoringResult, TransactionSubmission submission ){
        TransferResponse response = new TransferResponse();
       response.setCreatedAt(scoringResult.getCreatedAt());
       response.setDecision(scoringResult.getDecision());
       response.setRiskScore(scoringResult.getRiskScore());
       response.setScoringPath(scoringResult.getScoringPath());
       response.setThreshold(scoringResult.getThreshold());
       response.setTransactionId(submission.getId());
       response.setScoringV(scoringResult.getScoringV());
       response.setModelUsed(scoringResult.getModelUsed());
        
        return response;
    }
    public TransferStatusResponse toTransferStatusResponse(ScoringResult scoringResult){
        TransferStatusResponse response = new TransferStatusResponse();
       response.setCreatedAt(scoringResult.getCreatedAt());
       response.setDecision(scoringResult.getDecision());
       response.setRiskScore(scoringResult.getRiskScore());
       response.setScoringPath(scoringResult.getScoringPath());
       response.setThreshold(scoringResult.getThreshold());
    
       response.setScoringV(scoringResult.getScoringV());
       response.setModelUsed(scoringResult.getModelUsed());
        
        return response;
    }
    public  ScoringResult toScoringResult(TransactionSubmission submission, Assessment decision, BigDecimal threshold, String scoringPath, String scoringV,String modelUsed, BigDecimal riskScore){
       ScoringResult res = new ScoringResult();
       //filling the data from  parameters;
        res.setTransaction(submission);//links the relationship 
        res.setModelUsed(modelUsed);
        res.setRiskScore(riskScore);
        res.setDecision(decision);
        res.setThreshold(threshold);
        res.setScoringV(scoringV);
         res.setScoringPath(scoringPath);
        res.setCreatedAt(LocalDateTime.now());
    return res;
    }
    
  }



