package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the restaurant kitchen: ingredients, menu preparation, and pricing.
 * Composition relationship with Restaurant.
 */
public class Kitchen {
    private Inventory inventory;
    private List<Menu> preparedMenu;  // menus available to sell today

    public Kitchen() {
        this.inventory = new Inventory();
        this.preparedMenu = new ArrayList<>();
    }

    /**
     * Add ingredient to inventory (called during preparation phase).
     */
    public void addIngredient(Ingredient ingredient) {
        inventory.addIngredient(ingredient);
    }

    /**
     * Set the price for a menu item.
     */
    public void setMenuPrice(Menu menu, double price) {
        menu.setPrice(price);
    }

    /**
     * Attempt to cook a menu item for a customer.
     * @throws OutOfStockException if ingredients are insufficient
     */
    public void cookItem(Menu item) throws OutOfStockException {
        item.prepare(inventory);
    }

    /**
     * Check if a menu item can still be made with current stock.
     */
    public boolean canCook(Menu item) {
        for (java.util.Map.Entry<String, Double> entry : item.getIngredients().entrySet()) {
            if (!inventory.hasEnough(entry.getKey(), entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Discard all remaining ingredients at end of day.
     * @return value of wasted ingredients
     */
    public double discardLeftovers() {
        return inventory.discardAll();
    }

    public Inventory getInventory() { return inventory; }
    public List<Menu> getPreparedMenu() { return preparedMenu; }
    public void setPreparedMenu(List<Menu> menu) { this.preparedMenu = menu; }

    public void addToMenu(Menu item) { preparedMenu.add(item); }
    public void removeFromMenu(Menu item) { preparedMenu.remove(item); }
}
