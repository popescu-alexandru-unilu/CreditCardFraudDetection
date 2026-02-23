package com.project.antifraud.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class TransferRequest{
    @NotBlank
    private String externalRef;
     @NotBlank
    private String cardToken;
     @NotNull
     @DecimalMin("0.01")
    private BigDecimal amount;
     @NotBlank
    private String currency;
     @NotBlank
    private String vendorId;
     @NotBlank
    private String vendorCountry;
     @NotBlank
    private String customerId;
     @NotBlank
    private String ipAddress;
     @NotNull
    private LocalDateTime transferTime;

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

}