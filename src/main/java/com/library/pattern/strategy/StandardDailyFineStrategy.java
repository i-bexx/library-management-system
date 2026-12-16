package com.library.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Standard daily fine strategy: applies a fixed daily rate for every overdue day.
 */
public class StandardDailyFineStrategy implements FineCalculationStrategy {

    public static final String CODE = "STANDARD";

    @Override
    public BigDecimal calculateFine(int lateDays, BigDecimal dailyRate) {
        if (lateDays <= 0 || dailyRate == null || dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return dailyRate.multiply(BigDecimal.valueOf(lateDays)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getStrategyCode() {
        return CODE;
    }

    @Override
    public String getDisplayName() {
        return "Standart Gunluk Ceza";
    }
}
