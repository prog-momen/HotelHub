package com.hotelhub.pricing;

import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Money;
import java.time.LocalDate;

public class FlexibleRefundPolicy implements RefundPolicy {
    @Override
    public String getPolicyName() {
        return "Flexible Full Refund Policy";
    }

    @Override
    public Money calculateRefund(
            Money paidTotal,
            MembershipLevel membershipLevel,
            LocalDate checkInDate,
            LocalDate cancellationDate) {
        return paidTotal;
    }
}
