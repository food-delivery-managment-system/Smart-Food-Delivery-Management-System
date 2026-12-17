package domain.driver;
/** Car drivers can carry larger orders up to a configured item limit. */
public class CarDriver extends Driver {
    private final double maxDistanceKm;
    private final int maxItems;
    public CarDriver(String id, String name, double lat, double lon, double speed, double maxDistanceKm, int maxItems) {
        super(id, name, lat, lon, speed, DriverStatus.AVAILABLE);
        if (!Double.isFinite(maxDistanceKm) || maxDistanceKm <= 0 || maxItems < 1) throw new IllegalArgumentException("Invalid car limits");
        this.maxDistanceKm = maxDistanceKm; this.maxItems = maxItems;
    }
    @Override public boolean canDeliver(double distanceKm, int itemCount) {
        return Double.isFinite(distanceKm) && distanceKm >= 0 && itemCount > 0 && distanceKm <= maxDistanceKm && itemCount <= maxItems;
    }
}
