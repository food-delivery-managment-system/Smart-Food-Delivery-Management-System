package domain.driver;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DriverTypeTest {
 @Test void bicycleRejectsLongDistanceAndLargeOrder() {
  BicycleDriver d = new BicycleDriver("b1","B",0,0,15,5,3);
  assertTrue(d.canDeliver(4,2)); assertFalse(d.canDeliver(6,2)); assertFalse(d.canDeliver(4,4));
 }
 @Test void motorcycleEnforcesDistance() {
  MotorcycleDriver d = new MotorcycleDriver("m1","M",0,0,35,20);
  assertTrue(d.canDeliver(18,5)); assertFalse(d.canDeliver(21,1));
 }
 @Test void carSupportsLargeOrdersWithinRange() {
  CarDriver d = new CarDriver("c1","C",0,0,45,50,20);
  assertTrue(d.canDeliver(40,15)); assertFalse(d.canDeliver(40,21));
 }
 @Test void electricVehicleKeepsReserve() {
  ElectricVehicleDriver d = new ElectricVehicleDriver("e1","E",0,0,40,20,3);
  assertTrue(d.canDeliver(17,2)); assertFalse(d.canDeliver(18,2));
 }
 @Test void rejectsInvalidConstructorValues() {
  assertThrows(IllegalArgumentException.class, () -> new MotorcycleDriver("m","M",0,0,20,-1));
  assertThrows(IllegalArgumentException.class, () -> new CarDriver("c","C",0,0,20,10,0));
 }
}
