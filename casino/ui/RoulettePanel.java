// extends ui
/**
 * Runs Roulette Graphical User Interface
 *
 * @author joseph
 * OpenAI ChatGPT (GPT-6) based on the assignment outline and 
 * requirements provided by the student l ala la
 */

package casino.ui;

import casino.core.HumanPlayer;
import casino.games.roulette.Roulette;
import casino.persistence.PlayerRepository;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
public class RoulettePanel extends JPanel {

    private final Roulette roulette;
    private final HumanPlayer player;
    private final Runnable onExit;

    private final JLabel balanceLabel;
    private final JLabel currentBetLabel;
    private final JLabel resultLabel;
    private final JLabel messageLabel;

    private final JTextField wagerField;
    private final JComboBox<String> betChoice;

    private final JSpinner minNumber;
    private final JSpinner maxNumber;

    public RoulettePanel(
            HumanPlayer player,
            PlayerRepository repository,
            Runnable onExit) {

        this.player = player;
        this.roulette = new Roulette(player);
        this.onExit = onExit;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(0x0B, 0x5D, 0x2E));

        // Top information section
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);

        JLabel title = new JLabel("Roulette", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JPanel playerInfo = new JPanel(new FlowLayout());
        playerInfo.setOpaque(false);

        balanceLabel = new JLabel();
        currentBetLabel = new JLabel();

        balanceLabel.setForeground(Color.WHITE);
        currentBetLabel.setForeground(Color.WHITE);

        playerInfo.add(balanceLabel);
        playerInfo.add(currentBetLabel);

        header.add(title);
        header.add(playerInfo);

        add(header, BorderLayout.NORTH);

        // Betting section
        JPanel bettingPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        bettingPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));
        bettingPanel.setOpaque(false);

        JLabel betLabel = new JLabel("Select Bet:");
        betLabel.setForeground(Color.WHITE);

        betChoice = new JComboBox<>(new String[]{
            "1 - Red",
            "2 - Black",
            "3 - Green (0 or 00)",
            "4 - Even",
            "5 - Odd",
            "6 - Number Range"
        });

        JLabel wagerLabel = new JLabel("Wager Amount:");
        wagerLabel.setForeground(Color.WHITE);

        wagerField = new JTextField();

        JLabel minLabel = new JLabel("Minimum Number:");
        minLabel.setForeground(Color.WHITE);

        minNumber = new JSpinner(new SpinnerNumberModel(1, 1, 36, 1));

        JLabel maxLabel = new JLabel("Maximum Number:");
        maxLabel.setForeground(Color.WHITE);

        maxNumber = new JSpinner(new SpinnerNumberModel(36, 1, 36, 1));

        bettingPanel.add(betLabel);
        bettingPanel.add(betChoice);

        bettingPanel.add(wagerLabel);
        bettingPanel.add(wagerField);

        bettingPanel.add(minLabel);
        bettingPanel.add(minNumber);

        bettingPanel.add(maxLabel);
        bettingPanel.add(maxNumber);

        add(bettingPanel, BorderLayout.CENTER);

        // Result and message section
        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        bottomPanel.setOpaque(false);

        resultLabel = new JLabel("Place your bet and spin!", SwingConstants.CENTER);
        resultLabel.setForeground(Color.WHITE);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 20));

        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.WHITE);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setOpaque(false);

        JButton spinButton = new JButton("Spin");
        JButton backButton = new JButton("Back");

        spinButton.addActionListener(e -> spin());

        backButton.addActionListener(e -> {
            if (onExit != null) {
                onExit.run();
            }
        });

        buttons.add(spinButton);
        buttons.add(backButton);

        bottomPanel.add(resultLabel);
        bottomPanel.add(messageLabel);
        bottomPanel.add(buttons);

        add(bottomPanel, BorderLayout.SOUTH);

        updateBalance();
    }

    private void spin() {

        try {
            int wagerAmount = Integer.parseInt(wagerField.getText().trim());

            String selection = String.valueOf(betChoice.getSelectedIndex() + 1);

            int min = (int) minNumber.getValue();
            int max = (int) maxNumber.getValue();

            if (selection.equals("6") && min > max) {
                JOptionPane.showMessageDialog(
                        this,
                        "Minimum number cannot exceed maximum number."
                );
                return;
            }

            Roulette.RoundResult result = roulette.playRound(
                    selection,
                    min,
                    max,
                    wagerAmount
            );

            resultLabel.setText(
                    "Result: " + result.getNumber()
                    + " - " + result.getColor()
            );

            if (result.isWon()) {
                messageLabel.setText(
                        "You won! Payout multiplier: "
                        + result.getPayoutMultiplier()
                );
            } else {
                messageLabel.setText("You lost this round.");
            }

            updateBalance();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid wager amount."
            );
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        }
    }

    private void updateBalance() {
        balanceLabel.setText("Balance: $" + player.getBalance());
        currentBetLabel.setText(
                "Current Bet: $" + player.getWager().getCurrentBet()
        );
    }
}
