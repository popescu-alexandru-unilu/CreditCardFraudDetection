package com.project.antifraud.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.antifraud.entity.Assessment;

public class TransferResponse{
    

  private BigDecimal riskScore;
  private Assessment decision;
 private String scoringPath;
 private String scoringV;
private Long transactionId;
private BigDecimal threshold;
private String modelUsed;
private LocalDateTime createdAt;

    public BigDecimal getRiskScore() {return riskScore;}

    public void setRiskScore(BigDecimal riskScore) {this.riskScore= riskScore;}
     public BigDecimal getThreshold() {return threshold;}

    public void setThreshold(BigDecimal threshold) {this.threshold= threshold;}
      public String getModelUsed() {return modelUsed;}
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed;}
     public String getScoringPath() {return scoringPath;}
    public void setScoringPath(String scoringPath) { this.scoringPath = scoringPath;}
  public String getScoringV() {return scoringV;}
    public void setScoringV(String scoringV) { this.scoringV = scoringV;}
public Assessment getDecision() {return decision;}

  public void setDecision(Assessment decision) {this.decision= decision;}
  
   public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}
  public LocalDateTime getCreatedAt() {return createdAt;}
   public Long getTransactionId() {return transactionId;}

    public void setTransactionId(Long transactionId) {this.transactionId= transactionId;}

    
  
  
      

}