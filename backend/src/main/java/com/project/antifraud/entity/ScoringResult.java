package com.project.antifraud.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name = "SCORING_RESULTS")
public class ScoringResult {
    @Id
   @GeneratedValue(strategy = GenerationType.SEQUENCE, generator= "seq_scoring_results")
   @SequenceGenerator(name ="seq_scoring_results", sequenceName="SEQ_SCORING_RESULTS", allocationSize = 1)
    private Long id;

    @OneToOne
    @JoinColumn(name = "TRANSACTION_ID")
    private TransactionSubmission transaction;

    @Column(name = "RISK_SCORE")
    private BigDecimal riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "DECISION")
    private Assessment decision;

    @Column(name = "MODEL_USED")
    private String modelUsed ;

    @Column(name = "THRESHOLD")
    private BigDecimal threshold;


    @Column(name = "SCORING_VERSION")
    private String scoringV;

     @Column(name = "SCORING_PATH")
    private String scoringPath;

   

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    public Long getId() {
return id;}

    public void setId(Long id) {this.id = id;}

    public TransactionSubmission getTransaction() {return transaction;}

    public void setTransaction(TransactionSubmission transaction) { this.transaction= transaction;}

    public BigDecimal getRiskScore() {return riskScore; }

    public void setRiskScore(BigDecimal riskScore) {this.riskScore =riskScore;}

    public Assessment getDecision() {return decision;}

    public void setDecision(Assessment decision) {this.decision = decision;}

    public BigDecimal getThreshold() {return threshold;}

    public void setThreshold(BigDecimal threshold) {this.threshold =threshold;}
     public String getModelUsed() {return modelUsed;}

    public void setModelUsed(String modelUsed) { this.modelUsed =modelUsed; }

    public String getScoringV() {return scoringV;}

    public void setScoringV(String scoringV) { this.scoringV =scoringV; }
     public String getScoringPath() {return scoringPath;}

    public void setScoringPath(String scoringPath) { this.scoringPath =scoringPath; }

    public LocalDateTime getCreatedAt() {return createdAt;}

    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt= createdAt;}
}
