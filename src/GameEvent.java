package src;

/**
 * Abstract base class for daily disaster events.
 * At least one disaster occurs per day.
 */
public abstract class GameEvent {
    protected String name;
    protected String description;
    protected boolean wasPrevented;

    public GameEvent(String name, String description) {
        this.name = name;
        this.description = description;
        this.wasPrevented = false;
    }

    /**
     * Execute the event, applying its effects.
     * @param inventory the kitchen inventory to affect
     * @param player the player to affect (for money changes)
     * @return description of what happened
     */
    public abstract String trigger(Inventory inventory, Player player);

    /**
     * Check if this event can be prevented by the player's charms.
     * @param player the player with charms
     * @return true if an applicable charm is active
     */
    public abstract boolean canBePrevented(Player player);

    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isWasPrevented() { return wasPrevented; }

    @Override
    public String toString() {
        return String.format("⚡ BENCANA: %s - %s", name, description);
    }
}
