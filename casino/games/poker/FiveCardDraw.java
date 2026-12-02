package casino.games.poker;

import casino.cards.Card;
import casino.cards.Deck;
import casino.core.AIPlayer;
import casino.core.HumanPlayer;
import casino.core.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Runs one round of five card draw: deal, draw phase, then showdown.
 * The round uses a Wager ante and a pot.
 *
 * @author Kaleb
 */
public class FiveCardDraw {

    private final Deck deck;
    // Key is the player, value is the 5 cards they hold
    private final Map<Player, List<Card>> playerHands;
    // Used to rank hands when deciding the winner
    private final HandEvaluator handEvaluator;
    private int pot;
    public static final int ANTE = 10;
    private int ante = ANTE;   // amount each player antes this hand
    public static final int AI_BALANCE = 100;
    /**
     * Creates a game with a freshly shuffled deck and an empty hand for each player.
     *
     * @param players the players at the table, in turn order
     */
    public FiveCardDraw(List<Player> players) {
        this.deck = new Deck();
        this.deck.shuffle();
        this.playerHands = new LinkedHashMap<>();
        this.handEvaluator = new HandEvaluator();

        for (Player player : players) {
            playerHands.put(player, new ArrayList<>());
        }
    }
    /**
     * Sets how much each player antes. Call before {@link #startRound()}.
     * Capped at {@link #AI_BALANCE} so the AI players can always cover it.
     *
     * @param ante the amount each player antes (1 to AI_BALANCE)
     * @throws IllegalArgumentException if the amount is outside that range
     */
    public void setAnte(int ante) {
        if (ante < 1 || ante > AI_BALANCE) {
            throw new IllegalArgumentException("Ante must be between 1 and " + AI_BALANCE);
        }
        this.ante = ante;
    }

    /**
     * Returns the amount each player antes this hand.
     *
     * @return the ante
     */
    public int getAnte() {
        return ante;
    }

    /**
     * Plays one full round and prints the winner.
     */
    public void play() {
        startRound();
        for (Player player : new ArrayList<>(playerHands.keySet())) {
            handleDrawPhase(player);
        }
        List<Player> winners = finishRound();
        if (winners.size() == 1) {
            System.out.println("Winner: " + winners.get(0).getName());
        } else if (winners.size() > 1) {
            System.out.println("Tie, pot split between " + winners.size() + " players");
        }
    }
    //Deals 5 cards to every player. Private since only play() should start a deal.
    private void dealInitialHands() {
        for (Player player : playerHands.keySet()) {
            List<Card> hand = playerHands.get(player);
            for (int i = 0; i < 5; i++) {
                hand.add(deck.drawCard());
            }
        }
    }
    private void collectAntes() {
        Iterator<Player> it = playerHands.keySet().iterator();
        while (it.hasNext()) {
            Player player = it.next();
            if (player.getWager().placeBet(ante)) {
                pot += ante;
            } else {
                it.remove();   // safe: removing through the iterator, not the map
            }
        }
    }
    private void payOut(List<Player> winners) {
        if (winners.isEmpty()) {
            return;
        }
        for (Player player : playerHands.keySet()) {
            player.getWager().lose();
        }
        int share = pot / winners.size();
        int oddChips = pot % winners.size();
        for (Player winner : winners) {
            winner.getWager().awardPot(share);
        }
        if (oddChips > 0) {
            winners.get(0).getWager().awardPot(oddChips);
        }
        pot = 0;
    }
    /**
     * Lets a player discard cards and draws the same number of replacements.
     *
     * @param player the player whose draw phase is being run
     */
    public int handleDrawPhase(Player player) {
        return discardAndDraw(player, player.chooseDiscards(playerHands.get(player)));
    }
    /**
     * Finds the player with the strongest hand. Ties go to whoever was
     * added to the table first.
     *
     * @return the winning player
     */
    private List<Player> determineWinners() {
        List<Player> winners = new ArrayList<>();
        List<Card> bestHand = null;
        for (Player player : playerHands.keySet()) {
            List<Card> hand = playerHands.get(player);
            int result = (bestHand == null) ? 1 : handEvaluator.compareHands(hand, bestHand);
            if (result > 0) {
                winners.clear();
                winners.add(player);
                bestHand = hand;
            } else if (result == 0) {
                winners.add(player);
            }
        }
        return winners;
    }
    /**
     * Plays five card draw hands against AI opponents until the player quits
     * or can no longer afford the ante.
     *
     * @param human the logged-in player
     * @param input the shared Scanner (never closed here)
     */
    public static void playPoker(HumanPlayer human, Scanner input) {
        while (true) {
            if (human.getBalance() < FiveCardDraw.ANTE) {
                System.out.println("Not enough credits to ante.");
                return;
            }

            List<Player> table = new ArrayList<>();
            table.add(human);
            table.add(new AIPlayer("AI 1", AI_BALANCE));
            table.add(new AIPlayer("AI 2", AI_BALANCE));

            new FiveCardDraw(table).play();

            System.out.println("Balance: $" + human.getBalance());
            System.out.print("Play another hand? (y/n): ");
            if (!input.nextLine().trim().equalsIgnoreCase("y")) {
                return;
            }
        }
    }
    /**
     * Returns a player's current cards.
     *
     * @param player the player to look up
     * @return that player's hand
     */
    public List<Card> getHand(Player player) {
        return playerHands.get(player);
    }
    /**
     * Collects the antes and deals five cards to each player who paid.
     */
    public void startRound() {
        collectAntes();
        dealInitialHands();
    }
    /**
     * Removes the given cards from a player's hand and draws the same number
     * of replacements.
     *
     * @param player the player drawing
     * @param discards the cards to throw away (must be in the player's hand)
     */
    public int discardAndDraw(Player player, List<Card> discards) {
        List<Card> hand = playerHands.get(player);
        hand.removeAll(discards);
        for (int i = 0; i < discards.size(); i++) {
            hand.add(deck.drawCard());
        }
        return discards.size();
    }
    /**
     * Finds the winner, pays out the pot and clears it.
     *
     * @return the winning player, or null if nobody could ante
     */
    public List<Player> finishRound() {
        List<Player> winners = determineWinners();
        payOut(winners);
        return winners;
    }
    public List<Player> getPlayers() { return new ArrayList<>(playerHands.keySet()); }

    public HandRank getHandRank(Player player) {
        return handEvaluator.handStrength(playerHands.get(player));
    }
    public int getPot() { return pot; }
}