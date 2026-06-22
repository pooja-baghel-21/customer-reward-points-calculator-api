package com.retailer.rewards.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Encapsulates the business rule for converting a transaction dollar amount
 * into reward points.
 *
 * <p>Rules:</p>
 * <ul>
 *     <li>2 points for every dollar spent over $100</li>
 *     <li>1 point for every dollar spent between $50 and $100</li>
 *     <li>No points for the portion of a purchase at or below $50</li>
 * </ul>
 *
 * <p>Example: a $120 purchase = (2 &times; $20) + (1 &times; $50) = 90 points.</p>
 */
public final class RewardPointsCalculator {

    private static final BigDecimal LOWER_THRESHOLD = BigDecimal.valueOf(50);
    private static final BigDecimal UPPER_THRESHOLD = BigDecimal.valueOf(100);
    private static final int LOWER_MULTIPLIER = 1;
    private static final int UPPER_MULTIPLIER = 2;

    private RewardPointsCalculator() {
        // utility class
    }

    /**
     * Calculates the reward points earned for a single transaction amount.
     *
     * <p>Fractional dollar amounts are rounded down to the nearest whole
     * dollar of "points-eligible" spend at each tier boundary, consistent
     * with awarding points only for whole dollars spent.</p>
     *
     * @param amount the transaction amount; must not be null or negative
     * @return the number of points earned, never negative
     */
    public static long calculate(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Transaction amount must not be null");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Transaction amount must not be negative");
        }

        long points = 0;

        if (amount.compareTo(UPPER_THRESHOLD) > 0) {
            BigDecimal amountOverUpper = amount.subtract(UPPER_THRESHOLD);
            points += amountOverUpper.setScale(0, RoundingMode.FLOOR).longValueExact() * UPPER_MULTIPLIER;
            // The entire $50-$100 band is fully covered by this transaction.
            BigDecimal lowerBand = UPPER_THRESHOLD.subtract(LOWER_THRESHOLD);
            points += lowerBand.longValueExact() * LOWER_MULTIPLIER;
        } else if (amount.compareTo(LOWER_THRESHOLD) > 0) {
            BigDecimal amountOverLower = amount.subtract(LOWER_THRESHOLD);
            points += amountOverLower.setScale(0, RoundingMode.FLOOR).longValueExact() * LOWER_MULTIPLIER;
        }

        return points;
    }
}
