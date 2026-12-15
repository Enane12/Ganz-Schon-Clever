package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class JoinLobbyAck extends Message {
    private final String message;

    public JoinLobbyAck (String message) {
        this.message = message;
    }

    public String getType() { return "JoinLobbyAck"; }
    public String getMessage() { return message; }
}
