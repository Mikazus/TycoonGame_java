package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Supplier shop where players buy ingredients.
 * Prices are fixed and do not change over time.
 */
public class Supplier {
    private String name;
    private List<Ingredient> catalog;

    public Supplier(String name) {
        this.name = name;
        this.catalog = new ArrayList<>();
        initializeCatalog();
    }

    /**
     * Set up the fixed ingredient catalog with realistic prices.
     */
    private void initializeCatalog() {
        // Grains & Carbs
        catalog.add(new Ingredient("beras", 0, 12, "gr"));
        catalog.add(new Ingredient("mie", 0, 8, "gr"));
        catalog.add(new Ingredient("tepung", 0, 6, "gr"));
        catalog.add(new Ingredient("tepung ketan", 0, 10, "gr"));

        // Proteins
        catalog.add(new Ingredient("ayam", 0, 35, "gr"));
        catalog.add(new Ingredient("telur", 0, 2500, "butir"));
        catalog.add(new Ingredient("daging sapi", 0, 80, "gr"));

        // Vegetables & Fruits
        catalog.add(new Ingredient("sayuran", 0, 8, "gr"));
        catalog.add(new Ingredient("kentang", 0, 10, "gr"));
        catalog.add(new Ingredient("pisang", 0, 1500, "buah"));
        catalog.add(new Ingredient("jeruk", 0, 2000, "buah"));

        // Beverages & Dairy
        catalog.add(new Ingredient("kopi", 0, 50, "gr"));
        catalog.add(new Ingredient("susu", 0, 15, "ml"));
        catalog.add(new Ingredient("coklat", 0, 30, "gr"));

        // Condiments
        catalog.add(new Ingredient("gula", 0, 5, "gr"));
        catalog.add(new Ingredient("garam", 0, 3, "gr"));
        catalog.add(new Ingredient("kecap", 0, 8, "ml"));
        catalog.add(new Ingredient("bumbu", 0, 20, "gr"));
        catalog.add(new Ingredient("gula merah", 0, 12, "gr"));
        catalog.add(new Ingredient("kelapa", 0, 10, "gr"));
    }

    /**
     * Purchase an ingredient.
     * @param ingredientName name to buy
     * @param quantity how much to buy
     * @param player the player buying
     * @return the ingredient object added, or null if insufficient funds
     */
    public Ingredient purchase(String ingredientName, double quantity, Player player) {
        for (Ingredient template : catalog) {
            if (template.getName().equalsIgnoreCase(ingredientName)) {
                double cost = template.getPricePerUnit() * quantity;
                if (player.spendMoney(cost)) {
                    return new Ingredient(ingredientName, quantity, template.getPricePerUnit(), template.getUnit());
                }
                return null; // insufficient funds
            }
        }
        return null; // not found
    }

    public List<Ingredient> getCatalog() { return catalog; }
    public String getName() { return name; }

    /**
     * Get price per unit for a specific ingredient.
     */
    public double getPricePerUnit(String ingredientName) {
        for (Ingredient ing : catalog) {
            if (ing.getName().equalsIgnoreCase(ingredientName)) {
                return ing.getPricePerUnit();
            }
        }
        return -1;
    }
}
