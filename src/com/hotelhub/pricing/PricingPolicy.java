package com.hotelhub.pricing;

import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Money;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface PricingPolicy {
    String getPolicyName();

    Money calculateFinalTotal(
            BigDecimal subtotalAmount,
            LocalDate checkInDate,
            int numberOfNights,
            MembershipLevel membershipLevel);
}
