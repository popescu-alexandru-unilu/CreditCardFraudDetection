package com.project.antifraud.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.antifraud.entity.Assessment;
 public class TransferStatusResponse{
      

   private BigDecimal riskScore;
    private LocalDateTime createdAt;
     private Assessment decision;
    private String sourceMode;

private String modelUsed;
 private String scoringPath;
 private String scoringV;

private BigDecimal threshold;


    
     public BigDecimal getThreshold() {return threshold;}

    public void setThreshold(BigDecimal threshold) {this.threshold= threshold;}
      public String getSourceMode() {return sourceMode;}
    public void setSourceMode(String sourceMode) { this.sourceMode = sourceMode;}
     public String getScoringPath() {return scoringPath;}
    public void setScoringPath(String scoringPath) { this.scoringPath = scoringPath;}
  public String getScoringV() {return scoringV;}
    public void setScoringV(String scoringV) { this.scoringV = scoringV;}
  public String getModelUsed() {return modelUsed;}
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed;}


    public BigDecimal getRiskScore(){return riskScore;}

    public void setRiskScore(BigDecimal riskScore){this.riskScore= riskScore;}

    public LocalDateTime getCreatedAt() {return createdAt;}

    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt= createdAt;}

    public Assessment getDecision() {return decision;}

    public void setDecision(Assessment decision) {this.decision= decision;}
   
 }