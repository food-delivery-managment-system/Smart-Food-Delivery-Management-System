package strategy.pricing;
/** Strategy for calculating a food subtotal after pricing rules. */
public interface PricingStrategy {
    double calculate(double subtotal);
}
