package src;

/**
 * CleanerCharm: Reduces the chance of rat attacks (tikus pemakan bahan baku).
 */
public class CleanerCharm extends Charm {
    public CleanerCharm() {
        super("Jimat Cleaner", 20000, "Mengurangi peluang serangan tikus!");
    }

    @Override
    public String applyEffect() {
        return String.format("🧹 Jimat Cleaner aktif! Mengurangi %.0f%% peluang serangan tikus.",
            effectPercentage * 100);
    }

    @Override
    public String getType() { return "CLEANER"; }
}
