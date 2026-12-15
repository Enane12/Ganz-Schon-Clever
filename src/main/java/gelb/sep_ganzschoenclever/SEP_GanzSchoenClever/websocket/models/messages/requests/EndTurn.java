package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class EndTurn extends Message {
    private String username;
    private String lobbyName;
    private String browserGeneratedSessionId;



    public EndTurn() {
    }


    @Override
    public String getType() {
        return "EndTurn";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public void setLobbyName(String lobbyName) {
        this.lobbyName = lobbyName;
    }

    public String getBrowserGeneratedSessionId() {
        return browserGeneratedSessionId;
    }

    public void setBrowserGeneratedSessionId(String browserGeneratedSessionId) {
        this.browserGeneratedSessionId = browserGeneratedSessionId;
    }
}