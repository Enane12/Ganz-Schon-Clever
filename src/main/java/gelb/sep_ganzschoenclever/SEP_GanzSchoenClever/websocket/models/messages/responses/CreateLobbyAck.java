package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class CreateLobbyAck extends Message {
    private final String message;

    public CreateLobbyAck(String message) {
        this.message = message;
    }

    public String getType() { return "CreateLobbyAck"; }
    public String getMessage() { return message; }
}
