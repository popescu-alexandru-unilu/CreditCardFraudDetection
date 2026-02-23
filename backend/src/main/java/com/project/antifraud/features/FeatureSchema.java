package com.project.antifraud.features;
public final class FeatureSchema{
    private FeatureSchema(){

    }
    public static double[] toArray(FeatureVector fv) {

        return new double [] {
            fv.amount(),
         fv.amountLog(),
        
        fv.hourOfDay(),
        fv.dayOfWeek(),
        fv.cardTokenLen(),
        fv.customerIdLen(),
        fv.vendorIdLen(),
        fv.fingerprintLen(),
        fv.fingerprintParts(),
        fv.hasAddr1(),
        fv.hasEmailDomain()
        };
    }
}