package com.hotelhub.pricing;

import com.hotelhub.model.room.Room;
import java.math.BigDecimal;

public interface PriceCalculator {
    BigDecimal calculateSubtotal(Room targetRoom, int numberOfNights);

    String describeCharges();
}
