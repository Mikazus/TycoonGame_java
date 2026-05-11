package src;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.List;

/**
 * Day Summary screen – shown after selling phase.
 * Displays daily P&L, transaction table, charm status, and navigation.
 */
public class SummaryPanel extends JPanel {

    private final GameGUI gui;
    private final Game    game;

    private BufferedImage maskotImage;

    // Summary stat labels
    private JLabel dayLabel;
    private JLabel revenueLabel;
    private JLabel expenseLabel;
    private JLabel wasteLabel;
    private JLabel profitLabel;
    private JLabel moneyLabel;

    // Transactions table
    private DefaultTableModel txModel;

    // Charm status
    private JTextArea charmArea;

    // Overall log
    private JTextArea fullLog;

    public SummaryPanel(GameGUI gui, Game game) {
        this.gui  = gui;
        this.game = game;
        try { maskotImage = ImageIO.read(new File("maskot.png")); } catch (Exception ignored) {}
        buildUI();
    }

    private void buildUI() {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildTopBar(),   BorderLayout.NORTH);
        add(buildCentre(),   BorderLayout.CENTER);
        add(buildBottom(),   BorderLayout.SOUTH);
    }

    // ── TOP BAR ─────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(UITheme.BG_MID);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("📊  RINGKASAN HARI");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.ACCENT_GOLD);

        dayLabel = new JLabel("Hari ke-1");
        dayLabel.setFont(UITheme.FONT_BOLD);
        dayLabel.setForeground(UITheme.TEXT_WHITE);

        moneyLabel = UITheme.makeMoneyLabel("💰 Total: Rp 0");

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        right.add(dayLabel);
        right.add(moneyLabel);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── CENTRE ──────────────────────────────────────────────────────────────
    private JPanel buildCentre() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ---- Left: mascot + big numbers ----
        JPanel leftCol = new JPanel();
        leftCol.setBackground(UITheme.BG_DARK);
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setPreferredSize(new Dimension(280, 0));

        // Mascot display
        JPanel mascotPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                if (maskotImage != null) {
                    int h = Math.min(getHeight() - 20, 220);
                    int w = (int)(maskotImage.getWidth() * (double)h / maskotImage.getHeight());
                    int x = (getWidth() - w) / 2;
                    g.drawImage(maskotImage, x, (getHeight() - h) / 2, w, h, this);
                }
            }
        };
        mascotPanel.setOpaque(false);
        mascotPanel.setPreferredSize(new Dimension(260, 220));
        mascotPanel.setMaximumSize(new Dimension(260, 220));
        mascotPanel.setAlignmentX(CENTER_ALIGNMENT);

        // P&L card
        JPanel plCard = UITheme.makeCard(UITheme.BG_CARD);
        plCard.setLayout(new GridLayout(5, 1, 4, 4));
        plCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        plCard.setMaximumSize(new Dimension(260, 180));
        plCard.setAlignmentX(CENTER_ALIGNMENT);

        revenueLabel = bigStatLabel("💵 Pendapatan",  "Rp 0", UITheme.ACCENT_GREEN);
        expenseLabel = bigStatLabel("💸 Pengeluaran", "Rp 0", UITheme.ACCENT_RED);
        wasteLabel   = bigStatLabel("🗑️ Bahan sisa",  "Rp 0", UITheme.ACCENT_AMBER);
        profitLabel  = bigStatLabel("📈 Profit",      "Rp 0", UITheme.ACCENT_GOLD);

        plCard.add(revenueLabel);
        plCard.add(expenseLabel);
        plCard.add(wasteLabel);
        plCard.add(profitLabel);

        // Active charms
        JPanel charmCard = UITheme.makeCard(UITheme.BG_CARD2);
        charmCard.setLayout(new BorderLayout(0, 6));
        charmCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        charmCard.setMaximumSize(new Dimension(260, 130));
        charmCard.setAlignmentX(CENTER_ALIGNMENT);

        JLabel charmHdr = UITheme.makeHeader("✨ Jimat Aktif");
        charmArea = UITheme.makeLogArea();
        charmArea.setRows(4);
        charmArea.setBackground(UITheme.BG_CARD2.darker());

        charmCard.add(charmHdr, BorderLayout.NORTH);
        charmCard.add(UITheme.makeScrollPane(charmArea), BorderLayout.CENTER);

        leftCol.add(Box.createVerticalStrut(8));
        leftCol.add(mascotPanel);
        leftCol.add(Box.createVerticalStrut(10));
        leftCol.add(plCard);
        leftCol.add(Box.createVerticalStrut(10));
        leftCol.add(charmCard);
        leftCol.add(Box.createVerticalGlue());

        // ---- Right: transaction table + full log ----
        JPanel rightCol = new JPanel(new BorderLayout(0, 8));
        rightCol.setBackground(UITheme.BG_DARK);

        // Transaction table
        JPanel txCard = UITheme.makeCard(UITheme.BG_CARD);
        txCard.setLayout(new BorderLayout(0, 6));
        txCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel txHdr = UITheme.makeHeader("🧾 Transaksi Hari Ini");
        String[] txCols = {"Pelanggan", "Total", "Tip", "Status"};
        txModel = new DefaultTableModel(txCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable txTable = styledTable(txModel);

        txCard.add(txHdr, BorderLayout.NORTH);
        txCard.add(UITheme.makeScrollPane(txTable), BorderLayout.CENTER);

        // Full log
        JPanel logCard = UITheme.makeCard(UITheme.BG_CARD);
        logCard.setLayout(new BorderLayout(0, 6));
        logCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        logCard.setPreferredSize(new Dimension(0, 180));

        JLabel logHdr = UITheme.makeHeader("📜 Log Lengkap");
        fullLog = UITheme.makeLogArea();

        logCard.add(logHdr, BorderLayout.NORTH);
        logCard.add(UITheme.makeScrollPane(fullLog), BorderLayout.CENTER);

        rightCol.add(txCard,  BorderLayout.CENTER);
        rightCol.add(logCard, BorderLayout.SOUTH);

        p.add(leftCol,  BorderLayout.WEST);
        p.add(rightCol, BorderLayout.CENTER);
        return p;
    }

    private JLabel bigStatLabel(String prefix, String value, Color color) {
        JLabel lbl = new JLabel(prefix + ": " + value);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(color);
        lbl.setOpaque(false);
        return lbl;
    }

    // ── BOTTOM ───────────────────────────────────────────────────────────────
    private JPanel buildBottom() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bar.setBackground(UITheme.BG_MID);

        JButton nextBtn = UITheme.makeButton("➡  Lanjut Hari Berikutnya", UITheme.ACCENT_GREEN, Color.WHITE);
        nextBtn.setPreferredSize(new Dimension(220, 48));
        nextBtn.addActionListener(e -> {
            game.nextDay();
            game.startPreparationPhase();
            gui.showScreen(GameGUI.SCREEN_PREPARATION);
        });

        JButton sellBtn = UITheme.makeButton("🔙  Kembali ke Penjualan", UITheme.BG_CARD2, UITheme.TEXT_GOLD);
        sellBtn.setPreferredSize(new Dimension(210, 48));
        sellBtn.addActionListener(e -> gui.showScreen(GameGUI.SCREEN_SELLING));

        JButton menuBtn = UITheme.makeButton("🏠  Menu Utama", UITheme.ACCENT_RED, Color.WHITE);
        menuBtn.setPreferredSize(new Dimension(150, 48));
        menuBtn.addActionListener(e -> {
            game.saveGame();
            gui.showScreen(GameGUI.SCREEN_MAIN_MENU);
        });

        bar.add(menuBtn);
        bar.add(sellBtn);
        bar.add(nextBtn);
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

    /** Called by GameGUI whenever this panel is shown. */
    public void refresh() {
        if (game.getPlayer() == null) return;

        dayLabel.setText("Hari ke-" + game.getCurrentDay());
        moneyLabel.setText("💰 Total Uang: Rp " + String.format("%,.0f", game.getPlayer().getMoney()));

        revenueLabel.setText("💵 Pendapatan: Rp " + String.format("%,.0f", game.getDailyRevenue()));
        expenseLabel.setText("💸 Pengeluaran: Rp " + String.format("%,.0f", game.getDailyExpenses()));
        wasteLabel.setText("🗑️ Bahan sisa: Rp " + String.format("%,.0f", game.getDailyWaste()));
        double profit = game.getNetProfit();
        profitLabel.setText("📈 Profit: Rp " + String.format("%,.0f", profit));
        profitLabel.setForeground(profit >= 0 ? UITheme.ACCENT_GREEN : UITheme.ACCENT_RED);

        // Transactions
        txModel.setRowCount(0);
        List<Transaction> transactions = game.getDailyTransactions();
        synchronized(transactions) {
            for (Transaction tx : transactions) {
                txModel.addRow(new Object[]{
                    tx.getOrder().getCustomer().getName(),
                    "Rp " + String.format("%,.0f", tx.getOrder().getTotalRevenue()),
                    tx.getTipAmount() > 0 ? "Rp " + String.format("%,.0f", tx.getTipAmount()) : "-",
                    tx.isSuccessful() ? "✅ Sukses" : "❌ Kabur"
                });
            }
        }

        // Charm status
        charmArea.setText("");
        List<Charm> charms = game.getPlayer().getCharms();
        if (charms.isEmpty()) {
            charmArea.setText("Tidak ada jimat aktif.");
        } else {
            for (Charm c : charms) {
                charmArea.append(c.toString() + "\n");
            }
        }

        // Full log
        fullLog.setText("");
        List<String> logLines = game.getDailyLog();
        synchronized(logLines) {
            for (String line : logLines) {
                fullLog.append(line + "\n");
            }
        }
        fullLog.setCaretPosition(0);
    }
}
