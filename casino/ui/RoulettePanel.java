// extends ui
/**
 * Runs Roulette Graphical User Interface
 *
 * @author joseph
 * OpenAI ChatGPT (GPT-6) based on the assignment outline and 
 * requirements provided by the student
 */

package casino.ui;

import casino.core.HumanPlayer;
import casino.games.roulette.Roulette;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RoulettePanel extends JPanel {

    private static final Color FELT = new Color(0x0B, 0x5D, 0x2E);
    private static final Color CARD_BACK = new Color(0x20, 0x45, 0x85);

    private final HumanPlayer player;
    private final Roulette roulette;
    private final Runnable onExit;

    private JLabel creditsLabel;
    private JLabel resultLabel;
    private JLabel messageLabel;

    private JComboBox<String> betChoice;
    private JTextField wagerField;
    private JTextField minField;
    private JTextField maxField;

    private JButton spinButton;

    public RoulettePanel(HumanPlayer player, Runnable onExit) {

        this.player = player;
        this.onExit = onExit;
        this.roulette = new Roulette();

        setLayout(new BorderLayout(10, 10));
        setBackground(FELT);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        createHeader();
        createBettingArea();
        createBottomArea();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(FELT);

        creditsLabel = new JLabel(
                "Credits: $" + player.getBalance()
        );

        creditsLabel.setForeground(Color.WHITE);
        creditsLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel title = new JLabel(
                "ROULETTE",
                SwingConstants.CENTER
        );

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));

        header.add(creditsLabel, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
    }

    private void createBettingArea() {

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(FELT);

        // Betting selection panel.
        JPanel bettingPanel = new JPanel(new GridBagLayout());
        bettingPanel.setBackground(FELT);
        bettingPanel.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(Color.WHITE),
                        "Place Your Bet",
                        0,
                        0,
                        new Font("Arial", Font.BOLD, 16),
                        Color.WHITE
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Bet type.
        JLabel betLabel = new JLabel("Bet Type:");
        betLabel.setForeground(Color.WHITE);

        String[] betOptions = {
                "Red",
                "Black",
                "Green (0 or 00)",
                "Even",
                "Odd",
                "Number Range"
        };

        betChoice = new JComboBox<>(betOptions);
        betChoice.setFont(new Font("Arial", Font.PLAIN, 14));

        gbc.gridx = 0;
        gbc.gridy = 0;
        bettingPanel.add(betLabel, gbc);

        gbc.gridx = 1;
        bettingPanel.add(betChoice, gbc);

        // Wager amount.
        JLabel wagerLabel = new JLabel("Wager Amount:");
        wagerLabel.setForeground(Color.WHITE);

        wagerField = new JTextField(10);
        wagerField.setFont(new Font("Arial", Font.PLAIN, 14));

        gbc.gridx = 0;
        gbc.gridy = 1;
        bettingPanel.add(wagerLabel, gbc);

        gbc.gridx = 1;
        bettingPanel.add(wagerField, gbc);

        // Number range fields.
        JLabel minLabel = new JLabel("Lowest Number:");
        minLabel.setForeground(Color.WHITE);

        minField = new JTextField("1", 5);

        JLabel maxLabel = new JLabel("Highest Number:");
        maxLabel.setForeground(Color.WHITE);

        maxField = new JTextField("36", 5);

        JPanel rangePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rangePanel.setBackground(FELT);

        rangePanel.add(minLabel);
        rangePanel.add(minField);
        rangePanel.add(maxLabel);
        rangePanel.add(maxField);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        bettingPanel.add(rangePanel, gbc);

        // Only enable range fields when Number Range is selected.
        minField.setEnabled(false);
        maxField.setEnabled(false);

        betChoice.addActionListener(e -> {
            boolean rangeSelected =
                    betChoice.getSelectedIndex() == 5;

            minField.setEnabled(rangeSelected);
            maxField.setEnabled(rangeSelected);
        });

        // Add betting panel.
        mainPanel.add(bettingPanel);

        // Roulette information.
        JPanel informationPanel = new JPanel();
        informationPanel.setBackground(FELT);
        informationPanel.setLayout(new BoxLayout(
                informationPanel,
                BoxLayout.Y_AXIS
        ));

        JLabel informationTitle = new JLabel("Available Bets");
        informationTitle.setForeground(Color.WHITE);
        informationTitle.setFont(new Font("Arial", Font.BOLD, 17));

        JLabel information = new JLabel(
                "<html>"
                + "Red / Black: 1 to 1 payout<br>"
                + "Even / Odd: 1 to 1 payout<br>"
                + "Green (0 or 00): 17 to 1 payout<br>"
                + "Number Range: Payout depends on range size"
                + "</html>"
        );

        information.setForeground(Color.WHITE);
        information.setFont(new Font("Arial", Font.PLAIN, 14));

        informationPanel.add(informationTitle);
        informationPanel.add(Box.createVerticalStrut(8));
        informationPanel.add(information);

        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(informationPanel);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void createBottomArea() {

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(FELT);

        // Result display.
        JPanel resultPanel = new JPanel();
        resultPanel.setBackground(FELT);
        resultPanel.setLayout(new BoxLayout(
                resultPanel,
                BoxLayout.Y_AXIS
        ));

        resultLabel = new JLabel("Result: Waiting for spin...");
        resultLabel.setForeground(Color.WHITE);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 18));
        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        messageLabel = new JLabel("Place a bet and spin the wheel.");
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        resultPanel.add(resultLabel);
        resultPanel.add(Box.createVerticalStrut(8));
        resultPanel.add(messageLabel);

        // Buttons.
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5)
        );

        buttonPanel.setBackground(FELT);

        spinButton = new JButton("Spin");
        spinButton.setFont(new Font("Arial", Font.BOLD, 15));
        spinButton.setBackground(CARD_BACK);
        spinButton.setForeground(Color.WHITE);
        spinButton.addActionListener(e -> spinWheel());

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 15));
        backButton.addActionListener(e -> exitGame());

        buttonPanel.add(spinButton);
        buttonPanel.add(backButton);

        bottomPanel.add(resultPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void spinWheel() {

        try {

            // Get wager amount.
            int wagerAmount = Integer.parseInt(
                    wagerField.getText().trim()
            );

            // Get bet selection.
            String betType = String.valueOf(
                    betChoice.getSelectedIndex() + 1
            );

            // Get number range if selected.
            int min = 1;
            int max = 36;

            if (betType.equals("6")) {

                min = Integer.parseInt(minField.getText().trim());
                max = Integer.parseInt(maxField.getText().trim());

                if (min < 1 || max > 36 || min > max) {
                    messageLabel.setText(
                            "Enter a valid number range (1-36)."
                    );
                    return;
                }
            }

            // Play the round using Roulette.java.
            Roulette.RoundResult result = roulette.playRound(
                    player,
                    betType,
                    min,
                    max,
                    wagerAmount
            );

            // Display the result.
            resultLabel.setText(
                    "Number: " + result.getNumber()
                    + " | Color: " + result.getColor()
                    + " | " + result.getOddEven()
            );

            // Display win or loss.
            if (result.isWon()) {

                messageLabel.setText(
                        "You won! Payout: "
                        + String.format(
                                "$%.2f",
                                wagerAmount * result.getPayoutMultiplier()
                        )
                );

            } else {

                messageLabel.setText("You lost this round.");
            }

            // Update credits.
            creditsLabel.setText(
                    "Credits: $" + result.getBalance()
            );

        } catch (NumberFormatException ex) {

            messageLabel.setText(
                    "Please enter valid whole numbers."
            );

        } catch (IllegalArgumentException ex) {

            messageLabel.setText(ex.getMessage());
        }
    }

    private void exitGame() {

        if (onExit != null) {
            onExit.run();
        } else {
            Window window = SwingUtilities.getWindowAncestor(this);

            if (window != null) {
                window.dispose();
            }
        }
    }
}
