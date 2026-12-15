package service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import domain.Menu;
import domain.MenuItem;

class MenuTest {

	@Test
	void testMenuCreationAndSetters() {
        // Arrange
        String menuId = "MENU-01";
        MenuItem initialItem = new MenuItem("I1", "Pizza", 12.0, true);
        List<MenuItem> items = Arrays.asList(initialItem);
        Menu menu = new Menu(menuId, items);

        // Act
        MenuItem newItem = new MenuItem("I2", "Burger", 10.0, true);
        List<MenuItem> updatedItems = Arrays.asList(newItem);
        menu.setItems(updatedItems);

        // Assert
        assertEquals(menuId, menu.getMenuId());
        assertEquals(1, menu.getItems().size());
        assertEquals("I2", menu.getItems().get(0).getItemId());
    }

}
