package io.github.dwchambers91.goals;

import java.math.BigDecimal;

public record Goal(
        Long id,
        String name,
        int currentAge,
        BigDecimal targetAmount,
        int targetAge,
        BigDecimal currentSavings,
        BigDecimal monthlyContribution) {

    public Goal withId(Long newId) {
        return new Goal(newId, name, currentAge, targetAmount, targetAge, currentSavings, monthlyContribution);
    }
}