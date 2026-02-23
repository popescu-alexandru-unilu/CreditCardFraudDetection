package com.project.antifraud.entity;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Type;




@Entity
@Table( name = "CARD_COLLECTION")
public  class CardDetails{
@Id
@GeneratedValue(strategy=GenerationType.SEQUENCE, generator="seq_card_collection")
@SequenceGenerator(name= "seq_card_collection", sequenceName="SEQ_CARD_COLLECTION" )
private Long id;
@Column(name="CARD_TOKEN")
private String cardToken;
@Enumerated(EnumType.STRING)
@Column(name="COLLECTION_TYPE")
private CollectionType collectionType;
@Column(name="ACTIVE", columnDefinition="number(1)")
@Type(type="org.hibernate.type.NumericBooleanType")//this forces Oracle-compatible DDL anddata mapping
private Boolean active;
@Column(name="REASON")
private String reason;
@Column(name="CREATED_AT")
private LocalDateTime createdAt;


public enum CollectionType{
    BLACKLIST,WHITELIST
}

public Long getId(){return id;}
public void setId(Long id){this.id=id;}
public String getCardToken(){return cardToken;}
public void setCardToken(String cardToken){this.cardToken=cardToken;}
public CollectionType getCollectionType(){return collectionType;}
public void setCollectionType(CollectionType collectionType){this.collectionType=collectionType;}
public Boolean getActive(){return active;}
public void setActive(Boolean active){this.active=active;}
public String getReason(){return reason;}
public void setReason(String reason){this.reason=reason;}
public LocalDateTime getCreatedAt(){return createdAt;}
public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}

}