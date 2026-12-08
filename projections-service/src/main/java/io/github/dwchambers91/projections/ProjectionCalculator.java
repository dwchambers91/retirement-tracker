package io.github.dwchambers91.projections;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

// java version of projectGoal from projection.ts same formulas
// monthly compounding whole years only since ages are whole numbers
// Service so spring can inject it into the controller in 11.2
@Service
public class ProjectionCalculator {

    // 5% a year same default as DEFAULT_ANNUAL_RETURN in angular
    // string constructor because new BigDecimal(0.05) would carry the double's tiny error
    public static final BigDecimal DEFAULT_ANNUAL_RETURN = new BigDecimal("0.05");

    // 34 significant digits for the middle steps
    // without a MathContext divide throws on repeating decimals like 10000 / 12
    private static final MathContext PRECISION = MathContext.DECIMAL128;

    private static final BigDecimal TWELVE = BigDecimal.valueOf(12);

    // version with the default 5% rate
    public Projection project(ProjectionRequest request) {
        return project(request, DEFAULT_ANNUAL_RETURN);
    }

    public Projection project(ProjectionRequest request, BigDecimal annualReturnRate) {
        int months = (request.targetAge() - request.currentAge()) * 12;

        // no time left so the balance is just todays savings
        // cant spread a shortfall over 0 months so required and extra are null
        if (months <= 0) {
            BigDecimal balance = toCents(request.currentSavings());
            return new Projection(balance, meetsTarget(balance, request), null, null);
        }

        BigDecimal monthlyRate = annualReturnRate.divide(TWELVE, PRECISION);
        // signum is -1 0 or 1 so 0 means no return
        // that needs its own path because the contribution formula divides by the rate
        boolean noReturn = monthlyRate.signum() == 0;

        // how much 1 dollar saved today grows to (1 + r)^months
        BigDecimal savingsGrowth = noReturn
                ? BigDecimal.ONE
                : BigDecimal.ONE.add(monthlyRate).pow(months, PRECISION);

        // how much 1 dollar a month grows to future value of an annuity ((1 + r)^months - 1) / r
        // with no return its just the number of months
        BigDecimal contributionGrowth = noReturn
                ? BigDecimal.valueOf(months)
                : savingsGrowth.subtract(BigDecimal.ONE).divide(monthlyRate, PRECISION);

        BigDecimal grownSavings = request.currentSavings().multiply(savingsGrowth, PRECISION);
        BigDecimal projected = grownSavings.add(
                request.monthlyContribution().multiply(contributionGrowth, PRECISION));

        // whats still missing after savings grow then split it over the months
        // max(ZERO) clamps it so it never suggests a negative contribution same as Math.max(0, ...)
        BigDecimal shortfall = request.targetAmount().subtract(grownSavings);
        BigDecimal required = shortfall.divide(contributionGrowth, PRECISION).max(BigDecimal.ZERO);
        BigDecimal extra = required.subtract(request.monthlyContribution()).max(BigDecimal.ZERO);

        // round only at the very end so rounding errors dont pile up across steps
        BigDecimal balance = toCents(projected);
        return new Projection(balance, meetsTarget(balance, request), toCents(required), toCents(extra));
    }

    // on track uses the rounded balance so the status always agrees with the number the user sees
    // compareTo not equals so 16000 and 16000.00 count as the same
    private static boolean meetsTarget(BigDecimal balance, ProjectionRequest request) {
        return balance.compareTo(request.targetAmount()) >= 0;
    }

    // 2 decimal places with bankers rounding (HALF_EVEN) the usual choice in finance
    private static BigDecimal toCents(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_EVEN);
    }
}