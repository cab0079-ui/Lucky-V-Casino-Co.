//extends game


/**
 * Runs Roulette logic
 *
 * @author joseph
 * OpenAI ChatGPT (GPT-6) based on the assignment outline and 
 * requirements provided by the student
 */
package casino.games.roulette;

import casino.core.HumanPlayer;
import casino.core.Wager;
import casino.games.roulette.Wheel;

public class Roulette {

    private final Wheel wheel;

    public Roulette() {
        wheel = new Wheel();
    }

    /**
     * Plays one round of roulette.
     *
     * betType:
     * 1 = Red
     * 2 = Black
     * 3 = Green (0 or 00)
     * 4 = Even
     * 5 = Odd
     * 6 = Number range
     */
    public RoundResult playRound(
            HumanPlayer player,
            String betType,
            int min,
            int max,
            int wagerAmount) {

        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }

        if (betType == null || !betType.matches("[1-6]")) {
            throw new IllegalArgumentException("Invalid bet selection.");
        }

        if (betType.equals("6")) {
            if (min < 1 || max > 36 || min > max) {
                throw new IllegalArgumentException("Invalid number range.");
            }
        }

        Wager wager = player.getWager();

        if (!wager.placeBet(wagerAmount)) {
            throw new IllegalArgumentException(
                    "Invalid wager amount or insufficient credits.");
        }

        // Spin the wheel.
        Wheel.WheelResult result = wheel.spin();

        String number = result.getNumber();
        String color = result.getColor();
        String oddEven = result.getOddEven();

        boolean won = false;
        double payoutMultiplier = 0;

        // Determine whether the bet won.
        switch (betType) {
            case "1":
                won = color.equals("red");
                payoutMultiplier = 2.0;
                break;

            case "2":
                won = color.equals("black");
                payoutMultiplier = 2.0;
                break;

            case "3":
                won = color.equals("green");
                payoutMultiplier = 18.0;
                break;

            case "4":
                won = oddEven.equals("even");
                payoutMultiplier = 2.0;
                break;

            case "5":
                won = oddEven.equals("odd");
                payoutMultiplier = 2.0;
                break;

            case "6":
                int landedNumber = Integer.parseInt(number);

                won = landedNumber >= min && landedNumber <= max;

                int numberCount = max - min + 1;
                payoutMultiplier = 36.0 / numberCount;
                break;
        }

        // Update the player's credits.
        if (won) {
            wager.win(payoutMultiplier);
        } else {
            wager.lose();
        }

        return new RoundResult(
                number,
                color,
                oddEven,
                won,
                wagerAmount,
                payoutMultiplier,
                player.getBalance()
        );
    }

    /**
     * Stores the results of a roulette round.
     */
    public static class RoundResult {

        private final String number;
        private final String color;
        private final String oddEven;
        private final boolean won;
        private final int wagerAmount;
        private final double payoutMultiplier;
        private final int balance;

        public RoundResult(
                String number,
                String color,
                String oddEven,
                boolean won,
                int wagerAmount,
                double payoutMultiplier,
                int balance) {

            this.number = number;
            this.color = color;
            this.oddEven = oddEven;
            this.won = won;
            this.wagerAmount = wagerAmount;
            this.payoutMultiplier = payoutMultiplier;
            this.balance = balance;
        }

        public String getNumber() {
            return number;
        }

        public String getColor() {
            return color;
        }

        public String getOddEven() {
            return oddEven;
        }

        public boolean isWon() {
            return won;
        }

        public int getWagerAmount() {
            return wagerAmount;
        }

        public double getPayoutMultiplier() {
            return payoutMultiplier;
        }

        public int getBalance() {
            return balance;
        }
    }
}
