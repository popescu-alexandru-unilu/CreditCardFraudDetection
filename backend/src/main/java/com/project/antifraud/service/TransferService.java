package com.project.antifraud.service;
import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;

import com.project.antifraud.entity.ActivationRules;
import com.project.antifraud.entity.TransactionRecord;
import com.project.antifraud.entity.Transfer;
import com.project.antifraud.repo.TransferRepo;
@Stateless
public class TransferService{
    @Inject
    private TransferRepo transferRepo;
    public Transfer process(Transfer transfer,TransactionRecord record,List<ActivationRules>rules){
        record.setTransfer(transfer);
        transfer.setResult(record);
        for (ActivationRules r:rules){
            r.setTransactionRecord(record);
        }
        record.setRules(rules);
        return transferRepo.save(transfer);
    }
}