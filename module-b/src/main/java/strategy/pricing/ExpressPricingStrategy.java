package strategy.pricing;
public class ExpressPricingStrategy extends NormalPricingStrategy {
    private final double expressFee;
    public ExpressPricingStrategy(double expressFee) {
        if (!Double.isFinite(expressFee) || expressFee < 0) throw new IllegalArgumentException("Express fee must be non-negative");
        this.expressFee = expressFee;
    }
    @Override public double calculate(double subtotal) { return valid(subtotal) + expressFee; }
}
