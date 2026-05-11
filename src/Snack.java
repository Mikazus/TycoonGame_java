package src;

/**
 * Snack (camilan) menu items like Kentang Goreng, Pisang Goreng, Kelepon.
 */
public class Snack extends Menu {
    private String snackType; // "goreng", "kukus", "panggang"
    private boolean isSweet;

    public Snack(String name, double price, String snackType, boolean isSweet) {
        super(name, price);
        this.snackType = snackType;
        this.isSweet = isSweet;
    }

    public String getSnackType() { return snackType; }
    public boolean isSweet() { return isSweet; }

    @Override
    public String getCategory() {
        return "Camilan";
    }

    @Override
    public String getDescription() {
        return String.format("%s (%s, %s) - Rp %.0f",
            name, snackType, isSweet ? "Manis" : "Gurih", price);
    }

    @Override
    public double sell() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("🍟 [Camilan] %s - Rp %.0f", name, price);
    }
}
