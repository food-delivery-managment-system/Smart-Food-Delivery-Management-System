package strategy.driver;
import domain.driver.Driver;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
/** Selects the eligible driver geographically closest to the restaurant coordinates. */
public class NearestDriverStrategy implements DriverSelectionStrategy {
    private final double restaurantLatitude;
    private final double restaurantLongitude;
    public NearestDriverStrategy(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90 ||
            !Double.isFinite(longitude) || longitude < -180 || longitude > 180) throw new IllegalArgumentException("Invalid restaurant coordinates");
        restaurantLatitude = latitude; restaurantLongitude = longitude;
    }
    @Override public domain.driver.Driver select(List<Driver> eligibleDrivers, double distance) {
        if (eligibleDrivers == null || eligibleDrivers.isEmpty()) return null;
        Optional<Driver> result = eligibleDrivers.stream().min(Comparator.comparingDouble(this::distanceToRestaurant));
        return result.orElse(null);
    }
    private double distanceToRestaurant(Driver d) {
        double lat = Math.toRadians(d.getLatitude() - restaurantLatitude);
        double lon = Math.toRadians(d.getLongitude() - restaurantLongitude);
        double a = Math.sin(lat/2)*Math.sin(lat/2) + Math.cos(Math.toRadians(restaurantLatitude))*Math.cos(Math.toRadians(d.getLatitude()))*Math.sin(lon/2)*Math.sin(lon/2);
        return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
}
