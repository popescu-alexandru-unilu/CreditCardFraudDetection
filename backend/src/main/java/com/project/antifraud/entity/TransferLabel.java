package com.project.antifraud.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "TRANSFER_LABELS")
public class TransferLabel{
    @Id
    @Column(name= "TRANSFER_ID")
    private Long transferId;
    @Column(name ="IS_FRAUD", nullable=false)
    private Integer isFraud;
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name="TRANSFER_ID")
    private Transfer transfer;

    public TransferLabel(){}
    public TransferLabel(Long transferId, int isFraud){
        this.transferId=transferId;
        this.isFraud=isFraud;

    }
    public Long getTransferId(){
        return transferId;
    }
    public Integer getIsFraud(){
        return isFraud;
    }
    public Transfer getTransfer(){
        return transfer;
    }
    public void setTransfer(Transfer transfer){this.transfer=transfer;}
    public void setTransferId(Long transferId){this.transferId = transferId;}
    public void setIsFraud(Integer isFraud){this.isFraud=isFraud;}

}