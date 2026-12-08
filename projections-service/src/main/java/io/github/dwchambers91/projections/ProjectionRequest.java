package io.github.dwchambers91.projections;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// the goal numbers the math needs no id or name since this service doesnt store anything
// same field order and rules as GoalRequest in goals-service except the age rule (see below)
// Integer not int so a missing field is null and NotNull catches it instead of jackson using 0
public record ProjectionRequest(
        @NotNull @Min(18) @Max(99)
        Integer currentAge,

        @NotNull @DecimalMin("1") @Digits(integer = 13, fraction = 2)
        BigDecimal targetAmount,

        @NotNull @Min(18) @Max(100)
        Integer targetAge,

        @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2)
        BigDecimal currentSavings,

        @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2)
        BigDecimal monthlyContribution) {

    // this service has its own contract
    // equal ages are allowed since the calculator handles no time left on purpose
    // only a target age before current age is nonsense
    // name starts with "is" so hibernate validator treats it like a getter and runs it
    @AssertTrue(message = "targetAge must not be before currentAge")
    public boolean isTargetAgeNotBeforeCurrentAge() {
        if (currentAge == null || targetAge == null) {
            return true; // NotNull already reports missing values
        }
        return targetAge >= currentAge;
    }
}