package src;

/**
 * Represents a single ingredient used in cooking menu items.
 * Encapsulates name, quantity on hand, and unit price.
 */
public class Ingredient {
    private String name;
    private double quantity;   // current stock amount
    private double pricePerUnit;
    private String unit;       // e.g., "gr", "butir", "ml", "buah"

    public Ingredient(String name, double quantity, double pricePerUnit, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.unit = unit;
    }

    // Copy constructor for purchase actions
    public Ingredient(Ingredient other) {
        this.name = other.name;
        this.quantity = other.quantity;
        this.pricePerUnit = other.pricePerUnit;
        this.unit = other.unit;
    }

    public String getName() { return name; }
    public double getQuantity() { return quantity; }
    public double getPricePerUnit() { return pricePerUnit; }
    public String getUnit() { return unit; }

    public void setQuantity(double quantity) { this.quantity = Math.max(0, quantity); }

    /**
     * Reduce stock by given amount.
     * @param amount to consume
     * @throws OutOfStockException if insufficient stock
     */
    public void consume(double amount, String menuName) throws OutOfStockException {
        if (amount > quantity) {
            throw new OutOfStockException(menuName, name, amount, quantity);
        }
        quantity -= amount;
    }

    /**
     * Add stock (after purchase).
     */
    public void restock(double amount) {
        this.quantity += amount;
    }

    public double getTotalValue() {
        return quantity * pricePerUnit;
    }

    @Override
    public String toString() {
        return String.format("%s: %.1f %s (Rp %.0f/unit)", name, quantity, unit, pricePerUnit);
    }
}
