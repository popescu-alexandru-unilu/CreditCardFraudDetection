package com.project.antifraud.repo;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import com.project.antifraud.entity.Assessment;
import com.project.antifraud.entity.Transfer;
@Stateless
public class TransferRepo{
    @PersistenceContext(unitName="riskDetection")
    private EntityManager entityManager;
    public Optional<Transfer>findByExternalRef(String externalRef){
        TypedQuery<Transfer> q = entityManager.createQuery(
            "select t from Transfer t where t.externalRef = :externalRef ",
            Transfer.class
        );
        q.setParameter("externalRef", externalRef);
        List<Transfer> rows= q.getResultList();
        if(rows.isEmpty()){
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
        
    }
    public Transfer save(Transfer t){
        if ( t.getId() == null){
            entityManager.persist(t);
            return t;
        }
        return entityManager.merge(t);
    }
    public Optional<Transfer>findById(Long id){
        List<Transfer>rows=entityManager.createQuery(
            "select distinct t from Transfer t "  + 
             "left join fetch t.result r "  +  
             "left join fetch r.rules "  +  
             " where t.id = :id",
            Transfer.class
        )
        .setParameter("id",id)
        .getResultList();
        return rows.isEmpty()?Optional.empty():Optional.of(rows.get(0));
    }
    public long countRecentCardToken(String cardToken, LocalDateTime start, LocalDateTime end){
        return entityManager.createQuery("select count(t) from Transfer t " + 
        "where t.cardToken = :cardToken " + 
        "and t.transferTime between :start and :end ", Long.class)
        .setParameter("cardToken",cardToken)
        .setParameter("start",start)
        .setParameter("end",end)
        .getSingleResult();
    }
    public List<Transfer>search(Assessment approval,Integer riskMinimum,Integer riskMaximum,LocalDateTime from,LocalDateTime to,String cardToken,String vendorId,int page,int size){
      String jpql="select distinct t from Transfer t " + 
            "left join  t.result r "  +    
            "where (:approval is null or r.approval = :approval) "  + 
            "and (:riskMinimum is null or r.riskScore >= :riskMinimum) "  + 
            "and (:riskMaximum is null or r.riskScore <= :riskMaximum) "  +  
            "and (:from is null or t.transferTime >= :from) " + 
            "and (:to is null or t.transferTime <= :to) "  +
            "and (:cardToken is null or t.cardToken = :cardToken) " + 
            "and (:vendorId is null or t.vendorId = :vendorId) "  +  
            "order by t.transferTime desc";
        TypedQuery<Transfer>q=entityManager.createQuery(jpql,Transfer.class)
            .setParameter("approval",approval)
            .setParameter("riskMinimum",riskMinimum)
            .setParameter("riskMaximum",riskMaximum)
            .setParameter("from",from)
            .setParameter("to",to)
            .setParameter("cardToken", blankToNull(cardToken))
            .setParameter("vendorId", blankToNull(vendorId));
          
            return q.getResultList();
    }
    private String blankToNull(String b){
        if ( b == null) return null;
        b=b.trim();
        return b.isEmpty()?null:b;
    }
    private void applyPagination(TypedQuery<Transfer>query, int page, int size){
          query.setFirstResult(page*size);
            query.setMaxResults(size);
    }
}