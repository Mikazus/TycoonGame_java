package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a customer placing an order at the restaurant.
 * Can cancel or switch orders randomly when items are unavailable.
 */
public class Customer {
    protected String name;
    protected List<Menu> desiredOrder;  // what they want to order
    protected boolean isRunaway;        // pembeli kabur flag
    private static final Random random = new Random();
    private static int customerCount = 0;

    public Customer() {
        this.name = "Pelanggan #" + (++customerCount);
        this.desiredOrder = new ArrayList<>();
        this.isRunaway = random.nextDouble() < 0.05;
    }

    public Customer(String name) {
        this.name = name;
        this.desiredOrder = new ArrayList<>();
        this.isRunaway = random.nextDouble() < 0.05;
    }

    public void generateOrder(List<Menu> available, int max) {
        desiredOrder.clear();
        if (available.isEmpty()) return;
        int num = random.nextInt(max) + 1;
        for (int i = 0; i < num; i++) desiredOrder.add(available.get(random.nextInt(available.size())));
    }

    public boolean handleOutOfStock(Menu unavailable, List<Menu> alts) {
        if (alts.isEmpty()) return false;
        if (random.nextDouble() < 0.6) {
            desiredOrder.remove(unavailable);
            if (!desiredOrder.isEmpty() || random.nextDouble() < 0.5) {
                desiredOrder.add(alts.get(random.nextInt(alts.size())));
                return true;
            }
        }
        return false;
    }

    public String getName() { return name; }
    public List<Menu> getDesiredOrder() { return desiredOrder; }
    public boolean isRunaway() { return isRunaway; }
    public void setRunaway(boolean r) { this.isRunaway = r; }
    public int getCapacityUsed() { return 1; }
    public static void resetCount() { customerCount = 0; }

    @Override
    public String toString() { return String.format("%s (%d item)", name, desiredOrder.size()); }
}
