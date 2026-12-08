package io.github.dwchambers91.projections;

import java.math.BigDecimal;

// result of the math same 4 fields as the Projection interface in angular
// all money is rounded to cents
// required and extra are null when theres no time left since you cant spread money over 0 months
// null matches number | null on the angular side
public record Projection(
        BigDecimal projectedBalance,
        boolean onTrack,
        BigDecimal requiredMonthlyContribution,
        BigDecimal extraMonthlyNeeded) {
}