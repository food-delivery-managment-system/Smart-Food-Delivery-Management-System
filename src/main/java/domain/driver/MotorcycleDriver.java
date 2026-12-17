package domain.driver;
/** Motorcycle drivers handle medium-distance deliveries. */
public class MotorcycleDriver extends Driver {
    private final double maxDistanceKm;
    public MotorcycleDriver(String id, String name, double lat, double lon, double speed, double maxDistanceKm) {
        super(id, name, lat, lon, speed, DriverStatus.AVAILABLE);
        if (!Double.isFinite(maxDistanceKm) || maxDistanceKm <= 0) throw new IllegalArgumentException("Maximum distance must be positive");
        this.maxDistanceKm = maxDistanceKm;
    }
    @Override public boolean canDeliver(double distanceKm, int itemCount) {
        return Double.isFinite(distanceKm) && distanceKm >= 0 && itemCount > 0 && distanceKm <= maxDistanceKm;
    }
    public double getMaxDistanceKm() { return maxDistanceKm; }
}
