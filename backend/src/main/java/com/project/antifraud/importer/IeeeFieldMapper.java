package  com.project.antifraud.importer;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.antifraud.entity.Transfer;

public final class IeeeFieldMapper{
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2017,12,1,0,0);
    private static final String CURRENCY ="USD";
    private static final String VENDOR_COUNTRY = "NA";
    public MappedTransfer map(RowView row){
        String transactionId= require(row,"TransactionID");
         String amountRaw= require(row,"TransactionAmt");
          String dtRaw= require(row,"TransactionDT");
           String card1= require(row,"card1");
           String addr1 =row.get("addr1");
           String productCd =row.get("ProductCD");

           String deviceType = row.get("DeviceType");
           String deviceInfo = row.get("DeviceInfo");
           String emailDomain = row.get("P_emaildomain");

           Transfer t = new Transfer();
           t.setExternalRef("IEEE-"+transactionId);
           t.setAmount(new BigDecimal(amountRaw));
           t.setTransferTime(BASE_DATE.plusSeconds(parseLong(dtRaw)));
           t.setCardToken(buildCardToken(card1));
           t.setCustomerId(buildCustomerId(card1,addr1));
           t.setVendorId("prod:" + nullSafe(productCd));
           t.setVendorCountry(VENDOR_COUNTRY);
           t.setCurrency(CURRENCY);
           t.setIpAddress(fingerprint(deviceType,deviceInfo,emailDomain));
           t.setCreatedAt((t.getTransferTime()));
           int isFraud= parseIntOrDefault(row.get("isFraud"),0);
           return new MappedTransfer(t,isFraud);

    }
    private static String buildCardToken(String card1){
            return "card1:"+card1.trim();
        
       
    }
    private static String buildCustomerId(String card1,String addr1){
        if( addr1 == null|| addr1.isBlank()){
            return  "cust:"+card1.trim();
            }
            return  "addr1:" + addr1.trim();
        
        


    }
    private String fingerprint(String deviceType,String deviceInfo,String emailDomain){
        return norm(deviceType)+ "|" + norm(deviceInfo) + "|"  + norm(emailDomain);
    }
    private static String norm(String value){
        if ( value == null || value.isBlank()){
            return "na";
        }
        return value.trim().toLowerCase();
    }
    private static String nullSafe(String value){
        return value == null ? "na":value.trim();
    }
    private static  long parseLong(String value){
        try {
            return Long.parseLong(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid long value: " +value, e);
        }
    }
    private static int parseIntOrDefault(String value, int fallback ){
        if ( value == null || value.isBlank()){
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
    private static String require(RowView row, String column){
        String value =row.get(column);
        if(value == null|| value.isBlank()){
            throw new IllegalArgumentException("Missing required column " + column);
        }
        return value;
    }
    public static final class MappedTransfer{
        private final Transfer transfer;
        private final int isFraud;

        public MappedTransfer ( Transfer transfer, int isFraud){
            this.transfer = transfer;
            this.isFraud=isFraud;
        }
        public Transfer getTransfer(){
            return transfer;
        }
        public int getIsFraud(){
            return isFraud;
        }
    }
    @FunctionalInterface
    public  interface  RowView{
        String get(String column);
    }
   
}