package src;

/**
 * CharmingCharm: Makes some customers leave tips (membayar lebih).
 */
public class CharmingCharm extends Charm {
    public CharmingCharm() {
        super("Jimat Charming", 25000, "Beberapa pembeli akan memberikan tips!");
    }

    @Override
    public String applyEffect() {
        return String.format("💰 Jimat Charming aktif! %.0f%% peluang mendapat tips dari pembeli.",
            effectPercentage * 100);
    }

    @Override
    public String getType() { return "CHARMING"; }
}
