package com.project.antifraud.service;
import com.project.antifraud.entity.Assessment;
import java.util.ArrayList;
import java.util.List;

public class FraudEvaluation{
    private int riskScore;
    private Assessment approval;
    private final List<RuleMatch>ruleMatches= new ArrayList<>();
    public FraudEvaluation(){
        
    }
    public int getRiskScore(){
        return riskScore;
    }
    public void setRiskScore(int riskScore){
        this.riskScore = riskScore;
    }
    public Assessment getAssessment(){
        return approval;
    }
    public void setAssessment(Assessment approval){
        this.approval=approval;
    }
    public List<RuleMatch> getRuleMatches(){
        return ruleMatches;
    }
    public void addRule(String ruleCode, String description, int points){
        RuleMatch match = new RuleMatch();
        match.setRuleCode(ruleCode);
        match.setDescription(description);
        match.setPoints(points);
        ruleMatches.add(match);
    }
}