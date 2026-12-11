package com.hotelhub.pricing;

import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StandardRefundPolicy implements RefundPolicy {
    private static final int FULL_REFUND_MIN_DAYS = 7;
    private static final int PARTIAL_REFUND_MIN_DAYS = 2;
    private static final BigDecimal PARTIAL_REFUND_RATIO = new BigDecimal("0.50");

    @Override
    public String getPolicyName() {
        return "Standard Refund Policy";
    }

    @Override
    public Money calculateRefund(
            Money paidTotal,
            MembershipLevel membershipLevel,
            LocalDate checkInDate,
            LocalDate cancellationDate) {
        if (membershipLevel.isGuaranteedFullRefund()) {
            return paidTotal;
        }
        long daysUntilCheckIn = ChronoUnit.DAYS.between(cancellationDate, checkInDate);
        if (daysUntilCheckIn >= FULL_REFUND_MIN_DAYS) {
            return paidTotal;
        }
        if (daysUntilCheckIn >= PARTIAL_REFUND_MIN_DAYS) {
            return paidTotal.multiplyAndRound(PARTIAL_REFUND_RATIO);
        }
        return Money.ZERO;
    }
}
