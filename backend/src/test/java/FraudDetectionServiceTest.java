import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;


import com.project.antifraud.service.FraudDetectionService;
import com.project.antifraud.service.RuleEngine;
import com.project.antifraud.service.FraudEvaluation;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.Transfer;
import com.project.antifraud.ml.ModelScorer;
import com.project.antifraud.features.FeatureBuilder;
import com.project.antifraud.features.FeatureVector;
import com.project.antifraud.repo.TransferRepo;
import com.project.antifraud.repo.CardDetailsRepo;
@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest{
@Mock FeatureBuilder featureBuilder;
@Mock TransferRepo transferRepo;
@Mock CardDetailsRepo cardDetailsRepo;


@Mock
RuleEngine ruleEngine;
@Mock
ModelScorer modelScorer;
@InjectMocks
FraudDetectionService svc;

@Test
void blockWhenAmountOver10k(){
    Transfer t = new Transfer();
    t.setAmount(new BigDecimal("12000"));// The trigger for the blcok;
    t.setTransferTime(LocalDateTime.now());
    

   //ell the mock to return an "Approve" result so we can prove;hat the 12,000 amount overrides it to a "Block"
    FraudEvaluation fe =new FraudEvaluation();
  
    fe.setAssessment(Assessment.APPROVE);
      fe.setRiskScore(10);
     
    when(ruleEngine.evaluate(any(), anyLong(), anyBoolean(), anyBoolean())).thenReturn(fe);
     when(transferRepo.save(any())).thenAnswer(i -> i.getArgument(0));
    Transfer saved = svc.processTransfer(t);
    assertEquals(Assessment.BLOCK, saved.getResult().getApproval());
}
@Test
void mlModelUsesModelProbability(){
    System.setProperty("scoring.mode","ML");
    try{

    Transfer t = new Transfer();
    t.setAmount(new BigDecimal("100"));
    t.setTransferTime(LocalDateTime.now());
    t.setCardToken("safe-tok");
// We simulate the ML model saying "This is only 10% risky"
    when(modelScorer.predictProba(any())).thenReturn(0.1);
    
   FraudEvaluation fe =new FraudEvaluation();
    fe.setRiskScore(0);
    fe.setAssessment(Assessment.APPROVE);
    when(ruleEngine.evaluate(any(), anyLong(), anyBoolean(), anyBoolean()))
        .thenReturn(fe);
   
    
    when(transferRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    FeatureVector fv = mock(FeatureVector.class);
when(featureBuilder.build(any())).thenReturn(fv);
when(modelScorer.predictProba(fv)).thenReturn(0.1);

    Transfer saved = svc.processTransfer(t);
    assertEquals(Assessment.APPROVE, saved.getResult().getApproval());
    verify(featureBuilder).build(any());

    verify(modelScorer).predictProba(fv);}finally{

   
    System.clearProperty("scoring.mode"); }

}
@Test
void reviewWhenAmountIsExactly5k() {
    // 1. Arrange: Amount is exactly 5000
    Transfer t = new Transfer();
    t.setAmount(new BigDecimal("5000"));
    t.setTransferTime(LocalDateTime.now());

    // Setup a "Safe" evaluation (Score 10, APPROVE)
    setupSafeMocks(10);

    // 2. Act
    Transfer result = svc.processTransfer(t);

    // 3. Assert: Should be upgraded to REVIEW and score at least 50
    assertEquals(Assessment.REVIEW, result.getResult().getApproval());
    assertTrue(result.getResult().getRiskScore() >= 50);
}

@Test
void blockWhenAmountIsExactly10k() {
    // 1. Arrange: Amount is exactly 10000
    Transfer t = new Transfer();
    t.setAmount(new BigDecimal("10000"));
    t.setTransferTime(LocalDateTime.now());

    setupSafeMocks(10);

    // 2. Act
    Transfer result = svc.processTransfer(t);

    // 3. Assert: Should be upgraded to BLOCK and score at least 100
    assertEquals(Assessment.BLOCK, result.getResult().getApproval());
    assertTrue(result.getResult().getRiskScore() >= 100);
}

@Test
void approveWhenAmountBelow5000AndLowRisk() {
    // 1. Arrange: Amount is just under the limit
    Transfer t = new Transfer();
    t.setAmount(new BigDecimal("4999.99"));
    t.setTransferTime(LocalDateTime.now());

    setupSafeMocks(10);

    // 2. Act
    Transfer result = svc.processTransfer(t);

    // 3. Assert: No override happens
    assertEquals(Assessment.APPROVE, result.getResult().getApproval());
    assertEquals(10, result.getResult().getRiskScore());
}

// Helper method to keep the tests clean and readable
private void setupSafeMocks(int score) {
    FraudEvaluation fe = new FraudEvaluation();
    fe.setAssessment(Assessment.APPROVE);
    fe.setRiskScore(score);
    
    when(ruleEngine.evaluate(any(), anyLong(), anyBoolean(), anyBoolean())).thenReturn(fe);
    when(transferRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
}

}