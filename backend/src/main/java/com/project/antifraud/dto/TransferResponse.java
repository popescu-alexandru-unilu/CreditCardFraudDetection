package com.project.antifraud.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.json.bind.annotation.JsonbTransient;

import com.project.antifraud.entity.ActivationRules;
import com.project.antifraud.entity.Assessment;

public class TransferResponse{
    private Long  id;
    private String externalRef;
     
    private String cardToken;
     
    
    private BigDecimal amount;
    
    private String currency;
     
    private String vendorId;
     
    private String vendorCountry;
    private LocalDateTime processedAt;
    private String customerId;
    private Assessment approval;
    private String ipAddress;
    private LocalDateTime transferTime;
    private LocalDateTime createdAt;
    private  Integer riskScore;
    @JsonbTransient
    private List<ActivationRules>rules= new ArrayList<>();

    public String getExternalRef(){
        return externalRef;
    }
    public void setExternalRef(String externalRef){
        this.externalRef=externalRef;
    }
      public String getCardToken(){return cardToken;}
    public void setCardToken(String cardToken){this.cardToken=cardToken;}
    public String getCurrency(){return currency;}
    public void setCurrency(String currency){this.currency=currency;}
    public String getVendorId(){return vendorId;}
    public void setVendorId(String vendorId){this.vendorId=vendorId;}
    public String getVendorCountry(){return vendorCountry;}
    public void setVendorCountry(String vendorCountry){this.vendorCountry=vendorCountry;}
    public String getCustomerId(){return customerId;}
    public void setCustomerId(String customerId){this.customerId=customerId;}
    public String getIpAddress(){return ipAddress;}
    public void setIpAddress(String ipAddress){this.ipAddress=ipAddress;}
    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal amount){this.amount=amount;}
    public LocalDateTime getTransferTime(){return transferTime;}
    public void setTransferTime(LocalDateTime transferTime){this.transferTime=transferTime;}
      public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
    public Integer getRiskScore(){return riskScore;}
    public void setRiskScore(Integer riskScore){this.riskScore=riskScore;}
    public Assessment getApproval(){return approval;}
    public void setApproval(Assessment approval){this.approval=approval;}
    public LocalDateTime getProcessedAt(){return processedAt;}
    public void setProcessedAt(LocalDateTime processedAt){this.processedAt=processedAt;}
     @JsonbTransient
    public List<ActivationRules> getRules(){return rules;}
    public void setRules(List<ActivationRules> rules){this.rules=rules;}



}