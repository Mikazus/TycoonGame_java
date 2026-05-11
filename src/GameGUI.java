package src;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window. Uses CardLayout to switch between screens.
 */
public class GameGUI extends JFrame {
    public static final String SCREEN_MAIN_MENU   = "MAIN_MENU";
    public static final String SCREEN_PREPARATION = "PREPARATION";
    public static final String SCREEN_SELLING     = "SELLING";
    public static final String SCREEN_SUMMARY     = "SUMMARY";

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private Game game;

    // Panels
    private MainMenuPanel mainMenuPanel;
    private PrepPhasePanel prepPhasePanel;
    private SellPhasePanel sellPhasePanel;
    private SummaryPanel summaryPanel;

    public GameGUI() {
        game = new Game();
        initFrame();
        initPanels();
        showScreen(SCREEN_MAIN_MENU);
        setVisible(true);
    }

    private void initFrame() {
        setTitle("Warung MBG – Restaurant Tycoon");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1100, 720));
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Custom taskbar icon via maskot
        try {
            Image icon = Toolkit.getDefaultToolkit().getImage("maskot.png");
            setIconImage(icon);
        } catch (Exception ignored) {}
    }

    private void initPanels() {
        cardLayout  = new CardLayout();
        cardPanel   = new JPanel(cardLayout);

        mainMenuPanel  = new MainMenuPanel(this, game);
        prepPhasePanel = new PrepPhasePanel(this, game);
        sellPhasePanel = new SellPhasePanel(this, game);
        summaryPanel   = new SummaryPanel(this, game);

        cardPanel.add(mainMenuPanel,  SCREEN_MAIN_MENU);
        cardPanel.add(prepPhasePanel, SCREEN_PREPARATION);
        cardPanel.add(sellPhasePanel, SCREEN_SELLING);
        cardPanel.add(summaryPanel,   SCREEN_SUMMARY);

        setContentPane(cardPanel);
        pack();
    }

    /** Switch the visible screen. */
    public void showScreen(String name) {
        cardLayout.show(cardPanel, name);
        switch (name) {
            case SCREEN_PREPARATION -> prepPhasePanel.refresh();
            case SCREEN_SELLING     -> sellPhasePanel.refresh();
            case SCREEN_SUMMARY     -> summaryPanel.refresh();
            case SCREEN_MAIN_MENU   -> mainMenuPanel.refresh();
        }
    }

    public Game getGame() { return game; }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(GameGUI::new);
    }
}
