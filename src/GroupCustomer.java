package src;

import java.util.List;
import java.util.Random;

/**
 * A group of customers visiting together.
 * Takes up multiple seats (group size) in the restaurant.
 * Extends Customer with group-specific behavior.
 */
public class GroupCustomer extends Customer {
    private int groupSize;
    private String groupName;
    private static final Random random = new Random();

    public GroupCustomer(int groupSize) {
        super();
        this.groupSize = Math.max(2, groupSize);
        this.groupName = "Rombongan " + this.name;
        this.name = groupName;
    }

    public GroupCustomer(String groupName, int groupSize) {
        super(groupName);
        this.groupSize = Math.max(2, groupSize);
        this.groupName = groupName;
    }

    @Override
    public int getCapacityUsed() {
        return groupSize;
    }

    /**
     * Groups order more items since there are multiple people.
     */
    @Override
    public void generateOrder(List<Menu> availableMenu, int maxItemsPerPerson) {
        desiredOrder.clear();
        if (availableMenu.isEmpty()) return;

        // Each person in group orders 1-2 items
        int totalItems = groupSize * (random.nextInt(2) + 1);
        for (int i = 0; i < totalItems; i++) {
            Menu selected = availableMenu.get(random.nextInt(availableMenu.size()));
            desiredOrder.add(selected);
        }
    }

    public int getGroupSize() { return groupSize; }
    public String getGroupName() { return groupName; }

    @Override
    public String toString() {
        return String.format("👨‍👩‍👧‍👦 %s (%d orang, %d item)", groupName, groupSize, desiredOrder.size());
    }
}
