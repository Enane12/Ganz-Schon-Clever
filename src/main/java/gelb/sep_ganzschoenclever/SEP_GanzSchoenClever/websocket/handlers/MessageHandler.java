package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

public interface MessageHandler {
    void handle(WebSocketSession session, TextMessage message) throws Exception;
}
