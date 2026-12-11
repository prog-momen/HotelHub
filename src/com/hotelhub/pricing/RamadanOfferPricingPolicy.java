package com.hotelhub.pricing;

import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Money;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RamadanOfferPricingPolicy implements PricingPolicy {
    private static final BigDecimal RAMADAN_DISCOUNT_MULTIPLIER = new BigDecimal("0.85");
    private static final BigDecimal VAT_MULTIPLIER = new BigDecimal("1.16");

    @Override
    public String getPolicyName() {
        return "Ramadan Offer";
    }

    @Override
    public Money calculateFinalTotal(
            BigDecimal subtotalAmount,
            LocalDate checkInDate,
            int numberOfNights,
            MembershipLevel membershipLevel) {
        BigDecimal discountedTotal = subtotalAmount.multiply(RAMADAN_DISCOUNT_MULTIPLIER);
        BigDecimal totalWithVat = discountedTotal.multiply(VAT_MULTIPLIER);
        return Money.fromUnrounded(totalWithVat);
    }
}
