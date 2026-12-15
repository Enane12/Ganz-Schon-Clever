package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;
import java.util.Map;

public class GameStateUpdateMessage extends Message {
    private ArrayList<DieDTO> dices;
    private String currentPlayer;
    private int round;
    private Map<String, String> scoreCards;

    public GameStateUpdateMessage(ArrayList<DieDTO> dices, String currentPlayer, int round, Map<String, String> scoreCards) {
        this.dices = dices;
        this.currentPlayer = currentPlayer;
        this.round = round;
        this.scoreCards = scoreCards;
    }
    public String getType() { return "GameStateUpdate"; }

    public ArrayList<DieDTO> getDices() { return dices; }

    public void setDice(ArrayList<DieDTO> dices) {
        this.dices = dices;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public Map<String, String> getScoreCards() {
        return scoreCards;
    }

    public void setScoreCards(Map<String, String> scoreCards) {
        this.scoreCards = scoreCards;
    }
}
