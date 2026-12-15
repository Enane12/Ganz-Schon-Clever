package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.SessionInfo;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.GetLobbies;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.JoinLobbyAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ErrorMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.UpdatePlayersMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.stream.Collectors;

@Component
public class JoinLobbyHandler implements MessageHandler {

    private final ObjectMapper objectMapper;

    // browserGeneratedSessionId -> Player
    private final Map<String, Player> players;

    // lobbyName -> lobby
    private final HashMap<String, Lobby> lobbies;

    Map<String, ScheduledFuture<?>> lobbiesToDelete;

    BroadcastUtil broadcastUtil;

    public JoinLobbyHandler(Map<String, Player> players, HashMap<String, Lobby> lobbies, Map<String, ScheduledFuture<?>> lobbiesToDelete) {
        this.objectMapper = new ObjectMapper();
        this.players = players;
        this.lobbies = lobbies;
        this.lobbiesToDelete = lobbiesToDelete;

        broadcastUtil = new BroadcastUtil(objectMapper);
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {

        String json = message.getPayload();
        Message data = objectMapper.readValue(json, Message.class);

        String type = data.getType();
        String browserGeneratedSessionId = data.getBrowserGeneratedSessionId();
        String username = data.getUsername();
        String lobbyName = data.getLobbyName();

        Lobby lobby = lobbies.get(lobbyName);

        // Add player to the lobby
        if (lobby != null && username != null) {
            lobby.addPlayer(browserGeneratedSessionId, players.get(browserGeneratedSessionId));

            // Update session tracking
            SessionInfo sessionInfo = new SessionInfo(browserGeneratedSessionId, session);
            players.put(browserGeneratedSessionId, new Player(sessionInfo, username));

            broadcastUtil.broadcast(lobby.getPlayersInLobbyAsWebSocketSession(), new UpdatePlayersMessage(lobby.getPlayersInLobbyAsUsername()));

            // Confirm successful join to the user
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new JoinLobbyAck("Joined lobby successfully")
            )));

            if(lobbiesToDelete.containsKey(lobbyName)) {
                ScheduledFuture<?> future = lobbiesToDelete.get(lobbyName);
                if (future != null) {
                    future.cancel(true); // Cancel the cleanup task
                }
                lobbiesToDelete.remove(lobbyName);
            }

        } else {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ErrorMessage(("Lobby not found or invalid username")
                    ))));
        }

    }
}
