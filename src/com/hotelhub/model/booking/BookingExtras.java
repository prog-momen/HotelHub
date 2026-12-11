package com.hotelhub.model.booking;

import com.hotelhub.pricing.AirportPickupDecorator;
import com.hotelhub.pricing.ExtraBedDecorator;
import com.hotelhub.pricing.LateCheckoutDecorator;
import com.hotelhub.pricing.PriceCalculator;
import com.hotelhub.pricing.RoomBasePriceCalculator;

public final class BookingExtras {
    private final boolean extraBedIncluded;
    private final boolean airportPickupIncluded;
    private final boolean lateCheckoutIncluded;
    private final String specialRequests;

    public BookingExtras(
            boolean extraBedIncluded,
            boolean airportPickupIncluded,
            boolean lateCheckoutIncluded,
            String specialRequests) {
        this.extraBedIncluded = extraBedIncluded;
        this.airportPickupIncluded = airportPickupIncluded;
        this.lateCheckoutIncluded = lateCheckoutIncluded;
        this.specialRequests = (specialRequests == null || specialRequests.isBlank())
                ? ""
                : specialRequests.trim();
    }

    public static BookingExtras none() {
        return new BookingExtras(false, false, false, "");
    }

    public boolean isExtraBedIncluded() {
        return extraBedIncluded;
    }

    public boolean isAirportPickupIncluded() {
        return airportPickupIncluded;
    }

    public boolean isLateCheckoutIncluded() {
        return lateCheckoutIncluded;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public PriceCalculator buildDecoratedPriceCalculator() {
        PriceCalculator activeCalculator = new RoomBasePriceCalculator();
        if (extraBedIncluded) {
            activeCalculator = new ExtraBedDecorator(activeCalculator);
        }
        if (airportPickupIncluded) {
            activeCalculator = new AirportPickupDecorator(activeCalculator);
        }
        if (lateCheckoutIncluded) {
            activeCalculator = new LateCheckoutDecorator(activeCalculator);
        }
        return activeCalculator;
    }

    @Override
    public String toString() {
        StringBuilder summaryBuilder = new StringBuilder();
        if (extraBedIncluded) {
            summaryBuilder.append("Extra bed");
        }
        if (airportPickupIncluded) {
            if (summaryBuilder.length() > 0) {
                summaryBuilder.append(", ");
            }
            summaryBuilder.append("Airport pickup");
        }
        if (lateCheckoutIncluded) {
            if (summaryBuilder.length() > 0) {
                summaryBuilder.append(", ");
            }
            summaryBuilder.append("Late checkout");
        }
        if (!specialRequests.isEmpty()) {
            if (summaryBuilder.length() > 0) {
                summaryBuilder.append(", ");
            }
            summaryBuilder.append("Notes: ").append(specialRequests);
        }
        return summaryBuilder.length() == 0 ? "None" : summaryBuilder.toString();
    }
}
