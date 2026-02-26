package com.project.antifraud.repo;
import java.util.List;
import java.util.Optional;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

import com.project.antifraud.entity.CardDetails;
import com.project.antifraud.entity.CardDetails.CollectionType;
@Stateless
public class CardDetailsRepo{
    @PersistenceContext(unitName="riskDetection")
    private EntityManager entityManager;
    public Optional<CardDetails>findActive(String cardToken,CardDetails.CollectionType type){
        TypedQuery<CardDetails>q=entityManager.createQuery(
            "select c from CardDetails c "  +  
             "where c.cardToken= :cardToken "   +  
             "and c.collectionType= :type "  +  
              "and c.active=true",
            CardDetails.class
        );
        q.setParameter("cardToken",cardToken);
        q.setParameter("type", type);
        List<CardDetails> rows = q.getResultList();
        if (rows ==null||rows.isEmpty()){
            return Optional.empty();
        }
        return Optional.of(rows.get(0));
    }
    public boolean isBlackListed(String cardToken){
        return isListed(cardToken,CollectionType.BLACKLIST);
    }
    public boolean isWhiteListed(String cardToken){
        return isListed(cardToken,CollectionType.WHITELIST);
    }
    private boolean isListed(String cardToken, CollectionType type){
        return findActive(cardToken, type).isPresent();
    }

}


