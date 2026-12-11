package com.hotelhub.model.value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class Money implements Comparable<Money> {
    private static final int CURRENCY_SCALE = 2;
    private static final BigDecimal CENTS_MULTIPLIER = new BigDecimal("100");
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal normalizedAmount;

    private Money(BigDecimal rawAmount) {
        if (rawAmount == null) {
            throw new IllegalArgumentException("Monetary amount must not be null.");
        }
        this.normalizedAmount = rawAmount.setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
    }

    public static Money of(BigDecimal rawAmount) {
        return new Money(rawAmount);
    }

    public static Money of(String textualAmount) {
        if (textualAmount == null || textualAmount.isBlank()) {
            throw new IllegalArgumentException("Monetary text must not be blank.");
        }
        return new Money(new BigDecimal(textualAmount.trim()));
    }

    public static Money fromUnrounded(BigDecimal unroundedAmount) {
        return new Money(unroundedAmount);
    }

    public BigDecimal getAmount() {
        return normalizedAmount;
    }

    public Money add(Money additionAmount) {
        Objects.requireNonNull(additionAmount, "Addition amount must not be null.");
        return new Money(normalizedAmount.add(additionAmount.normalizedAmount));
    }

    public Money subtract(Money subtractionAmount) {
        Objects.requireNonNull(subtractionAmount, "Subtraction amount must not be null.");
        return new Money(normalizedAmount.subtract(subtractionAmount.normalizedAmount));
    }

    public Money multiplyAndRound(BigDecimal multiplierFactor) {
        Objects.requireNonNull(multiplierFactor, "Multiplier factor must not be null.");
        return new Money(normalizedAmount.multiply(multiplierFactor));
    }

    public long toCents() {
        return normalizedAmount.multiply(CENTS_MULTIPLIER).longValueExact();
    }

    public boolean isPositive() {
        return normalizedAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isZero() {
        return normalizedAmount.compareTo(BigDecimal.ZERO) == 0;
    }

    @Override
    public int compareTo(Money otherMoney) {
        return normalizedAmount.compareTo(otherMoney.normalizedAmount);
    }

    @Override
    public boolean equals(Object candidateObject) {
        if (this == candidateObject) {
            return true;
        }
        if (candidateObject == null || getClass() != candidateObject.getClass()) {
            return false;
        }
        Money otherMoney = (Money) candidateObject;
        return normalizedAmount.compareTo(otherMoney.normalizedAmount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedAmount);
    }

    @Override
    public String toString() {
        return normalizedAmount.toPlainString();
    }
}
