package com.project.antifraud.repo;

import java.util.Optional;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.project.antifraud.entity.TransactionSubmission;
@Stateless
public class TransactionSubmissionRepo {
    @PersistenceContext(unitName = "riskDetection")
    private EntityManager em;
    public TransactionSubmission save (TransactionSubmission submission){
        em.persist(submission);
        return submission;

    }// each request reates one submission row ; if someone tries to  update  a sub via detached entity flow, it fails fast nstead of silently merging
    //I use persist here because TRANSACTION_RECORDS is append-only input, so every call must create a new immutable row, not merge/update an existing one.


    public Optional<TransactionSubmission> findById(Long id) {
        return Optional.ofNullable(em.find(TransactionSubmission.class, id));
    }

    
}
