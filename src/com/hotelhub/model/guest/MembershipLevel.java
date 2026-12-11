package com.hotelhub.model.guest;

import java.math.BigDecimal;

public enum MembershipLevel {
    REGULAR(new BigDecimal("1.00"), false),
    SILVER(new BigDecimal("0.95"), false),
    GOLD(new BigDecimal("0.90"), true);

    private final BigDecimal pricingMultiplier;
    private final boolean guaranteedFullRefund;

    MembershipLevel(BigDecimal pricingMultiplier, boolean guaranteedFullRefund) {
        this.pricingMultiplier = pricingMultiplier;
        this.guaranteedFullRefund = guaranteedFullRefund;
    }

    public BigDecimal getPricingMultiplier() {
        return pricingMultiplier;
    }

    public boolean isGuaranteedFullRefund() {
        return guaranteedFullRefund;
    }
}
