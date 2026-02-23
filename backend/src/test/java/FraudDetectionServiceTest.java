import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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
    t.setAmount(new BigDecimal("12000"));
    t.setTransferTime(LocalDateTime.now());
    t.setCardToken("tok");

    when(transferRepo.countRecentCardToken(any(), any(), any())).thenReturn(0L);
    when(cardDetailsRepo.isBlackListed(any())).thenReturn(false);
    when(cardDetailsRepo.isWhiteListed(any())).thenReturn(false);
    FraudEvaluation fe =new FraudEvaluation();
    fe.setRiskScore(10);
    fe.setAssessment(Assessment.APPROVE);
    when(ruleEngine.evaluate(any(), anyLong(), anyBoolean(), anyBoolean()))
        .thenReturn(fe);
    when(transferRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

    Transfer saved = svc.processTransfer(t);
    assertEquals(Assessment.BLOCK, saved.getResult().getApproval());
}
@Test
void mlModelUsesModelProbability(){
    System.setProperty("scoring.mode","ML");
    System.setProperty("scoring.threshold.block","0.8");
    System.setProperty("scoring.threshold.review","0.5");

    Transfer t = new Transfer();
    t.setAmount(new BigDecimal("100"));
    t.setTransferTime(LocalDateTime.now());
    t.setCardToken("tok");

    when(transferRepo.countRecentCardToken(any(), any(), any())).thenReturn(0L);
    when(cardDetailsRepo.isBlackListed(any())).thenReturn(false);
    when(cardDetailsRepo.isWhiteListed(any())).thenReturn(false);
   FraudEvaluation fe =new FraudEvaluation();
    fe.setRiskScore(10);
    fe.setAssessment(Assessment.APPROVE);
    when(ruleEngine.evaluate(any(), anyLong(), anyBoolean(), anyBoolean()))
        .thenReturn(fe);
    when(featureBuilder.build(any())).thenReturn(new FeatureVector(0,0,0,0,0,0,0,0,0,0,0));
    when(modelScorer.predictProba(any())).thenReturn(0.9);
    when(transferRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

    Transfer saved = svc.processTransfer(t);
    assertEquals(Assessment.APPROVE, saved.getResult().getApproval());

}
}