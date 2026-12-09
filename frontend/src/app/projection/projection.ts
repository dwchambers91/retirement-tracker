// shape of what the projections service sends back
// java BigDecimal comes over as plain json numbers
// required and extra are null when theres no time left
export interface Projection {
  projectedBalance: number;
  onTrack: boolean;
  requiredMonthlyContribution: number | null;
  extraMonthlyNeeded: number | null;
}

// only used for the disclaimer text now
// has to match DEFAULT_ANNUAL_RETURN in the java ProjectionCalculator
export const DEFAULT_ANNUAL_RETURN = 0.05;
