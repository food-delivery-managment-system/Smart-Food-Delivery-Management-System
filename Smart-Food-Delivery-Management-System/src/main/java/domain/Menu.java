package domain;

import java.util.List;

public class Menu {
    private String menuId;
    private List<MenuItem> items;

    public Menu(String menuId, List<MenuItem> items) {
        this.menuId = menuId;
        this.items = items;
    }

    public String getMenuId() { return menuId; }
    public List<MenuItem> getItems() { return items; }
    public void setItems(List<MenuItem> items) { this.items = items; }
}