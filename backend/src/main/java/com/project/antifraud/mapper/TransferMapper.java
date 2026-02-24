package com.project.antifraud.mapper;
import java.time.LocalDateTime;
import java.util.Collections;
import com.project.antifraud.entity.ActivationRules;
import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import com.project.antifraud.dto.ActivationRulesDto;

import com.project.antifraud.dto.TransferRequest;
import com.project.antifraud.dto.TransferResponse;
import com.project.antifraud.dto.TransferStatusResponse;
import com.project.antifraud.entity.TransactionRecord;
import com.project.antifraud.entity.Transfer;

@ApplicationScoped
public class TransferMapper{
     public Transfer fromRequest(TransferRequest req){
        Transfer t = new Transfer();
        t.setExternalRef(req.getExternalRef());
        t.setCardToken(req.getCardToken());
        t.setAmount(req.getAmount());
        t.setCurrency(upper(req.getCurrency()));
        t.setVendorId(req.getVendorId());
        t.setVendorCountry(upper(req.getVendorCountry()));
        t.setCustomerId(req.getCustomerId());
        t.setIpAddress(req.getIpAddress());
        t.setTransferTime(req.getTransferTime());
        t.setCreatedAt(LocalDateTime.now());
        return t;
     }
     public TransferResponse toResponse(Transfer t){
        TransferResponse r = new TransferResponse();
        r.setId(t.getId());
        r.setExternalRef(t.getExternalRef());
        r.setCardToken(t.getCardToken());
        r.setAmount(t.getAmount());
        r.setCurrency(t.getCurrency());
        r.setVendorId(t.getVendorId());
        r.setVendorCountry(t.getVendorCountry());
        r.setCustomerId(t.getCustomerId());
        r.setIpAddress(t.getIpAddress());
        r.setTransferTime(t.getTransferTime());
        r.setCreatedAt(t.getCreatedAt());
        TransactionRecord result = t.getResult();
        if (result == null){
            r.setActivationRules(Collections.emptyList());
            return r;
        }
       
        r.setRiskScore(result.getRiskScore());
        r.setApproval(result.getApproval());
        r.setProcessedAt(result.getProcessedAt());

        if (result.getRules() == null || result.getRules().isEmpty()){
                r.setActivationRules(Collections.emptyList());
        return r;
            }

        ArrayList<ActivationRulesDto> mappedRules = new ArrayList<>();
        for(ActivationRules rule : result.getRules()){
            ActivationRulesDto dto = new ActivationRulesDto(
                rule.getRuleCode(),
                rule.getDescription(),
                rule.getPoints()
            );
            mappedRules.add(dto);
        }
          r.setActivationRules(mappedRules);
          return r;
       
            
        
        }
        public TransferStatusResponse toStatusResponse(Transfer t){
            TransferStatusResponse s = new TransferStatusResponse();
            s.setId(t.getId());
            s.setExternalRef(t.getExternalRef());
            TransactionRecord result =  t.getResult();
            if (result != null){
                s.setRiskScore(result.getRiskScore());
                s.setApproval(result.getApproval());
                s.setProcessedAt(result.getProcessedAt());
            } 
            return s;
        }
        private String upper(String s){
            return s == null ? null : s.toUpperCase();
        }


        }

