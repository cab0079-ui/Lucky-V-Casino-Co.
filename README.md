# Lucky V Casino

A virtual casino built for CS 321-01 as an object-oriented programming
project. A single player creates or loads a profile, then plays Blackjack,
Five Card Draw Poker or Roulette with a balance that is saved between
sessions. Built in Java with a Swing GUI.

## Team
- Kaleb Hankerson: poker, players, persistence,wagering, profile and game windows
- Chase Bradley: cards, Blackjack
- Joseph Dial: Roulette and the wheel

## Requirements
- Java JDK 25

## How to Run
**From an IDE (IntelliJ or NetBeans):** open the project and run
`casino.Main`.

**From the command line** (from the project root, with sources in `src`):

```
javac -d out $(find src -name "*.java")
java -cp out casino.Main
```

## How to Play
1. **Profile window.** Create a profile with a username (letters, numbers,
   `_` or `-`) and a starting balance of at least $100, or load an existing
   profile. A loaded profile keeps its saved balance.
2. **Game menu.** Choose Blackjack, Five Card Draw or Roulette, or log out.
3. **Play.** Place a bet or ante, make your decisions and see the result.
   Your balance updates after every round.
4. **Leave.** Back returns to the menu, Log Out returns to the profile window,
   and closing the window quits. Your balance is saved in each case.

### Games
- **Blackjack:** play against a dealer and an AI player with Hit and Stay.
  A blackjack pays 3:2.
- **Five Card Draw:** choose an ante ($10, $25 or $50), click the cards you
  want to discard, then Draw. You play against two AI opponents, the best
  hand wins the pot, and exact ties split it.
- **Roulette:** bet on red, black, green (0 or 00), even, odd or a range of
  numbers on a wheel with 0 and 00.

## Project Structure
```
casino
├── Main                 entry point
├── cards                Card, Deck, Rank, Suit
├── core                 Player, HumanPlayer, AIPlayer, Action, Wager
├── games
│   ├── poker            FiveCardDraw, HandEvaluator, HandRank
│   ├── blackjack        Blackjack, Hand
│   └── roulette         Roulette, Wheel
├── persistence          PlayerRepository, FilePlayerRepository
└── ui                   all Swing windows and panels
```
Only `casino.ui` uses Swing. The game classes contain the rules and know
nothing about the screen, and profiles are stored through the
`PlayerRepository` interface.

## Status
All three games are playable from the game menu, and profiles are saved
and loaded.

Known limitations:
- The game does not end when the balance reaches 0. You are only blocked
  from betting more than you have.
- Poker uses a fixed ante chosen before each hand, not a full betting round.
- Closing the window during a hand forfeits that hand's ante or bet.
- *(Update this line when Chase's Blackjack changes are in: Blackjack
  currently plays on its own credits and does not share the saved balance.)*

## AI Assistance
Parts of this project were written with help from AI tools. Acknowledgments
are in the headers of the affected files.

## IDE Notes
This project is developed across both IntelliJ and NetBeans.
Do not commit `.idea/`, `nbproject/`, or any compiled `.class` files.
See `.gitignore`.