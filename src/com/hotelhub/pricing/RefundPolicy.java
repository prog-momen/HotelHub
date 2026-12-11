package com.hotelhub.pricing;

import com.hotelhub.model.guest.MembershipLevel;
import com.hotelhub.model.value.Money;
import java.time.LocalDate;

public interface RefundPolicy {
    String getPolicyName();

    Money calculateRefund(
            Money paidTotal,
            MembershipLevel membershipLevel,
            LocalDate checkInDate,
            LocalDate cancellationDate);
}
