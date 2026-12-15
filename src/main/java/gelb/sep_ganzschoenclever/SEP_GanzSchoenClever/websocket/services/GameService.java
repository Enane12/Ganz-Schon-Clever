package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.services;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.ScoreCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// logic of the game
public class GameService {
    private ArrayList<Die> silverPlatter;

    private int round;

    private int maxRounds;

    private ArrayList<Die> dice;
    private Die yellowDie = Die.YELLOW;
    private Die blueDie = Die.BLUE;
    private Die greenDie = Die.GREEN;
    private Die orangeDie = Die.ORANGE;
    private Die purpleDie = Die.PURPLE;
    private Die whiteDie = Die.WHITE;

    private ArrayList<Player> players;
    private int currentPlayerIndex;

    public GameService(ArrayList<Player> players) {
        silverPlatter = new ArrayList<>();
        round = 1;
        this.dice = new ArrayList<>();
        dice.add(yellowDie);
        dice.add(blueDie);
        dice.add(greenDie);
        dice.add(orangeDie);
        dice.add(purpleDie);
        dice.add(whiteDie);

        this.players = players;

        switch (players.size()) {
            case 1, 2:
                maxRounds = 6;
                break;

            case 3:
                maxRounds = 5;
                break;

            case 4:
                maxRounds = 4;
                break;
        }

        for (Player player: players) {
            player.setScoreCard(new ScoreCard());
        }

        this.currentPlayerIndex = 0;
    }
    public ArrayList<Player> getPlayers() {
        return players;
    }

    public Die getWhiteDie() {
        return whiteDie;
    }
    public Die getBlueDie() {
        return blueDie;
    }


    public Player getCurrPlayer() {
        if (players != null && !players.isEmpty() && currentPlayerIndex >= 0 && currentPlayerIndex < players.size()) {
            return players.get(currentPlayerIndex);
        } else {
            throw new IndexOutOfBoundsException("Current player index out of bounds or players list is empty");
        } }

    public int getRound() { return round; }

    public boolean isGameOver() {
        return round > maxRounds;
    }

    public void resetPickedDice() {
        for (Die die: dice)
            die.setPicked(false);
    }

    public void resetSelectedDice() {
        for (Die die: dice)
            die.setSelected(false);
    }

    public void resetSilverPlatter() { silverPlatter.clear(); }

    public void incrementRoundForAllPlayers() {
        round++;

        for(Player player: players) {
            player.getScoreCard().incrementRounds();
        }
    }

    // Purpose: to check if you can select the die. if true you can select, false you cannot
    public boolean selectDie(Die selectedDie) {
        if (silverPlatter.contains(selectedDie))
            return false;
        else
            resetSelectedDice();

        selectedDie.setSelected(true);
        return true;
    }

    // the integer is for the white in order to map which field the player has chosen to pick.
    // 0 -> yellow, 1 -> blue, 2 -> green, 3 -> orange, 4 -> purple
    public void pickDie(Die pickedDie, int field, String position) {
        Player currPlayer = players.get(currentPlayerIndex);
        ScoreCard  currPlayerScoreCard = currPlayer.getScoreCard();

        switch (pickedDie) {
            case YELLOW:
                currPlayerScoreCard.getYellowField().addCross(position);
                break;
            case BLUE:
                currPlayerScoreCard.getBlueField().addCross(pickedDie.getValue() + whiteDie.getValue());
                break;
            case GREEN:
                currPlayerScoreCard.getGreenField().addValue(pickedDie.getValue());
                break;
            case ORANGE:
                currPlayerScoreCard.getOrangeField().addValue(pickedDie.getValue());
                break;
            case PURPLE:
                currPlayerScoreCard.getPurpleField().addValue(pickedDie.getValue());
                break;
            case WHITE:
                switch (field) {
                    case 0:
                        currPlayerScoreCard.getYellowField().addCross(position);
                        break;
                    case 1:
                        currPlayerScoreCard.getBlueField().addCross(pickedDie.getValue() + blueDie.getValue());
                        break;
                    case 2:
                        currPlayerScoreCard.getGreenField().addValue(pickedDie.getValue());
                        break;
                    case 3:
                        currPlayerScoreCard.getOrangeField().addValue(pickedDie.getValue());
                        break;
                    case 4:
                        currPlayerScoreCard.getPurpleField().addValue(pickedDie.getValue());
                        break;
                }
                break;
            default:
                throw new IllegalArgumentException("Invalid die type: " + pickedDie);
        }

        pickedDie.setPicked(true);
        silverPlatter.add(pickedDie);

        for (Die die: dice) {
            if (die != pickedDie && !silverPlatter.contains(die) && pickedDie.getValue() > die.getValue()) {
                die.setPicked(true);
                silverPlatter.add(die);
            }
        }
    }

    public void rollDice() {
        resetSelectedDice();
        for (Die die : dice) {
            if (!die.isPicked() && !silverPlatter.contains(die)) {
                die.rollDie();
            }
        }
    }

    public void endTurn() {
        resetPickedDice();
        resetSelectedDice();
        resetSilverPlatter();
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }
    public ArrayList<Die> getAllDice() {
        ArrayList<Die> availableDice = new ArrayList<>();

        for (Die die : dice) {
            if (!die.isPicked() && !silverPlatter.contains(die)) {
                availableDice.add(die);
            }
        }
        return availableDice;
    }
    public boolean shouldEndRound() {
        return currentPlayerIndex == 0;
    }
    public void restartGame() {
        // Reset round to 1
        round = 1;

        // Reset dice
        dice.clear();
        dice.add(yellowDie);
        dice.add(blueDie);
        dice.add(greenDie);
        dice.add(orangeDie);
        dice.add(purpleDie);
        dice.add(whiteDie);

        // Reset silver platter
        silverPlatter.clear();

        // Reset max rounds based on number of players
        switch (players.size()) {
            case 1, 2:
                maxRounds = 6;
                break;
            case 3:
                maxRounds = 5;
                break;
            case 4:
                maxRounds = 4;
                break;
        }

        // Reset score cards for all players
        for (Player player : players) {
            player.setScoreCard(new ScoreCard());
        }

        // Reset current player to the first player
        currentPlayerIndex = 0;

        // Reset all dice states
        resetPickedDice();
        resetSelectedDice();
    }
}