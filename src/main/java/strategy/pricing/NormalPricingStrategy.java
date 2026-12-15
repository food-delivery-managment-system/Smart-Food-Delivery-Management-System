package strategy.pricing;
public class NormalPricingStrategy implements PricingStrategy {
    @Override public double calculate(double subtotal) { return valid(subtotal); }
    protected double valid(double amount) {
        if (!Double.isFinite(amount) || amount < 0) throw new IllegalArgumentException("Amount must be finite and non-negative");
        return amount;
    }
}
