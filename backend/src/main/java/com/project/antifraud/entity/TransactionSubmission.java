package com.project.antifraud.entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
@Table(name = "TRANSACTION_RECORDS")
public class TransactionSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_transaction_records")
    @SequenceGenerator(name = "seq_transaction_records", sequenceName = "SEQ_TRANSACTION_RECORDS", allocationSize = 1)
    
    private Long id;

    
    @Column(name = "TRANS_DATE_TRANS_TIME")
    private Long transDateTransTime;

    @Column(name = "CREDIT_CARD_NUM")
    private String creditCardNum;


    @Column(name = "DATE_BIRTH")
    private LocalDate dob;

    @Column(name = "AMOUNT")
    private BigDecimal amount;

    @Column(name = "FIRST_NAME")
    private String firstName;
    
    @Column(name = "LAST_NAME")
    private String lastName;
    
    @Column(name = "GENDER")
    private String gender;
    
    @Column(name = "CATEGORY")
    private String category;
    
    @Column(name = "MERCHANT")
    private String merchant;
    
    @Column(name = "CITY")
    private String city;
    
    @Column(name = "STREET")
    private String street;
    
    @Column(name = "STATES")
    private String state;
    
    @Column(name = "ZIP")
    private String zip;
    
    @Column(name = "LAT")
    private BigDecimal lat;

    @Column(name = "TRANS_NUM")
    private String transNum;
    
    @Column(name = "JOBS")
    private String job;

    @Column(name = "CITY_POP")
    private Long cityPop;
    @Column(name = "LONGITUDE")
    private BigDecimal longitude;
  
    @Column(name = "UNIX_TIME")
    private Long unixTime;
    
    @Column(name = "MERCH_LONG")
    private BigDecimal merchLong;

    @Column(name = "MERCH_LAT")
    private BigDecimal merchLat;

    @Column(name = "SOURCE_MODE")
    private String sourceMode;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;


    @OneToOne(mappedBy = "transaction", fetch = FetchType.LAZY)
    private ScoringResult scoringResult;

    public Long getId() {return id;}

    public void setId(Long id) {this.id = id;}
    public Long getTransDateTransTime() {return transDateTransTime;}

    public void setTransDateTransTime(Long transDateTransTime) {this.transDateTransTime = transDateTransTime;}

    public BigDecimal getAmount() {return amount;}
    public void setAmount(BigDecimal amount) {this.amount = amount;}
    public void setCityPop(Long cityPop) {this.cityPop = cityPop;}
    public Long getCityPop() {return cityPop;}
    public void setUnixTime(Long unixTime) {this.unixTime = unixTime;}
    public Long getUnixTime() {return unixTime;}

      public BigDecimal getMerchLat() {return merchLat;}
    public void setMerchLat(BigDecimal merchLat) {this.merchLat = merchLat;}
      public BigDecimal getMerchLong() {return merchLong;}
    public void setMerchLong(BigDecimal merchLong) {this.merchLong = merchLong;}
      public BigDecimal getLat() {return lat;}
    public void setLat(BigDecimal lat) {this.lat = lat;}
      public BigDecimal getLongitude() {return longitude;}
    public void setLongitude(BigDecimal longitude) {this.longitude = longitude;}
     public LocalDate getDob() { return dob;}

    public void setDob(LocalDate dob){this.dob = dob;}
     public String getMerchant() { return merchant;}

    public void setMerchant(String merchant){this.merchant = merchant;}
     public String getLastName() { return lastName;}

    public void setLastName(String lastName){this.lastName = lastName;}
     public String getFirstName() { return firstName;}
    public void setFirstName(String firstName){this.firstName = firstName;}
     public String getState() { return state;}

    public void setState(String state){this.state = state;}
     public String getCreditCardNum() { return creditCardNum;}

    public void setCreditCardNum(String creditCardNum){this.creditCardNum = creditCardNum;}
     public String getJob() { return job;}

    public void setJob(String job){this.job = job;}
     public String getTransNum() { return transNum;}
    public void setTransNum(String transNum){this.transNum = transNum;}

     public String getCity() { return city;}

    public void setCity(String city){this.city = city;}
     public String getStreet() { return street;}

    public void setGender(String gender){this.gender = gender;}
    
     public String getGender() { return gender;}

    public void setStreet(String street){this.street = street;}
     public String getZip() { return zip;}

    public void setZip(String zip){this.zip = zip;}

   public void setCategory(String category){this.category = category;}
     public String getCategory() { return category;}

    public String getSourceMode() {return sourceMode;}
    public void setSourceMode(String sourceMode) { this.sourceMode = sourceMode;}

    public LocalDateTime getCreatedAt() {return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

   

    public ScoringResult getScoringResult() {return scoringResult;}
    public void setScoringResult(ScoringResult scoringResult) {this.scoringResult =scoringResult;}
}
