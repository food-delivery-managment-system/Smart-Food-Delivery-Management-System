package strategy.pricing;
public class PeakHourPricingStrategy extends NormalPricingStrategy {
    private final double multiplier;
    public PeakHourPricingStrategy(double multiplier) {
        if (!Double.isFinite(multiplier) || multiplier < 1.0) throw new IllegalArgumentException("Peak multiplier must be at least 1");
        this.multiplier = multiplier;
    }
    @Override public double calculate(double subtotal) { return valid(subtotal) * multiplier; }
}
