package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.DieDTO;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.ArrayList;
import java.util.List;

public class RestartGameAck extends Message {
    private boolean success;
    private String currentPlayer;
    private int round;
    private ArrayList<DieDTO> dice;

    public RestartGameAck(boolean success, String currentPlayer, int round, ArrayList<DieDTO> dice) {
        this.success = success;
        this.currentPlayer = currentPlayer;
        this.round = round;
        this.dice = dice;
    }

    @Override
    public String getType() {
        return "RestartGameAck";
    }

    // Getters and setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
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

    public ArrayList<DieDTO> getDice() {
        return dice;
    }

    public void setDice(ArrayList<DieDTO> dice) {
        this.dice = dice;
    }
}
