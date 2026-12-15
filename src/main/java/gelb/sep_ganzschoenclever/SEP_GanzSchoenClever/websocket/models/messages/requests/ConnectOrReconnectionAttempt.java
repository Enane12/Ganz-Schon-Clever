package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class ConnectOrReconnectionAttempt extends Message {

    private String browserGeneratedSessionId;
    private String username;

    public String getType() {
        return "reconnect";
    }

    public String getBrowserGeneratedSessionId() {
        return browserGeneratedSessionId;
    }

    public String getUsername() {
        return username;
    }
}
