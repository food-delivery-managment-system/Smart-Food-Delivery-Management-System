package domain.driver;
/** Electric vehicle drivers must have enough remaining range for the trip plus a safety reserve. */
public class ElectricVehicleDriver extends Driver {
    private final double remainingRangeKm;
    private final double safetyReserveKm;
    public ElectricVehicleDriver(String id, String name, double lat, double lon, double speed,
                                 double remainingRangeKm, double safetyReserveKm) {
        super(id, name, lat, lon, speed, DriverStatus.AVAILABLE);
        if (!Double.isFinite(remainingRangeKm) || remainingRangeKm < 0 ||
            !Double.isFinite(safetyReserveKm) || safetyReserveKm < 0) throw new IllegalArgumentException("Invalid range");
        this.remainingRangeKm = remainingRangeKm; this.safetyReserveKm = safetyReserveKm;
    }
    @Override public boolean canDeliver(double distanceKm, int itemCount) {
        return Double.isFinite(distanceKm) && distanceKm >= 0 && itemCount > 0 &&
               distanceKm + safetyReserveKm <= remainingRangeKm;
    }
    public double getRemainingRangeKm() { return remainingRangeKm; }
}
