package src;

/**
 * SecurityCharm: Reduces the chance of runaway customers (pembeli kabur).
 */
public class SecurityCharm extends Charm {
    public SecurityCharm() {
        super("Jimat Security", 30000, "Mengurangi peluang pembeli kabur!");
    }

    @Override
    public String applyEffect() {
        return String.format("🛡️ Jimat Security aktif! Mengurangi %.0f%% peluang pembeli kabur.",
            effectPercentage * 100);
    }

    @Override
    public String getType() { return "SECURITY"; }
}
