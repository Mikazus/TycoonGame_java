package src;

/**
 * Custom exception thrown when a menu item cannot be prepared
 * due to insufficient ingredient stock.
 */
public class OutOfStockException extends Exception {
    private final String itemName;
    private final String ingredientName;
    private final double required;
    private final double available;

    public OutOfStockException(String itemName, String ingredientName, double required, double available) {
        super(String.format(
            "Stok habis! Menu '%s' membutuhkan %.1f unit '%s', tapi hanya tersedia %.1f unit.",
            itemName, required, ingredientName, available
        ));
        this.itemName = itemName;
        this.ingredientName = ingredientName;
        this.required = required;
        this.available = available;
    }

    public String getItemName() { return itemName; }
    public String getIngredientName() { return ingredientName; }
    public double getRequired() { return required; }
    public double getAvailable() { return available; }
}
