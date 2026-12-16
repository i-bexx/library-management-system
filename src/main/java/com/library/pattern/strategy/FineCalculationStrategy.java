package com.library.pattern.strategy;

import java.math.BigDecimal;

/**
 * STRATEGY DESIGN PATTERN (Ek Desen 1):
 * Gecikme cezasi hesaplama politikasini calisma zamaninda degistirebilmeyi saglar.
 */
public interface FineCalculationStrategy {

    BigDecimal calculateFine(int lateDays, BigDecimal dailyRate);

    String getStrategyCode();

    String getDisplayName();
}
