package src;

/**
 * Coffee-based drink (e.g., Es Kopi, Americano, Kopi Susu).
 */
public class CoffeeBased extends Drink {
    private int espressoShots;

    public CoffeeBased(String name, double price, boolean isCold, int espressoShots) {
        super(name, price, "coffee", isCold);
        this.espressoShots = espressoShots;
    }

    public int getEspressoShots() { return espressoShots; }

    @Override
    public String getDescription() {
        return String.format("%s (%s, %d shot) - Rp %.0f",
            name, isCold ? "Dingin" : "Panas", espressoShots, price);
    }

    @Override
    public String toString() {
        return String.format("☕ [Coffee] %s - Rp %.0f", name, price);
    }
}
