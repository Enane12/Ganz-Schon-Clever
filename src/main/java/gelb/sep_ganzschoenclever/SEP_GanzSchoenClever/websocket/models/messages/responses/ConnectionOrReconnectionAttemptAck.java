package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class ConnectionOrReconnectionAttemptAck extends Message {
    private final String message;

    public ConnectionOrReconnectionAttemptAck(String message) {
        this.message = message;
    }

    public String getType() { return "ConnectionOrReconnectionAttemptAck"; }
    public String getMessage() { return message; }
}
