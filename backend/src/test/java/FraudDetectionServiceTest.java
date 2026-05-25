package com.project.antifraud.service;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.ScoringResult;
import com.project.antifraud.entity.TransactionSubmission;
import com.project.antifraud.mapper.MappingObjects;
import com.project.antifraud.repo.ScoringResultRepo;
import com.project.antifraud.repo.TransactionSubmissionRepo;


@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest{


 @Mock private TransactionSubmissionRepo transactionRepo;
    @Mock private ScoringResultRepo scoringRepo;
    @Mock private MappingObjects mapper;

@InjectMocks
    FraudDetectionService svc;
@Test
void shouldUseFallbackWhenPrimaryFails() {
    // Arrange
    FraudDetectionService spy1= spy(svc);
    TransferRequest req=createRequest();
    doReturn(null).when(spy1).requestPrimaryScore(req);
     doReturn(createFallbackPayLoad()).when(spy1).requestFallbackScore(req);
     TransactionSubmission submission = createSubmission();
     ScoringResult scoringResult=createScoringResult();
     TransferResponse response = new TransferResponse();
     when(mapper.toScoringResult(
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any()
     )).thenReturn(scoringResult);
     when(transactionRepo.save(submission)).thenReturn(submission);
     when(mapper.toTransactionSubmission(req, "WEB_FORM")).thenReturn(submission);
     when(mapper.toTransferResponse(scoringResult, submission)).thenReturn(response);
    spy1.submitTransfer(req);
    verify(spy1).requestFallbackScore(req);
    
   
}
@Test
void shouldSavePrimaryResultWithoutUsingFallback (){
    FraudDetectionService spy1= spy(svc);
    TransferRequest req=createRequest();

doReturn(createPrimaryPayLoad()).when(spy1).requestPrimaryScore(req);
    TransactionSubmission submission = createSubmission();
     ScoringResult scoringResult=createScoringResult();
     TransferResponse response = new TransferResponse();
     when(mapper.toScoringResult(
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any()
     )).thenReturn(scoringResult);
     when(transactionRepo.save(submission)).thenReturn(submission);
     when(mapper.toTransactionSubmission(req, "WEB_FORM")).thenReturn(submission);
     when(mapper.toTransferResponse(scoringResult, submission)).thenReturn(response);
    spy1.submitTransfer(req);
    verify(spy1,never()).requestFallbackScore(req);//pruimary returns data _> fallback should never be called
}

private FraudDetectionService.ScoringPayLoad createPrimaryPayLoad(){
   return new FraudDetectionService.ScoringPayLoad( new BigDecimal("0.1111"),
    Assessment.APPROVE,
    FraudDetectionService.PRIMARY_MODEL_NAME,
    new BigDecimal("0.82"),
    FraudDetectionService.PRIMARY_SCORING_PATH,
    "xgbboost_rimary_1");


}
private FraudDetectionService.ScoringPayLoad createFallbackPayLoad(){
   return new FraudDetectionService.ScoringPayLoad( new BigDecimal("0.551"),
    Assessment.REVIEW,
    FraudDetectionService.FALLBACK_MODEL_NAME,
    new BigDecimal("0.6678"),
    FraudDetectionService.FALLBACK_SCORING_PATH,
    "milp_rules_final_1");


}
private TransferRequest createRequest(){
    TransferRequest req= new TransferRequest();
    req.setAmount(new BigDecimal("160.55"));
    req.setCity("Esch-Sur-Alzette");
    req.setCityPop(2200000L);
    req.setCategory("shopping_net");
    req.setDob(LocalDate.of(1999,9,1));
    req.setGender("male");
    req.setLat(new BigDecimal("44.4268"));
    req.setLongitude(new BigDecimal("26.1025"));
    req.setJob("Engineer");
    req.setState("LUX");
    req.setTransDateTransTime(Long.MAX_VALUE);
    req.setUnixTime(1714637700L);
    req.setMerchant("fraud-check");
    req.setZip("210202");
    req.setTransNum("txn-123");
    req.setMerchLat(new BigDecimal("44.4376"));
    req.setMerchLong(new BigDecimal("26.1100"));
    return req;
}
private TransactionSubmission createSubmission(){
    return new TransactionSubmission();
    
}
private ScoringResult createScoringResult(){
    ScoringResult res = new ScoringResult();
    res.setRiskScore(new BigDecimal("0.18060"));
    res.setDecision(Assessment.APPROVE);
    
    return res;
}





}