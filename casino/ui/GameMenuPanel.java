package casino.ui;

import casino.core.HumanPlayer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/**
 * Game selection screen: shows who is playing and their balance, with one
 * button per game and a Log Out button. It does not open anything itself;
 * each button calls the callback it was given. A game whose callback is
 * {@code null} is shown disabled as "coming soon".
 *
 * @author Kaleb
 */
@SuppressWarnings("serial")
public class GameMenuPanel extends JPanel {

    private static final Color FELT = new Color(0x0B, 0x5D, 0x2E);

    /**
     * Builds the menu.
     *
     * @param player the logged-in player, shown in the header
     * @param onPoker run when Five Card Draw is chosen (null if not available yet)
     * @param onBlackjack run when Blackjack is chosen (null if not available yet)
     * @param onRoulette run when Roulette is chosen (null if not available yet)
     * @param onLogout run when the player logs out
     */
    public GameMenuPanel(HumanPlayer player, Runnable onPoker, Runnable onBlackjack,
                         Runnable onRoulette, Runnable onLogout) {
        setLayout(new GridBagLayout());          // centers the column below
        setBackground(FELT);

        JLabel title = new JLabel("Choose a Game", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 30f));
        title.setForeground(Color.WHITE);

        JLabel welcome = new JLabel("Welcome, " + player.getName(), SwingConstants.CENTER);
        welcome.setForeground(Color.WHITE);
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 16f));

        JLabel balance = new JLabel("Balance: $" + player.getBalance(), SwingConstants.CENTER);
        balance.setForeground(Color.WHITE);
        balance.setFont(balance.getFont().deriveFont(Font.BOLD, 16f));

        JPanel column = new JPanel(new GridLayout(0, 1, 0, 10));
        column.setOpaque(false);
        column.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        column.setPreferredSize(new Dimension(340, 400));
        column.add(title);
        column.add(welcome);
        column.add(balance);
        column.add(gameButton("Blackjack", onBlackjack));
        column.add(gameButton("Five Card Draw", onPoker));
        column.add(gameButton("Roulette", onRoulette));

        JButton logout = new JButton("Log Out");
        logout.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });
        column.add(logout);
        add(column);
    }

    /**
     * Makes a game button that runs the given action, or a disabled
     * "coming soon" button if there is no action yet.
     *
     * @param name the game's name
     * @param action what to run when pressed, or null if the game isn't ready
     * @return the button
     */
    private static JButton gameButton(String name, Runnable action) {
        if (action == null) {
            JButton soon = new JButton(name + " (coming soon)");
            soon.setEnabled(false);
            return soon;
        }
        JButton button = new JButton(name);
        button.addActionListener(e -> action.run());
        return button;
    }
}