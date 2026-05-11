package src;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class SaveLoadManager {
    private static final String SAVE_FILE = "savegame.txt";
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public boolean saveGame(Player player) {
        try (var writer = new PrintWriter(new FileWriter(SAVE_FILE))) {
            var sdf = new SimpleDateFormat(DATE_FORMAT);
            writer.println("# Warung MBG Save File\n# Saved: " + sdf.format(new Date()));
            writer.println("PLAYER_NAME=" + player.getName());
            writer.println("MONEY=" + player.getMoney());
            writer.println("DAYS_SURVIVED=" + player.getDaysSurvived());
            writer.println("TOTAL_EARNED=" + player.getTotalEarned());
            writer.println("TOTAL_SPENT=" + player.getTotalSpent());
            writer.println("UPGRADE_LEVEL=" + player.getRestaurant().getUpgradeLevel());
            writer.println("DINING_CAPACITY=" + player.getRestaurant().getDiningArea().getCapacity());
            writer.println("CHARM_COUNT=" + player.getCharms().size());
            for (var c : player.getCharms())
                writer.println("CHARM=" + c.getType() + "," + c.getEffectPercentage() + "," + c.getPrice());
            writer.flush();
            return true;
        } catch (IOException e) { return false; }
    }

    public Player loadGame() {
        var f = new File(SAVE_FILE);
        if (!f.exists()) return null;
        try (var r = new BufferedReader(new FileReader(f))) {
            String name = "Player";
            double money = 100000, tE = 0, tS = 0;
            int days = 0, cap = 10;
            var charms = new ArrayList<Charm>();
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                var p = line.split("=", 2);
                if (p.length < 2) continue;
                var k = p[0].trim();
                var v = p[1].trim();
                switch (k) {
                    case "PLAYER_NAME" -> name = v;
                    case "MONEY" -> money = Double.parseDouble(v);
                    case "DAYS_SURVIVED" -> days = Integer.parseInt(v);
                    case "TOTAL_EARNED" -> tE = Double.parseDouble(v);
                    case "TOTAL_SPENT" -> tS = Double.parseDouble(v);
                    case "DINING_CAPACITY" -> cap = Integer.parseInt(v);
                    case "CHARM" -> {
                        var cp = v.split(",");
                        var c = switch (cp[0].trim()) {
                            case "CHARMING" -> new CharmingCharm();
                            case "SECURITY" -> new SecurityCharm();
                            case "CLEANER" -> new CleanerCharm();
                            default -> null;
                        };
                        if (c != null) {
                            c.setEffectPercentage(Double.parseDouble(cp[1].trim()));
                            c.setPrice(Double.parseDouble(cp[2].trim()));
                            charms.add(c);
                        }
                    }
                }
            }
            var p = new Player(name, money);
            p.setDaysSurvived(days); p.setTotalEarned(tE); p.setTotalSpent(tS);
            charms.forEach(p::addCharm);
            int extra = cap - 10;
            if (extra > 0) p.getRestaurant().getDiningArea().upgrade(extra);
            return p;
        } catch (Exception e) { return null; }
    }

    public boolean hasSaveFile() { return new File(SAVE_FILE).exists(); }
    public boolean deleteSave() { var f = new File(SAVE_FILE); return !f.exists() || f.delete(); }
    public String getSaveFilePath() { return new File(SAVE_FILE).getAbsolutePath(); }
}
