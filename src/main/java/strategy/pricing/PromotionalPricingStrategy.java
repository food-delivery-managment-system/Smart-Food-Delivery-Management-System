package strategy.pricing;
public class PromotionalPricingStrategy extends NormalPricingStrategy {
    private final double discountRate;
    public PromotionalPricingStrategy(double discountRate) {
        if (!Double.isFinite(discountRate) || discountRate < 0 || discountRate > 1) throw new IllegalArgumentException("Discount rate must be between 0 and 1");
        this.discountRate = discountRate;
    }
    @Override public double calculate(double subtotal) { return valid(subtotal) * (1.0 - discountRate); }
    public double getDiscountRate() { return discountRate; }
}
