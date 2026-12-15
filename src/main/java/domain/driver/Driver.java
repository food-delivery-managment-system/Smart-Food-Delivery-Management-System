package domain.driver;

/** Base type for delivery drivers. Distances are expressed in kilometres. */
public abstract class Driver {
    private final String id;
    private final String name;
    private final double latitude;
    private final double longitude;
    private final double averageSpeedKmh;
    private DriverStatus status;

    protected Driver(String id, String name, double latitude, double longitude,
                     double averageSpeedKmh, DriverStatus status) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Driver id is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Driver name is required");
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) throw new IllegalArgumentException("Invalid latitude");
        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) throw new IllegalArgumentException("Invalid longitude");
        if (!Double.isFinite(averageSpeedKmh) || averageSpeedKmh <= 0) throw new IllegalArgumentException("Speed must be positive");
        if (status == null) throw new IllegalArgumentException("Status is required");
        this.id = id; this.name = name; this.latitude = latitude; this.longitude = longitude;
        this.averageSpeedKmh = averageSpeedKmh; this.status = status;
    }
    public abstract boolean canDeliver(double distanceKm, int itemCount);
    public String getId() { return id; }
    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getAverageSpeedKmh() { return averageSpeedKmh; }
    public DriverStatus getStatus() { return status; }
    public void setStatus(DriverStatus status) {
        if (status == null) throw new IllegalArgumentException("Status is required");
        this.status = status;
    }
    public double estimatedMinutes(double distanceKm) {
        if (!Double.isFinite(distanceKm) || distanceKm < 0) throw new IllegalArgumentException("Distance cannot be negative");
        return distanceKm / averageSpeedKmh * 60.0;
    }
}
