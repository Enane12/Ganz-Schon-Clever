package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.SessionInfo;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.requests.ConnectOrReconnectionAttempt;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ConnectionOrReconnectionAttemptAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ErrorMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Component
public class ConnectionOrReconnectionAttemptHandler implements MessageHandler {

    private final ObjectMapper objectMapper;

    // browserGeneratedSessionId -> Player
    private final Map<String, Player> players;

    private final Map<String, ScheduledFuture<?>> disconnectedPlayers;

    public ConnectionOrReconnectionAttemptHandler(Map<String, Player> players, Map<String, ScheduledFuture<?>> disconnectedPlayers) {
        this.objectMapper = new ObjectMapper();
        this.players = players;
        this.disconnectedPlayers = disconnectedPlayers;
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {

        String json = message.getPayload();
        Message data = objectMapper.readValue(json, Message.class);

        String browserGeneratedSessionId = data.getBrowserGeneratedSessionId();
        String username = data.getUsername();

        if (username == null || username.trim().isEmpty()) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ErrorMessage(("Invalid username")
                    ))));
            return;
        }

        if (disconnectedPlayers.containsKey(browserGeneratedSessionId)) {

            // Cancel the scheduled cleanup
            ScheduledFuture<?> future = disconnectedPlayers.get(browserGeneratedSessionId);
            if (future != null) {
                future.cancel(true); // Cancel the cleanup task
            }
            disconnectedPlayers.remove(browserGeneratedSessionId);

            // Re-add session to active sessions
            SessionInfo sessionInfo = new SessionInfo(browserGeneratedSessionId, session);
            players.put(browserGeneratedSessionId, new Player(sessionInfo, username));

            // Notify the user of successful reconnection
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ConnectionOrReconnectionAttemptAck("Reconnected successfully!")
            )));

            Player player = players.get(browserGeneratedSessionId);

            System.out.println("Player with username: "
                    + player.getUsername() +

                    ", browserGeneratedId: "
                    + player.getSessionInfo().getBrowserGeneratedSessionIdId() +

                    ", WebSocketSessionId: "
                    + player.getSessionInfo().getWebSocketSession().getId() + " has reconnected."
            );

        } else {
            boolean nameInUse = players.values().stream().anyMatch(p -> p.getUsername().equals(username)) ||
                    disconnectedPlayers.keySet().stream().anyMatch(id -> players.get(id).getUsername().equals(username));

            if (nameInUse) {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                        new ErrorMessage(("Name already in use")
                        ))));
            } else {
                SessionInfo sessionInfo = new SessionInfo(browserGeneratedSessionId, session);
                players.put(browserGeneratedSessionId, new Player(sessionInfo, username));

                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                        new ConnectionOrReconnectionAttemptAck("Username accepted")
                )));
            }
        }

    }
}
