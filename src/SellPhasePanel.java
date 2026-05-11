package src;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.List;

/**
 * Selling Phase screen.
 * Shows the restaurant background, simulates customers arriving,
 * and logs all transactions + events with animated feel.
 */
public class SellPhasePanel extends JPanel {

    private final GameGUI gui;
    private final Game    game;

    private BufferedImage bgImage;
    private BufferedImage tikusImage;

    private JLabel dayLabel;
    private JLabel moneyLabel;
    private JLabel statusLabel;

    private JTextArea eventLog;
    private JProgressBar customerBar;
    private JLabel customersLabel;

    private JPanel statsPanel;
    private JLabel revenueLabel;
    private JLabel expenseLabel;
    private JLabel wasteLabel;
    private JLabel profitLabel;

    private JButton startBtn;
    private JButton nextBtn;

    private boolean simulationDone = false;

    public SellPhasePanel(GameGUI gui, Game game) {
        this.gui  = gui;
        this.game = game;
        try { bgImage   = ImageIO.read(new File("background.png")); } catch (Exception ignored) {}
        try { tikusImage = ImageIO.read(new File("tikus.png")); }     catch (Exception ignored) {}
        buildUI();
    }

    // ── BUILD ────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_DARK);

        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCentre(),    BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(UITheme.BG_MID);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);

        JButton menuBtn = UITheme.makeButton("🏠", UITheme.ACCENT_RED, Color.WHITE);
        menuBtn.setPreferredSize(new Dimension(48, 36));
        menuBtn.addActionListener(e -> {
            game.saveGame();
            gui.showScreen(GameGUI.SCREEN_MAIN_MENU);
        });

        JLabel phase = new JLabel("🏪  FASE BERJUALAN");
        phase.setFont(UITheme.FONT_HEADER);
        phase.setForeground(UITheme.ACCENT_GREEN);

        leftPanel.add(menuBtn);
        leftPanel.add(phase);

        dayLabel   = new JLabel("Hari ke-1");
        dayLabel.setFont(UITheme.FONT_BOLD);
        dayLabel.setForeground(UITheme.TEXT_WHITE);

        moneyLabel = UITheme.makeMoneyLabel("💰 Rp 0");

        statusLabel = new JLabel("Siap membuka warung...");
        statusLabel.setFont(UITheme.FONT_BODY);
        statusLabel.setForeground(UITheme.ACCENT_AMBER);

        JPanel centre = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        centre.setOpaque(false);
        centre.add(dayLabel);
        centre.add(moneyLabel);
        centre.add(statusLabel);

        bar.add(leftPanel,  BorderLayout.WEST);
        bar.add(centre, BorderLayout.CENTER);
        return bar;
    }

    private JPanel buildCentre() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(UITheme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ---- Background preview ----
        JPanel bgPreview = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    Graphics2D g2 = (Graphics2D)g;
                    g2.setColor(new Color(0, 0, 0, 120));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    g.setColor(UITheme.BG_MID);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                // Draw tikus in corner during simulation (fun easter egg)
                if (simulationDone && tikusImage != null) {
                    int h = 130;
                    int w = (int)(tikusImage.getWidth() * (double)h / tikusImage.getHeight());
                    g.drawImage(tikusImage, getWidth() - w - 10, getHeight() - h - 10, w, h, this);
                }
            }
        };
        bgPreview.setPreferredSize(new Dimension(0, 260));
        bgPreview.setLayout(new BoxLayout(bgPreview, BoxLayout.Y_AXIS));

        // Customer progress bar inside background
        JPanel barPanel = new JPanel(new BorderLayout(4, 0));
        barPanel.setOpaque(false);
        barPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));

        customersLabel = new JLabel("0 / 0 pelanggan");
        customersLabel.setFont(UITheme.FONT_BOLD);
        customersLabel.setForeground(UITheme.ACCENT_GOLD);

        customerBar = new JProgressBar(0, 100);
        customerBar.setString("Menunggu...");
        customerBar.setStringPainted(true);
        customerBar.setForeground(UITheme.ACCENT_GREEN);
        customerBar.setBackground(new Color(30, 30, 30, 180));
        customerBar.setFont(UITheme.FONT_SMALL);
        customerBar.setPreferredSize(new Dimension(0, 22));

        barPanel.add(customersLabel, BorderLayout.WEST);
        barPanel.add(customerBar,    BorderLayout.CENTER);
        bgPreview.add(barPanel);
        bgPreview.add(Box.createVerticalGlue());

        // ---- Event log ----
        JPanel logCard = UITheme.makeCard(UITheme.BG_CARD);
        logCard.setLayout(new BorderLayout(0, 6));
        logCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel logHdr = UITheme.makeHeader("📋 Log Kejadian");
        eventLog = UITheme.makeLogArea();
        eventLog.setRows(12);

        logCard.add(logHdr,                         BorderLayout.NORTH);
        logCard.add(UITheme.makeScrollPane(eventLog), BorderLayout.CENTER);

        // ---- Stats card ----
        statsPanel = UITheme.makeCard(UITheme.BG_CARD2);
        statsPanel.setLayout(new GridLayout(4, 2, 6, 6));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        revenueLabel = statLabel("💵 Pendapatan: Rp 0", UITheme.ACCENT_GREEN);
        expenseLabel = statLabel("💸 Pengeluaran: Rp 0", UITheme.ACCENT_RED);
        wasteLabel   = statLabel("🗑️ Bahan sisa: Rp 0",  UITheme.ACCENT_AMBER);
        profitLabel  = statLabel("📈 Profit: Rp 0",      UITheme.ACCENT_GOLD);

        statsPanel.add(revenueLabel);
        statsPanel.add(expenseLabel);
        statsPanel.add(wasteLabel);
        statsPanel.add(profitLabel);
        statsPanel.add(new JLabel()); // spacer
        statsPanel.add(new JLabel()); // spacer
        statsPanel.add(new JLabel()); // spacer
        statsPanel.add(new JLabel()); // spacer

        JPanel rightCol = new JPanel(new BorderLayout(0, 8));
        rightCol.setBackground(UITheme.BG_DARK);
        rightCol.add(logCard,    BorderLayout.CENTER);
        rightCol.add(statsPanel, BorderLayout.SOUTH);

        p.add(bgPreview, BorderLayout.NORTH);
        p.add(rightCol,  BorderLayout.CENTER);
        return p;
    }

    private JLabel statLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(color);
        lbl.setOpaque(false);
        return lbl;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bar.setBackground(UITheme.BG_MID);

        startBtn = UITheme.makeButton("▶  Buka Warung!", UITheme.ACCENT_GREEN, Color.WHITE);
        startBtn.setPreferredSize(new Dimension(180, 48));
        startBtn.addActionListener(e -> runSimulation());

        nextBtn = UITheme.makeButton("➡  Hari Berikutnya", UITheme.ACCENT_AMBER, Color.BLACK);
        nextBtn.setPreferredSize(new Dimension(190, 48));
        nextBtn.setEnabled(false);
        nextBtn.addActionListener(e -> {
            game.nextDay();
            game.startPreparationPhase();
            game.saveGame();
            simulationDone = false;
            gui.showScreen(GameGUI.SCREEN_PREPARATION);
        });

        JButton summaryBtn = UITheme.makeButton("📊  Lihat Ringkasan", UITheme.ACCENT_BLUE, Color.WHITE);
        summaryBtn.setPreferredSize(new Dimension(190, 48));
        summaryBtn.addActionListener(e -> gui.showScreen(GameGUI.SCREEN_SUMMARY));

        bar.add(startBtn);
        bar.add(summaryBtn);
        bar.add(nextBtn);
        return bar;
    }

    // ── SIMULATION ───────────────────────────────────────────────────────────
    private void runSimulation() {
        startBtn.setEnabled(false);
        statusLabel.setText("☕ Warung sedang buka...");
        eventLog.setText(""); customerBar.setValue(0);
        customerBar.setString("Pelanggan berdatangan...");

        new SwingWorker<List<String>, String>() {
            @Override protected List<String> doInBackground() throws Exception {
                Thread.sleep(600); return game.startSellingPhase();
            }
            @Override protected void done() {
                try {
                    for (var ev : get()) eventLog.append(ev + "\n");
                    eventLog.setCaretPosition(eventLog.getDocument().getLength());

                    revenueLabel.setText(String.format("💵 Pendapatan: Rp %,.0f", game.getDailyRevenue()));
                    expenseLabel.setText(String.format("💸 Pengeluaran: Rp %,.0f", game.getDailyExpenses()));
                    wasteLabel.setText(String.format("🗑️ Bahan sisa: Rp %,.0f", game.getDailyWaste()));
                    var profit = game.getNetProfit();
                    profitLabel.setText(String.format("📈 Profit: Rp %,.0f", profit));
                    profitLabel.setForeground(profit >= 0 ? UITheme.ACCENT_GREEN : UITheme.ACCENT_RED);

                    moneyLabel.setText("💰 Rp " + String.format("%,.0f", game.getPlayer().getMoney()));
                    customerBar.setValue(100); customerBar.setString("Hari selesai!");
                    statusLabel.setText("✅ Warung tutup."); simulationDone = true; nextBtn.setEnabled(true); repaint();
                } catch (Exception ex) { eventLog.append("❌ Error: " + ex.getMessage() + "\n"); }
            }
        }.execute();
    }

    public void refresh() {
        if (game.getPlayer() == null) return;
        dayLabel.setText("Hari ke-" + game.getCurrentDay());
        moneyLabel.setText("💰 Rp " + String.format("%,.0f", game.getPlayer().getMoney()));
        statusLabel.setText("Siap membuka..."); eventLog.setText("");
        customerBar.setValue(0); customerBar.setString("Menunggu...");
        startBtn.setEnabled(true); nextBtn.setEnabled(false); simulationDone = false;
        revenueLabel.setText("💵 Pendapatan: Rp 0"); expenseLabel.setText("💸 Pengeluaran: Rp 0");
        wasteLabel.setText("🗑️ Bahan sisa: Rp 0"); profitLabel.setText("📈 Profit: Rp 0");
        profitLabel.setForeground(UITheme.ACCENT_GOLD);
    }
}
