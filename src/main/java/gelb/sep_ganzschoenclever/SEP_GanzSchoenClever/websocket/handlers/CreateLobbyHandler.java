package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util.BroadcastUtil;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Lobby;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.Player;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.CreateLobbyAck;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.ErrorMessage;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses.UpdatePlayersMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CreateLobbyHandler implements MessageHandler {

    private final ObjectMapper objectMapper;

    // browserGeneratedSessionId -> Player
    private final Map<String, Player> players;

    // lobbyName -> lobby
    private final HashMap<String, Lobby> lobbies;

    private final BroadcastUtil broadcastUtil;

    public CreateLobbyHandler(Map<String, Player> players, HashMap<String, Lobby> lobbies, BroadcastUtil broadcastUtil) {
        this.objectMapper = new ObjectMapper();
        this.players = players;
        this.lobbies = lobbies;
        this.broadcastUtil = broadcastUtil;
    }

    @Override
    public void handle(WebSocketSession session, TextMessage message) throws Exception {

        String json = message.getPayload();
        Message data = objectMapper.readValue(json, Message.class);

        String type = data.getType();
        String browserGeneratedSessionId = data.getBrowserGeneratedSessionId();
        String username = data.getUsername();
        String lobbyName = data.getLobbyName();
        int numOfPlayersAllowed = data.getNumOfPlayerAllowed();

        if ((lobbies.get(lobbyName) == null)) {
            Lobby lobby = new Lobby(lobbyName, numOfPlayersAllowed);
            lobbies.put(lobbyName, lobby);
//            lobby.addPlayer(browserGeneratedSessionId, username);
            lobby.addPlayer(browserGeneratedSessionId, players.get(browserGeneratedSessionId));
//            broadcastUtil.broadcastLobbyUpdate(lobby, players);
//            broadcastUtil.broadcastLobbyUpdate(lobby);
//            broadcastUtil.broadcast(players.values().stream()
 //                   .map(p -> p.getSessionInfo().getWebSocketSession())
//                    .collect(Collectors.toCollection(ArrayList::new)), new UpdatePlayersMessage(lobby.getPlayersInLobbyAsUsername()));
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new CreateLobbyAck("Lobby created")
            )));
        } else {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(
                    new ErrorMessage(("Lobby already exists")
                    ))));
        }

    }
}
