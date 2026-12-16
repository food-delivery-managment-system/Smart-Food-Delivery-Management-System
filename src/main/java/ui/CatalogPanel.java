package ui;

import domain.MenuItem;
import domain.Restaurant;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;

/** Read-only restaurant and available-menu view backed by RestaurantService. */
final class CatalogPanel extends JPanel {
    private final AppContext app;
    private final DefaultListModel<Restaurant> restaurantModel = new DefaultListModel<>();
    private final DefaultTableModel menuModel = new DefaultTableModel(
            new Object[]{"Item", "Price", "Availability"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable menuTable = new JTable(menuModel);

    CatalogPanel(AppContext app) {
        this.app = app;
        setLayout(new BorderLayout(16, 0));
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 26, 26, 26));

        JLabel title = new JLabel("Restaurants and available menu items");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 21f));
        title.setForeground(UiStyle.DARK);
        DefaultListModel<Restaurant> initial = restaurantModel;
        app.restaurants().forEach(initial::addElement);
        JList<Restaurant> restaurants = new JList<>(restaurantModel);
        restaurants.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        restaurants.setFixedCellHeight(48);
        restaurants.setCellRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel(value.getName());
            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            label.setBackground(selected ? new java.awt.Color(250, 232, 218) : UiStyle.WHITE);
            label.setForeground(UiStyle.DARK);
            return label;
        });
        restaurants.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) showMenu(restaurants.getSelectedValue());
        });

        menuTable.setRowHeight(34);
        menuTable.setFillsViewportHeight(true);
        menuTable.getTableHeader().setReorderingAllowed(false);
        JPanel left = section("Open restaurants", new JScrollPane(restaurants));
        JPanel right = section("Menu", new JScrollPane(menuTable));
        JPanel content = new JPanel(new java.awt.GridLayout(1, 2, 16, 0));
        content.setOpaque(false);
        content.add(left);
        content.add(right);
        add(title, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        if (!restaurantModel.isEmpty()) restaurants.setSelectedIndex(0);
    }

    private JPanel section(String title, JScrollPane content) {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setForeground(UiStyle.MUTED);
        section.add(label, BorderLayout.NORTH);
        content.getViewport().setBackground(UiStyle.WHITE);
        content.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
        section.add(content, BorderLayout.CENTER);
        return section;
    }

    private void showMenu(Restaurant restaurant) {
        menuModel.setRowCount(0);
        if (restaurant == null) return;
        for (MenuItem item : app.restaurantService().getRestaurantMenu(restaurant.getRestaurantId())) {
            menuModel.addRow(new Object[]{item.getName(), String.format("%.2f", item.getPrice()), "Available"});
        }
    }
}
