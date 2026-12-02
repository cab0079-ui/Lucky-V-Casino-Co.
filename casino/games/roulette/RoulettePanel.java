/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */

/**
 *
 * @author Joseph
 */

package casino.games.roulette;

import casino.core.HumanPlayer;
import casino.core.Wager;
import casino.games.roulette.Wheel;
import casino.games.roulette.Roulette;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class RoulettePanel extends JPanel {

    private final HumanPlayer player;
    private final Wheel wheel;

    private JLabel balanceLabel;
    private JLabel selectionLabel;
    private JLabel resultLabel;
    private JTextField wagerField;

    private BetSelection selectedBet;

    private interface BetRule {
        boolean wins(Wheel.WheelResult result);
    }

    private static class BetSelection {
        String name;
        double multiplier;
        BetRule rule;

        BetSelection(String name, double multiplier, BetRule rule) {
            this.name = name;
            this.multiplier = multiplier;
            this.rule = rule;
        }
    }

    public RoulettePanel(HumanPlayer player) {
        this.player = player;
        this.wheel = new Wheel();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        createInterface();
        updateBalance();
    }

    private void createInterface() {

        // Top section
        JPanel topPanel = new JPanel(new GridLayout(2, 1));

        JLabel title = new JLabel(
            "AMERICAN ROULETTE",
            SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 24));

        balanceLabel = new JLabel(
            "Credits: " + player.getBalance(),
            SwingConstants.CENTER
        );

        topPanel.add(title);
        topPanel.add(balanceLabel);

        add(topPanel, BorderLayout.NORTH);

        // Betting board
        JPanel board = new JPanel(new GridLayout(0, 3, 5, 5));
        board.setBorder(BorderFactory.createTitledBorder("Select Your Bet"));

        // Green bets
        addBetButton(board, "0", 36.0, r -> r.getNumber().equals("0"),
            new Color(0, 120, 0));

        addBetButton(board, "00", 36.0, r -> r.getNumber().equals("00"),
            new Color(0, 120, 0));

        addBetButton(board, "Green (0 or 00)", 18.0,
            r -> r.getColor().equals("green"),
            new Color(0, 120, 0));

        // Number bets: 1 through 36
        for (int number = 1; number <= 36; number++) {
            final String target = String.valueOf(number);

            Color buttonColor = wheelColor(number);

            addBetButton(
                board,
                target,
                36.0,
                r -> r.getNumber().equals(target),
                buttonColor
            );
        }

        add(board, BorderLayout.CENTER);

        // Outside bets
        JPanel bottomPanel = new JPanel(new GridLayout(0, 3, 5, 5));

        bottomPanel.setBorder(
            BorderFactory.createTitledBorder("Outside Bets")
        );

        addBetButton(bottomPanel, "Red", 2.0,
            r -> r.getColor().equals("red"), Color.RED);

        addBetButton(bottomPanel, "Black", 2.0,
            r -> r.getColor().equals("black"), Color.BLACK);

        addBetButton(bottomPanel, "Even", 2.0,
            r -> r.getOddEven().equals("even"), Color.GRAY);

        addBetButton(bottomPanel, "Odd", 2.0,
            r -> r.getOddEven().equals("odd"), Color.GRAY);

        // Dozen bets
        addBetButton(bottomPanel, "1st 12", 3.0,
            r -> inRange(r, 1, 12), Color.GRAY);

        addBetButton(bottomPanel, "2nd 12", 3.0,
            r -> inRange(r, 13, 24), Color.GRAY);

        addBetButton(bottomPanel, "3rd 12", 3.0,
            r -> inRange(r, 25, 36), Color.GRAY);

        addBetButton(bottomPanel, "1-18", 2.0,
            r -> inRange(r, 1, 18), Color.GRAY);

        addBetButton(bottomPanel, "19-36", 2.0,
            r -> inRange(r, 19, 36), Color.GRAY);

        // Wager controls
        JPanel controls = new JPanel(new GridLayout(0, 1, 5, 5));

        selectionLabel = new JLabel(
            "Selected bet: None",
            SwingConstants.CENTER
        );

        wagerField = new JTextField();
        wagerField.setHorizontalAlignment(JTextField.CENTER);

        JLabel wagerPrompt = new JLabel(
            "Enter wager amount:",
            SwingConstants.CENTER
        );

        JButton spinButton = new JButton("SPIN");
        spinButton.setFont(new Font("Arial", Font.BOLD, 18));
        spinButton.addActionListener(e -> spinWheel());

        resultLabel = new JLabel(
            "Choose a bet to begin.",
            SwingConstants.CENTER
        );

        JButton exitButton = new JButton("Exit to Game Menu");
        exitButton.addActionListener(e ->
            firePropertyChange("exitRoulette", false, true)
        );

        controls.add(selectionLabel);
        controls.add(wagerPrompt);
        controls.add(wagerField);
        controls.add(spinButton);
        controls.add(resultLabel);
        controls.add(exitButton);

        JPanel southPanel = new JPanel(new BorderLayout(5, 5));
        southPanel.add(bottomPanel, BorderLayout.CENTER);
        southPanel.add(controls, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
    }

    private void addBetButton(
        JPanel panel,
        String name,
        double multiplier,
        BetRule rule,
        Color color
    ) {
        JButton button = new JButton(name);

        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setOpaque(true);
        button.setFont(new Font("Arial", Font.BOLD, 12));

        button.addActionListener(e -> {
            selectedBet = new BetSelection(name, multiplier, rule);
            selectionLabel.setText("Selected bet: " + name);
            resultLabel.setText("Enter your wager and spin.");
        });

        panel.add(button);
    }

    private Color wheelColor(int number) {
        boolean red = (
            number == 1 || number == 3 || number == 5 ||
            number == 7 || number == 9 || number == 12 ||
            number == 14 || number == 16 || number == 18 ||
            number == 19 || number == 21 || number == 23 ||
            number == 25 || number == 27 || number == 30 ||
            number == 32 || number == 34 || number == 36
        );

        return red ? Color.RED : Color.BLACK;
    }

    private boolean inRange(
        Wheel.WheelResult result,
        int minimum,
        int maximum
    ) {
        try {
            int number = Integer.parseInt(result.getNumber());
            return number >= minimum && number <= maximum;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void spinWheel() {

        if (selectedBet == null) {
            resultLabel.setText("Please select a bet first.");
            return;
        }

        int amount;

        try {
            amount = Integer.parseInt(wagerField.getText().trim());
        } catch (NumberFormatException e) {
            resultLabel.setText("Enter a valid wager amount.");
            return;
        }

        Wager wager = player.getWager();

        if (!wager.placeBet(amount)) {
            resultLabel.setText(
                "Invalid wager or insufficient credits."
            );
            return;
        }

        // Use the existing Wheel class to spin.
        Wheel.WheelResult result = wheel.spin();

        boolean won = selectedBet.rule.wins(result);

        if (won) {
            wager.win(selectedBet.multiplier);

            resultLabel.setText(
                "Landed on " + result.getNumber()
                + " (" + result.getColor() + "). YOU WIN!"
            );
        } else {
            wager.lose();

            resultLabel.setText(
                "Landed on " + result.getNumber()
                + " (" + result.getColor() + "). YOU LOSE!"
            );
        }

        updateBalance();

        // Require a new selection for the next spin.
        selectedBet = null;
        selectionLabel.setText("Selected bet: None");
        wagerField.setText("");
    }

    private void updateBalance() {
        balanceLabel.setText(
            "Credits: " + player.getBalance()
        );
    }
}
