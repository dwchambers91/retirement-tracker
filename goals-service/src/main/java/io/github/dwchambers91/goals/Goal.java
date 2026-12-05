package io.github.dwchambers91.goals;

import java.math.BigDecimal;

// this is what the api sends back as json (a dto not the database entity)
// a record gives me the constructor equals hashCode toString and getters for free
// records are immutable so nobody can change a goal after its built
// bigdecimal for money because double has rounding errors (0.1 + 0.2 is not 0.3)
public record Goal(
        Long id,
        String name,
        int currentAge,
        BigDecimal targetAmount,
        int targetAge,
        BigDecimal currentSavings,
        BigDecimal monthlyContribution) {

}
