package src;

/**
 * Represents food (makanan) menu items like Nasi Goreng, Ayam Bakar, etc.
 * Extends abstract Menu class.
 */
public class Food extends Menu {
    private String cookingMethod; // e.g., "goreng", "bakar", "rebus"

    public Food(String name, double price, String cookingMethod) {
        super(name, price);
        this.cookingMethod = cookingMethod;
    }

    @Override
    public String getCategory() {
        return "Makanan";
    }

    @Override
    public String getDescription() {
        return String.format("%s (%s) - Rp %.0f", name, cookingMethod, price);
    }

    public String getCookingMethod() { return cookingMethod; }

    @Override
    public double sell() {
        // Polymorphism: Food sell logs cooking method
        return price;
    }

    @Override
    public String toString() {
        return String.format("🍽️ [Makanan] %s (%s) - Rp %.0f", name, cookingMethod, price);
    }
}
