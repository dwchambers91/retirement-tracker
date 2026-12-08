package io.github.dwchambers91.projections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

// same 7 hand checked cases as projection.spec.ts in angular so both versions have to agree
// plain junit no spring needed since the calculator has no dependencies
// a Service class is still just a normal java object i can new up
class ProjectionCalculatorTest {

    private final ProjectionCalculator calculator = new ProjectionCalculator();

    private static final BigDecimal NO_RETURN = BigDecimal.ZERO;

    // defaults match the angular test helper age 60 to 61 so its exactly 12 months
    private static ProjectionRequest request(String targetAmount, String currentSavings, String monthlyContribution) {
        return request(60, 61, targetAmount, currentSavings, monthlyContribution);
    }

    // overload for the case where i need different ages
    private static ProjectionRequest request(int currentAge, int targetAge,
                                             String targetAmount, String currentSavings, String monthlyContribution) {
        return new ProjectionRequest(currentAge, new BigDecimal(targetAmount), targetAge,
                new BigDecimal(currentSavings), new BigDecimal(monthlyContribution));
    }

    // Nested groups tests like describe blocks in vitest
    // DisplayName is the readable name in the test report like the it strings
    @Nested
    @DisplayName("with no investment return")
    class NoReturn {

        // 10000 + 500 x 12 = 16000
        @Test
        @DisplayName("adds savings and contributions")
        void addsSavingsAndContributions() {
            Projection result = calculator.project(request("16000", "10000", "500"), NO_RETURN);

            assertThat(result.projectedBalance()).isEqualByComparingTo("16000.00");
        }

        @Test
        @DisplayName("is on track when the projection exactly meets the target")
        void onTrackWhenExactlyMeetsTarget() {
            assertThat(calculator.project(request("16000", "10000", "500"), NO_RETURN).onTrack()).isTrue();
        }

        // need 20000 - 10000 = 10000 over 12 months = 833.33 a month thats 333.33 more than the 500
        // exact cents instead of toBeCloseTo since BigDecimal doesnt have floating point drift
        @Test
        @DisplayName("is behind and shows the extra needed when short of the target")
        void behindShowsExtraNeeded() {
            Projection result = calculator.project(request("20000", "10000", "500"), NO_RETURN);

            assertThat(result.onTrack()).isFalse();
            assertThat(result.requiredMonthlyContribution()).isEqualByComparingTo("833.33");
            assertThat(result.extraMonthlyNeeded()).isEqualByComparingTo("333.33");
        }
    }

    @Nested
    @DisplayName("with an investment return")
    class WithReturn {

        // 12% a year is 1% a month so 1000 x 1.01^12 = 1126.83
        @Test
        @DisplayName("grows existing savings with monthly compounding")
        void growsSavings() {
            Projection result = calculator.project(request("16000", "1000", "0"), new BigDecimal("0.12"));

            assertThat(result.projectedBalance()).isEqualByComparingTo("1126.83");
        }

        // 100 a month for 12 months at 1% a month = 100 x (1.01^12 - 1) / 0.01 = 1268.25
        @Test
        @DisplayName("grows monthly contributions with monthly compounding")
        void growsContributions() {
            Projection result = calculator.project(request("16000", "0", "100"), new BigDecimal("0.12"));

            assertThat(result.projectedBalance()).isEqualByComparingTo("1268.25");
        }

        // savings already beat the target so the required amount is clamped to 0 not negative
        @Test
        @DisplayName("needs no extra contribution when savings alone exceed the target")
        void noExtraWhenSavingsExceedTarget() {
            Projection result = calculator.project(request("20000", "50000", "500"), new BigDecimal("0.05"));

            assertThat(result.onTrack()).isTrue();
            assertThat(result.requiredMonthlyContribution()).isEqualByComparingTo("0");
            assertThat(result.extraMonthlyNeeded()).isEqualByComparingTo("0");
        }
    }

    @Nested
    @DisplayName("with no time left")
    class NoTimeLeft {

        // current age equals target age so 0 months
        // balance is just current savings and theres nothing to divide the shortfall over
        @Test
        @DisplayName("projects current savings and cannot suggest a monthly amount")
        void projectsCurrentSavingsOnly() {
            Projection result = calculator.project(request(61, 61, "16000", "10000", "500"), new BigDecimal("0.05"));

            assertThat(result.projectedBalance()).isEqualByComparingTo("10000.00");
            assertThat(result.onTrack()).isFalse();
            assertThat(result.requiredMonthlyContribution()).isNull();
            assertThat(result.extraMonthlyNeeded()).isNull();
        }
    }
}