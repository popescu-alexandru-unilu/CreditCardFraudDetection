package com.project.antifraud.repo;

import java.util.Optional;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.project.antifraud.entity.ScoringResult;

@Stateless
public class ScoringResultRepo{
    @PersistenceContext(unitName="riskDetection")
    private EntityManager em;
    public ScoringResult save (ScoringResult res){
        em.persist(res);
        return res;
   
    }
     public Optional<ScoringResult>findById(Long id){
    
        return Optional.ofNullable(em.find(ScoringResult.class,id));
    }

}