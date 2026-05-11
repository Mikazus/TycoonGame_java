package src;

import java.util.HashMap;
import java.util.Map;

/**
 * Abstract base class for all menu items.
 * Implements Sellable interface and enforces common menu properties.
 * Uses Template Method pattern for ingredient consumption.
 */
public abstract class Menu implements Sellable {
    protected String name;
    protected double price;       // selling price set by player
    protected Map<String, Double> ingredients; // ingredient name -> quantity needed

    public Menu(String name, double price) {
        this.name = name;
        this.price = price;
        this.ingredients = new HashMap<>();
    }

    /**
     * Add an ingredient requirement for this menu item.
     */
    public void addIngredient(String ingredientName, double quantity) {
        ingredients.put(ingredientName.toLowerCase(), quantity);
    }

    /**
     * Attempt to prepare this menu item by consuming from inventory.
     * @param inventory the shared ingredient inventory
     * @throws OutOfStockException if any ingredient is missing
     */
    public void prepare(Inventory inventory) throws OutOfStockException {
        // Validate first (all or nothing)
        for (Map.Entry<String, Double> entry : ingredients.entrySet()) {
            if (!inventory.hasEnough(entry.getKey(), entry.getValue())) {
                Ingredient ing = inventory.getIngredient(entry.getKey());
                double available = (ing != null) ? ing.getQuantity() : 0;
                throw new OutOfStockException(name, entry.getKey(), entry.getValue(), available);
            }
        }
        // Now consume
        for (Map.Entry<String, Double> entry : ingredients.entrySet()) {
            inventory.consume(entry.getKey(), entry.getValue(), name);
        }
    }

    /**
     * Calculate the total cost of ingredients for this menu.
     */
    @Override
    public double getCost() {
        // Approximate cost based on ingredient map (actual cost from inventory)
        return 0; // overridden with actual inventory reference if needed
    }

    /**
     * Calculate cost using live inventory prices.
     */
    public double getCostFromInventory(Inventory inventory) {
        double total = 0;
        for (Map.Entry<String, Double> entry : ingredients.entrySet()) {
            Ingredient ing = inventory.getIngredient(entry.getKey());
            if (ing != null) {
                total += ing.getPricePerUnit() * entry.getValue();
            }
        }
        return total;
    }

    @Override
    public double sell() {
        return price;
    }

    @Override
    public double getPrice() { return price; }

    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Harga tidak boleh negatif!");
        this.price = price;
    }

    public String getName() { return name; }
    public Map<String, Double> getIngredients() { return ingredients; }

    /**
     * Get the category/type of this menu item.
     * Must be overridden by each subclass.
     */
    public abstract String getCategory();

    /**
     * Get a formatted description for display.
     */
    public abstract String getDescription();

    @Override
    public String toString() {
        return String.format("[%s] %s - Rp %.0f", getCategory(), name, price);
    }
}
