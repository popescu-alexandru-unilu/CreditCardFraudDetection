package com.project.antifraud.mapper;
import java.time.LocalDateTime;
import java.util.Collections;
import com.project.antifraud.entity.ActivationRules;
import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import com.project.antifraud.dto.ActivationRulesDto;
import java.util.List;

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
        mapTransferFields(t,r);
        TransactionRecord result = t.getResult();
        if (result == null){
            r.setActivationRules(Collections.emptyList());
            return r;
        }
       
      mapResultFields(result,r);

        
          r.setActivationRules(mapActivationRules(result));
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
        private void mapTransferFields(Transfer source, TransferResponse target){
            target.setId(source.getId());
        target.setExternalRef(source.getExternalRef());
        target.setCardToken(source.getCardToken());
        target.setAmount(source.getAmount());
        target.setCurrency(source.getCurrency());
        target.setVendorId(source.getVendorId());
        target.setVendorCountry(source.getVendorCountry());
        target.setCustomerId(source.getCustomerId());
        target.setIpAddress(source.getIpAddress());
        target.setTransferTime(source.getTransferTime());
        target.setCreatedAt(source.getCreatedAt());
        }
        private void mapResultFields(TransactionRecord result, TransferResponse target){
            target.setRiskScore(result.getRiskScore());
        target.setApproval(result.getApproval());
        target.setProcessedAt(result.getProcessedAt());
        }
        private List<ActivationRulesDto>mapActivationRules(TransactionRecord result){
            if (result.getRules() == null || result.getRules().isEmpty()){
              
        return  Collections.emptyList();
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
        return mappedRules;
        }


        }

