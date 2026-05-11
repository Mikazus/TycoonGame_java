package src;

/**
 * Abstract class for drinks (minuman).
 * Each drink subtype (coffee, milk, fruit based) extends this.
 */
public abstract class Drink extends Menu {
    protected String drinkType; // "coffee", "milk", "fruit"
    protected boolean isCold;

    public Drink(String name, double price, String drinkType, boolean isCold) {
        super(name, price);
        this.drinkType = drinkType;
        this.isCold = isCold;
    }

    public String getDrinkType() { return drinkType; }
    public boolean isCold() { return isCold; }

    @Override
    public String getCategory() {
        return "Minuman";
    }

    @Override
    public double sell() {
        return price;
    }
}
