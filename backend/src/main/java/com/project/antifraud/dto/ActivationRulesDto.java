package com.project.antifraud.dto;

public class ActivationRulesDto{
    private String ruleCode;
    private String description;
    private int points;
    public ActivationRulesDto(){

    }
      public ActivationRulesDto(String ruleCode,String description,int points){
        this.ruleCode =ruleCode;
        this.description=description;
        this.points=points;
    }

    public String getRuleCode(){
        return ruleCode;
    }
    public void setRuleCode(String ruleCode){
        this.ruleCode =ruleCode;
    }
    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.description=description;
    }
    public int getPoints(){
        return points;
    }
    public void setPoints(int points){
        this.points=points;
    }
}