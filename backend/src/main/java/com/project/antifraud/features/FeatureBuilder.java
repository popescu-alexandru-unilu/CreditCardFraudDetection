package com.project.antifraud.features;
import java.time.LocalDateTime;

import javax.enterprise.context.ApplicationScoped;

import com.project.antifraud.entity.Transfer;

@ApplicationScoped
public class FeatureBuilder{
    public FeatureVector build(Transfer t){
        double amount = t.getAmount()==null ? 0.0 : t.getAmount().doubleValue();
        double amountLog= Math.log1p(Math.max(0.0,amount));

        LocalDateTime time = t.getTransferTime();
        int hour = time == null ? 0 : time.getHour();
        int dow = time == null ? 0 : time.getDayOfWeek().getValue();

        String card = safe(t.getCardToken());
        String cust =safe(t.getCustomerId());
        String vend= safe(t.getVendorId());
        String fp = safe(t.getIpAddress());

        int fpParts = fp.isBlank() ? 0 : 1 + (int)fp.chars().filter(ch->ch == '|').count();
        int hasAddr1= cust.contains("addr1:") ? 1 : 0;
        int hasEmail = 0;
        if (!fp.isBlank()){
            String [] parts = fp.split("\\|", -1);
            String last = parts.length == 0 ? "" : parts[parts.length-1].trim().toLowerCase();
            hasEmail = (!last.isBlank() && ! "na".equals(last) ) ? 1 : 0;
        }
        return new FeatureVector(
     amount,
     amountLog,
     hour,
     dow,
     card.length(),
     cust.length(),
     vend.length(),
     fp.length(),
     fpParts,
     hasAddr1,
     hasEmail
);
    }
    private static String safe(String s){
        return s==null ? "" : s.trim();
    }
}