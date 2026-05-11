package src;

import javax.swing.*;
import java.awt.*;

public class UITheme {
    public static final Color BG_DARK = new Color(0x1A1208), BG_MID = new Color(0x2C1D0E), BG_CARD = new Color(0x3D2914), BG_CARD2 = new Color(0x4A331A),
            ACCENT_GOLD = new Color(0xF5C518), ACCENT_AMBER = new Color(0xE88C00), ACCENT_RED = new Color(0xC0392B), ACCENT_GREEN = new Color(0x27AE60),
            ACCENT_BLUE = new Color(0x2980B9), TEXT_WHITE = new Color(0xFFF8EE), TEXT_MUTED = new Color(0xB09A7A), TEXT_GOLD = new Color(0xF5C518);

    public static final Font FONT_TITLE = new Font("Segoe UI", 1, 32), FONT_HEADER = new Font("Segoe UI", 1, 18), FONT_BODY = new Font("Segoe UI", 0, 14),
            FONT_SMALL = new Font("Segoe UI", 0, 12), FONT_MONO = new Font("Consolas", 0, 13), FONT_BOLD = new Font("Segoe UI", 1, 14);

    public static JButton makeButton(String text, Color bg, Color fg) {
        var btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker().darker() : getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(fg);
                var fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setFont(FONT_BOLD); btn.setForeground(fg); btn.setBackground(bg);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); btn.setPreferredSize(new Dimension(200, 42));
        return btn;
    }

    public static JPanel makeCard(Color bg) {
        var p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                var g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        p.setOpaque(false); return p;
    }

    public static JSeparator makeSep() {
        var s = new JSeparator(); s.setForeground(ACCENT_AMBER); s.setBackground(BG_MID); return s;
    }

    public static JLabel makeHeader(String text) {
        var l = new JLabel(text); l.setFont(FONT_HEADER); l.setForeground(ACCENT_GOLD); return l;
    }

    public static JTextArea makeLogArea() {
        var a = new JTextArea(); a.setEditable(false); a.setFont(FONT_MONO); a.setBackground(new Color(0x140D04));
        a.setForeground(new Color(0xC8E6C9)); a.setLineWrap(true); a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10)); return a;
    }

    public static JLabel makeMoneyLabel(String p) {
        var l = new JLabel(p); l.setFont(new Font("Segoe UI", 1, 16)); l.setForeground(ACCENT_GOLD); return l;
    }

    public static JScrollPane makeScrollPane(Component v) {
        var s = new JScrollPane(v); s.setBackground(BG_DARK); s.getViewport().setBackground(BG_DARK);
        s.setBorder(BorderFactory.createLineBorder(BG_CARD2, 1)); s.getVerticalScrollBar().setUnitIncrement(16); return s;
    }

    public static JPanel makeGradientPanel(Color t, Color b) {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ((Graphics2D) g).setPaint(new GradientPaint(0, 0, t, 0, getHeight(), b));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }
}
