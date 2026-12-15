package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.ScoreCard;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.ScoreCard_old;

public class Player {
    private String username;
    private SessionInfo sessionInfo;
    private ScoreCard scoreCard;

    public Player(SessionInfo sessionInfo, String username) {
        this.sessionInfo = sessionInfo;
        this.username = username;
        this.scoreCard = new ScoreCard();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public SessionInfo getSessionInfo() { return sessionInfo; }
    public void setSessionInfo(SessionInfo sessionInfo) { this.sessionInfo = sessionInfo; }

    public ScoreCard getScoreCard() { return scoreCard; }
    public void setScoreCard(ScoreCard scoreCard) { this.scoreCard = scoreCard; }

    public String toString() {
        return "Player: {SessionInfo: " + sessionInfo.toString() + ", username :" + username + "}";
    }
}
