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
        List<RuleResult> results= Parallel
        ? evaluateRulesParallel(transfer,recentCount,blacklisted,whitelisted)
        : evaluateRulesSingle(transfer,recentCount,blacklisted,whitelisted);
        FraudEvaluation evaluation = new FraudEvaluation();
        int score = 0;
        for (RuleResult r : results){
            score += r.points;
            evaluation.addRule(r.ruleCode, r.description, r.points);
        }
        if (score<0) score = 0;
        Assessment approval = decide(score,blacklisted);
        evaluation.setRiskScore(score);
        evaluation.setAssessment(approval);
        return evaluation;
    }
        private List<RuleResult> evaluateRulesSingle(
            Transfer transfer,
            long recentCount,
            boolean blacklisted,
            boolean whitelisted
        ){
            List<Supplier<RuleResult>> tasks = buildRuleTasks(transfer, recentCount, blacklisted, whitelisted);
            List<RuleResult> results = new ArrayList<>(tasks.size());
            for (Supplier<RuleResult>t : tasks){
                results.add(t.get());
            }
            return results;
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
            List<Supplier<RuleResult>>tasks = new ArrayList<>();
        
        if( blacklisted){
            tasks.add(() -> rule("BLACKLISTED_CARD", "Card is blacklisted",100));
            double amount =transfer.getAmount().doubleValue();
          
            if ( amount >= 10000){
                  tasks.add(() -> rule("AMOUNT_CRITICAL","Amount well above 10.000",40));

            }else if (amount >= 5000){
               tasks.add(() -> rule("AMOUNT_HIGH","Amount above 5.000",20));
            }

            String country = transfer.getVendorCountry();
            if(isHighRiskCountry(country)){
                tasks.add(() -> rule("HIGH_RISK_COUNTRY", "High risk country",30));
            }
   
          
                   
                
                


        }
         

        //night time check transfer
        int hour= transfer.getTransferTime().getHour();
        if (hour >= 0 && hour <=5){
             tasks.add(() -> rule("NIGHT_ACTIVITY", "Night transaction",10));
            

        }
        //velocity check
        if (recentCount >= 10){
            tasks.add(() -> rule("VELOCITY_CHECK","Too many transfers in a short period of time",35));
           

        }
        String currency = transfer.getCurrency();
        if( isUncommonCurrency(currency)){
             tasks.add(() -> rule("UNCOMMON_CURRENCY", "Unsual currency",12));
        }
        
        if(whitelisted){
               tasks.add(() -> rule("WHITELISTED_CARD", "Card is whitelisted",-23));
           

        }
        return tasks;

           
       
        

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
            return !currency.equals("USD")&&
            !currency.equals("EUR")&&
            !currency.equals("GBP")&&
            !currency.equals("RON");
        
            }
            private static Assessment decide(int score, boolean blacklisted){
                if (blacklisted){
            return Assessment.BLOCK;
        }else if (score >= 75){
             return Assessment.BLOCK;
        }else if (score >= 40){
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
}
 