package io.github.dwchambers91.goals;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// what the client sends in for a POST
// no id field because the database picks the id not the client
// the annotations are bean validation rules and they match the angular form validators
// they only run when the controller puts @Valid on the parameter
// server validation is the real check since anyone can skip the angular form and hit the api directly
public record GoalRequest(
        // notblank also rejects "   " which plain required in angular lets through
        @NotBlank @Size(max = 50)
        String name,

        // Integer instead of int so a missing field comes in as null and notnull catches it
        // with int jackson would fill in 0 and the error would say min 18 which is confusing
        @NotNull @Min(18) @Max(99)
        Integer currentAge,

        // digits 13 and 2 matches the DECIMAL(15,2) column so too big a number is a 400 not a database 500
        @NotNull @DecimalMin("1") @Digits(integer = 13, fraction = 2)
        BigDecimal targetAmount,

        @NotNull @Min(18) @Max(100)
        Integer targetAge,

        @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2)
        BigDecimal currentSavings,

        @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2)
        BigDecimal monthlyContribution) {

    // cross field rule same as targetAgeAfterCurrentAge in the angular form
    // the name has to start with "is" so hibernate validator treats it like a getter and checks it
    // if i named it something like checkAges it would silently never run
    @AssertTrue(message = "targetAge must be greater than currentAge")
    public boolean isTargetAgeAfterCurrentAge() {
        if (currentAge == null || targetAge == null) {
            return true; // @NotNull already reports missing values
        }
        return targetAge > currentAge;
    }
}
