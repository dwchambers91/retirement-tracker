package io.github.dwchambers91.projections;

import java.math.BigDecimal;

// the goal numbers the math needs no id or name since this service doesnt store anything
// same field order as the Goal record in goals-service
public record ProjectionRequest(
        int currentAge,
        BigDecimal targetAmount,
        int targetAge,
        BigDecimal currentSavings,
        BigDecimal monthlyContribution) {
}