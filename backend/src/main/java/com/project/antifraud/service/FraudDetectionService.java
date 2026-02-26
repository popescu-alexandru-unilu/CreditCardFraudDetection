package com.project.antifraud.service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import com.project.antifraud.exception.ConflictException;

import javax.ejb.Stateless;
import javax.inject.Inject;
import com.project.antifraud.exception.ResourceNotFoundException;
import com.project.antifraud.features.FeatureBuilder;
import com.project.antifraud.ml.ModelScorer;
import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.dto.TransferStatusResponse;
import com.project.antifraud.entity.ActivationRules;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.TransactionRecord;
import com.project.antifraud.entity.Transfer;
import com.project.antifraud.mapper.TransferMapper;
import com.project.antifraud.repo.CardDetailsRepo;
import com.project.antifraud.repo.TransferRepo;

@Stateless
public  class FraudDetectionService{
    @Inject
    private FeatureBuilder featureBuilder;
    @Inject
    private ModelScorer modelScorer;
    @Inject
    private TransferMapper transferMapper;
    @Inject
    private TransferRepo transferRepo;
    @Inject
    private CardDetailsRepo cardDetailsRepo;
    @Inject
    private  RuleEngine ruleEngine;
    //we check for existing transfers
    public Transfer processTransfer(Transfer transfer){
        long recentCount = countRecentCardTransfers(transfer);
        // 1. Ask the database if this reference is already taken
  assertExternalRefIsUnique(transfer.getExternalRef());
        // Optional<Transfer> existing=transferRepo.findByExternalRef(transfer.getExternalRef());
        // if (existing.isPresent()){//we reuse the same externalRef by using isPresent()
        //     throw new RuntimeException("Transfer is already existing with this external reference");

        // }
       
       
        boolean blacklisted = isBlackListedCard(transfer.getCardToken());
         boolean whitelisted = isWhiteListedCard(transfer.getCardToken());
           FraudEvaluation eval = evaluateRules(transfer, recentCount, blacklisted, whitelisted);

         Mode mode =Mode.fromProp();
         double p = calculateProbability(transfer, eval, mode);

         DecisionOutcome outcome =calculateDecision(transfer, eval, mode ,p);
         Assessment decision = outcome.decision;
         int riskScore=outcome.riskScore;
         TransactionRecord record = new TransactionRecord();
         record.setRiskScore(riskScore);
         record.setApproval(decision);
         record.setProcessedAt(LocalDateTime.now());

         //
        record.setRules(buildActivationRules(record, eval));

         // here connect the objects
         record.setTransfer(transfer);
         transfer.setResult(record);
         return transferRepo.save(transfer);


    }
    public TransferResponse submitTransfer(TransferRequest request){
        Transfer transfer = transferMapper.fromRequest(request);
        Transfer saved =processTransfer(transfer);
        return transferMapper.toResponse(saved);
    }
    public TransferResponse getTransfer(Long id){
        Transfer t = transferRepo.findById(id)
        .orElseThrow(()-> new ResourceNotFoundException("transfer was not found"+id));
        return transferMapper.toResponse(t);
    }
    public TransferStatusResponse getTransferStatus(Long id){
        Transfer t = transferRepo.findById(id)
        .orElseThrow(()-> new ResourceNotFoundException("transfer was not found"+id));
        return transferMapper.toStatusResponse(t);
    }
    public List<TransferResponse> search(
        Assessment approval,
        Integer riskMinimum,
        Integer riskMaximum,
        LocalDateTime fromDate,
        LocalDateTime toDate,
        String cardToken,
        String vendorId,
        int page,
        int size
    ){
        List<Transfer> items =transferRepo.search(
            approval,riskMinimum,riskMaximum, fromDate, toDate,cardToken,vendorId,page,size
        );
        return items.stream()
        .map(transferMapper::toResponse)
        .collect(Collectors.toList());
    }
    private enum Mode{RULES,ML,HYBRID;
    static Mode fromProp(){
        String raw = System.getProperty("scoring.mode","RULES");
        try{return Mode.valueOf(raw.trim().toUpperCase());}catch(Exception e){return RULES; }

    }}
    private static double propDouble(String key, String def){
        return Double.parseDouble(System.getProperty(key,def));
    }
    private static int propInt(String key, String def){
        return Integer.parseInt(System.getProperty(key,def));
    }
    private static double clamp01(double p){
        if (p<0.0) return 0.0;
        if (p>1.0)return 1.0;
        return p;
    }
    private static double pRules(int riskScore){
        int max =propInt("scoring.rules.maxScore","100");
        if ( max <= 0) return 0.0;
        return clamp01(riskScore/ (double)max);
    }
    private static int riskFromP(double p){
       return (int)Math.round(clamp01(p) *100.0);
    }
    private static Assessment triage(double p){
        double tReview= propDouble("scoring.threshold.review", "0.20");
        double tBlock = propDouble("scoring.threshold.block","0.80");
        double x=clamp01(p);
        if ( x>= tBlock)return Assessment.BLOCK;
        if ( x >=tReview) return Assessment.REVIEW;
        return Assessment.APPROVE;
    }
    private void assertExternalRefIsUnique(String externalRef){
        transferRepo.findByExternalRef(externalRef)
    // 2. If it is present, throw the specific ConflictException
    .ifPresent(existing -> {
        throw new ConflictException("Transfer already exists with reference: " + externalRef);
    });
    }
    private long countRecentCardTransfers(Transfer transfer){
        LocalDateTime from = transfer.getTransferTime().minusMinutes(10);
         return transferRepo.countRecentCardToken(
            transfer.getCardToken(),
            from,
            transfer.getTransferTime()
        );
    }
    private boolean isBlackListedCard(String cardToken){
        return cardDetailsRepo.isBlackListed(cardToken);
    }
    private boolean isWhiteListedCard(String cardToken){
        return cardDetailsRepo.isWhiteListed(cardToken);
    }
    private FraudEvaluation evaluateRules( Transfer transfer,
           long  recentCount,
          boolean   blacklisted,
           boolean  whitelisted){
        return ruleEngine.evaluate(
            transfer,
            recentCount,
            blacklisted,
            whitelisted
         );
    }
    private double calculateProbability(Transfer transfer, FraudEvaluation eval, Mode mode){
        double rulesP=pRules(eval.getRiskScore());
         double mlP=(mode == Mode.RULES) ? 0.0 : modelScorer.predictProba(featureBuilder.build(transfer));
       

         double hybridWeight = propDouble("scoring.hybrid.weight","0.70");
         return switch(mode){
            case RULES -> rulesP;
            case ML -> mlP;
            case HYBRID -> clamp01(hybridWeight *mlP +(1.0-hybridWeight) * rulesP);
         };
    }
    private static final class DecisionOutcome{
        final Assessment decision;
        final int riskScore;
        DecisionOutcome(Assessment decision, int riskScore){
            this.decision=decision;
            this.riskScore =riskScore;
        }
    }
    private DecisionOutcome calculateDecision(
        Transfer transfer,
        FraudEvaluation eval,
        Mode mode,
        double probability
    ){
        Assessment decision =triage(probability);
         int riskScore=(mode == Mode.RULES) ? eval.getRiskScore() : riskFromP(probability);
         double amount = transfer.getAmount() == null ? 0.0 : transfer.getAmount().doubleValue();
         if (amount >= 10000){
            decision =Assessment.BLOCK;
            riskScore= Math.max(riskScore,100);
         }else if ( amount >= 5000){
            decision = Assessment.REVIEW;
            riskScore = Math.max(riskScore,50);
         }
         return new DecisionOutcome(decision, riskScore);
    }
    private List<ActivationRules>buildActivationRules(TransactionRecord record, FraudEvaluation eval){
        List<ActivationRules> rules = new ArrayList<>();
         for(RuleMatch m : eval.getRuleMatches() ){
            ActivationRules rule = new ActivationRules();
            rule.setRuleCode(m.getRuleCode());
            rule.setDescription(m.getDescription());
            rule.setPoints(m.getPoints());
            rule.setTransactionRecord(record);
            rules.add(rule);
         }
         return rules;
    }
    



}
