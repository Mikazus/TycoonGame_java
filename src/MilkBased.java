package src;

/**
 * Milk-based drink (e.g., Susu Coklat, Milkshake, Teh Susu).
 */
public class MilkBased extends Drink {
    private String flavor; // "chocolate", "vanilla", "original"

    public MilkBased(String name, double price, boolean isCold, String flavor) {
        super(name, price, "milk", isCold);
        this.flavor = flavor;
    }

    public String getFlavor() { return flavor; }

    @Override
    public String getDescription() {
        return String.format("%s (%s, %s) - Rp %.0f",
            name, flavor, isCold ? "Dingin" : "Panas", price);
    }

    @Override
    public String toString() {
        return String.format("🥛 [Milk] %s - Rp %.0f", name, price);
    }
}
