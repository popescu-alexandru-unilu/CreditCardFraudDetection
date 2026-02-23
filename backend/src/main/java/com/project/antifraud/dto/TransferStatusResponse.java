package com.project.antifraud.dto;
import java.time.LocalDateTime;

import com.project.antifraud.entity.Assessment;
 public class TransferStatusResponse{
    private Long  id;
    private String externalRef;
    private  Integer riskScore;
    private LocalDateTime processedAt;
    private Assessment approval;
    public String getExternalRef(){
        return externalRef;
    }
    public void setExternalRef(String externalRef){
        this.externalRef=externalRef;
    }
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public Integer getRiskScore(){return riskScore;}
    public void setRiskScore(Integer riskScore){this.riskScore=riskScore;}
    public Assessment getApproval(){return approval;}
    public void setApproval(Assessment approval){this.approval=approval;}
    public LocalDateTime getProcessedAt(){return processedAt;}
    public void setProcessedAt(LocalDateTime processedAt){this.processedAt=processedAt;}

 }