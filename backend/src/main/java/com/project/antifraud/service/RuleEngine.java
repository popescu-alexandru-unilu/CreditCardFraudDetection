package com.project.antifraud.service;
import javax.enterprise.context.ApplicationScoped;
import javax.annotation.PreDestroy;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.CompletableFuture;
import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.Transfer;
import java.util.ArrayList;
import java.util.List;


@ApplicationScoped
public class RuleEngine{
    private static final boolean Parallel =
    Boolean.parseBoolean(System.getProperty("scoring.parallel","false"));
    private final ExecutorService pool=
    Executors.newFixedThreadPool(Math.max(2,Runtime.getRuntime().availableProcessors()));
    @PreDestroy
    public void shutdownPool(){
        pool.shutdown();
    }
    public FraudEvaluation evaluate(Transfer transfer,
    
    long recentCount,
    boolean blacklisted,
    boolean whitelisted

    ){
       
        List<RuleResult> ruleResults =collectRuleResults(transfer, recentCount, blacklisted, whitelisted);

        return buildEvaluation(ruleResults,blacklisted);
       
    }
        private List<RuleResult> evaluateRulesSingle(
            Transfer transfer,
            long recentCount,
            boolean blacklisted,
            boolean whitelisted
        ){
            List<Supplier<RuleResult>> ruleTasks = buildRuleTasks(transfer, recentCount, blacklisted, whitelisted);
            List<RuleResult> ruleResults = new ArrayList<>(ruleTasks.size());
            for (Supplier<RuleResult>task : ruleTasks){
                ruleResults.add(task.get());
            }
            return ruleResults;
        }
        private List<RuleResult> evaluateRulesParallel(
             Transfer transfer,
            long recentCount,
            boolean blacklisted,
            boolean whitelisted
        ){
            List<Supplier<RuleResult>> tasks = buildRuleTasks(transfer, recentCount, blacklisted, whitelisted);
            List<CompletableFuture<RuleResult>> futures = tasks.stream()
            .map(t-> CompletableFuture.supplyAsync(t, pool))
            .collect(Collectors.toList());
            return futures.stream()
            .map(CompletableFuture::join)
            .collect(Collectors.toList());

        }
        private List<Supplier<RuleResult>>buildRuleTasks(
              Transfer transfer,
            long recentCount,
            boolean blacklisted,
            boolean whitelisted
        ){
            List<Supplier<RuleResult>>ruleTasks = new ArrayList<>();
        
        
          
                   
          addBlacklistRules(ruleTasks, transfer, blacklisted);      
                 //night time check transfer
        addNightActivityRule(ruleTasks,transfer);
        //velocity check
        addVelocityCheckRole(ruleTasks,recentCount);
        addCurrency(ruleTasks,transfer.getCurrency());
        
        addWhiteListed(ruleTasks, whitelisted);
        return ruleTasks;


        }
         

       

           
       
        
    
    
    private static boolean isHighRiskCountry(String country){
                return country.equals("KP") ||
                country.equals("IR")||
                country.equals("RU")||
                country.equals("NG")||
                country.equals("SY");
            }
    private static RuleResult rule (String code, String description, int points){
                return new RuleResult(code,description, points);
            }
            private static boolean isUncommonCurrency(String currency){
                String c =currency.trim().toUpperCase();
                if (c.isEmpty()){
                    return false;
                }
            return !c.equals("USD")&&
            !c.equals("EUR")&&
            !c.equals("GBP")&&
            !c.equals("RON");
        
            }
            private static Assessment decide(int totalScore, boolean blacklisted){
                if (blacklisted){
            return Assessment.BLOCK;
        }else if (totalScore >= 75){
             return Assessment.BLOCK;
        }else if (totalScore >= 40){
             return  Assessment.REVIEW;
        }else{
            return Assessment.APPROVE;
        }
            }
            private static final class RuleResult{
                final String ruleCode;
                final String description;
                final int points;
                RuleResult(String ruleCode,String description, int points){
                    this.ruleCode = ruleCode;
                    this.description=description;
                    this.points= points;
                }
            }
            private FraudEvaluation buildEvaluation(List<RuleResult> ruleResults,boolean blacklisted ){
                FraudEvaluation evaluation = new FraudEvaluation();
                int totalScore=0;
                for (RuleResult ruleResult : ruleResults ){
                    totalScore += ruleResult.points;
                    evaluation.addRule(ruleResult.ruleCode,ruleResult.description,ruleResult.points);
                }
                if(totalScore < 0)totalScore=0;
                Assessment approval = decide(totalScore,blacklisted);
                evaluation.setRiskScore(totalScore);
                evaluation.setAssessment(approval);
                return evaluation;
            }
            private List<RuleResult> collectRuleResults(Transfer transfer,
            long recentCount,
            boolean blacklisted,
            boolean whitelisted){
               return Parallel
                ? evaluateRulesParallel(transfer,recentCount,blacklisted,whitelisted)
                : evaluateRulesSingle(transfer,recentCount,blacklisted,whitelisted);
            } 
            private void addNightActivityRule(List<Supplier<RuleResult>> ruleTasks,Transfer transfer){
                int h = transfer.getTransferTime().getHour();
                if (h >= 0 && h <= 5){
                    ruleTasks.add(() -> rule("NIGHT_ACTIVITY", "Night transaction",10));
                }
            }
            private void addVelocityCheckRole(List<Supplier<RuleResult>> ruleTasks,long recentCount){
                if (recentCount >= 10){
            ruleTasks.add(() -> rule("VELOCITY_CHECK","Too many transfers in a short period of time",35));
           

        }
            }
             private void addCurrency(List<Supplier<RuleResult>> ruleTasks, String currency ){
                
             if( isUncommonCurrency(currency)){
             ruleTasks.add(() -> rule("UNCOMMON_CURRENCY", "Unsual currency",12));
             }   
             }
             private void addWhiteListed(List<Supplier<RuleResult>> ruleTasks, boolean whitelisted ){

             
             if(whitelisted){
               ruleTasks.add(() -> rule("WHITELISTED_CARD", "Card is whitelisted",-23));
           

        }   }
        private void addBlacklistRules(List<Supplier<RuleResult>> ruleTasks, Transfer transfer, boolean blacklisted) {
    // 1. Check the 'blacklisted' boolean
    // 2. Get 'amount' from 'transfer' and check its value
    // 3. Get 'country' from 'transfer' and check if it's high risk
    if( blacklisted){
            ruleTasks.add(() -> rule("BLACKLISTED_CARD", "Card is blacklisted",100));
            double amount =transfer.getAmount().doubleValue();
          
            if ( amount >= 10000){
                  ruleTasks.add(() -> rule("AMOUNT_CRITICAL","Amount well above 10.000",40));

            }else if (amount >= 5000){
               ruleTasks.add(() -> rule("AMOUNT_HIGH","Amount above 5.000",20));
            }

            String country = transfer.getVendorCountry();
            if(isHighRiskCountry(country)){
                ruleTasks.add(() -> rule("HIGH_RISK_COUNTRY", "High risk country",30));
            }
   
}    
}
}
 