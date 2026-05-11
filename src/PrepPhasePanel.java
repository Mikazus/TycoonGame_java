package src;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.*;
import java.util.List;

/**
 * Preparation Phase screen.
 * Left: supplier catalog to buy ingredients + charm shop.
 * Right: current inventory + price editor + day info.
 * Bottom: action log + navigation.
 */
public class PrepPhasePanel extends JPanel {

    private final GameGUI gui;
    private final Game    game;

    private BufferedImage bgImage;

    // Status bar
    private JLabel dayLabel;
    private JLabel moneyLabel;

    // Supplier table
    private DefaultTableModel supplierModel;
    private JTextField qtyField;

    // Inventory table
    private DefaultTableModel inventoryModel;

    // Price editor
    private DefaultTableModel menuPriceModel;

    // Charm shop
    private DefaultListModel<String> charmListModel;

    // Log
    private JTextArea logArea;

    public PrepPhasePanel(GameGUI gui, Game game) {
        this.gui  = gui;
        this.game = game;
        try { bgImage = ImageIO.read(new File("background.png")); } catch (Exception ignored) {}
        buildUI();
    }

    // -----------------------------------------------------------------------
    private void buildUI() {
        setLayout(new BorderLayout(6, 6));
        setBackground(UITheme.BG_DARK);

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCentreArea(), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // ── TOP BAR ─────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(UITheme.BG_MID);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        // Left: menu button + phase label
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);
        
        JButton menuBtn = UITheme.makeButton("🏠", UITheme.ACCENT_RED, Color.WHITE);
        menuBtn.setPreferredSize(new Dimension(48, 36));
        menuBtn.addActionListener(e -> {
            game.saveGame();
            gui.showScreen(GameGUI.SCREEN_MAIN_MENU);
        });
        
        JLabel phase = new JLabel("🛒  FASE PERSIAPAN");
        phase.setFont(UITheme.FONT_HEADER);
        phase.setForeground(UITheme.ACCENT_AMBER);
        
        leftPanel.add(menuBtn);
        leftPanel.add(phase);

        // Centre: day + money
        dayLabel   = new JLabel("Hari ke-1");
        dayLabel.setFont(UITheme.FONT_BOLD);
        dayLabel.setForeground(UITheme.TEXT_WHITE);

        moneyLabel = UITheme.makeMoneyLabel("💰 Rp 0");

        JPanel centreBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        centreBar.setOpaque(false);
        centreBar.add(dayLabel);
        centreBar.add(moneyLabel);

        // Right: capacity info
        JLabel capLbl = new JLabel("Kapasitas: –");
        capLbl.setFont(UITheme.FONT_SMALL);
        capLbl.setForeground(UITheme.TEXT_MUTED);
        capLbl.setName("capLbl"); // reference for refresh

