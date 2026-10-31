package strategy.driver;
import domain.driver.Driver;
import java.util.Comparator;
import java.util.List;
/** Selects the eligible driver with the shortest estimated travel time. */
public class FastestDriverStrategy implements DriverSelectionStrategy {
    @Override public Driver select(List<Driver> eligibleDrivers, double deliveryDistanceKm) {
        if (eligibleDrivers == null || eligibleDrivers.isEmpty()) return null;
        return eligibleDrivers.stream().min(Comparator.comparingDouble(d -> d.estimatedMinutes(deliveryDistanceKm))).orElse(null);
    }
}
