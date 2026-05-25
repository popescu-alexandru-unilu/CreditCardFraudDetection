package com.project.antifraud.dto;
import java.math.BigDecimal;
import java.time.LocalDate;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class TransferRequest{
  

    
   @NotNull
    private Long transDateTransTime;

    private String creditCardNum;


        @NotNull
    private LocalDate dob;
    @NotNull
   @DecimalMin("0.01")
    private BigDecimal amount;

    private String firstName;
    private String lastName;
    
    @NotBlank
    private String gender;
    @NotBlank
    private String category;
    
    @NotBlank
    private String merchant;
    
  @NotBlank
    private String city;
    
    private String street;
    
  @NotBlank
    private String state;
    
  @NotBlank
    private String zip;
    @NotNull
    private BigDecimal lat;

    @NotBlank
    private String transNum;
    
   @NotBlank
    private String job;

    @NotNull
    @Min(0)
    private Long cityPop;
    @NotNull
    private BigDecimal longitude;
   @NotNull
    @Min(0)
    private Long unixTime;
    
    @NotNull
    private BigDecimal merchLong;

@NotNull
 private BigDecimal merchLat;
   
    private String sourceMode;
    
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
       public void setCategory(String category){this.category = category;}
     public String getCategory() { return category;}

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

  

    public String getSourceMode() {return sourceMode;}
    public void setSourceMode(String sourceMode) { this.sourceMode = sourceMode;}

   
   

}