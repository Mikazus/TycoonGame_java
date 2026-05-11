package src;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Title / main-menu screen.
 * Shows the background art, mascot, and New Game / Load Game / Quit buttons.
 */
public class MainMenuPanel extends JPanel {

    private final GameGUI gui;
    private final Game game;

    private BufferedImage bgImage;
    private BufferedImage maskotImage;
    private JLabel moneyLabel;

    public MainMenuPanel(GameGUI gui, Game game) {
        this.gui  = gui;
        this.game = game;
        loadImages();
        buildUI();
    }

    private void loadImages() {
        try { bgImage     = ImageIO.read(new File("background.png")); } catch (Exception ignored) {}
        try { maskotImage = ImageIO.read(new File("maskot.png"));     } catch (Exception ignored) {}
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setOpaque(false);

        // ---------- background layer ----------
        JPanel bg = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    // Draw background stretched
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                    // Overlay dark vignette
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(0, 0, 0, 160));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    g.setColor(UITheme.BG_DARK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                // Draw mascot bottom-left
                if (maskotImage != null) {
                    int h = (int)(getHeight() * 0.55);
                    int w = (int)(maskotImage.getWidth() * ((double)h / maskotImage.getHeight()));
                    g.drawImage(maskotImage, 20, getHeight() - h - 10, w, h, this);
                }
            }
        };
        bg.setLayout(new BorderLayout());

        // ---------- centre content card ----------
        JPanel card = UITheme.makeCard(new Color(30, 18, 8, 220));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 50, 36, 50));

        // Logo / title
        JLabel titleLbl = new JLabel("WARUNG MBG", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLbl.setForeground(UITheme.ACCENT_GOLD);
        titleLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel("Restaurant Tycoon", SwingConstants.CENTER);
        subLbl.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        subLbl.setForeground(UITheme.TEXT_MUTED);
        subLbl.setAlignmentX(CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.ACCENT_AMBER);
        sep.setMaximumSize(new Dimension(300, 2));

        // Buttons
        JButton btnNew  = UITheme.makeButton("🍽️  Game Baru",   UITheme.ACCENT_AMBER, Color.WHITE);
        JButton btnLoad = UITheme.makeButton("💾  Lanjutkan",   UITheme.BG_CARD2,     UITheme.TEXT_GOLD);
        JButton btnQuit = UITheme.makeButton("🚪  Keluar",       UITheme.ACCENT_RED,   Color.WHITE);

        for (JButton b : new JButton[]{btnNew, btnLoad, btnQuit}) {
            b.setAlignmentX(CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(260, 48));
        }

        btnNew.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(gui,
                "Masukkan nama pemilik warung:",
                "Mulai Game Baru", JOptionPane.QUESTION_MESSAGE);
            if (name != null && !name.trim().isEmpty()) {
                game.newGame(name.trim());
                game.startPreparationPhase();
                gui.showScreen(GameGUI.SCREEN_PREPARATION);
            }
        });

        btnLoad.addActionListener(e -> {
            if (game.getSaveLoadManager().hasSaveFile()) {
                if (game.loadGame()) {
                    game.startPreparationPhase();
                    gui.showScreen(GameGUI.SCREEN_PREPARATION);
                } else {
                    JOptionPane.showMessageDialog(gui, "Gagal memuat save game!", "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(gui, "Tidak ada save game yang ditemukan.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        btnQuit.addActionListener(e -> System.exit(0));

        // Credits
        JLabel credit = new JLabel("© 2025 Warung MBG Team – OOP Assignment", SwingConstants.CENTER);
        credit.setFont(UITheme.FONT_SMALL);
        credit.setForeground(UITheme.TEXT_MUTED);
        credit.setAlignmentX(CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(18));
        card.add(sep);
        card.add(Box.createVerticalStrut(30));
        card.add(btnNew);
        card.add(Box.createVerticalStrut(12));
        card.add(btnLoad);
        card.add(Box.createVerticalStrut(12));
        card.add(btnQuit);
        card.add(Box.createVerticalStrut(24));
        card.add(credit);
        card.add(Box.createVerticalGlue());

        // Place card in centre
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);
        centre.add(card);

        bg.add(centre, BorderLayout.CENTER);
        add(bg, BorderLayout.CENTER);
    }

    public void refresh() {
        // Check if save file exists for the Load button state
        repaint();
    }
}
