package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

// logic of the game
public class GameService_old {
    private ArrayList<Player> players;
    private int currentPlayerIndex;
    private int currentRound;
    private ArrayList<Bonus> bonuses;
    private int maxRounds;

    public GameService_old(ArrayList<Player> players) {
        this.players = players;
        this.bonuses = new ArrayList<>();

        // Determine the number of rounds based on the number of players
        this.maxRounds = switch (players.size()) {
            case 4 -> 4; //4 Rounds
            case 3 -> 5; // 5 Rounds
            case 1, 2 -> 6; // 6 Rounds
            default -> throw new IllegalArgumentException("Unsupported number of players: " + players.size());
        };

        // randomly choosing who starts
        this.currentPlayerIndex = new Random().nextInt(players.size());
        this.currentRound = 1; // Game starts at round 1
    }

    public boolean isGameOver() {
        return currentRound > maxRounds;
    }

    public void playTurn() {
        Player currentPlayer = players.get(currentPlayerIndex);

        // logic of playing the turn
        // ...

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();

        // Check if round ends (all players had their turn)
        if (currentPlayerIndex == 0) {
            endRound();
        }
    }

    private void endRound() {
        // Apply round-specific logic
        for (Player player : players) {
//            player.markRound(currentRound); // Assuming markRound updates the player's state
        }

        // Assign bonuses for the round
        switch (currentRound) {
            case 1, 3:
                bonuses.add(Bonus.RETHROW);
                break;
            case 2:
                bonuses.add(Bonus.PLUS_ONE);
                break;
            case 4:
                // options
                System.out.println("choose bonus :");
                System.out.println("1. BLACK_CROSS");
                System.out.println("2. BLACK_SIX");

                // to read what choose the player
                Scanner scanner = new Scanner(System.in);
                int choice = scanner.nextInt();

                // add the choice of the Player
                if (choice == 1) {
                    bonuses.add(Bonus.BLACK_CROSS);
                    System.out.println("You have chosen BLACK_CROSS !");
                } else if (choice == 2) {
                    bonuses.add(Bonus.BLACK_SIX);
                    System.out.println("You have chosen BLACK_SIX !");
                } else {
                    System.out.println("You have to choose one of the following bonus: BLACK_CROSS or BLACK_SIX.");
                }
                break;

            case 5:
            case 6:
                // No bonus for these rounds
                break;
        }

        currentRound++;
    }
}