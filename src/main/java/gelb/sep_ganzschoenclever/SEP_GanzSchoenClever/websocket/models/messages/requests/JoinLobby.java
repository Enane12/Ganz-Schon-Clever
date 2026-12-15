package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class JoinLobby extends Message {

    private String lobbyName;
    private String username;

    public String getType() {
        return "joinLobby";
    }

    public String getUsername() {
        return username;
    }

    public String getLobbyName() {
        return lobbyName;
    }
}
