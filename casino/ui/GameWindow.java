package casino.ui;

import casino.core.HumanPlayer;
import casino.persistence.PlayerRepository;


import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * The second window: holds the game menu and every game screen, showing one
 * at a time. Each screen is a panel; this window decides which one is on top,
 * saves the player when the window closes, and returns to the profile window
 * on log out.
 *
 * <p>To add a game: build its panel with the constructor
 * {@code (HumanPlayer, PlayerRepository, Runnable onExit)}, add a
 * {@code showXxx()} method like {@link #showPoker()}, and pass that method to
 * the matching slot in {@link #showMenu()} in place of {@code null}.</p>
 *
 * @author Kaleb
 */
@SuppressWarnings("serial")
public class GameWindow extends JFrame {

    private static final String MENU = "menu";
    private static final String POKER = "poker";
    private static final String BLACKJACK = "blackjack";
    private static final String ROULETTE = "roulette";

    private final HumanPlayer player;
    private final PlayerRepository repository;
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private final Map<String, JComponent> cards = new HashMap<>();   // lets a screen be replaced, not stacked

    /**
     * Opens the game window for a player.
     *
     * @param player the player who just logged in
     * @param repository where the player's balance is saved
     */
    public GameWindow(HumanPlayer player, PlayerRepository repository) {
        super("Lucky V Casino");
        this.player = player;
        this.repository = repository;

        // This is the last window, so closing it ends the program. Save first,
        // because the X button doesn't press any Back button.
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                repository.save(player);
            }
        });

        setContentPane(screens);
        showMenu();
        setSize(700, 640);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Shows the game menu, rebuilt each time so it displays the current balance.
     * A {@code null} in a game slot shows that game as "coming soon".
     */
    private void showMenu() {
        repository.save(player);
        showCard(new GameMenuPanel(
                player,
                this::showPoker,
                this::showBlackjack,   // Blackjack
                this::showRoulette,    // was null
                this::logOut), MENU);
    }

    /** Shows five card draw. Back returns to the menu. */
    private void showPoker() {
        showCard(new PokerPanel(player, repository, this::showMenu), POKER);
    }
    
    /** Shows blackjack. Back returns to the menu */
    private void showBlackjack() {
        showCard(new BlackjackPanel(player.getWager(), () -> {
            repository.save(player);
            showMenu();
        }), BLACKJACK);
    }
    /** Shows roulette, back returns to the menu*/
    private void showRoulette() {
        showCard(new RoulettePanel(player, repository, this::showMenu), ROULETTE);
    }

    /** Saves the player, closes this window and returns to the profile window. */
    private void logOut() {
        repository.save(player);
        dispose();
        new CasinoWindow();
    }

    /**
     * Puts a screen on top, removing the old one with the same name first so
     * screens never stack up.
     *
     * @param panel the screen to show
     * @param name the screen's name in the layout
     */
    private void showCard(JComponent panel, String name) {
        JComponent old = cards.put(name, panel);
        if (old != null) {
            screens.remove(old);
        }
        screens.add(panel, name);
        layout.show(screens, name);
        screens.revalidate();
        screens.repaint();
    }
}
