package com.project.antifraud.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
@Entity
@Table(name="TRANSFERS")
public class Transfer{
    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE,generator="seq_transfers")
    @SequenceGenerator(name="seq_transfers",sequenceName="TRANSACTIONS")
    private Long id;
    @Column(name="EXTERNAL_REF")
    private String externalRef;
    @Column(name="CARD_TOKEN")
    private String cardToken;
    @Column(name="AMOUNT")
    private BigDecimal amount;
    @Column(name="CURRENCY")
    private String currency;
    @Column(name="VENDOR_ID")
    private String vendorId;
    @Column(name="VENDOR_COUNTRY")
    private String vendorCountry;
    @Column(name="CUSTOMER_ID")
    private String customerId;
    @Column(name="IP_ADDRESS")
    private String ipAddress;
    @Column(name="TRANSFER_TIME")
    private LocalDateTime transferTime;
    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
    @OneToOne(mappedBy="transfer",fetch=FetchType.LAZY, cascade=CascadeType.ALL)
    private TransactionRecord result;
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public String getExternalRef(){return externalRef;}
    public void setExternalRef(String externalRef){this.externalRef=externalRef;}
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
    public TransactionRecord getResult(){return result;}
    public void setResult(TransactionRecord result){this.result=result;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
}