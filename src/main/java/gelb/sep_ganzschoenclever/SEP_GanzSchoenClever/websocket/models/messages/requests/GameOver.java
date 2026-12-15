package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

import java.util.HashMap;
import java.util.Map;


public class GameOver extends Message {
    private Map<String, Integer> finalScores;

    public GameOver() {
        this.finalScores = new HashMap<>();
    }
    public void setFinalScores(Map<String, Integer> finalScores) {
        this.finalScores = finalScores;
    }
    public Map<String, Integer> getFinalScores() {
        return finalScores;
    }

    @Override
    public String getType() {
        return "GameOver";
    }

}