        bar.add(leftPanel,    BorderLayout.WEST);
        bar.add(centreBar, BorderLayout.CENTER);
        bar.add(capLbl,   BorderLayout.EAST);
        return bar;
    }

    // ── CENTRE ──────────────────────────────────────────────────────────────
    private JSplitPane buildCentreArea() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildLeftPanel(), buildRightPanel());
        split.setDividerLocation(520);
        split.setBackground(UITheme.BG_DARK);
        split.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        split.setDividerSize(6);
        return split;
    }

    // ── LEFT: supplier + charm shop ─────────────────────────────────────────
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

        // ---- Supplier table ----
        JPanel supplierCard = UITheme.makeCard(UITheme.BG_CARD);
        supplierCard.setLayout(new BorderLayout(0, 6));
        supplierCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel supHdr = UITheme.makeHeader("🏪 Toko Supplier Pak Budi");
        supplierCard.add(supHdr, BorderLayout.NORTH);

        String[] supCols = {"Bahan", "Unit", "Harga/Unit"};
        supplierModel = new DefaultTableModel(supCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable supTable = styledTable(supplierModel);

        JPanel buyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buyPanel.setOpaque(false);
        JLabel qtyLbl = new JLabel("Jumlah:");
        qtyLbl.setForeground(UITheme.TEXT_WHITE);
        qtyLbl.setFont(UITheme.FONT_BODY);
        qtyField = new JTextField("100", 6);
        styleTextField(qtyField);
        JButton buyBtn = UITheme.makeButton("Beli", UITheme.ACCENT_GREEN, Color.WHITE);
        buyBtn.setPreferredSize(new Dimension(90, 34));
        buyPanel.add(qtyLbl);
        buyPanel.add(qtyField);
        buyPanel.add(buyBtn);

        buyBtn.addActionListener(e -> {
            int row = supTable.getSelectedRow();
            if (row < 0) { appendLog("⚠️ Pilih bahan terlebih dahulu!"); return; }
            String name = (String) supplierModel.getValueAt(row, 0);
            try {
                double qty = Double.parseDouble(qtyField.getText().trim());
                if (qty <= 0) {
                    appendLog("⚠️ Jumlah harus lebih dari 0!");
                    return;
                }
                String result = game.buyIngredient(name, qty);
                appendLog(result);
                refreshMoney();
                refreshInventory();
            } catch (NumberFormatException ex) {
                appendLog("⚠️ Jumlah tidak valid!");
            }
        });

        supplierCard.add(UITheme.makeScrollPane(supTable), BorderLayout.CENTER);
        supplierCard.add(buyPanel, BorderLayout.SOUTH);

        // ---- Charm shop ----
        JPanel charmCard = UITheme.makeCard(UITheme.BG_CARD);
        charmCard.setLayout(new BorderLayout(0, 6));
        charmCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        charmCard.setPreferredSize(new Dimension(0, 200));

        JLabel charmHdr = UITheme.makeHeader("✨ Toko Jimat Mbah Surip");
        charmCard.add(charmHdr, BorderLayout.NORTH);

        charmListModel = new DefaultListModel<>();
        JList<String> charmList = new JList<>(charmListModel);
        charmList.setBackground(UITheme.BG_DARK);
        charmList.setForeground(UITheme.TEXT_WHITE);
        charmList.setFont(UITheme.FONT_BODY);
        charmList.setSelectionBackground(UITheme.ACCENT_AMBER);
        charmList.setSelectionForeground(Color.BLACK);

        JButton buyCharmBtn = UITheme.makeButton("Beli Jimat", UITheme.ACCENT_AMBER, Color.BLACK);
        buyCharmBtn.setPreferredSize(new Dimension(130, 34));
        buyCharmBtn.addActionListener(e -> {
            int idx = charmList.getSelectedIndex();
            if (idx < 0) { appendLog("⚠️ Pilih jimat!"); return; }
            String result = game.buyCharm(idx);
            appendLog(result);
            refreshMoney();
            refreshCharms();
        });

        charmCard.add(UITheme.makeScrollPane(charmList), BorderLayout.CENTER);
        charmCard.add(buyCharmBtn, BorderLayout.SOUTH);

        p.add(supplierCard, BorderLayout.CENTER);
        p.add(charmCard,    BorderLayout.SOUTH);
        return p;
    }

    // ── RIGHT: inventory + price editor + upgrade ────────────────────────────
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        // Inventory
        JPanel invCard = UITheme.makeCard(UITheme.BG_CARD);
        invCard.setLayout(new BorderLayout(0, 6));
        invCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel invHdr = UITheme.makeHeader("📦 Stok Gudang");
        invCard.add(invHdr, BorderLayout.NORTH);

        String[] invCols = {"Bahan", "Stok", "Unit", "Harga/Unit"};
        inventoryModel = new DefaultTableModel(invCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable invTable = styledTable(inventoryModel);
        invCard.add(UITheme.makeScrollPane(invTable), BorderLayout.CENTER);

        // Menu price editor
        JPanel priceCard = UITheme.makeCard(UITheme.BG_CARD);
        priceCard.setLayout(new BorderLayout(0, 6));
        priceCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        priceCard.setPreferredSize(new Dimension(0, 220));

        JLabel priceHdr = UITheme.makeHeader("💲 Atur Harga Menu");
        priceCard.add(priceHdr, BorderLayout.NORTH);

        String[] priceCols = {"Menu", "Kategori", "Harga Saat Ini"};
        menuPriceModel = new DefaultTableModel(priceCols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 2; }
        };
        JTable priceTable = styledTable(menuPriceModel);
        priceTable.getColumnModel().getColumn(2).setCellEditor(
            new DefaultCellEditor(new JTextField()));

        // Commit price changes on table edit
        menuPriceModel.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 2) {
                int row = e.getFirstRow();
                try {
                    String menuName = (String) menuPriceModel.getValueAt(row, 0);
                    double newPrice = Double.parseDouble(menuPriceModel.getValueAt(row, 2).toString());
                    if (newPrice < 0) {
                        appendLog("⚠️ Harga tidak bisa negatif!");
                        SwingUtilities.invokeLater(this::refreshMenuPrices);
                        return;
                    }
                    for (Menu m : game.getPlayer().getRestaurant().getMasterMenu()) {
                        if (m.getName().equals(menuName)) {
                            m.setPrice(newPrice);
                            appendLog("💲 Harga " + menuName + " diubah ke Rp " +
                                String.format("%.0f", newPrice));
                            break;
                        }
                    }
                } catch (NumberFormatException ignored) {}
            }
        });

        priceCard.add(UITheme.makeScrollPane(priceTable), BorderLayout.CENTER);

        // Upgrade button
        JButton upgradeBtn = UITheme.makeButton("⬆ Upgrade Kapasitas (Rp 50.000)",
            UITheme.ACCENT_BLUE, Color.WHITE);
        upgradeBtn.setMaximumSize(new Dimension(9999, 42));
        upgradeBtn.addActionListener(e -> {
            String result = game.upgradeCapacity();
            appendLog(result);
            refreshMoney();
            refresh();
        });

        JPanel upgPanel = new JPanel(new BorderLayout());
        upgPanel.setOpaque(false);
        upgPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        upgPanel.add(upgradeBtn);
        priceCard.add(upgPanel, BorderLayout.SOUTH);

        p.add(invCard,   BorderLayout.CENTER);
        p.add(priceCard, BorderLayout.SOUTH);
        return p;
    }

    // ── BOTTOM BAR ───────────────────────────────────────────────────────────
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(UITheme.BG_MID);
        bar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        logArea = UITheme.makeLogArea();
        JScrollPane logScroll = UITheme.makeScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(0, 100));

        JButton startSelling = UITheme.makeButton("▶  Mulai Berjualan!", UITheme.ACCENT_GREEN, Color.WHITE);
        startSelling.setPreferredSize(new Dimension(280, 54));
        startSelling.setFont(new Font("Segoe UI", Font.BOLD, 18));
        startSelling.addActionListener(e -> {
            game.saveGame();
            gui.showScreen(GameGUI.SCREEN_SELLING);
        });

        bar.add(logScroll, BorderLayout.CENTER);
        bar.add(startSelling, BorderLayout.EAST);
        return bar;
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────
    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(new Color(0x14, 0x0D, 0x04));
        table.setForeground(UITheme.TEXT_WHITE);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(UITheme.BG_CARD2);
        table.getTableHeader().setBackground(UITheme.BG_CARD);
        table.getTableHeader().setForeground(UITheme.ACCENT_GOLD);
        table.getTableHeader().setFont(UITheme.FONT_BOLD);
        table.setSelectionBackground(UITheme.ACCENT_AMBER);
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);
        return table;
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(UITheme.BG_DARK);
        tf.setForeground(UITheme.TEXT_WHITE);
        tf.setFont(UITheme.FONT_BODY);
        tf.setCaretColor(UITheme.ACCENT_GOLD);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.ACCENT_AMBER, 1),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)));
    }

    private void appendLog(String text) {
        logArea.append(text + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void refreshMoney() {
        if (game.getPlayer() != null)
            moneyLabel.setText("💰 Rp " + String.format("%,.0f", game.getPlayer().getMoney()));
    }

    private void refreshInventory() {
        inventoryModel.setRowCount(0);
        if (game.getPlayer() == null) return;
        for (var ing : game.getPlayer().getRestaurant().getKitchen().getInventory().getAllIngredients()) {
            inventoryModel.addRow(new Object[]{ ing.getName(), String.format("%.1f", ing.getQuantity()), ing.getUnit(), "Rp " + String.format("%.0f", ing.getPricePerUnit()) });
        }
    }

    private void refreshCharms() {
        charmListModel.clear();
        var charms = game.getCharmShop().getAvailableCharms();
        for (var c : charms) charmListModel.addElement(c.toString());
    }

    private void refreshSupplier() {
        supplierModel.setRowCount(0);
        for (var ing : game.getSupplier().getCatalog()) {
            supplierModel.addRow(new Object[]{ ing.getName(), ing.getUnit(), "Rp " + String.format("%.0f", ing.getPricePerUnit()) });
        }
    }

    private void refreshMenuPrices() {
        menuPriceModel.setRowCount(0);
        if (game.getPlayer() == null) return;
        for (var m : game.getPlayer().getRestaurant().getMasterMenu()) {
            menuPriceModel.addRow(new Object[]{ m.getName(), m.getCategory(), String.format("%.0f", m.getPrice()) });
        }
    }

    public void refresh() {
        if (game.getPlayer() == null) return;
        dayLabel.setText("Hari ke-" + game.getCurrentDay());
        refreshMoney(); refreshSupplier(); refreshInventory(); refreshMenuPrices(); refreshCharms();
        logArea.setText("");
        var logLines = game.getDailyLog();
        synchronized(logLines) { for (var line : logLines) appendLog(line); }
    }
}
