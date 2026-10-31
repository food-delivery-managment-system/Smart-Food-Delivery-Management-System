package domain.driver;
/** Bicycle drivers are limited to short trips and small orders. */
public class BicycleDriver extends Driver {
    private final double maxDistanceKm;
    private final int maxItems;
    public BicycleDriver(String id, String name, double lat, double lon, double speed, double maxDistanceKm, int maxItems) {
        super(id, name, lat, lon, speed, DriverStatus.AVAILABLE);
        if (!Double.isFinite(maxDistanceKm) || maxDistanceKm <= 0 || maxItems < 1) throw new IllegalArgumentException("Invalid bicycle limits");
        this.maxDistanceKm = maxDistanceKm; this.maxItems = maxItems;
    }
    @Override public boolean canDeliver(double distanceKm, int itemCount) {
        return validRequest(distanceKm, itemCount) && distanceKm <= maxDistanceKm && itemCount <= maxItems;
    }
    private boolean validRequest(double d, int n) { return Double.isFinite(d) && d >= 0 && n > 0; }
    public double getMaxDistanceKm() { return maxDistanceKm; }
}
