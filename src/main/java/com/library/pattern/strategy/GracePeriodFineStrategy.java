package com.library.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Hosgoru sureli ceza: ilk 2 gun cezasizdir, 3. gunden itibaren her gun icin standart ceza uygulanir.
 */
public class GracePeriodFineStrategy implements FineCalculationStrategy {

    public static final String CODE = "GRACE_PERIOD";
    private static final int GRACE_DAYS = 2;

    @Override
    public BigDecimal calculateFine(int lateDays, BigDecimal dailyRate) {
        if (lateDays <= GRACE_DAYS || dailyRate == null || dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return dailyRate.multiply(BigDecimal.valueOf(lateDays - GRACE_DAYS)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getStrategyCode() {
        return CODE;
    }

    @Override
    public String getDisplayName() {
        return "Hosgoru Sureli Ceza (Ilk 2 Gun Cezasiz)";
    }
}
