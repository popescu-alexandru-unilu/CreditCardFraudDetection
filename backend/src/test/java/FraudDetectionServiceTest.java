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

}