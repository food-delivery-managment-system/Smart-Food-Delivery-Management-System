package service;
import strategy.pricing.PricingStrategy;
/** Combines food pricing, distance-based delivery cost and the final amount. */
public class PricingService {
    private final double baseDeliveryFee;
    private final double feePerKm;
    public PricingService(double baseDeliveryFee, double feePerKm) {
        if (!Double.isFinite(baseDeliveryFee) || baseDeliveryFee < 0 ||
            !Double.isFinite(feePerKm) || feePerKm < 0) throw new IllegalArgumentException("Fees must be non-negative");
        this.baseDeliveryFee = baseDeliveryFee; this.feePerKm = feePerKm;
    }
    public double calculateDeliveryFee(double distanceKm) {
        if (!Double.isFinite(distanceKm) || distanceKm < 0) throw new IllegalArgumentException("Distance must be non-negative");
        return baseDeliveryFee + distanceKm * feePerKm;
    }
    public double calculateFinalTotal(double foodSubtotal, double distanceKm, PricingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Pricing strategy is required");
        double pricedFood = strategy.calculate(foodSubtotal);
        return roundMoney(pricedFood + calculateDeliveryFee(distanceKm));
    }
    public static double roundMoney(double amount) { return Math.round((amount + 1e-9) * 100.0) / 100.0; }
}
