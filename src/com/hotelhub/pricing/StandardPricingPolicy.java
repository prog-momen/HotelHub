package com.hotelhub.pricing;

import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

public class StandardPricingPolicy implements PricingPolicy {
    private static final BigDecimal SUMMER_SEASON_MULTIPLIER = new BigDecimal("1.20");
    private static final BigDecimal LONG_STAY_MULTIPLIER = new BigDecimal("0.90");
    private static final BigDecimal VAT_MULTIPLIER = new BigDecimal("1.16");
    private static final int LONG_STAY_THRESHOLD_NIGHTS = 7;

    @Override
    public String getPolicyName() {
        return "Standard";
    }

    @Override
    public Money calculateFinalTotal(
            BigDecimal subtotalAmount,
            LocalDate checkInDate,
            int numberOfNights,
            MembershipLevel membershipLevel) {
        BigDecimal runningTotal = subtotalAmount;

        Month checkInMonth = checkInDate.getMonth();
        if (checkInMonth == Month.JULY || checkInMonth == Month.AUGUST) {
            runningTotal = runningTotal.multiply(SUMMER_SEASON_MULTIPLIER);
        }

        if (numberOfNights >= LONG_STAY_THRESHOLD_NIGHTS) {
            runningTotal = runningTotal.multiply(LONG_STAY_MULTIPLIER);
        }

        runningTotal = runningTotal.multiply(membershipLevel.getPricingMultiplier());
        runningTotal = runningTotal.multiply(VAT_MULTIPLIER);

        return Money.fromUnrounded(runningTotal);
    }
}
