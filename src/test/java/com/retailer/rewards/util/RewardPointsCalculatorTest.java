package com.retailer.rewards.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link RewardPointsCalculator}.
 *
 * <p>Verifies the tiered points formula: 2 points per dollar over $100,
 * plus 1 point per dollar between $50 and $100, with careful attention to
 * boundary conditions.</p>
 */
class RewardPointsCalculatorTest {

    @Test
    void exampleFromSpec_120Dollars_yields90Points() {
        // 2x$20 (over $100) + 1x$50 (the $50-$100 band) = 40 + 50 = 90
        long points = RewardPointsCalculator.calculate(new BigDecimal("120.00"));
        assertThat(points).isEqualTo(90);
    }

    @ParameterizedTest(name = "${0} should yield {1} points")
    @CsvSource({
            "0.00, 0",
            "25.00, 0",
            "50.00, 0",      // exactly at lower threshold -> no points
            "50.01, 0",      // fractional cent above threshold floors to 0
            "51.00, 1",
            "75.50, 25",     // floor(25.50) = 25
            "99.99, 49",     // floor(49.99) = 49
            "100.00, 50",    // exactly at upper threshold -> full $50 band, no over-$100 points
            "100.01, 50",    // fractional cent over upper threshold floors to 0 extra
            "101.00, 52",    // 1x2 (over 100) + 50 (band) = 52
            "120.00, 90",    // spec example
            "150.00, 150",   // (50*2)+(50*1)
            "200.00, 250",   // (100*2)+(50*1)
            "1000.00, 1850"  // (900*2)+(50*1)
    })
    void calculate_variousAmounts_yieldsExpectedPoints(String amount, long expectedPoints) {
        long points = RewardPointsCalculator.calculate(new BigDecimal(amount));
        assertThat(points).isEqualTo(expectedPoints);
    }

    @Test
    void calculate_nullAmount_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> RewardPointsCalculator.calculate(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null");
    }

    @Test
    void calculate_negativeAmount_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> RewardPointsCalculator.calculate(new BigDecimal("-10.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void calculate_zeroAmount_yieldsZeroPoints() {
        long points = RewardPointsCalculator.calculate(BigDecimal.ZERO);
        assertThat(points).isZero();
    }
}
