package com.library.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Progressive fine strategy: standard daily rate for the first 7 days, then 1.5x daily rate from day 8 onward.
 */
public class ProgressiveFineStrategy implements FineCalculationStrategy {

    public static final String CODE = "PROGRESSIVE";
    private static final int THRESHOLD_DAYS = 7;
    private static final BigDecimal EXTRA_MULTIPLIER = new BigDecimal("1.5");

    @Override
    public BigDecimal calculateFine(int lateDays, BigDecimal dailyRate) {
        if (lateDays <= 0 || dailyRate == null || dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (lateDays <= THRESHOLD_DAYS) {
            return dailyRate.multiply(BigDecimal.valueOf(lateDays)).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal firstTier = dailyRate.multiply(BigDecimal.valueOf(THRESHOLD_DAYS));
        BigDecimal extraTier = dailyRate.multiply(EXTRA_MULTIPLIER)
                .multiply(BigDecimal.valueOf(lateDays - THRESHOLD_DAYS));
        return firstTier.add(extraTier).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getStrategyCode() {
        return CODE;
    }

    @Override
    public String getDisplayName() {
        return "Kademeli Artan Ceza (7+ Gun %50 Zamli)";
    }
}
