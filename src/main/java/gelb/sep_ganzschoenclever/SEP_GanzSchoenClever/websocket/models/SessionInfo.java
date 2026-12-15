package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models;

import org.springframework.web.socket.WebSocketSession;

public class SessionInfo {

    private final String browserGeneratedSessionId;
    private final WebSocketSession webSocketSession;

    public SessionInfo(String browserGeneratedSessionId, WebSocketSession webSocketSession) {
        this.browserGeneratedSessionId = browserGeneratedSessionId;
        this.webSocketSession = webSocketSession;
    }

    public String getBrowserGeneratedSessionIdId() { return browserGeneratedSessionId; }
    public WebSocketSession getWebSocketSession() { return webSocketSession; }
    public String toString() {
        return "SessionInfo: {browserGeneratedSessionId: " + browserGeneratedSessionId + ", webSocketSession: " + webSocketSession.getId() + "}";
    }
}
