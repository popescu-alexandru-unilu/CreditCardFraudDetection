package com.project.antifraud.features;

public record FeatureVector(
    double amount,
    double amountLog,
    int hourOfDay,
    int dayOfWeek,
    int cardTokenLen,
    int customerIdLen,
    int vendorIdLen,
    int fingerprintLen,
    int fingerprintParts,
    int hasAddr1,
    int hasEmailDomain
){}