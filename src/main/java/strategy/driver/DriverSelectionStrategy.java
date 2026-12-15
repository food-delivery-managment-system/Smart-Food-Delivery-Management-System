package strategy.driver;
import domain.driver.Driver;
import java.util.List;
public interface DriverSelectionStrategy {
    Driver select(List<Driver> eligibleDrivers, double deliveryDistanceKm);
}
