package com.project.antifraud.entity;
import java.time.LocalDateTime;
import java.util.List;

import javax.json.bind.annotation.JsonbTransient;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

@Entity
@Table(name="TRANSACTION_RECORDS")
public class TransactionRecord{
    @Id
    @GeneratedValue(strategy= GenerationType.SEQUENCE,generator="seq_transaction_records")
    @SequenceGenerator(name="seq_transaction_records",sequenceName="SEQ_TRANSACTION_RECORDS")
    private Long id;
    @JsonbTransient
    @OneToOne(fetch =FetchType.LAZY)
    @JoinColumn(name="TRANSFER_ID")
    private Transfer transfer;
    @Column(name="RISK_SCORE")
    private  Integer riskScore;
    @Enumerated(EnumType.STRING)
    @Column(name="APPROVAL")
    private Assessment approval;
    @Column(name="PROCESSED_AT")
    private LocalDateTime processedAt;
    @OneToMany(mappedBy="record",fetch=FetchType.LAZY, cascade=CascadeType.ALL,orphanRemoval=true)
    private List<ActivationRules>rules;

    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    @JsonbTransient
    public Transfer getTransfer(){return transfer;}
    public void setTransfer(Transfer transfer){this.transfer=transfer;}
    public Integer getRiskScore(){return riskScore;}
    public void setRiskScore(Integer riskScore){this.riskScore=riskScore;}
    public Assessment getApproval(){return approval;}
    public void setApproval(Assessment approval){this.approval=approval;}
    public LocalDateTime getProcessedAt(){return processedAt;}
    public void setProcessedAt(LocalDateTime processedAt){this.processedAt=processedAt;}
    public List<ActivationRules> getRules(){return rules;}
    public void setRules(List<ActivationRules> rules){this.rules=rules;}

}