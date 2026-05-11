package src;

import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

/**
 * Manages the restaurant's ingredient inventory.
 * Acts as a central repository for all ingredient stocks.
 */
public class Inventory {
    private Map<String, Ingredient> ingredients;

    public Inventory() {
        this.ingredients = new HashMap<>();
    }

    /**
     * Add a new ingredient type or restock existing one.
     */
    public void addIngredient(Ingredient ingredient) {
        String key = ingredient.getName().toLowerCase();
        if (ingredients.containsKey(key)) {
            ingredients.get(key).restock(ingredient.getQuantity());
        } else {
            ingredients.put(key, new Ingredient(ingredient));
        }
    }

    /**
     * Check if sufficient stock exists for a given ingredient.
     */
    public boolean hasEnough(String ingredientName, double amount) {
        Ingredient ing = ingredients.get(ingredientName.toLowerCase());
        return ing != null && ing.getQuantity() >= amount;
    }

    /**
     * Consume ingredients for a menu item.
     * @throws OutOfStockException if any ingredient is insufficient
     */
    public void consume(String ingredientName, double amount, String menuName) throws OutOfStockException {
        Ingredient ing = ingredients.get(ingredientName.toLowerCase());
        if (ing == null) {
            throw new OutOfStockException(menuName, ingredientName, amount, 0);
        }
        ing.consume(amount, menuName);
    }

    /**
     * Get an ingredient by name (for display).
     */
    public Ingredient getIngredient(String name) {
        return ingredients.get(name.toLowerCase());
    }

    /**
     * Discard all remaining ingredients at end of day (waste cost).
     * @return total value of wasted ingredients
     */
    public double discardAll() {
        double totalWaste = 0;
        for (Ingredient ing : ingredients.values()) {
            totalWaste += ing.getTotalValue();
            ing.setQuantity(0);
        }
        return totalWaste;
    }

    /**
     * Remove some random amount from ingredients (rat attack).
     * @param percentage fraction of each ingredient to remove (0.0 - 1.0)
     * @return total value lost
     */
    public double ratAttack(double percentage) {
        double totalLost = 0;
        for (Ingredient ing : ingredients.values()) {
            double eaten = ing.getQuantity() * percentage;
            totalLost += eaten * ing.getPricePerUnit();
            ing.setQuantity(ing.getQuantity() - eaten);
        }
        return totalLost;
    }

    public Collection<Ingredient> getAllIngredients() {
        return ingredients.values();
    }

    public Map<String, Ingredient> getIngredientMap() {
        return ingredients;
    }

    public int size() {
        return ingredients.size();
    }
}
