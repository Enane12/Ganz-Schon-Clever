package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class JoinGameAck extends Message {
    private final String message;

    public JoinGameAck (String message) {
        this.message = message;
    }

    public String getType() { return "JoinGameAck"; }
    public String getMessage() { return message; }
}
