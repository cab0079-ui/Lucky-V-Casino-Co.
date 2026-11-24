
/**
 *
 * @author Joseph
 */

package casino.core;

import casino.games.poker.FiveCardDraw;
import casino.games.blackjack.Blackjack;
import casino.games.roulette.RoulettePanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

public class GamePanel extends JPanel {

    private final HumanPlayer player;

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    private JLabel balanceLabel;
    private JLabel statusLabel;

    private JButton rouletteButton;
    private JButton pokerButton;
    private JButton blackjackButton;
    private JButton backButton;

    public GamePanel(HumanPlayer player) {

        this.player = player;

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        setLayout(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);

        createGameMenu();

        showGameMenu();
    }

    // Creates the main game selection screen.
    private void createGameMenu() {

        JPanel menuPanel = new JPanel(new BorderLayout(20, 20));

        menuPanel.setBorder(
            BorderFactory.createEmptyBorder(40, 60, 40, 60)
        );

        menuPanel.setBackground(new Color(30, 30, 30));

        // Title and player information.
        JPanel headerPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        headerPanel.setBackground(new Color(30, 30, 30));

        JLabel titleLabel = new JLabel(
            "CASINO GAME MENU",
            SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);

        JLabel playerLabel = new JLabel(
            "Player: " + player.getName(),
            SwingConstants.CENTER
        );

        playerLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        playerLabel.setForeground(Color.WHITE);

        balanceLabel = new JLabel(
            "Balance: " + player.getBalance() + " credits",
            SwingConstants.CENTER
        );

        balanceLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        balanceLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel);
        headerPanel.add(playerLabel);
        headerPanel.add(balanceLabel);

        menuPanel.add(headerPanel, BorderLayout.NORTH);

        // Game selection buttons.
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 15, 15));

        buttonPanel.setBackground(new Color(30, 30, 30));

        rouletteButton = createButton("Roulette");
        pokerButton = createButton("Five-Card Poker");
        blackjackButton = createButton("Blackjack");
        backButton = createButton("Back to Save File Menu");

        rouletteButton.addActionListener(e -> openRoulette());

        pokerButton.addActionListener(e ->
            runGame("Five-Card Poker", () -> {
                FiveCardDraw game = new FiveCardDraw();
                game.play(player);
            })
        );

        blackjackButton.addActionListener(e ->
            runGame("Blackjack", () -> {
                Blackjack game = new Blackjack();
                game.play(player);
            })
        );

        backButton.addActionListener(e -> {
            firePropertyChange(
                "backToSaveMenu",
                false,
                true
            );
        });

        buttonPanel.add(rouletteButton);
        buttonPanel.add(pokerButton);
        buttonPanel.add(blackjackButton);
        buttonPanel.add(backButton);

        menuPanel.add(buttonPanel, BorderLayout.CENTER);

        // Status message.
        statusLabel = new JLabel(
            "Choose a game to play.",
            SwingConstants.CENTER
        );

        statusLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        statusLabel.setForeground(Color.WHITE);

        menuPanel.add(statusLabel, BorderLayout.SOUTH);

        mainPanel.add(menuPanel, "MENU");
    }

    // Creates a consistent button style.
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(250, 60));

        button.setBackground(new Color(40, 120, 70));
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);
        button.setOpaque(true);

        return button;
    }

    // Opens the Roulette GUI.
    private void openRoulette() {

        RoulettePanel roulettePanel = new RoulettePanel(player);

        roulettePanel.addPropertyChangeListener(
            "exitRoulette",
            event -> {
                updateBalance();
                showGameMenu();
            }
        );

        mainPanel.add(roulettePanel, "ROULETTE");

        cardLayout.show(mainPanel, "ROULETTE");
    }

    // Runs an existing console-based game without freezing Swing.
    private void runGame(String gameName, Runnable game) {

        setGameButtonsEnabled(false);

        statusLabel.setText("Starting " + gameName + "...");

        SwingWorker<Void, Void> worker =
            new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() {

                    game.run();

                    return null;
                }

                @Override
                protected void done() {

                    try {
                        get();

                        statusLabel.setText(
                            gameName + " finished. Choose another game."
                        );

                    } catch (Exception ex) {

                        statusLabel.setText(
                            "An error occurred while running " + gameName
                        );

                        ex.printStackTrace();
                    }

                    updateBalance();
                    setGameButtonsEnabled(true);
                }
            };

        worker.execute();
    }

    // Updates the displayed player balance.
    private void updateBalance() {

        balanceLabel.setText(
            "Balance: " + player.getBalance() + " credits"
        );
    }

    // Enables or disables the game selection buttons.
    private void setGameButtonsEnabled(boolean enabled) {

        rouletteButton.setEnabled(enabled);
        pokerButton.setEnabled(enabled);
        blackjackButton.setEnabled(enabled);
        backButton.setEnabled(enabled);
    }

    // Returns to the game selection menu.
    private void showGameMenu() {

        updateBalance();

        cardLayout.show(mainPanel, "MENU");
    }

}
