package com.project.antifraud.entity;
import javax.json.bind.annotation.JsonbTransient;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
@Entity
@Table(name="ACTIVATION_RULES")
public class ActivationRules{
    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator ="seq_activation_rules")
    @SequenceGenerator(name="seq_activation_rules", sequenceName="SEQ_ACTIVATION_RULES")
    private Long id;
    @JsonbTransient//to hide the refrences and avoid the bug cycle back 
    @ManyToOne(fetch =FetchType.LAZY)
    @JoinColumn(name="RECORD_ID")
    private TransactionRecord record;
    @Column(name="RULE_CODE")
    private String ruleCode;
    @Column(name="DESCRIPTION")
    private String description;
    @Column(name="POINTS")
    private Integer points;

    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    @JsonbTransient
    public TransactionRecord getTransactionRecord(){return record;}
    public void setTransactionRecord(TransactionRecord record){this.record=record;}
    public String getRuleCode(){return ruleCode;}
    public void setRuleCode(String ruleCode){this.ruleCode=ruleCode;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description=description;}
    public Integer getPoints(){return points;}
    public void setPoints(Integer points){this.points=points;}
    
}