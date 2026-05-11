package src;

/**
 * Fruit-based drink (e.g., Jus Jeruk, Es Buah, Jus Alpukat).
 */
public class FruitBased extends Drink {
    private String fruitType;

    public FruitBased(String name, double price, boolean isCold, String fruitType) {
        super(name, price, "fruit", isCold);
        this.fruitType = fruitType;
    }

    public String getFruitType() { return fruitType; }

    @Override
    public String getDescription() {
        return String.format("%s (Buah: %s, %s) - Rp %.0f",
            name, fruitType, isCold ? "Dingin" : "Panas", price);
    }

    @Override
    public String toString() {
        return String.format("🍹 [Fruit] %s - Rp %.0f", name, price);
    }
}
