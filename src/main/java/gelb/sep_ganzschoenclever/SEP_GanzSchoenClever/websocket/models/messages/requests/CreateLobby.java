package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class CreateLobby extends Message {

    private String lobbyName;
    private Lobby lobby;

    public CreateLobby(String lobbyName, Lobby lobby) {
        this.lobbyName = lobbyName;
        this.lobby = lobby;
    }

    @Override
    public String getType() {
        return "createLobby";
    }

    public String getLobbyName() {
        return lobbyName;
    }

    public Lobby getLobby() {
        return lobby;
    }
}
