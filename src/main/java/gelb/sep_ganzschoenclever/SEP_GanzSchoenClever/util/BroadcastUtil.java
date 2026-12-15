package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Game;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.JoinGameAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.UpdatePlayersMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class BroadcastUtil {

    private final ObjectMapper objectMapper;

    public BroadcastUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void broadcast(List<WebSocketSession> sessions, Message message) throws Exception {
        String payload = objectMapper.writeValueAsString(message);

        for (WebSocketSession wss : sessions) {
            if (wss != null && wss.isOpen()) {
                wss.sendMessage((new TextMessage(payload)));
            }
        }

    }
}