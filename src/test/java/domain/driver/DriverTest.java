
package domain.driver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DriverTest {

    private static class TestDriver extends Driver {

        TestDriver(String id, String name, double latitude,
                   double longitude, double speed, DriverStatus status) {
            super(id, name, latitude, longitude, speed, status);
        }

        @Override
        public boolean canDeliver(double distanceKm, int itemCount) {
            return true;
        }
    }

    @Test
    void testConstructorWithValidValues() {
        Driver driver = new TestDriver(
            "D1", "Ahmad", 32.22, 35.26, 40,
            DriverStatus.AVAILABLE
        );

        assertEquals("D1", driver.getId());
        assertEquals("Ahmad", driver.getName());
        assertEquals(32.22, driver.getLatitude());
        assertEquals(35.26, driver.getLongitude());
        assertEquals(40, driver.getAverageSpeedKmh());
        assertEquals(DriverStatus.AVAILABLE, driver.getStatus());
    }

    @Test
    void testConstructorWithNullId() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver(null, "Ahmad", 32, 35, 40,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithBlankId() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver(" ", "Ahmad", 32, 35, 40,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithNullName() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver("D1", null, 32, 35, 40,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithBlankName() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver("D1", " ", 32, 35, 40,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithInvalidLatitude() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver("D1", "Ahmad", 91, 35, 40,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithInvalidLongitude() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver("D1", "Ahmad", 32, 181, 40,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithInvalidSpeed() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver("D1", "Ahmad", 32, 35, 0,
                DriverStatus.AVAILABLE)
        );
    }

    @Test
    void testConstructorWithNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
            new TestDriver("D1", "Ahmad", 32, 35, 40, null)
        );
    }

    @Test
    void testSetStatusWithValidValue() {
        Driver driver = new TestDriver(
            "D1", "Ahmad", 32, 35, 40,
            DriverStatus.AVAILABLE
        );

        driver.setStatus(DriverStatus.BUSY);

        assertEquals(DriverStatus.BUSY, driver.getStatus());
    }

    @Test
    void testSetStatusWithNull() {
        Driver driver = new TestDriver(
            "D1", "Ahmad", 32, 35, 40,
            DriverStatus.AVAILABLE
        );

        assertThrows(IllegalArgumentException.class, () ->
            driver.setStatus(null)
        );
    }

    @Test
    void testEstimatedMinutes() {
        Driver driver = new TestDriver(
            "D1", "Ahmad", 32, 35, 40,
            DriverStatus.AVAILABLE
        );

        assertEquals(30.0, driver.estimatedMinutes(20));
    }

    @Test
    void testEstimatedMinutesWithZeroDistance() {
        Driver driver = new TestDriver(
            "D1", "Ahmad", 32, 35, 40,
            DriverStatus.AVAILABLE
        );

        assertEquals(0.0, driver.estimatedMinutes(0));
    }

    @Test
    void testEstimatedMinutesWithNegativeDistance() {
        Driver driver = new TestDriver(
            "D1", "Ahmad", 32, 35, 40,
            DriverStatus.AVAILABLE
        );

        assertThrows(IllegalArgumentException.class, () ->
            driver.estimatedMinutes(-5)
        );
    }
}
